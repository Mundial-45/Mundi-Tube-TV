#!/usr/bin/env bash
set -euo pipefail
umask 077
key=$(mktemp "$RUNNER_TEMP/mundi.XXXXXX")
trap 'rm -f "$key"' EXIT
printf '%s' "${STORE:?}" | base64 -d > "$key"
unset STORE
tools="$ANDROID_HOME/build-tools/35.0.0"
mkdir -p dist
expected=$(cat ci/signing.sha256)
[[ $expected =~ ^[0-9a-f]{64}$ ]]
for abi in universal arm64-v8a armeabi-v7a; do
  case $abi in
    universal) suffix= ;;
    arm64-v8a) suffix=-arm64 ;;
    armeabi-v7a) suffix=-armv7 ;;
  esac
  src="input/Mundi_stable_0.1.${MUNDI_CODE}_$abi.apk"
  apk="dist/Mundi-Tube-TV$suffix.apk"
  "$tools/apksigner" sign --ks "$key" --ks-key-alias "$KEY_ALIAS" --ks-pass env:STORE_PASS --key-pass env:KEY_PASS --out "$apk" "$src"
  cert=$("$tools/apksigner" verify --print-certs "$apk")
  actual=$(awk '/^Signer #[0-9]+ certificate SHA-256 digest:/ {print $NF}' <<<"$cert")
  [[ "$actual" == "$expected" ]]
  info=$("$tools/aapt" dump badging "$apk")
  [[ $info == "package: name='com.mundi.tubetv' versionCode='$MUNDI_CODE' "* ]]
  grep -qx "sdkVersion:'26'" <<<"$info"
  if grep -q '^application-debuggable' <<<"$info"; then exit 1; fi
done
cd dist
base="https://github.com/Mundial-45/Mundi-Tube-TV/releases/download/v0.1.$MUNDI_CODE/Mundi-Tube-TV"
cat > update.json <<JSON
{"package":{"downloadUrl":"$base.apk","downloadUrlList_arm64-v8a":["$base-arm64.apk"],"downloadUrlList_armeabi-v7a":["$base-armv7.apk"]},"0.1.$MUNDI_CODE":{"versionCode":$MUNDI_CODE,"changelog":["Mundi Tube TV · 0.1.$MUNDI_CODE"]}}
JSON
sha256sum *.apk update.json >SHA256SUMS
