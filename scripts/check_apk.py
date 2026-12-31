"""Check a built APK using Android SDK tools on the GitHub runner."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import xml.etree.ElementTree as ET
import zipfile

ANDROID = "{http://schemas.android.com/apk/res/android}"
PACKAGE = "pt.ruialexrib.maravilhabasket"
# Public certificate fingerprint of the locally signed v2.10 release.
CERT = "7c54b77e3aea79336fd0d1289628519569ad7865249f0ba0e712df656dab45be"


def require(condition, message):
    if not condition:
        raise SystemExit(message)


def check_manifest(root, debug):
    expected = PACKAGE + (".debug" if debug else "")
    require(root.get("package") == expected, "Unexpected package ID")
    permissions = [p.get(ANDROID + "name") for p in root if p.tag.startswith("uses-permission")]
    expected_permissions = {"android.permission.INTERNET", "android.permission.RECORD_AUDIO",
                                 "android.permission.REQUEST_INSTALL_PACKAGES"}
    if int(root.get(ANDROID + "versionCode", "0")) >= 24:
        expected_permissions.add("android.permission.CAMERA")
    notifications = int(root.get(ANDROID + "versionCode", "0")) >= 27
    if notifications:
        expected_permissions.update({"android.permission.POST_NOTIFICATIONS", "android.permission.ACCESS_NETWORK_STATE",
                                     "android.permission.WAKE_LOCK", "com.google.android.c2dm.permission.RECEIVE"})
    require(set(permissions) == expected_permissions,
            "Unexpected permissions")
    app = root.find("application")
    require(app is not None, "Missing application")
    for flag in ("allowBackup", "usesCleartextTraffic"):
        require(app.get(ANDROID + flag) == "false", f"Disable {flag}")
    require(ANDROID + "networkSecurityConfig" not in app.attrib, "Review network security overrides")
    if not debug:
        require(app.get(ANDROID + "debuggable", "false") == "false", "Debuggable release")
    components = [c for c in app if c.tag in ("activity", "activity-alias", "service", "receiver", "provider")]
    activity, receiver = app.find("activity"), app.find("receiver")
    if notifications:
        services = {node.get(ANDROID + "name"): node for node in app.findall("service")}
        job = "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService"
        require(set(services) == {PACKAGE + ".FamilyMessages", job,
                                  "com.google.firebase.components.ComponentDiscoveryService",
                                  "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery"}
                and all(s.get(ANDROID + "exported") == "false" for s in services.values())
                and services[job].get(ANDROID + "permission") == "android.permission.BIND_JOB_SERVICE"
                and app.get(ANDROID + "name") == PACKAGE + ".BasketApp", "Review notification services")
        push = next((r for r in app.findall("receiver") if r.get(ANDROID + "name") ==
                     "com.google.firebase.iid.FirebaseInstanceIdReceiver"), None)
        require(push is not None and push.get(ANDROID + "permission") == "com.google.android.c2dm.permission.SEND"
                and push.get(ANDROID + "exported") == "true"
                and [a.get(ANDROID + "name") for a in push.findall("intent-filter/action")] ==
                ["com.google.android.c2dm.intent.RECEIVE"], "Review protected FCM receiver")
    require(len(components) == (7 if notifications else 2) and activity is not None and receiver is not None and
            activity.get(ANDROID + "name") in (".Main", PACKAGE + ".Main") and
            receiver.get(ANDROID + "name") == PACKAGE + ".InstallResult" and
            receiver.get(ANDROID + "exported") == "false" and len(receiver) == 0,
            "Review Android components")


def check_endpoints(data):
    # No Worker URL belongs in either build variant.
    for raw in (data.lower(), data.replace(b"\0", b"").lower()):
        require(b".workers.dev" not in raw and not re.search(rb"https://[a-z0-9.-]+/lista\b", raw),
                "Embedded shopping server found")


def check_release(apk, metadata, root):
    version = root.get(ANDROID + "versionName")
    require(metadata["tag_name"] == "v" + version, "Release tag differs from APK version")
    assets = [a for a in metadata["assets"] if a["name"].endswith(".apk")]
    require(len(assets) == 1 and assets[0]["name"] == apk.name, "Expected one release APK")
    digest = hashlib.sha256(apk.read_bytes()).hexdigest()
    require(assets[0].get("digest") == "sha256:" + digest, "GitHub digest mismatch")
    require(digest in metadata["body"].split(), "Missing or mismatched SHA-256 in release notes")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("mode", choices=["debug", "release"])
    parser.add_argument("apk", type=Path)
    parser.add_argument("--metadata", type=Path)
    args = parser.parse_args()
    debug = args.mode == "debug"
    sdk = Path(os.environ["ANDROID_HOME"])
    tools = sdk / "build-tools/35.0.0"
    apk = args.apk.resolve()
    result = subprocess.check_output([tools / "apksigner", "verify", "--print-certs", apk], text=True)
    signers = re.findall(r"^Signer #[0-9]+ certificate SHA-256 digest: ([0-9a-f]+)$", result, re.M)
    require(len(signers) == 1, "Expected exactly one APK signer")
    require(signers[0] != CERT if debug else signers[0] == CERT, "Unexpected signing certificate")
    xml = subprocess.check_output([sdk / "cmdline-tools/latest/bin/apkanalyzer", "manifest", "print", apk])
    root = ET.fromstring(xml)
    check_manifest(root, debug)
    with zipfile.ZipFile(apk) as archive:
        for entry in archive.infolist():
            check_endpoints(archive.read(entry))
        require(not any(re.search(r"(?i)(^|/)(secrets/|credentials/|\.env|[^/]+\.(p12|jks|keystore|pem|key|env)$)",
                                  name) for name in archive.namelist()), "Sensitive APK entry")
    if debug:
        source = ET.parse("android/AndroidManifest.xml").getroot()
        check_manifest(source, False)
        for key in ("versionName", "versionCode"):
            require(root.get(ANDROID + key) == source.get(ANDROID + key), "APK version mismatch")
    else:
        require(args.metadata, "Release metadata required")
        check_release(apk, json.loads(args.metadata.read_text()), root)
    print("APK policy and signature verified")


if __name__ == "__main__":
    main()
