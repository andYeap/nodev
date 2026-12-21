#!/usr/bin/env bash
# Pemeriksaan penuh sebelum commit: tes unit + lint + build debug + build release, lalu ringkasan hasil.
# Berjalan dalam scope systemd dengan batas memori dan CPU bila tersedia, satu pekerjaan berat sekali jalan.
# Pemakaian: scripts/check.sh [tugas-gradle...]   (default: :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleRelease)
set -euo pipefail
cd "$(dirname "$0")/.."

if [ -z "${JAVA_HOME:-}" ] && command -v mise >/dev/null; then
  JAVA_HOME=$(mise where java@21 2>/dev/null || true)
  export JAVA_HOME
fi
export ANDROID_HOME=${ANDROID_HOME:-$HOME/Android/Sdk}

available_kb=$(awk '/MemAvailable/ {print $2}' /proc/meminfo 2>/dev/null || echo 0)
if [ "$available_kb" -gt 0 ] && [ "$available_kb" -lt 3145728 ]; then
  echo "memori tersedia $((available_kb / 1024)) MiB, di bawah 3 GiB: tutup proses lain dulu" >&2
  exit 1
fi

tasks=("$@")
[ ${#tasks[@]} -gt 0 ] || tasks=(:app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleRelease)

wrap=()
if command -v systemd-run >/dev/null; then
  wrap=(systemd-run --user --scope -q -p MemoryMax=6G -p CPUQuota=400%)
fi

status=0
"${wrap[@]}" nice -n 15 ./gradlew "${tasks[@]}" -q || status=$?
scripts/test-summary.sh || status=$?
exit "$status"
