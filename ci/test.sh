#!/usr/bin/env bash
set -eu
tmp=$(mktemp -d)
javac -d "$tmp" $(find src -name DialogueDsp.java) ci/TestAudio.java
java -ea -cp "$tmp" TestAudio
javac -d "$tmp" \
  src/common/src/main/java/com/liskovsoft/smartyoutubetv2/common/misc/ChannelBlacklist.java \
  src/common/src/main/java/com/liskovsoft/smartyoutubetv2/common/misc/CrashLog.java \
  src/common/src/main/java/com/liskovsoft/smartyoutubetv2/common/misc/LiteMemoryPolicy.java \
  ci/TestStability.java
java -ea -cp "$tmp" TestStability
javac -d "$tmp" \
  src/common/src/main/java/com/liskovsoft/smartyoutubetv2/common/misc/AccountProfiles.java \
  ci/TestAccounts.java
java -ea -cp "$tmp" TestAccounts
