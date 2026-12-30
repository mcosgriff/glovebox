#!/usr/bin/env bash
# Which of ci.yml's checks a change can affect. ci.yml's `build` is the check main's ruleset requires, and a
# workflow that `paths:` leaves out never reports it, so a pull request that skipped CI could never merge. ci.yml
# therefore always runs, and this decides which of its jobs do; a job skipped by its `if` counts as passed.
#
#   ci-changes.sh <base> <head>   names the jobs to run, one `job=true|false` line each (for $GITHUB_OUTPUT)
#   ci-changes.sh                 everything: a run that isn't a pull request or a push to main (a dispatch)
#
# Each job's list is every file it reads, found in the build files, the tests and the scripts it calls, not
# guessed from folder names. A pattern is a bash pattern, where * also matches /. Change a list with the job.
set -euo pipefail

# What every Gradle job reads: the four modules (settings.gradle.kts includes all of them, so even
# :baselineprofile's build file is read by every build), the build files and wrapper, the version catalog
# and verification metadata, version.txt (the app's versionName) and LICENSE (copied into the APK).
gradle=(
  'app/*' 'data/*' 'domain/*' 'baselineprofile/*'
  'gradle/*' 'gradlew' 'gradlew.bat' '*.gradle.kts' 'gradle.properties'
  'version.txt' 'LICENSE'
  '.github/workflows/ci.yml' '.github/scripts/ci-changes.sh'
)
# unit-tests also reads the import docs (ImportFormatTest, ImportFilesTest, ImportViewModelTest and
# domain/build.gradle.kts), runs the bulletins script's tests and uploads coverage under codecov.yml.
unit_tests=("${gradle[@]}" 'docs/import/*' 'scripts/*' 'codecov.yml')
lint=("${gradle[@]}")
# release-build also runs the Exodus scan, with its pinned analyzer and the permissions list.
release_build=("${gradle[@]}" '.github/scripts/exodus-scan.sh' '.github/scripts/exodus-analyze.py'
  '.github/scripts/exodus-analyze.py.lock' '.github/privacy/*')

if [ $# -eq 0 ]; then
  files=''
  all=true
else
  base=$1 head=$2
  all=false
  # A new branch, or a base this clone doesn't have: nothing to compare with, so everything runs.
  if [[ $base =~ ^0+$ ]] || ! git cat-file -e "$base^{commit}" 2>/dev/null; then
    all=true
  else
    files=$(git diff --name-only "$base...$head")
  fi
fi

matches() {
  local -n patterns=$1
  [ "$all" = true ] && return 0
  local f p
  while IFS= read -r f; do
    [ -n "$f" ] || continue
    for p in "${patterns[@]}"; do
      # shellcheck disable=SC2053 # $p is a pattern on purpose
      [[ $f == $p ]] && return 0
    done
  done <<<"$files"
  return 1
}

for job in unit_tests lint release_build; do
  if matches "$job"; then echo "$job=true"; else echo "$job=false"; fi
done
