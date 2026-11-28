#!/usr/bin/env python3
"""
Validate that every local image reference in README.md points to a file that
physically exists (case-sensitive), preventing broken images on GitHub.
Exit code 1 when any reference is broken.
"""
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
README = os.path.join(ROOT, "README.md")

IMAGE_RE = re.compile(r'!\[[^\]]*\]\(([^)\s]+)\)')


def main() -> int:
    with open(README, encoding="utf-8") as f:
        content = f.read()

    broken = []
    for m in IMAGE_RE.finditer(content):
        ref = m.group(1)
        if ref.startswith(("http://", "https://")):
            continue  # external — not validated here
        path = os.path.join(ROOT, ref)
        if not os.path.isfile(path):
            broken.append(ref)
        elif os.path.getsize(path) == 0:
            broken.append(ref + " (empty)")

    if broken:
        print("BROKEN IMAGE REFERENCES:", file=sys.stderr)
        for b in broken:
            print(" -", b, file=sys.stderr)
        return 1

    print("All README image references resolve to real files.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
