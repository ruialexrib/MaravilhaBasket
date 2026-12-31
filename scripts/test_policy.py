"""Offline regression tests with synthetic data only."""
import hashlib
from pathlib import Path
import tempfile
import unittest
import xml.etree.ElementTree as ET

from check_apk import ANDROID, check_manifest, check_release, check_endpoints
from check_repository import check


class PolicyTests(unittest.TestCase):
    def test_repository(self):
        check(".env.example", b"ENDPOINT=https://example.invalid/lista")
        for path, data in [("secrets/file", b""), ("key.p12", b""), (".env", b""),
                           ("source", b"a" * 24), ("source", b"b" * 48),
                           ("source", b"test." + b"workers.dev"),
                           ("tests/input", b"https://" + b"unexpected.invalid")]:
            with self.assertRaises(SystemExit):
                check(path, data)

    def test_manifest(self):
        root = ET.parse("android/AndroidManifest.xml").getroot()
        check_manifest(root, False)
        camera = next(p for p in root.findall("uses-permission") if p.get(ANDROID + "name") == "android.permission.CAMERA")
        root.remove(camera)
        with self.assertRaises(SystemExit):
            check_manifest(root, False)
        root.append(camera)
        push = root.findall("application/receiver")[1]
        permission = ANDROID + "permission"
        saved = push.attrib.pop(permission)
        with self.assertRaises(SystemExit):
            check_manifest(root, False)
        push.set(permission, saved)
        receiver = root.find("application/receiver")
        receiver.set(ANDROID + "exported", "true")
        with self.assertRaises(SystemExit):
            check_manifest(root, False)
        receiver.set(ANDROID + "exported", "false")
        for flag in ("allowBackup", "usesCleartextTraffic", "debuggable"):
            app = root.find("application")
            app.set(ANDROID + flag, "true")
            with self.assertRaises(SystemExit):
                check_manifest(root, False)
            app.set(ANDROID + flag, "false")
        ET.SubElement(root, "uses-permission", {ANDROID + "name": "unexpected"})
        with self.assertRaises(SystemExit):
            check_manifest(root, False)

    def test_endpoint_privacy(self):
        check_endpoints(b"https://api.github.com/repos/example")
        for address in ("https://example.org/lista", "sample." + "workers.dev"):
            for encoding in ("utf-8", "utf-16le"):
                with self.assertRaises(SystemExit):
                    check_endpoints(address.encode(encoding))

    def test_release(self):
        with tempfile.TemporaryDirectory() as folder:
            apk = Path(folder) / "sample.apk"
            apk.write_bytes(b"synthetic")
            digest = hashlib.sha256(apk.read_bytes()).hexdigest()
            meta = {"tag_name": "v1", "body": digest,
                    "assets": [{"name": apk.name, "digest": "sha256:" + digest}]}
            root = ET.Element("manifest", {ANDROID + "versionName": "1"})
            check_release(apk, meta, root)
            apk.write_bytes(b"changed")
            with self.assertRaises(SystemExit):
                check_release(apk, meta, root)


if __name__ == "__main__":
    unittest.main()
