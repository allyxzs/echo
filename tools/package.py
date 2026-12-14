#!/usr/bin/env python3
"""
Package ECHO v3.0.0 into EchoGame-v3.0.0.zip, with project files at ZIP root.
Excludes .git, caches, builds, credentials; validates the zip afterwards.

Usage: python3 tools/package.py            (from anywhere)
"""
import os
import sys
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PARENT = os.path.dirname(ROOT)
NAME = os.path.basename(ROOT)
OUT = os.path.join(PARENT, "EchoGame-v3.0.0.zip")

EXCLUDE_DIRS = {".git", ".gradle", "build", "bin", "out", ".idea", ".vscode",
                "__pycache__", "node_modules", "saves", "logs"}
EXCLUDE_EXT = {".log", ".tmp", ".env", ".key", ".pem", ".class"}
EXCLUDE_NAMES = {"EchoGame-v2.0.0.zip", "EchoGame-v2.1.0.zip", "EchoGame-v2.2.0.zip", "EchoGame-v2.5.0.zip", "EchoGame-v3.0.0.zip", "secrets.properties",
                 "local.properties", "desktop.ini", ".DS_Store"}


def want(dirpath: str, filename: str) -> bool:
    if filename in EXCLUDE_NAMES:
        return False
    if os.path.splitext(filename)[1].lower() in EXCLUDE_EXT:
        return False
    return True


def main() -> int:
    if not os.path.isdir(ROOT):
        print("project folder missing:", ROOT, file=sys.stderr)
        return 2

    if os.path.exists(OUT):
        os.remove(OUT)

    count = 0
    with zipfile.ZipFile(OUT, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        for base, dirs, files in os.walk(ROOT):
            dirs[:] = [d for d in dirs if d not in EXCLUDE_DIRS]
            for f in sorted(files):
                if not want(base, f):
                    continue
                full = os.path.join(base, f)
                arc = os.path.relpath(full, ROOT)  # project opens directly as a repository root
                z.write(full, arc)
                count += 1

    # validate
    if not os.path.isfile(OUT) or os.path.getsize(OUT) < 10_000:
        print("zip missing or suspiciously small:", OUT, file=sys.stderr)
        return 1

    with zipfile.ZipFile(OUT) as z:
        bad = z.testzip()
        if bad is not None:
            print("corrupt member:", bad, file=sys.stderr)
            return 1
        n = len(z.namelist())

    size_kb = os.path.getsize(OUT) / 1024
    print(f"OK: {OUT}")
    print(f"    members: {n} (files written: {count}), size: {size_kb:.0f} KB")
    return 0


if __name__ == "__main__":
    sys.exit(main())
