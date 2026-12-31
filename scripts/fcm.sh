#!/usr/bin/env bash
set -euo pipefail
mkdir -p /opt/fcm
fetch_library() {
  local sum="$1" url="$2" file="${2##*/}"
  case "$url" in
    https://dl.google.com/dl/android/maven2/*|https://repo.maven.apache.org/maven2/*) ;;
    *) exit 1 ;;
  esac
  curl -fsSL --retry 4 --max-time 120 "$url" -o "/tmp/$file"
  echo "$sum  /tmp/$file" | sha256sum -c -
  if [[ "$file" == *.aar ]]; then
    unzip -p "/tmp/$file" classes.jar > "/opt/fcm/${file%.aar}.jar"
  else
    cp "/tmp/$file" /opt/fcm/
  fi
  rm "/tmp/$file"
}
export -f fetch_library
xargs -P 6 -n 2 bash -euo pipefail -c 'fetch_library "$1" "$2"' _ < /opt/fcm.lock
