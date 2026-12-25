"""Writes lens/table.blood: glyph names, PDF encodings and the widths of the standard fonts.
Run once by hand when the lists change:  python3 tools/pdf_tables.py > lens/table.blood
Needs fontTools and reportlab, which carry Adobe's public glyph list and font metrics."""
from fontTools import agl, cffLib
from fontTools.ttLib import standardGlyphOrder as sgo
import unicodedata
import reportlab.pdfbase._fontdata as f

def join(v): return " ".join(v)
def enc(k):
    e = f.encodings[k]
    return [(n or "-") for n in e] + ["-"] * (256 - len(e))

names = {k: v for k, v in agl.AGL2UV.items()}
names = {k: (v if isinstance(v, int) else v[0]) for k, v in names.items()}
skip = ("cyrillic", "greek", "circle", "monospace", "coptic", "armenian", "afrikaans", "hebrew", "arabic")
for k, v in agl.LEGACY_AGL2UV.items():
    if k in names or len(v) != 1 or len(k) < 2 or any(s in k for s in skip): continue
    if v[0] < 0x530 or 0x2000 <= v[0] < 0x2700 or 0xFB00 <= v[0] <= 0xFB06: names[k] = v[0]
from fontTools.agl import _zapfDingbatsToUnicode as zapf_name
for n in f.encodings["ZapfDingbatsEncoding"]:
    if n and n not in names and zapf_name(n): names[n] = ord(zapf_name(n)[0])

def widths(font, e):
    w = f.widthsByFontGlyph[font]
    return [str(w.get(n, 0)) for n in enc(e)]

print("/// Glyph names, the encodings PDF names, and the widths of the fonts every reader is expected")
print("/// to have. Made by tools/pdf_tables.py from public lists.")
print("namespace lens.table\n")
def put(n, v): print('pub const %s: str = "%s"' % (n, v.replace("$", "$$")))
put("NAMES", join("%s %X" % (k, names[k]) for k in sorted(names)))
for n, e in (("STANDARD", "StandardEncoding"), ("WIN", "WinAnsiEncoding"), ("MAC", "MacRomanEncoding"), ("SYMBOL", "SymbolEncoding"), ("ZAPF", "ZapfDingbatsEncoding")): put(n, join(enc(e)))
for n, k in (("SANS", "Helvetica"), ("SANS_BOLD", "Helvetica-Bold"), ("SERIF", "Times-Roman"), ("SERIF_BOLD", "Times-Bold"), ("SERIF_ITALIC", "Times-Italic"), ("SERIF_BOLD_ITALIC", "Times-BoldItalic")): put(n, join(widths(k, "WinAnsiEncoding")))
put("SYMBOL_W", join(widths("Symbol", "SymbolEncoding")))
put("ZAPF_W", join(widths("ZapfDingbats", "ZapfDingbatsEncoding")))
put("CFF", join(cffLib.cffStandardStrings))
put("POST", join(sgo.standardGlyphOrder))
# Letters stored as the shapes they were drawn in, and the plain letters they stand for.
forms = []
for c in list(range(0xFB00, 0xFB07)) + list(range(0xFB50, 0xFDFC)) + list(range(0xFE70, 0xFEFD)):
    d = unicodedata.normalize("NFKC", chr(c))
    if unicodedata.name(chr(c), "") and d != chr(c) and " " not in d: forms.append("%X %s" % (c, "+".join("%X" % ord(x) for x in d)))
put("FORMS", join(forms))
