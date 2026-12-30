# /// script
# requires-python = ">=3.9"
# ///
"""
Run after `--write-verification-metadata` (#246, #238). Key servers answer on some runs and not others:
a key that couldn't be downloaded once is listed under <ignored-keys>, and when a later run does download
it and trusts groups with it, Gradle keeps the old "ignored" entry. An ignored key wins, so the artifacts
it signs end up with neither a usable key nor a checksum, and verification fails on them. This drops every
ignored key that is also trusted (its key is then in verification-keyring.keys).

The same race can pin one artifact to a key (<pgp value>) that is also ignored, while the rest of the
component, signed by the same key, got checksums (#273). Unignoring the key would leave those untrusted, so
the pinned artifact gets a checksum too, from the file Gradle just verified in its cache.

A key is trusted only once its fingerprint has been checked against one its project publishes (#638). The
keys in UNCONFIRMED failed that check, so they stay ignored and what they sign is checked by checksum only.
Gradle trusts any key it can download, whatever <ignored-keys> says, so on every run this takes their
trust out again, keeps them ignored, and gives the artifacts they sign a checksum from Gradle's cache (the
artifacts Gradle just verified with them). To trust one later, check its fingerprint and delete its line.
"""
import base64
import hashlib
import os
import re
import sys
from pathlib import Path

UNCONFIRMED = {  # long key id: what it signs
    "4B1E11D5A4B91E89": "protobuf-javalite 3.19.1 (com.google.protobuf)",
    "F6CE9695C9318406": "ZXing core 3.5.4 (com.google.zxing)",
    "DA70BCBA6D76AD03": "kaml 0.79.0 (com.charleskorn.kaml)",
    "EB095DA7D2F6AC0E": "tensorflow-lite-metadata 0.2.0 (org.tensorflow)",
    "36AB7ACFFF2027B1": "snakeyaml-engine-kmp 3.1.1 (it.krzeminski)",
    "BCF4173966770193": "org.jetbrains:annotations 13.0",
    "EB380DC13C39F675": "com.intellij:annotations 12.0",
    "5ED22F661BBF0ACC": "sqlite4java 1.0.392 (com.almworks.sqlite4java)",
    "40A3C4432BD7308C": "juniversalchardet 1.0.3 (com.googlecode.juniversalchardet)",
    "F8AA8FC31B5A274B": "Dagger and Hilt 2.61 (com.google.dagger), a new key after 95115197C5227C08",
}
UNCONFIRMED_REASON = "Fingerprint not confirmed outside the key servers (#638)"

path = Path(sys.argv[1] if len(sys.argv) > 1 else "gradle/verification-metadata.xml")
text = path.read_text()
cache = Path(os.environ.get("GRADLE_USER_HOME", Path.home() / ".gradle")) / "caches/modules-2/files-2.1"

# Take out the trust Gradle gave the unconfirmed keys, remembering what it covered.
untrusted = []  # (long key id, group, name, version, regex)


def untrust(element):
    key = element.group(1)[-16:]
    if key not in UNCONFIRMED:
        return element.group(0)
    for attrs in re.findall(r'<(?:trusted-key|trusting) ([^>]*?)/?>', element.group(0)):
        a = dict(re.findall(r'(\w+)="([^"]*)"', attrs))
        if "group" in a:
            untrusted.append((key, a["group"], a.get("name"), a.get("version"), a.get("regex") == "true"))
    return ""


text = re.sub(r'\n *<trusted-key id="([0-9A-F]+)"(?: [\w-]+="[^"]*")*\s*(?:/>|>.*?</trusted-key>)', untrust, text, flags=re.S)

# Keep them ignored, whether Gradle kept the entry or the file was started again.
keep = {k for k, *_ in untrusted} | {k for k in re.findall(r'<ignored-key id="([0-9A-F]+)"', text) if k in UNCONFIRMED}
for key in keep:
    text = re.sub(r'\n *<ignored-key id="%s"[^>]*/>' % key, "", text)
entries = re.findall(r'\n *<ignored-key id="[0-9A-F]+"[^>]*/>', text)
entries += ['\n         <ignored-key id="%s" reason="%s"/>' % (k, UNCONFIRMED_REASON) for k in keep]
entries.sort(key=lambda e: re.search(r'id="([0-9A-F]+)"', e).group(1))
block = '\n      <ignored-keys>%s\n      </ignored-keys>' % "".join(entries) if entries else ""
if re.search(r'\n *<ignored-keys>.*?</ignored-keys>', text, re.S):
    text = re.sub(r'\n *<ignored-keys>.*?</ignored-keys>', lambda m: block, text, flags=re.S)
elif block:
    text = re.sub(r'(\n *<verify-signatures>[^<]*</verify-signatures>)', lambda m: m.group(1) + block, text)

trusted = {fp[-16:] for fp in re.findall(r'<trusted-key id="([0-9A-F]+)"', text)}
stale = [k for k in re.findall(r'<ignored-key id="([0-9A-F]+)"', text) if k in trusted]
for key in stale:
    text = re.sub(r'\n\s*<ignored-key id="%s"[^>]*/>' % key, "", text)

ignored = set(re.findall(r'<ignored-key id="([0-9A-F]+)"', text))


def signers(asc):
    """Long ids of the keys that made an .asc signature (issuer and issuer fingerprint subpackets)."""
    raw = asc.read_bytes()
    if raw.lstrip().startswith(b"-----BEGIN"):
        lines = raw.decode("ascii", "replace").replace("\r", "").split("\n")
        lines = lines[next(i for i, l in enumerate(lines) if l.startswith("-----BEGIN")) + 1:]
        lines = lines[:next(i for i, l in enumerate(lines) if l.startswith("-----END"))]
        if "" in lines and any(":" in l for l in lines[:lines.index("")]):
            lines = lines[lines.index("") + 1:]
        raw = base64.b64decode("".join(l for l in lines if l and not l.startswith("=")))
    head, i = raw[0], 1
    if head & 0x40:
        first = raw[i]
        i += 1 if first < 192 else 2 if first < 224 else 5
    else:
        i += {0: 1, 1: 2, 2: 4}.get(head & 3, 0)
    body, ids = raw[i:], set()
    if body[0] == 3:
        return {body[7:15].hex().upper()}
    j = 4
    for _ in range(2):
        size = int.from_bytes(body[j:j + 2], "big")
        sub, j, k = body[j + 2:j + 2 + size], j + 2 + size, 0
        while k < len(sub):
            n = sub[k]
            if n < 192:
                k += 1
            elif n < 255:
                n, k = ((n - 192) << 8) + sub[k + 1] + 192, k + 2
            else:
                n, k = int.from_bytes(sub[k + 1:k + 5], "big"), k + 5
            kind, data = sub[k] & 0x7F, sub[k + 1:k + n]
            if kind == 16:
                ids.add(data.hex().upper())
            elif kind == 33:
                ids.add(data[1:].hex().upper()[-16:])
            k += n
    return ids


def matching(pattern, value, regex):
    return pattern is None or (re.fullmatch(pattern, value) if regex else pattern == value)


def sha256_entry(name, digest, reason):
    return ('         <artifact name="%s">\n            <sha256 value="%s" origin="Generated by Gradle" reason="%s"/>\n'
            '         </artifact>\n') % (name, digest, reason)


# Give a checksum to each cached artifact that an untrusted key signed and that has none yet.
checksummed = []
absent = []  # not in the cache, so given no checksum; verification fails on any the build still uses
for key, group, name, version, regex in untrusted:
    for gdir in (d for d in (cache.iterdir() if regex else [cache / group]) if d.is_dir() and matching(group, d.name, regex)):
        for ndir in (d for d in gdir.iterdir() if d.is_dir() and matching(name, d.name, regex)):
            for vdir in (d for d in ndir.iterdir() if d.is_dir() and matching(version, d.name, regex)):
                g, n, v = gdir.name, ndir.name, vdir.name
                for asc in sorted(vdir.glob("*/*.asc")):
                    if key not in signers(asc):
                        continue
                    file = asc.name[:-4]
                    digests = {hashlib.sha256(f.read_bytes()).hexdigest() for f in vdir.glob("*/" + file)}
                    if not digests:  # only its signature was fetched: the build no longer uses it (#689)
                        absent.append("%s:%s:%s %s" % (g, n, v, file))
                        continue
                    if len(digests) != 1:
                        sys.exit("More than one copy in Gradle's cache, with different contents: %s:%s:%s %s" % (g, n, v, file))
                    head = '<component group="%s" name="%s" version="%s">' % (g, n, v)
                    comp = re.search(r' *%s\n(.*?)\n *</component>\n' % re.escape(head), text, re.S)
                    if comp and re.search(r'<artifact name="%s">' % re.escape(file), comp.group(1)):
                        continue  # has a checksum already, or a <pgp> pin that the next step replaces
                    entry = sha256_entry(file, digests.pop(), UNCONFIRMED_REASON)
                    if comp:
                        names = re.findall(r'<artifact name="([^"]+)">', comp.group(1))
                        later = [a for a in names if a > file]
                        at = (comp.start(1) + comp.group(1).index('         <artifact name="%s">' % later[0])
                              if later else comp.end(1) + 1)
                        text = text[:at] + entry + text[at:]
                    else:
                        block = '      %s\n%s      </component>\n' % (head, entry)
                        after = [m for m in re.finditer(r' *<component group="([^"]+)" name="([^"]+)" version="([^"]+)">', text)
                                 if m.groups() > (g, n, v)]
                        at = after[0].start() if after else text.index("   </components>")
                        text = text[:at] + block + text[at:]
                    checksummed.append("%s:%s:%s %s" % (g, n, v, file))

pinned = []


def checksum(component):
    group, name, version = component.group(1), component.group(2), component.group(3)

    def artifact(a):
        if not any(k[-16:] in ignored for k in re.findall(r'<pgp value="([0-9A-F]+)"', a.group(0))):
            return a.group(0)
        files = list((cache / group / name / version).glob("*/" + a.group(1)))
        if not files:  # an older version the build no longer fetches: leave its entry as it is (#689)
            absent.append("%s:%s:%s %s" % (group, name, version, a.group(1)))
            return a.group(0)
        if len(files) != 1:
            sys.exit("More than one copy in Gradle's cache: %s:%s:%s %s" % (group, name, version, a.group(1)))
        digest = hashlib.sha256(files[0].read_bytes()).hexdigest()
        pinned.append(a.group(1))
        return '<artifact name="%s">\n            <sha256 value="%s" origin="Generated by Gradle" reason="A key couldn\'t be downloaded"/>\n         </artifact>' % (a.group(1), digest)

    return re.sub(r'<artifact name="([^"]+)">.*?</artifact>', artifact, component.group(0), flags=re.S)


text = re.sub(r'<component group="([^"]+)" name="([^"]+)" version="([^"]+)">.*?</component>', checksum, text, flags=re.S)
path.write_text(text)
print("Kept unconfirmed keys ignored (#638):", ", ".join(sorted(keep)) if keep else "none")
print("Checksums for artifacts those keys sign:", ", ".join(checksummed) if checksummed else "none needed")
print("Dropped ignored keys that are trusted:", ", ".join(stale) if stale else "none")
print("Checksums for artifacts pinned to an ignored key:", ", ".join(pinned) if pinned else "none")
print("Not in Gradle's cache, so left as they were:", ", ".join(sorted(set(absent))) if absent else "none")
