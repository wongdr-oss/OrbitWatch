#!/bin/bash
# Binary assets (fonts, launcher icons) are stored as .b64 text in this repo
# because the upload channel only accepts UTF-8. Run this once after cloning
# to restore the original binary files byte-for-byte.
set -euo pipefail
cd "$(dirname "$0")"
find . -name '*.b64' -print0 | while IFS= read -r -d '' f; do
  base64 -d "$f" > "${f%.b64}"
  echo "restored ${f%.b64}"
done
