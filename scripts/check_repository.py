"""Inspect tracked files without printing matches."""
from pathlib import Path
import re
import subprocess

PRIVATE = re.compile(
    r"(?i)(?:^|/)(?:secrets/|credentials/|\.wrangler/|\.env(?:\..*)?$|\.dev\.vars.*$|"
    r"wrangler\.(?:toml|jsonc?)$|local\.properties$|[^/]*worker\.js$)|"
    r"\.(?:p12|pfx|pem|jks|keystore|key|apk|aab|sqlite\d*|db|sql|txt|env|xlsx|zip|bundle|json)$"
)
CODE = re.compile(rb"(?i)(?<![a-z0-9])(?:[a-f0-9]{24}|[a-f0-9]{48})(?![a-z0-9])")
ENDPOINT = re.compile(rb"(?i)[a-z0-9.-]+\.workers\.dev\b")


def check(path, data):
    if path != ".env.example" and PRIVATE.search(path):
        raise SystemExit("Private or generated file tracked by Git")
    if CODE.search(data):
        raise SystemExit("Possible family or administrator code")
    if any(host != b"exemplo.workers.dev" for host in ENDPOINT.findall(data)):
        raise SystemExit("Unexpected Worker hostname")
    if path.startswith(("tests/", "servidor/test")):
        for host in re.findall(rb"https?://([a-z0-9.@-]+)", data, re.I):
            host = host.split(b"@")[-1]
            if not (host.endswith(b".example.org") or host in (b"example.org", b"127.0.0.1", b"localhost")):
                raise SystemExit("Use synthetic endpoints in tests")


if __name__ == "__main__":
    paths = subprocess.check_output(["git", "ls-files", "-z"]).decode().split("\0")
    for path in filter(None, paths):
        file = Path(path)
        if file.is_symlink() or not file.is_file():
            raise SystemExit("Unexpected link or missing tracked file")
        check(path, file.read_bytes())
    print("Repository policy verified")
