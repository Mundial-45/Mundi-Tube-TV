#!/usr/bin/env bash
# Run on a test device with MundiTube installed and the home screen unlocked.
set -euo pipefail
adb_bin=${ADB:-adb}
serial=${1:?Usage: bash ci/tv-smoke.sh SERIAL [report-directory]}
report=${2:-tv-smoke}
package=com.mundi.tubetv
device=("$adb_bin" -s "$serial")
mkdir -p "$report"
"${device[@]}" shell pm path "$package" > "$report/package.txt"
"${device[@]}" shell am force-stop "$package"
component=$("${device[@]}" shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.LEANBACK_LAUNCHER "$package" | tail -1 | tr -d '\r')
[[ "$component" == "$package/"* ]]
"${device[@]}" shell am start -W -n "$component" > "$report/startup.txt"
grep -q 'Status: ok' "$report/startup.txt"
"${device[@]}" shell dumpsys gfxinfo "$package" reset >/dev/null
for key in DPAD_LEFT DPAD_DOWN DPAD_UP DPAD_RIGHT DPAD_DOWN DPAD_UP; do
    "${device[@]}" shell input keyevent "KEYCODE_$key"
done
"${device[@]}" shell pidof "$package" > "$report/pid.txt"
test -s "$report/pid.txt"
"${device[@]}" shell dumpsys meminfo "$package" > "$report/memory.txt"
"${device[@]}" shell dumpsys gfxinfo "$package" > "$report/frames.txt"
printf 'Reports written to %s\n' "$report"
