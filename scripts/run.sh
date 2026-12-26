#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
case "${1:-}" in
  test) exec bash scripts/test.sh ;;
  debug)
    export ENDPOINT="${ENDPOINT:-https://exemplo.invalid/lista}"
    export KEYSTORE="${DEBUG_DIR:-/debug}/debug.p12"
    export PASS=android
    if [[ ! -f "$KEYSTORE" ]]; then
      keytool -genkeypair -alias debug -keystore "$KEYSTORE" -storetype PKCS12 \
        -storepass:env PASS -keyalg RSA -keysize 2048 -validity 3650 -dname "CN=MaravilhaBasket Debug"
    fi
    ;;
  release)
    [[ -n "${ENDPOINT:-}" && "$ENDPOINT" != *".invalid/"* ]] || { echo 'Set the release endpoint.' >&2; exit 2; }
    export KEYSTORE="${SECRETS_DIR:-/run/secrets}/keystore"
    password_file="${SECRETS_DIR:-/run/secrets}/password"
    [[ -s "$KEYSTORE" && -s "$password_file" ]] || { echo 'Missing signing files.' >&2; exit 2; }
    PASS=$(cat "$password_file")
    export PASS="${PASS%$'\r'}"
    ;;
  *) echo 'Choose test, debug or release.' >&2; exit 2 ;;
esac
bash scripts/test.sh
exec bash build.sh "$1"
