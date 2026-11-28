#!/usr/bin/env python3
"""
Generate the pixel bitmap font PNG (assets/ui/font.png) matching assets/ui/font.fnt.
Run from project root:  python3 tools/generate_font.py
Stdlib-only when Pillow is absent? Pillow required (tiny script).
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

# reuse the generator from copy_assets_from_v2
import importlib.util
spec = importlib.util.spec_from_file_location(
    "copymod", os.path.join(os.path.dirname(os.path.abspath(__file__)), "copy_assets_from_v2.py"))
mod = importlib.util.module_from_spec(spec)
try:
    spec.loader.exec_module(mod)
except SystemExit:
    pass
mod.gen_font_bitmap()
print("done")
