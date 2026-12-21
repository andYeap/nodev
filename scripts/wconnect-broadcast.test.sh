#!/usr/bin/env bash
# Menguji integrasi broadcast pada skrip lokal wconnect memakai mock adb.
# Jalankan: bash scripts/wconnect-broadcast.test.sh
set -euo pipefail

WCONNECT_BIN="${WCONNECT_BIN:-/home/nganu/.local/bin/wconnect}"
ACTION="io.github.andyeap.nodev.action.WIRELESS_PEER_STATUS"
COMPONENT="io.github.andyeap.nodev/.wireless.WirelessPeerReceiver"
DEVICE="192.168.1.50:37099"
USB_DEVICE="R9WN123456"

if [[ ! -x "${WCONNECT_BIN}" ]]; then
  echo "GAGAL: wconnect tidak ditemukan atau tidak executable: ${WCONNECT_BIN}" >&2
  exit 1
fi

tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT

mkdir -p "${tmp}/bin"

cat > "${tmp}/bin/hostname" <<'EOF'
#!/usr/bin/env bash
if [[ "${1:-}" == "-s" ]]; then
  echo "mockhost"
else
  echo "mockhost.local"
fi
EOF
chmod +x "${tmp}/bin/hostname"

cat > "${tmp}/bin/adb" <<'EOF'
#!/usr/bin/env bash
set -euo pipefail

log_file="${MOCK_ADB_LOG:?}"
printf '%s\n' "$*" >> "${log_file}"

if [[ "${1:-}" == "start-server" ]]; then
  exit 0
fi

if [[ "${1:-}" == "mdns" && "${2:-}" == "services" ]]; then
  if [[ -f "${MOCK_MDNS_FILE:-}" ]]; then
    cat "${MOCK_MDNS_FILE}"
  fi
  exit 0
fi

if [[ "${1:-}" == "devices" ]]; then
  echo "List of devices attached"
  if [[ -f "${MOCK_DEVICES_FILE:-}" ]]; then
    cat "${MOCK_DEVICES_FILE}"
  fi
  exit 0
fi

if [[ "${1:-}" == "connect" ]]; then
  ep="${2:-}"
  printf '%s\tdevice\n' "${ep}" >> "${MOCK_DEVICES_FILE}"
  echo "connected to ${ep}"
  exit 0
fi

if [[ "${1:-}" == "disconnect" ]]; then
  : > "${MOCK_DEVICES_FILE}"
  echo "disconnected everything"
  exit 0
fi

if [[ "${1:-}" == "-s" && "${3:-}" == "shell" && "${4:-}" == "am" && "${5:-}" == "broadcast" ]]; then
  if [[ "${MOCK_BROADCAST_FAIL:-0}" == "1" ]]; then
    echo "Error: broadcast failed" >&2
    exit 1
  fi
  echo "Broadcasting: Intent {}"
  exit 0
fi

exit 0
EOF
chmod +x "${tmp}/bin/adb"

assert_contains() {
  local label="$1"
  local file="$2"
  local needle="$3"
  if ! grep -qxF -- "${needle}" "${file}"; then
    printf 'GAGAL: %s\n--- diharapkan baris\n%s\n--- isi log\n' "${label}" "${needle}" >&2
    cat "${file}" >&2
    exit 1
  fi
}

assert_not_contains() {
  local label="$1"
  local file="$2"
  local needle="$3"
  if grep -qF -- "${needle}" "${file}"; then
    printf 'GAGAL: %s\n--- tidak diharapkan mengandung\n%s\n--- isi log\n' "${label}" "${needle}" >&2
    cat "${file}" >&2
    exit 1
  fi
}

assert_eq() {
  local label="$1"
  local want="$2"
  local got="$3"
  if [[ "${want}" != "${got}" ]]; then
    printf 'GAGAL: %s\n--- diharapkan\n%s\n--- didapat\n%s\n' "${label}" "${want}" "${got}" >&2
    exit 1
  fi
}

reset_case() {
  local case_dir="$1"
  rm -rf "${case_dir}"
  mkdir -p "${case_dir}"
  : > "${case_dir}/adb.log"
  : > "${case_dir}/devices.txt"
  : > "${case_dir}/mdns.txt"
}

# 1. connect memakai hostname -s default
case_dir="${tmp}/case_connect_default"
reset_case "${case_dir}"
printf 'adb-test\t_adb-tls-connect._tcp\t%s\n' "${DEVICE}" > "${case_dir}/mdns.txt"
env \
  PATH="${tmp}/bin:${PATH}" \
  MOCK_ADB_LOG="${case_dir}/adb.log" \
  MOCK_DEVICES_FILE="${case_dir}/devices.txt" \
  MOCK_MDNS_FILE="${case_dir}/mdns.txt" \
  "${WCONNECT_BIN}" connect >/dev/null
assert_contains \
  "connect default host label" \
  "${case_dir}/adb.log" \
  "-s ${DEVICE} shell am broadcast -a ${ACTION} -n ${COMPONENT} --es state connected --es host mockhost"

# 2. connect memakai override WCONNECT_HOST_LABEL (termasuk spasi)
case_dir="${tmp}/case_connect_override"
reset_case "${case_dir}"
printf 'adb-test\t_adb-tls-connect._tcp\t%s\n' "${DEVICE}" > "${case_dir}/mdns.txt"
env \
  PATH="${tmp}/bin:${PATH}" \
  MOCK_ADB_LOG="${case_dir}/adb.log" \
  MOCK_DEVICES_FILE="${case_dir}/devices.txt" \
  MOCK_MDNS_FILE="${case_dir}/mdns.txt" \
  WCONNECT_HOST_LABEL="Work Laptop" \
  "${WCONNECT_BIN}" connect >/dev/null
assert_contains \
  "connect override host label" \
  "${case_dir}/adb.log" \
  "-s ${DEVICE} shell am broadcast -a ${ACTION} -n ${COMPONENT} --es state connected --es host 'Work Laptop'"

# 2b. WCONNECT_HOST_LABEL hanya spasi jatuh kembali ke hostname -s default
case_dir="${tmp}/case_connect_blank_override"
reset_case "${case_dir}"
printf 'adb-test\t_adb-tls-connect._tcp\t%s\n' "${DEVICE}" > "${case_dir}/mdns.txt"
env \
  PATH="${tmp}/bin:${PATH}" \
  MOCK_ADB_LOG="${case_dir}/adb.log" \
  MOCK_DEVICES_FILE="${case_dir}/devices.txt" \
  MOCK_MDNS_FILE="${case_dir}/mdns.txt" \
  WCONNECT_HOST_LABEL="   " \
  "${WCONNECT_BIN}" connect >/dev/null
assert_contains \
  "connect blank override falls back to default host label" \
  "${case_dir}/adb.log" \
  "-s ${DEVICE} shell am broadcast -a ${ACTION} -n ${COMPONENT} --es state connected --es host mockhost"

# 3. connect tetap mengirim connected bila perangkat sudah terhubung
case_dir="${tmp}/case_connect_already"
reset_case "${case_dir}"
printf 'adb-test\t_adb-tls-connect._tcp\t%s\n' "${DEVICE}" > "${case_dir}/mdns.txt"
printf '%s\tdevice\n' "${DEVICE}" > "${case_dir}/devices.txt"
env \
  PATH="${tmp}/bin:${PATH}" \
  MOCK_ADB_LOG="${case_dir}/adb.log" \
  MOCK_DEVICES_FILE="${case_dir}/devices.txt" \
  MOCK_MDNS_FILE="${case_dir}/mdns.txt" \
  WCONNECT_HOST_LABEL="studio-pc" \
  "${WCONNECT_BIN}" connect >/dev/null
assert_contains \
  "connect already connected sends broadcast" \
  "${case_dir}/adb.log" \
  "-s ${DEVICE} shell am broadcast -a ${ACTION} -n ${COMPONENT} --es state connected --es host studio-pc"

# 4. watch mengirim heartbeat tiap WCONNECT_HEARTBEAT_INTERVAL, bukan tiap tick WCONNECT_INTERVAL
case_dir="${tmp}/case_watch"
reset_case "${case_dir}"
printf '%s\tdevice\n%s\tdevice\nlocalhost:5555\tdevice\n127.0.0.1:5555\tdevice\n' "${DEVICE}" "${USB_DEVICE}" > "${case_dir}/devices.txt"
env \
  PATH="${tmp}/bin:${PATH}" \
  MOCK_ADB_LOG="${case_dir}/adb.log" \
  MOCK_DEVICES_FILE="${case_dir}/devices.txt" \
  MOCK_MDNS_FILE="${case_dir}/mdns.txt" \
  WCONNECT_INTERVAL=1 \
  WCONNECT_HEARTBEAT_INTERVAL=3 \
  WCONNECT_HOST_LABEL="watch-pc" \
  "${WCONNECT_BIN}" watch >/dev/null 2>&1 &
watch_pid=$!

wait_deadline=$((SECONDS + 12))
while (( SECONDS < wait_deadline )); do
  devices_calls="$(grep -c '^devices$' "${case_dir}/adb.log" || true)"
  if (( devices_calls >= 5 )); then
    break
  fi
  sleep 0.2
done
kill "${watch_pid}" 2>/dev/null || true
wait "${watch_pid}" 2>/dev/null || true

devices_calls="$(grep -c '^devices$' "${case_dir}/adb.log" || true)"
broadcast_calls="$(grep -c "shell am broadcast -a ${ACTION}" "${case_dir}/adb.log" || true)"
if (( devices_calls < 5 )); then
  printf 'GAGAL: watch polling terlalu sedikit (%s)\n' "${devices_calls}" >&2
  exit 1
fi
if (( broadcast_calls < 2 || broadcast_calls > 3 )); then
  printf 'GAGAL: watch heartbeat interval count harus 2..3 (didapat %s, devices=%s)\n' "${broadcast_calls}" "${devices_calls}" >&2
  cat "${case_dir}/adb.log" >&2
  exit 1
fi
assert_contains \
  "watch heartbeat target wireless" \
  "${case_dir}/adb.log" \
  "-s ${DEVICE} shell am broadcast -a ${ACTION} -n ${COMPONENT} --es state connected --es host watch-pc"
assert_not_contains \
  "watch skips usb device" \
  "${case_dir}/adb.log" \
  "-s ${USB_DEVICE} shell am broadcast"
assert_not_contains \
  "watch skips localhost loopback" \
  "${case_dir}/adb.log" \
  "-s localhost:5555 shell am broadcast"
assert_not_contains \
  "watch skips 127.0.0.1 loopback" \
  "${case_dir}/adb.log" \
  "-s 127.0.0.1:5555 shell am broadcast"

# 5. disconnect mengirim disconnected sebelum adb disconnect dan mengabaikan USB
case_dir="${tmp}/case_disconnect"
reset_case "${case_dir}"
printf '%s\tdevice\n%s\tdevice\nlocalhost:5555\tdevice\n127.0.0.1:5555\tdevice\n' "${DEVICE}" "${USB_DEVICE}" > "${case_dir}/devices.txt"
env \
  PATH="${tmp}/bin:${PATH}" \
  MOCK_ADB_LOG="${case_dir}/adb.log" \
  MOCK_DEVICES_FILE="${case_dir}/devices.txt" \
  MOCK_MDNS_FILE="${case_dir}/mdns.txt" \
  "${WCONNECT_BIN}" disconnect >/dev/null

broadcast_line="$(grep -n -- "-s ${DEVICE} shell am broadcast -a ${ACTION} -n ${COMPONENT} --es state disconnected" "${case_dir}/adb.log" | cut -d: -f1 | head -n 1 || true)"
disconnect_line="$(grep -n '^disconnect$' "${case_dir}/adb.log" | cut -d: -f1 | head -n 1 || true)"
if [[ -z "${broadcast_line}" || -z "${disconnect_line}" ]] || (( broadcast_line >= disconnect_line )); then
  printf 'GAGAL: disconnect harus mengirim broadcast sebelum adb disconnect (broadcast=%s, disconnect=%s)\n' "${broadcast_line}" "${disconnect_line}" >&2
  cat "${case_dir}/adb.log" >&2
  exit 1
fi
assert_not_contains \
  "disconnect skips usb device" \
  "${case_dir}/adb.log" \
  "-s ${USB_DEVICE} shell am broadcast"
assert_not_contains \
  "disconnect skips localhost loopback" \
  "${case_dir}/adb.log" \
  "-s localhost:5555 shell am broadcast"
assert_not_contains \
  "disconnect skips 127.0.0.1 loopback" \
  "${case_dir}/adb.log" \
  "-s 127.0.0.1:5555 shell am broadcast"

# 6. kegagalan am broadcast tidak menggagalkan connect maupun disconnect
case_dir="${tmp}/case_fail"
reset_case "${case_dir}"
printf 'adb-test\t_adb-tls-connect._tcp\t%s\n' "${DEVICE}" > "${case_dir}/mdns.txt"
env \
  PATH="${tmp}/bin:${PATH}" \
  MOCK_ADB_LOG="${case_dir}/adb.log" \
  MOCK_DEVICES_FILE="${case_dir}/devices.txt" \
  MOCK_MDNS_FILE="${case_dir}/mdns.txt" \
  MOCK_BROADCAST_FAIL=1 \
  "${WCONNECT_BIN}" connect >/dev/null
env \
  PATH="${tmp}/bin:${PATH}" \
  MOCK_ADB_LOG="${case_dir}/adb.log" \
  MOCK_DEVICES_FILE="${case_dir}/devices.txt" \
  MOCK_MDNS_FILE="${case_dir}/mdns.txt" \
  MOCK_BROADCAST_FAIL=1 \
  "${WCONNECT_BIN}" disconnect >/dev/null

echo "wconnect-broadcast: semua lulus"
