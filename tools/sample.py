"""Packs the folder samples/ into body/app/sample.blood, and draws the small PDF that goes with it.
Run after changing a sample:  python3 tools/sample.py"""
import os
from reportlab.pdfbase.pdfmetrics import stringWidth as sw

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")

def wrap(t, font, size, w):
    out, line = [], ""
    for x in t.split():
        q = (line + " " + x).strip()
        if sw(q, font, size) > w and line: out.append(line); line = x
        else: line = q
    return out + [line]

F = {"T": "Times-Roman", "B": "Times-Bold", "I": "Times-Italic", "H": "Helvetica", "HB": "Helvetica-Bold"}
class Page:
    def __init__(s): s.c = []; s.y = 770
    def raw(s, x): s.c.append(x)
    def say(s, t, f, size, x, y, rgb="0.13 0.05 0.07"):
        t = t.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)")
        s.c.append("BT %s rg /%s %g Tf %g %g Td (%s) Tj ET" % (rgb, f, size, x, y, t))
    def mid(s, t, f, size, x, y, **k): s.say(t, f, size, x - sw(t, F[f], size) / 2, y, **k)
    def head(s, t): s.y -= 16; s.say(t, "HB", 14, 72, s.y, "0.65 0.04 0.12"); s.y -= 20
    def para(s, t):
        for l in wrap(t, F["T"], 11.5, 451): s.say(l, "T", 11.5, 72, s.y); s.y -= 16
        s.y -= 7

def loop(p, x0, y0, x1, y1, rgb, w=9):
    p.raw("%s RG %g w 1 J 1 j" % (rgb, w)); p.raw(" ".join(["%g %g m" % (x0[0], y0[0])] + ["%g %g %g %g %g %g c" % tuple(v) for v in x1]) + " S")

a = Page()
a.mid("The circulation of the blood", "B", 24, 297, a.y); a.y -= 24
a.mid("A short paper to read, pick apart and stain", "I", 12, 297, a.y); a.y -= 26
top = a.y
RED, BLUE = "0.82 0.10 0.17", "0.25 0.40 0.72"
def curve(p, rgb, *pts, w=8): p.raw("%s RG %g w 1 J" % (rgb, w)); p.raw("%g %g m " % pts[0] + " ".join("%g %g %g %g %g %g c" % q for q in pts[1:]) + " S")
cx, cy = 297, top - 120
# the small round above, the great round below; blue comes to the heart from the right-hand organs' veins
curve(a, BLUE, (cx - 16, cy + 6), (cx - 20, cy + 70, cx - 90, cy + 40, cx - 92, cy + 78), (cx - 92, cy + 104, cx - 40, cy + 104, cx, cy + 104))
curve(a, RED, (cx, cy + 104), (cx + 40, cy + 104, cx + 92, cy + 104, cx + 92, cy + 78), (cx + 90, cy + 40, cx + 20, cy + 70, cx + 16, cy + 6))
curve(a, RED, (cx + 16, cy - 8), (cx + 24, cy - 60, cx + 110, cy - 40, cx + 112, cy - 76), (cx + 112, cy - 104, cx + 50, cy - 104, cx, cy - 104))
curve(a, BLUE, (cx, cy - 104), (cx - 50, cy - 104, cx - 112, cy - 104, cx - 112, cy - 76), (cx - 110, cy - 40, cx - 24, cy - 60, cx - 16, cy - 8))
# the heart
a.raw("%s rg %g %g m %g %g %g %g %g %g c %g %g %g %g %g %g c %g %g %g %g %g %g c %g %g %g %g %g %g c f" % (("0.60 0.05 0.11",) + (cx, cy - 34, cx - 22, cy - 16, cx - 40, cy + 4, cx - 34, cy + 22, cx - 28, cy + 38, cx - 8, cy + 36, cx, cy + 20, cx + 8, cy + 36, cx + 28, cy + 38, cx + 34, cy + 22, cx + 40, cy + 4, cx + 22, cy - 16, cx, cy - 34)))
for t, dy in (("lungs", 104), ("body", -104)):
    a.raw("1 1 1 rg 0.6 0.5 0.52 RG 1 w %g %g 64 22 re B" % (cx - 32, cy + dy - 11)); a.mid(t, "H", 11, cx, cy + dy - 4)
a.mid("heart", "HB", 9.5, cx, cy - 3, rgb="1 1 1")
a.mid("Figure 1. Two rounds in one. Blue: poor in oxygen. Red: rich in oxygen.", "I", 10.5, 297, cy - 134)
a.y = cy - 156
a.head("1  Two rounds")
a.para("Blood moves in a figure of eight. From the right side of the heart it goes to the lungs, takes up oxygen and returns to the left side. From there it goes out to the body, gives up its oxygen and comes back to the right side. One drop needs about a minute for the whole journey at rest, and far less when you run.")
a.head("2  The pump")
a.para("Each beat ejects about 70 mL from either side. At 70 beats a minute that makes almost 5 litres, which is close to all the blood an adult has. The two sides must move the same volume; if one falls behind, blood dams up in front of it.")
a.head("3  The pipes")
a.para("Arteries are thick and elastic. They stretch when the heart ejects and spring back while it fills, so that the flow in the smallest vessels hardly stops. Veins are slack and hold more than half of all the blood. In the limbs they have valves, and every step you take squeezes blood towards the heart.")
b = Page()
b.head("4  What sets the flow")
b.para("Flow through a narrow tube rises with the pressure across it and with the fourth power of its radius. A vessel half as wide lets through one sixteenth of the blood. The body uses this all the time: small arteries in a resting muscle tighten, and those in a working muscle open.")
b.y -= 6
b.raw("0.96 0.92 0.93 rg 72 %g 451 104 re f" % (b.y - 92))
b.say("Radius", "HB", 10.5, 84, b.y - 8); b.say("Flow, compared with a full-width vessel", "HB", 10.5, 170, b.y - 8)
for i, (r, f) in enumerate(((1.0, 1.0), (0.9, 0.656), (0.8, 0.410), (0.7, 0.240), (0.5, 0.0625))):
    y = b.y - 26 - i * 15
    b.say("%d %%" % round(r * 100), "T", 11, 84, y); b.raw("%s rg 170 %g %g 9 re f" % (RED, y - 1, 280 * f)); b.say("%d %%" % round(f * 100), "T", 11, 176 + 280 * f, y)
b.y -= 116
b.head("5  Try it here")
b.para("Pick a sentence with the mouse, or press and hold a word with a finger, and choose a colour. Atrium writes the words into a cell named after this file, with a link back to this page. Click the stain to open that cell or to take the stain away.")
b.para("The side strip lists the pages, the contents and all stains. Ctrl and F searches the text.")

def build(pages):
    o = [None, None]
    fonts = 3
    objs = ["<< /Type /Catalog /Pages 2 0 R /Outlines 8 0 R >>", "<< /Type /Pages /Count %d /Kids [%s] >>" % (len(pages), " ".join("%d 0 R" % (20 + 2 * i) for i in range(len(pages))))]
    objs += ["<< /Type /Font /Subtype /Type1 /BaseFont /%s /Encoding /WinAnsiEncoding >>" % F[k] for k in ("T", "B", "I", "H", "HB")]
    heads = [("The circulation of the blood", 0, 800), ("1  Two rounds", 0, a.marks[0]), ("2  The pump", 0, a.marks[1]), ("3  The pipes", 0, a.marks[2]), ("4  What sets the flow", 1, b.marks[0]), ("5  Try it here", 1, b.marks[1])]
    objs.append("<< /Type /Outlines /First 9 0 R /Last %d 0 R /Count %d >>" % (8 + len(heads), len(heads)))
    for i, (t, p, y) in enumerate(heads):
        objs.append("<< /Title (%s) /Parent 8 0 R %s%s/Dest [%d 0 R /XYZ 0 %d 0] >>" % (t, "/Prev %d 0 R " % (8 + i) if i else "", "/Next %d 0 R " % (10 + i) if i + 1 < len(heads) else "", 20 + 2 * p, y))
    while len(objs) < 19: objs.append("null")
    for i, p in enumerate(pages):
        c = "\n".join(p.c)
        objs.append("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /T 3 0 R /B 4 0 R /I 5 0 R /H 6 0 R /HB 7 0 R >> >> /Contents %d 0 R >>" % (21 + 2 * i))
        objs.append("<< /Length %d >>\nstream\n%s\nendstream" % (len(c), c))
    d = "%PDF-1.4\n"; at = []
    for i, x in enumerate(objs): at.append(len(d)); d += "%d 0 obj\n%s\nendobj\n" % (i + 1, x)
    s = len(d)
    d += "xref\n0 %d\n0000000000 65535 f \n" % (len(objs) + 1) + "".join("%010d 00000 n \n" % q for q in at)
    return d + "trailer\n<< /Size %d /Root 1 0 R >>\nstartxref\n%d\n%%%%EOF\n" % (len(objs) + 1, s)

import re
for p in (a, b): p.marks = [int(float(m)) + 16 for m in re.findall(r"/HB 14 Tf 72 ([\d.]+) Td", "\n".join(p.c))]
with open(os.path.join(ROOT, "samples/Guide/Circulation.pdf"), "w", newline="\n") as f: f.write(build([a, b]))

# The list of shortcuts comes from the commands themselves.
src = open(os.path.join(ROOT, "body/app/reflex.blood"), encoding="utf-8").read()
cmds = [[x.replace("\\\\", "\\") for x in m] for m in re.findall(r'cm\("([^"]*)", "([^"]*)", "[^"]*", "([^"]*)", "([^"]*)"\)', src)]
def nice(k):
    for x, y in (("Mod", "Ctrl"), ("ArrowLeft", "Left"), ("ArrowRight", "Right")): k = k.replace(x, y)
    return " + ".join(k.split("+")) if k else ""
rows = ["| %s | %s | %s |" % (n, nice(a_), nice(b_)) for _, n, a_, b_ in cmds if a_ or b_]
keys = """---
tags: [guide]
---
There are two sets. Choose one in *Vitals* under *Keys*, where you can also change any single shortcut. Commands without a shortcut are in the *Reflexes*, the command palette.

| To do this | Atrium | Obsidian set |
| --- | --- | --- |
%s

## While writing

| Keys | What happens |
| --- | --- |
| Tab, Shift + Tab | Indent a list item, or take it back |
| Enter | Continues a list, a quote or a table |
| Ctrl + Z, Ctrl + Y | Undo, redo |
| Ctrl + click | Opens a link in a new tab |
| F3, Shift + F3 | Next or previous match, after Ctrl + F |
| Ctrl + wheel | Larger or smaller text |
| Escape | Closes what is open on top |
""" % "\n".join(rows)
with open(os.path.join(ROOT, "samples/Guide/Keys.md"), "w", encoding="utf-8", newline="\n") as f: f.write(keys)

def lit(t): return '"' + t.replace("\\", "\\\\").replace('"', '\\"').replace("$", "$$").replace("\n", "\\n").replace("\t", "\\t") + '"'
out = []
for d, _, fs in sorted(os.walk(os.path.join(ROOT, "samples"))):
    for n in sorted(fs):
        p = os.path.join(d, n)
        out.append((os.path.relpath(p, os.path.join(ROOT, "samples")).replace("\\", "/"), open(p, encoding="utf-8").read()))
with open(os.path.join(ROOT, "body/app/sample.blood"), "w", encoding="utf-8", newline="\n") as f:
    f.write("/// The corpus that shows what a corpus can do. Made from the folder samples/ by tools/sample.py.\nnamespace atrium.sample\n\n")
    f.write("pub fn files() -> Vec<(str, str)> {\n    [\n")
    for p, t in out: f.write("        (%s, %s),\n" % (lit(p), lit(t)))
    f.write("    ]\n}\n")
print(len(out), "files,", sum(len(t) for _, t in out), "characters")
