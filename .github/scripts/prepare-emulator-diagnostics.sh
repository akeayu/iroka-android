#!/usr/bin/env bash
set -euo pipefail

DIAG_DIR="$PWD/artifacts/emulator-diagnostics"
mkdir -p "$DIAG_DIR"

# Start ADB before the emulator runner launches its AVD.
adb start-server > "$DIAG_DIR/adb-server-start.txt" 2>&1

{
  echo "=== Pre-launch host diagnostics (UTC) ==="
  date -u
  uname -a
  echo "Logical CPUs: $(nproc)"
  free -h
  echo "=== KVM device ==="
  ls -l /dev/kvm
  echo "=== Emulator binary ==="
  emulator_bin="${ANDROID_SDK_ROOT:-${ANDROID_HOME:?ANDROID_SDK_ROOT or ANDROID_HOME must be set}}/emulator/emulator"
  if [[ ! -x "$emulator_bin" ]]; then
    echo "Android emulator executable not found or not executable: $emulator_bin" >&2
    exit 1
  fi

  # Version output is informational. Some hosted runners lack optional
  # desktop/audio libraries (for example libpulse.so.0) needed by QEMU's
  # version probe even though the emulator action can launch the AVD.
  if "$emulator_bin" -version; then
    echo "Emulator version probe completed."
  else
    probe_status=$?
    echo "WARNING: Optional emulator version probe failed (exit ${probe_status}); continuing diagnostics." >&2
  fi

  echo "=== ADB version ==="
  adb version
  echo "=== AVD inventory ==="
  avdmanager list avd
} > "$DIAG_DIR/host-prelaunch.txt" 2>&1

# Keep a bounded ADB/device watcher alive while the action boots the emulator.
# Once ADB reports a ready device, stream boot + test logcat until emulator teardown.
nohup bash -c '
set +e
dir="$1"
logcat_pid=""
cleanup() {
  if [[ -n "$logcat_pid" ]]; then
    kill "$logcat_pid" 2>/dev/null || true
    wait "$logcat_pid" 2>/dev/null || true
  fi
}
trap cleanup EXIT TERM INT

start="$(date +%s)"
for ((i=0; i<180; i++)); do
  {
    printf "\n=== ADB probe %s (elapsed %ss) ===\n" "$(date -u +%FT%TZ)" "$(( $(date +%s) - start ))"
    adb devices -l
  } >> "$dir/adb-device-watch.txt" 2>&1

  if [[ "$(adb -s emulator-5554 get-state 2>/dev/null)" == "device" ]]; then
    echo "Emulator became ADB-ready at $(date -u +%FT%TZ)" > "$dir/boot-ready.txt"
    adb -s emulator-5554 logcat -b all -v threadtime >> "$dir/logcat-boot-live.txt" 2>&1 &
    logcat_pid="$!"
    wait "$logcat_pid"
    exit 0
  fi
  sleep 5
done

echo "Emulator did not become ADB-ready within 900 seconds; last probe $(date -u +%FT%TZ)" > "$dir/boot-watch-timeout.txt"
' _ "$DIAG_DIR" > "$DIAG_DIR/startup-watcher.log" 2>&1 &
echo "$!" > "$DIAG_DIR/startup-watcher.pid"
