#!/usr/bin/env bash
# Meringkas hasil JUnit XML: baris "total=N failures=M", lalu satu baris "GAGAL: <nama tes>" per tes gagal.
# Pemakaian: scripts/test-summary.sh [folder-hasil]   (default: app/build/test-results/testDebugUnitTest)
set -euo pipefail

dir=${1:-app/build/test-results/testDebugUnitTest}
shopt -s nullglob
files=("$dir"/*.xml)
if [ ${#files[@]} -eq 0 ]; then
  echo "tidak ada hasil tes di $dir" >&2
  exit 1
fi

total=0
failures=0
for file in "${files[@]}"; do
  header=$(grep -m1 -o '<testsuite [^>]*>' "$file")
  total=$((total + $(sed -n 's/.* tests="\([0-9]*\)".*/\1/p' <<<"$header")))
  failures=$((failures + $(sed -n 's/.* failures="\([0-9]*\)".*/\1/p' <<<"$header") + $(sed -n 's/.* errors="\([0-9]*\)".*/\1/p' <<<"$header")))
done
echo "total=$total failures=$failures"

for file in "${files[@]}"; do
  grep -h -B1 -E '<(failure|error) ' "$file" | grep -o 'testcase name="[^"]*"' | sed 's/testcase name="\(.*\)"/GAGAL: \1/' || true
done
