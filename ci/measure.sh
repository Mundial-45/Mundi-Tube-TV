set -eu
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
jdk=$(dirname "$(dirname "$(readlink -f "$(command -v javac)")")")
gcc -shared -fPIC -O3 -Inative/rnnoise -I"$jdk/include" -I"$jdk/include/linux" native/bridge.c native/rnnoise/*.c -lm -o "$tmp/libmundispeech.so"
javac -d "$tmp" $(find src -name SpeechFocus.java) ci/MeasureFocus.java
python3 ci/measure-speech.py "$tmp" "$1"
