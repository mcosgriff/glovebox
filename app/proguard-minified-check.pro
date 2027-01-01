# Only for the `minifiedCheck` build type (#151), never the release.
#
# The test APK leaves out the libraries the app also bundles and takes them from the app, but R8 minifies the
# app without seeing what the tests use, and drops it: the test runner or EndToEndTest then dies of
# NoClassDefFoundError before testing anything. So those libraries are kept whole here. The app's own code and
# every other library are minified as in the release, which is what the test is there to check.
-keep class androidx.concurrent.futures.** { *; }
-keep class androidx.tracing.** { *; }
-keep class kotlin.** { *; }
-keep class kotlinx.coroutines.** { *; }
