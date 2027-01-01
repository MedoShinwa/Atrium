#!/usr/bin/env python3
"""Makes the fonts that only the Android app brings along.

Windows has Arial, Times, Courier and signs of its own; Android has not. These free ones have the same
widths (Liberation, Carlito) or the same signs (Noto Emoji), so pages, slides and notes look alike.

    make.py LIBERATION_DIR CARLITO_DIR NotoEmoji[wght].ttf
"""
import os
import sys

from fontTools import subset
from fontTools.ttLib import TTFont
from fontTools.varLib import instancer

HERE = os.path.dirname(os.path.abspath(__file__))
TAILS = {"r": "Regular", "b": "Bold", "i": "Italic", "z": "BoldItalic"}


CALLED = {"sans": "Atrium Print Sans", "serif": "Atrium Print Serif", "type": "Atrium Print Mono", "carlito": "Atrium Office Sans", "emoji": "Atrium Signs"}


def lean(font, name):
    """Without the instructions for screens of few dots, which nothing here reads. What has been changed
    may not go by its old name; the licence says so."""
    family, _, tail = name.partition("-")
    family, style = CALLED[family], TAILS.get(tail, "Regular").replace("BoldItalic", "Bold Italic")
    for i, t in ((1, family), (2, style), (3, f"{family} {style}"), (4, f"{family} {style}"), (6, f"{family} {style}".replace(" ", "")), (16, family), (17, style)):
        for r in [r for r in font["name"].names if r.nameID == i]:
            font["name"].setName(t, i, r.platformID, r.platEncID, r.langID)
    o = subset.Options()
    o.hinting = False
    o.layout_features = ["*"]
    o.glyph_names = False
    o.notdef_outline = True
    o.name_IDs = [0, 1, 2, 3, 4, 6, 13, 14, 16, 17]
    s = subset.Subsetter(o)
    s.populate(unicodes=font.getBestCmap().keys())
    s.subset(font)
    p = os.path.join(HERE, name + ".ttf")
    font.save(p)
    print(name, os.path.getsize(p))


lib, car, emoji = sys.argv[1:4]
for own, theirs in (("sans", "LiberationSans"), ("serif", "LiberationSerif"), ("type", "LiberationMono")):
    for t, tail in TAILS.items():
        lean(TTFont(f"{lib}/{theirs}-{tail}.ttf"), f"{own}-{t}")
for t, tail in TAILS.items():
    lean(TTFont(f"{car}/Carlito-{tail}.ttf"), f"carlito-{t}")
f = TTFont(emoji)
lean(instancer.instantiateVariableFont(f, {"wght": 500}), "emoji")
