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
