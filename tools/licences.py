#!/usr/bin/env python3
"""Puts the licences of everything inside Atrium and of Autopsy beside it into one text:  python3 tools/licences.py OUT"""
import os
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))


def text():
    read = lambda p: open(os.path.join(ROOT, p), encoding="utf-8").read().strip()
    return f"""{read("THIRD-PARTY.md")}

# Autopsy, the search engine beside Atrium

{read("autopsy/NOTICES.txt")}

## The licence of Autopsy

{read("autopsy/LICENSE")}
"""


if __name__ == "__main__":
    with open(sys.argv[1], "w", encoding="utf-8") as f:
        f.write(text())
