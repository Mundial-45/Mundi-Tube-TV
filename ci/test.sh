#!/usr/bin/env bash
set -eu
tmp=$(mktemp -d)
javac -d "$tmp" $(find src -name DialogueDsp.java) ci/TestAudio.java
java -ea -cp "$tmp" TestAudio
