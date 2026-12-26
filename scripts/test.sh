#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
temp=$(mktemp -d)
trap 'rm -rf "$temp"' EXIT
java com.sun.tools.javac.Main -encoding UTF-8 -d "$temp" android/ServerAddress.java tests/ServerAddressTest.java
java -cp "$temp" pt.ruialexrib.maravilhabasket.ServerAddressTest
(cd servidor && node test.mjs)
