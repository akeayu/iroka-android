#!/usr/bin/env bash
set +e

DIAG_DIR="$PWD/artifacts/emulator-diagnostics"
mkdir -p "$DIAG_DIR" || exit 2

collect_emulator_diagnostics() {
  TEST_EXIT="$1"
  trap - EXIT
  set +e

  {
    echo "=== In-emulator-action diagnostics (UTC) ==="
    date -u
    echo "=== ADB devices ==="
    gtimeout --signal=TERM --kill-after=5s 20s adb devices -l
    echo "=== Android process exit history ==="
    gtimeout --signal=TERM --kill-after=5s 20s adb -s emulator-5554 shell dumpsys activity exit-info org.iroka.android
    echo "=== IROKA memory state ==="
    gtimeout --signal=TERM --kill-after=5s 20s adb -s emulator-5554 shell dumpsys meminfo org.iroka.android
    echo "=== Emulator CPU state ==="
    gtimeout --signal=TERM --kill-after=5s 20s adb -s emulator-5554 shell dumpsys cpuinfo
    echo "=== Process list ==="
    gtimeout --signal=TERM --kill-after=5s 20s adb -s emulator-5554 shell ps -A
    echo "=== Activity processes ==="
    gtimeout --signal=TERM --kill-after=5s 20s adb -s emulator-5554 shell dumpsys activity processes
    echo "=== DropBox app ANR records ==="
    gtimeout --signal=TERM --kill-after=5s 30s adb -s emulator-5554 shell dumpsys dropbox --print data_app_anr
    echo "=== DropBox app crash records ==="
    gtimeout --signal=TERM --kill-after=5s 20s adb -s emulator-5554 shell dumpsys dropbox --print data_app_crash
    echo "=== DropBox system-server ANR records ==="
    gtimeout --signal=TERM --kill-after=5s 20s adb -s emulator-5554 shell dumpsys dropbox --print system_server_anr
    echo "=== DropBox system-server crash records ==="
    gtimeout --signal=TERM --kill-after=5s 20s adb -s emulator-5554 shell dumpsys dropbox --print system_server_crash
    echo "=== ANR trace directory ==="
    gtimeout --signal=TERM --kill-after=5s 20s adb -s emulator-5554 shell ls -l /data/anr
    echo "=== Tombstone directory ==="
    gtimeout --signal=TERM --kill-after=5s 20s adb -s emulator-5554 shell ls -l /data/tombstones
    echo "=== Logcat snapshot ==="
    gtimeout --signal=TERM --kill-after=5s 45s adb -s emulator-5554 logcat -b all -d -v threadtime
    echo "Instrumentation exit code: $TEST_EXIT"
  } > "$DIAG_DIR/device-state-live.txt" 2>&1

  exit "$TEST_EXIT"
}

trap 'collect_emulator_diagnostics "$?"' EXIT
gtimeout --signal=TERM --kill-after=30s 35m ./gradlew --no-daemon --stacktrace :app:connectedDebugAndroidTest
exit "$?"
