#!/usr/bin/env bash
# Checks which files listed in src/main/resources/gui/required_sources.txt are missing

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
REQUIRED_FILE="$ROOT_DIR/src/main/resources/gui/required_sources.txt"

if [ ! -f "$REQUIRED_FILE" ]; then
  echo "required_sources.txt not found at $REQUIRED_FILE"
  exit 2
fi

missing_count=0
missing_list=()

while IFS= read -r line || [ -n "$line" ]; do
  # strip leading/trailing whitespace
  trimmed="$(echo "$line" | sed -e 's/^[[:space:]]*//' -e 's/[[:space:]]*$//')"
  # skip comments and empty lines
  if [ -z "$trimmed" ] || [[ "$trimmed" == \#* ]]; then
    continue
  fi

  # resolve candidate locations to check
  path="$trimmed"
  candidates=(
    "$ROOT_DIR/src/main/resources/gui/$path"
    "$ROOT_DIR/src/main/resources/$path"
    "$ROOT_DIR/target/classes/$path"
  )

  found=false
  for cand in "${candidates[@]}"; do
    if [ -f "$cand" ]; then
      found=true
      break
    fi
  done

  if ! $found; then
    missing_count=$((missing_count+1))
    missing_list+=("$path")
    echo "MISSING: $path"
  fi
done < "$REQUIRED_FILE"

if [ $missing_count -eq 0 ]; then
  echo "All required assets are present (checked $REQUIRED_FILE)."
  exit 0
else
  echo "Total missing: $missing_count"
  exit 1
fi
