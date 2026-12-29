#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
ndk=${ANDROID_NDK_HOME:-}
if [[ ! -d "$ndk/toolchains" ]]; then
 ndk=$(find "${ANDROID_HOME:?}/ndk" -mindepth 1 -maxdepth 1 -type d | sort -V |tail -1)
fi
bin="$ndk/toolchains/llvm/prebuilt/linux-x86_64/bin"
for abi in arm64-v8a armeabi-v7a; do
 target=aarch64
 if [[ $abi == armeabi-v7a ]]; then target=armv7a; fi
 dest="../android/smarttubetv/src/main/jniLibs/$abi"
 mkdir -p "$dest"
 cc="$bin/${target}-linux-android26-clang"
 if [[ $abi == armeabi-v7a ]]; then cc="$bin/armv7a-linux-androideabi26-clang"; fi
 "$cc" -shared -fPIC -O3 -fvisibility=hidden -Irnnoise bridge.c rnnoise/*.c -lm -Wl,-z,max-page-size=16384 -Wl,--no-undefined -o "$dest/libmundispeech.so"
done
