#!/usr/bin/env python3
"""Draws the picture at the side of the installer: the icon among blood cells. Needs Pillow."""
import random
from pathlib import Path
from PIL import Image, ImageDraw
HERE = Path(__file__).resolve().parent.parent
K, W, H = 4, 164, 314
im = Image.new("RGB", (W * K, H * K), "#24070C")
d = ImageDraw.Draw(im)
rnd = random.Random(12)
for _ in range(26):
    x, y, r = rnd.uniform(0, W), rnd.uniform(0, H), rnd.uniform(4, 13)
    e = r * rnd.uniform(0.55, 1.0)
    if abs(x - W / 2) < 58 and abs(y - 128) < 62: continue
    for s, c in ((1.0, "#4A1118"), (0.45, "#3A0D13")):
        d.ellipse([(x - r * s) * K, (y - e * s) * K, (x + r * s) * K, (y + e * s) * K], fill=c)
heart = Image.open(HERE / "icons/256.png").convert("RGBA").resize((96 * K, 96 * K), Image.LANCZOS)
im.paste(heart, ((W - 96) // 2 * K, 80 * K), heart)
im.resize((W, H), Image.LANCZOS).save(HERE / "installer/side.bmp")
