#!/usr/bin/env bash
# ECHO 2.1.0 — one-shot setup & run (Linux/macOS)
set -euo pipefail
cd "$(dirname "$0")"

echo "== ECHO 2.1.0 setup =="
python3 tools/copy_assets_from_v2.py   # bring PNG/WAV from v2.0.0 or regenerate
python3 tools/install_wrapper.py       # official gradle wrapper jar
python3 tools/validate_assets.py
python3 tools/validate_readme.py       # README images must exist

echo "== compiling & testing =="
./gradlew test

echo "== done. run the game with:  ./gradlew desktop:run =="
