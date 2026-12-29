#!/usr/bin/env bash
set -euo pipefail
dir=android/smarttubetv/build/outputs/apk/ststable/release
aapt="$ANDROID_HOME/build-tools/30.0.3/aapt"
for abi in universal arm64-v8a armeabi-v7a; do
  apk="$dir/Mundi_stable_0.1.${MUNDI_CODE}_$abi.apk"
  info=$("$aapt" dump badging "$apk")
  [[ "$info" == "package: name='com.mundi.tubetv' versionCode='$MUNDI_CODE' "* ]]
  grep -qx "sdkVersion:'26'" <<<"$info"
  grep -qx "application-label:'MundiTube'" <<<"$info"
  grep -q "application-icon-" <<<"$info"
  if grep -q '^application-debuggable' <<<"$info"; then exit 1; fi
  libs=$(unzip -Z1 "$apk" | awk -F/ '/^lib\/.*\.so$/{print $2}' | LC_ALL=C sort -u | xargs)
  expected=$abi
  if [[ $abi == universal ]]; then expected="arm64-v8a armeabi-v7a"; fi
  echo "$abi · $libs"
  for arch in $expected; do unzip -p "$apk" "lib/$arch/libmundispeech.so" >/dev/null; done
  [[ "$libs" == "$expected" ]]
done
