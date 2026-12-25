#!/usr/bin/env bash
set +e

DIAG_DIR="$PWD/artifacts/emulator-diagnostics"
mkdir -p "$DIAG_DIR" || exit 2

adb logcat -b all -v threadtime > "$DIAG_DIR/logcat-live.txt" 2>&1 &
LOGCAT_PID=$!

collect_emulator_diagnostics() {
  TEST_EXIT=$?
  trap - EXIT
  set +e
  {
    echo "=== In-emulator-action diagnostics (UTC) ==="
    date -u
    echo "=== ADB devices ==="
    timeout --signal=TERM --kill-after=5s 20s adb devices -l
    echo "=== Android process exit history ==="
    timeout --signal=TERM --kill-after=5s 20s adb -s emulator-5554 shell dumpsys activity exit-info org.iroka.android
    echo "=== IROKA memory state ==="
    timeout --signal=TERM --kill-after=5s 20s adb -s emulator-5554 shell dumpsys meminfo org.iroka.android
    echo "=== CPU and memory pressure ==="
    timeout --signal=TERM --kill-after=5s 20s adb -s emulator-5554 shell cat /proc/pressure/cpu /proc/pressure/memory
    echo "=== Process list ==="
    timeout --signal=TERM --kill-after=5s 20s adb -s emulator-5554 shell ps -A
    echo "=== Activity processes ==="
    timeout --signal=TERM --kill-after=5s 20s adb -s emulator-5554 shell dumpsys activity processes
    echo "=== DropBox app ANR records ==="
    timeout --signal=TERM --kill-after=5s 20s adb -s emulator-5554 shell dumpsys dropbox --print data_app_anr
    echo "=== DropBox system-server ANR records ==="
    timeout --signal=TERM --kill-after=5s 20s adb -s emulator-5554 shell dumpsys dropbox --print system_server_anr
    echo "=== DropBox system-server crash records ==="
    timeout --signal=TERM --kill-after=5s 20s adb -s emulator-5554 shell dumpsys dropbox --print system_server_crash
    echo "=== ANR trace directory ==="
    timeout --signal=TERM --kill-after=5s 20s adb -s emulator-5554 shell ls -l /data/anr
    echo "=== Pull ANR traces ==="
    timeout --signal=TERM --kill-after=5s 30s adb -s emulator-5554 pull /data/anr "$DIAG_DIR/anr"
    echo "=== Tombstone directory ==="
    timeout --signal=TERM --kill-after=5s 20s adb -s emulator-5554 shell ls -l /data/tombstones
    echo "=== Pull tombstones ==="
    timeout --signal=TERM --kill-after=5s 30s adb -s emulator-5554 pull /data/tombstones "$DIAG_DIR/tombstones"
  } > "$DIAG_DIR/device-state-live.txt" 2>&1
  kill -INT "$LOGCAT_PID" 2>/dev/null
  wait "$LOGCAT_PID" 2>/dev/null
  echo "Instrumentation exit code: $TEST_EXIT" >> "$DIAG_DIR/device-state-live.txt"
  exit "$TEST_EXIT"
}

trap collect_emulator_diagnostics EXIT
timeout --signal=TERM --kill-after=30s 35m ./gradlew --no-daemon --stacktrace :app:connectedDebugAndroidTest
TEST_EXIT=$?
exit "$TEST_EXIT"
