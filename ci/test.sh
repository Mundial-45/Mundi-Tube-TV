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
jdk=$(dirname "$(dirname "$(readlink -f "$(command -v javac)")")")
gcc -shared -fPIC -O3 -Inative/rnnoise -I"$jdk/include" -I"$jdk/include/linux" native/bridge.c native/rnnoise/*.c -lm -o "$tmp/libmundispeech.so"
javac -d "$tmp" $(find src -name SpeechFocus.java) ci/TestSpeech.java ci/TestInferenceTiming.java
java -ea -Djava.library.path="$tmp" -cp "$tmp" TestSpeech
java -ea -cp "$tmp" com.google.android.exoplayer2.audio.TestInferenceTiming
javac -d "$tmp" $(find src -name EpisodeTitle.java) ci/TestEpisodeTitle.java
java -ea -cp "$tmp" TestEpisodeTitle
javac -d "$tmp" $(find src -name SeriesOrder.java) ci/TestSeriesOrder.java
java -ea -cp "$tmp" TestSeriesOrder
javac -d "$tmp" $(find src -name IntroTiming.java) ci/TestIntroTiming.java
java -ea -cp "$tmp" TestIntroTiming
javac -d "$tmp" src/common/src/main/java/com/liskovsoft/smartyoutubetv2/common/athan/PrayerTimes.java ci/TestPrayerTimes.java
java -ea -cp "$tmp" TestPrayerTimes
