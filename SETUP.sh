#!/usr/bin/env bash
# ECHO 2.2.0 — one-shot setup & run (Linux/macOS)
set -euo pipefail
cd "$(dirname "$0")"

echo "== ECHO 2.2.0 setup =="
python3 tools/install_wrapper.py       # official gradle wrapper jar
python3 tools/validate_assets.py
python3 tools/validate_readme.py       # README images must exist

echo "== compiling & testing =="
./gradlew clean test :desktop:dist

echo "== done. run the game with:  ./gradlew desktop:run =="
