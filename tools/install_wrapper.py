#!/usr/bin/env python3
"""
Bootstrap the Gradle Wrapper legitimately.

The gradle-wrapper.jar is a binary; this session cannot fabricate it honestly.
This script fetches the official wrapper files from the Gradle distribution
ZIP (trusted source: services.gradle.org), extracts gradle-wrapper.jar and
places gradle-wrapper.properties, completing the wrapper:

  gradlew / gradlew.bat      (already committed)
  gradle/wrapper/gradle-wrapper.properties  (copied from gradle_wrapper_properties.txt)
  gradle/wrapper/gradle-wrapper.jar         (extracted from the official ZIP)

Usage:  python3 tools/install_wrapper.py
Requires: internet access + Python 3.8+ (stdlib only).
"""
import os
import hashlib
import shutil
import struct
import subprocess
import sys
import tempfile
import urllib.request
import zipfile

GRADLE_VERSION = "9.9.3"
GRADLE_SHA256 = "4f2135b741f272acc88c168a52202a0a63fceee0cd61ee753da79694cd2b1e4b"
DIST_URL = f"https://services.gradle.org/distributions/gradle-{GRADLE_VERSION}-bin.zip"
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
WRAPPER_DIR = os.path.join(ROOT, "gradle", "wrapper")
PROPS_SRC = os.path.join(ROOT, "gradle_wrapper_properties.txt")
PROPS_DST = os.path.join(WRAPPER_DIR, "gradle-wrapper.properties")
JAR_DST = os.path.join(WRAPPER_DIR, "gradle-wrapper.jar")


def main() -> int:
    os.makedirs(WRAPPER_DIR, exist_ok=True)

    # 1. properties
    if os.path.exists(PROPS_SRC):
        shutil.copyfile(PROPS_SRC, PROPS_DST)
        print("wrote", PROPS_DST)
    else:
        print("missing", PROPS_SRC, file=sys.stderr)
        return 1

    # 2. official wrapper jar, extracted from the signed distribution zip
    if os.path.exists(JAR_DST):
        print("wrapper jar already present:", JAR_DST)
        return 0

    with tempfile.TemporaryDirectory() as td:
        zip_path = os.path.join(td, "gradle.zip")
        print("downloading", DIST_URL)
        try:
            urllib.request.urlretrieve(DIST_URL, zip_path)
        except Exception as e:
            print("download failed:", e, file=sys.stderr)
            return 1

        digest = hashlib.sha256()
        with open(zip_path, "rb") as downloaded:
            for block in iter(lambda: downloaded.read(1024 * 1024), b""):
                digest.update(block)
        if digest.hexdigest() != GRADLE_SHA256:
            print("Gradle distribution checksum mismatch; refusing to install wrapper", file=sys.stderr)
            return 1

        with zipfile.ZipFile(zip_path) as z:
            member = f"gradle-{GRADLE_VERSION}/lib/plugins/gradle-wrapper-{GRADLE_VERSION}.jar"
            names = z.namelist()
            if member not in names:
                # fallback: find any gradle-wrapper jar
                candidates = [n for n in names if "gradle-wrapper" in n and n.endswith(".jar")]
                if not candidates:
                    print("wrapper jar not found inside distribution", file=sys.stderr)
                    return 1
                member = candidates[0]
            with z.open(member) as src, open(JAR_DST, "wb") as dst:
                shutil.copyfileobj(src, dst)
        print("wrote", JAR_DST)

    # 3. sanity check: it must be a zip (jar) with GradleWrapperMain
    if not zipfile.is_zipfile(JAR_DST):
        print("downloaded jar is not valid", file=sys.stderr)
        return 1
    with zipfile.ZipFile(JAR_DST) as z:
        if not any("GradleWrapperMain" in n for n in z.namelist()):
            print("jar does not contain GradleWrapperMain", file=sys.stderr)
            return 1
    print("wrapper OK: ./gradlew assemble should now work")
    return 0


if __name__ == "__main__":
    sys.exit(main())
