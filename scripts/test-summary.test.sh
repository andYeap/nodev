#!/usr/bin/env bash
# Menguji scripts/test-summary.sh dengan fixture XML kecil. Jalankan: bash scripts/test-summary.test.sh
set -euo pipefail

here=$(cd "$(dirname "$0")" && pwd)
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT

expect() {
  local label=$1 want=$2 got=$3
  if [ "$want" != "$got" ]; then
    printf 'GAGAL: %s\n--- diharapkan\n%s\n--- didapat\n%s\n' "$label" "$want" "$got"
    exit 1
  fi
}

mkdir "$tmp/hijau"
cat > "$tmp/hijau/TEST-a.xml" <<'XML'
<?xml version="1.0" encoding="UTF-8"?>
<testsuite name="a" tests="3" skipped="0" failures="0" errors="0">
  <testcase name="satu" classname="a" time="0.1"/>
  <testcase name="dua" classname="a" time="0.1"/>
  <testcase name="tiga" classname="a" time="0.1"/>
</testsuite>
XML
cat > "$tmp/hijau/TEST-b.xml" <<'XML'
<?xml version="1.0" encoding="UTF-8"?>
<testsuite name="b" tests="2" skipped="0" failures="0" errors="0">
  <testcase name="empat" classname="b" time="0.1"/>
  <testcase name="lima" classname="b" time="0.1"/>
</testsuite>
XML
expect "semua lulus" "total=5 failures=0" "$("$here/test-summary.sh" "$tmp/hijau")"

mkdir "$tmp/merah"
cat > "$tmp/merah/TEST-c.xml" <<'XML'
<?xml version="1.0" encoding="UTF-8"?>
<testsuite name="c" tests="3" skipped="0" failures="1" errors="1">
  <testcase name="lulus" classname="c" time="0.1"/>
  <testcase name="tombol tidak tampil" classname="c" time="0.1">
    <failure message="expected:&lt;1&gt; but was:&lt;0&gt;" type="java.lang.AssertionError">trace</failure>
  </testcase>
  <testcase name="layar meledak" classname="c" time="0.1">
    <error message="boom" type="java.lang.IllegalStateException">trace</error>
  </testcase>
</testsuite>
XML
expect "ada yang gagal" "total=3 failures=2
GAGAL: tombol tidak tampil
GAGAL: layar meledak" "$("$here/test-summary.sh" "$tmp/merah")"

mkdir "$tmp/kosong"
if "$here/test-summary.sh" "$tmp/kosong" >/dev/null 2>&1; then
  echo "GAGAL: folder tanpa hasil harus keluar dengan status bukan nol"
  exit 1
fi

echo "test-summary: semua lulus"
