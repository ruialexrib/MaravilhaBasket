#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_HOME:?Set the Android SDK directory}"
: "${ENDPOINT:?Set the HTTPS URL ending in /lista}"
: "${KEYSTORE:?Set the signing keystore path}"
: "${PASS:?Set the signing password}"
[[ "$ENDPOINT" =~ ^https://[a-zA-Z0-9.-]+/lista$ ]] || exit 2
export PASS
B="$ANDROID_HOME/build-tools/35.0.0"
A="$ANDROID_HOME/platforms/android-35/android.jar"
mode=${1:-release}
[[ "$mode" == debug || "$mode" == release ]] || exit 2
version=$(sed -n 's/.*android:versionName="\([^"]*\)".*/\1/p' android/AndroidManifest.xml)
[[ "$version" =~ ^[0-9]+([.][0-9]+)*$ ]] || exit 2
mkdir -p build
work=$(mktemp -d "$PWD/build/session.XXXXXXXX")
trap 'rm -rf "$work"' EXIT
export TMPDIR="$work"
mkdir "$work/classes"
printf 'package pt.ruialexrib.maravilhabasket; final class BuildConfig { static final String ENDPOINT="%s"; }\n' "$ENDPOINT" > "$work/BuildConfig.java"
java com.sun.tools.javac.Main -encoding UTF-8 -source 8 -target 8 -bootclasspath "$A:$B/core-lambda-stubs.jar" -d "$work/classes" android/*.java "$work/BuildConfig.java"
"$B/d8" --min-api 26 --lib "$A" --output "$work" "$work"/classes/pt/ruialexrib/maravilhabasket/*.class
manifest=android/AndroidManifest.xml
if [[ "$mode" == debug ]]; then
  sed -e 's/package="pt.ruialexrib.maravilhabasket"/package="pt.ruialexrib.maravilhabasket.debug"/' \
      -e 's/android:name=".Main"/android:name="pt.ruialexrib.maravilhabasket.Main"/' \
      -e 's/android:label="MaravilhaBasket"/android:label="MaravilhaBasket Teste"/' "$manifest" > "$work/AndroidManifest.xml"
  manifest="$work/AndroidManifest.xml"
fi
"$B/aapt" package -f -M "$manifest" -S android/res -I "$A" -F "$work/temp.apk"
zip -qj "$work/temp.apk" "$work/classes.dex"
"$B/zipalign" -f 4 "$work/temp.apk" "$work/aligned.apk"
target="$work/app.apk"
"$B/apksigner" sign --ks "$KEYSTORE" --ks-pass env:PASS --out "$target" "$work/aligned.apk"
"$B/apksigner" verify --print-certs "$target"
"$B/aapt" dump badging "$target" | sed -n '1,10p'

name="MaravilhaBasket-${version}-${mode}.apk"
mv "$target" "build/$name"
(cd build && sha256sum "$name" > "$name.sha256" && sha256sum -c "$name.sha256")
echo "APK saved to build/$name"
