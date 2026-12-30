#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
temp=$(mktemp -d)
trap 'rm -rf "$temp"' EXIT
java com.sun.tools.javac.Main -cp "$ZXING_JAR" -d "$temp" android/RetailCode.java tests/RetailCodeTest.java
java -ea -cp "$temp:$ZXING_JAR" pt.ruialexrib.maravilhabasket.RetailCodeTest
java com.sun.tools.javac.Main -encoding UTF-8 -d "$temp" android/ServerAddress.java tests/ServerAddressTest.java android/UpdatePolicy.java tests/UpdatePolicyTest.java android/BasketActions.java tests/BasketActionsTest.java android/PullRefreshGesture.java tests/PullRefreshGestureTest.java
java -cp "$temp" pt.ruialexrib.maravilhabasket.ServerAddressTest
java -cp "$temp" pt.ruialexrib.maravilhabasket.UpdatePolicyTest
java -ea -cp "$temp" pt.ruialexrib.maravilhabasket.BasketActionsTest
java -cp "$temp" pt.ruialexrib.maravilhabasket.PullRefreshGestureTest
(cd servidor && node test.mjs)
node servidor/mcp/test.mjs
