#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
rev=c056940aa7074b767f610992f6b4c1b0c6f49c24
if [[ ! -d android/.git ]]; then
  git clone --depth 1 --branch 32.99s https://github.com/yuliskov/SmartTube.git android
fi
test "$(git -C android rev-parse HEAD)" = "$rev"
git -C android submodule update --init --recursive
if [[ -f android/smarttubetv/google-services.json ]]; then
  git -C android diff --exit-code -- smarttubetv/google-services.json
  mv android/smarttubetv/google-services.json android/.git/upstream-firebase.json
fi
cp -R src/. android/
chmod +x android/gradlew
java Brand.java android/smarttubetv/src/ststable/res
manifest=android/smarttubetv/src/main/AndroidManifest.xml
# Publish a resolved label for Android installers that do not load localized resources.
sed -i '0,/android:label="@string\/app_name"/s//android:label="MundiTube"/' "$manifest"
sed -i 's/tools:replace="android:theme,android:allowBackup"/tools:replace="android:theme,android:allowBackup,android:label"/' "$manifest"
if ! grep -q 'other.UpdateProvider' "$manifest"; then
  sed -i '/<\/application>/i\        <provider android:name="com.liskovsoft.smartyoutubetv2.tv.ui.playback.other.UpdateProvider" android:authorities="${applicationId}.tube.updates" android:exported="false" android:grantUriPermissions="true"><meta-data android:name="android.support.FILE_PROVIDER_PATHS" android:resource="@xml/tube_paths"/></provider>' "$manifest"
fi
if ! grep -q 'android:roundIcon' "$manifest"; then
  sed -i 's/android:icon="@mipmap\/app_icon"/android:icon="@mipmap\/app_icon"\n        android:roundIcon="@mipmap\/app_icon"/' "$manifest"
fi

bash native/build.sh
mkdir -p android/smarttubetv/src/main/assets/licenses
cp native/rnnoise/COPYING android/smarttubetv/src/main/assets/licenses/RNNoise.txt
