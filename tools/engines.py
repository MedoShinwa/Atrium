#!/usr/bin/env python3
"""Compares the search engines Atrium shows in its settings with those Autopsy has:  python3 tools/engines.py"""
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
read = lambda p: open(os.path.join(ROOT, p), encoding="utf-8").read()
WHAT = {"General": "The web", "Images": "Pictures", "Videos": "Videos", "News": "News", "It": "Code", "Science": "Science", "Music": "Music", "Map": "Maps", "Files": "Books and files", "Social": "Social"}

theirs = [(n, l, WHAT[c]) for n, l, c in re.findall(r'Donor \{ name: "([^"]+)", label: "([^"]+)", bang: "[^"]+", category: \.(\w+)', read("autopsy/src/donors.blood"))]
shown = re.search(r"pub const ENGINES:[^\n]*\n(.*?)\n\]", read("body/app/web.blood"), re.S).group(1)
ours = re.findall(r'\("([^"]+)", "([^"]+)", "([^"]+)"\)', shown)
if ours != theirs:
    sys.exit("The engines differ:\n" + "\n".join(str(x) for x in set(ours) ^ set(theirs)))
print(len(ours), "engines, the same in both places")
