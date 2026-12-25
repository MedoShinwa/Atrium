"""Finishes the Windows program:  python3 tools/pack.py raw.exe Atrium.exe fonts icons [version]
Marks it as a windowed app, adds the icon, version and manifest, and puts the fonts at its end."""
import struct, sys

src, dst, fonts, icons = sys.argv[1:5]
version = sys.argv[5] if len(sys.argv) > 5 else "1.0.0"
b = bytearray(open(src, "rb").read())
pe = struct.unpack_from("<I", b, 0x3C)[0]
assert b[pe:pe + 4] == b"PE\0\0" and struct.unpack_from("<H", b, pe + 24)[0] == 0x20B, "not a 64-bit program"
struct.pack_into("<H", b, pe + 24 + 68, 2)  # a window, not a console

# ── Resources ───────────────────────────────────────────────────────────────────────────────
def pad(x, n=4): return x + b"\0" * (-len(x) % n)
def wide(s): return s.encode("utf-16-le") + b"\0\0"
def block(key, value=b"", kids=b"", text=False):
    body = pad(b"\0" * 6 + wide(key)) + value
    if kids: body = pad(body) + kids
    size = len(value) // 2 if text else len(value)
    return struct.pack("<HHH", len(body), size, 1 if text else 0) + body[6:]
def table(pairs): return b"".join(pad(block(k, wide(v), text=True)) for k, v in pairs)
v = [int(x) for x in (version.split(".") + ["0"] * 4)[:4]]
hi, lo = v[0] << 16 | v[1], v[2] << 16 | v[3]
fixed = struct.pack("<13I", 0xFEEF04BD, 0x10000, hi, lo, hi, lo, 0x3F, 0, 0x40004, 1, 0, 0, 0)
strings = pad(block("StringFileInfo", kids=pad(block("040904B0", kids=table([
    ("CompanyName", "Atrium"), ("FileDescription", "Atrium"), ("FileVersion", version), ("InternalName", "Atrium"),
    ("OriginalFilename", "Atrium.exe"), ("ProductName", "Atrium"), ("ProductVersion", version)]), text=True)), text=True))
names = pad(block("VarFileInfo", kids=pad(block("Translation", struct.pack("<HH", 0x409, 1200))), text=True))
info = block("VS_VERSION_INFO", fixed, strings + names)
manifest = b"""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<assembly xmlns="urn:schemas-microsoft-com:asm.v1" manifestVersion="1.0">
  <assemblyIdentity type="win32" name="Atrium" version="%d.%d.%d.%d" processorArchitecture="amd64"/>
  <dependency><dependentAssembly><assemblyIdentity type="win32" name="Microsoft.Windows.Common-Controls" version="6.0.0.0" processorArchitecture="amd64" publicKeyToken="6595b64144ccf1df" language="*"/></dependentAssembly></dependency>
  <trustInfo xmlns="urn:schemas-microsoft-com:asm.v3"><security><requestedPrivileges><requestedExecutionLevel level="asInvoker" uiAccess="false"/></requestedPrivileges></security></trustInfo>
  <compatibility xmlns="urn:schemas-microsoft-com:compatibility.v1"><application><supportedOS Id="{8e0f7a12-bfb3-4fe8-b9a5-48fd50a15a9a}"/></application></compatibility>
  <application xmlns="urn:schemas-microsoft-com:asm.v3"><windowsSettings>
    <dpiAware xmlns="http://schemas.microsoft.com/SMI/2005/WindowsSettings">true/pm</dpiAware>
    <dpiAwareness xmlns="http://schemas.microsoft.com/SMI/2016/WindowsSettings">PerMonitorV2, PerMonitor</dpiAwareness>
    <longPathAware xmlns="http://schemas.microsoft.com/SMI/2016/WindowsSettings">true</longPathAware>
    <activeCodePage xmlns="http://schemas.microsoft.com/SMI/2019/WindowsSettings">UTF-8</activeCodePage>
  </windowsSettings></application>
</assembly>
""" % tuple(v)
sizes = [16, 20, 24, 32, 40, 48, 64, 128, 256]
pics = [open(f"{icons}/{s}.png", "rb").read() for s in sizes]
def entry(i, last): return struct.pack("<BBBBHHI", sizes[i] % 256, sizes[i] % 256, 0, 0, 1, 32, len(pics[i])) + last
group = struct.pack("<HHH", 0, 1, len(sizes)) + b"".join(entry(i, struct.pack("<H", i + 1)) for i in range(len(sizes)))
with open(f"{icons}/Atrium.ico", "wb") as f:
    at = 6 + 16 * len(sizes); head = struct.pack("<HHH", 0, 1, len(sizes))
    for i in range(len(sizes)): head += entry(i, struct.pack("<I", at)); at += len(pics[i])
    f.write(head + b"".join(pics))
# kind → name → bytes; the kinds and names must be in order.
tree = {3: {i + 1: p for i, p in enumerate(pics)}, 14: {1: group}, 16: {1: info}, 24: {1: manifest}}
def resources(rva):
    dirs, leaves, data = bytearray(), [], []
    n_dirs = 1 + len(tree) + sum(len(x) for x in tree.values())
    entries = len(tree) + 2 * sum(len(x) for x in tree.values())
    leaf_at = 16 * n_dirs + 8 * entries
    data_at = leaf_at + 16 * sum(len(x) for x in tree.values())
    data_at += -data_at % 8
    head = lambda n: struct.pack("<IIHHHH", 0, 0, 0, 0, 0, n)
    l1 = 16 + 8 * len(tree); l2 = l1 + sum(16 + 8 * len(x) for x in tree.values())
    top, mid, low, leaf, blob = head(len(tree)), b"", b"", b"", b""
    p1, p2, k = l1, l2, 0
    for kind in sorted(tree):
        top += struct.pack("<II", kind, 0x80000000 | p1); mid += head(len(tree[kind])); p1 += 16 + 8 * len(tree[kind])
        for name in sorted(tree[kind]):
            d = tree[kind][name]
            mid += struct.pack("<II", name, 0x80000000 | p2); low += head(1) + struct.pack("<II", 0x409, leaf_at + 16 * k); p2 += 24; k += 1
            leaf += struct.pack("<IIII", rva + data_at + len(blob), len(d), 0, 0); blob += pad(d, 8)
    out = top + mid + low + leaf
    return out + b"\0" * (data_at - len(out)) + blob

count, opt = struct.unpack_from("<H", b, pe + 6)[0], struct.unpack_from("<H", b, pe + 20)[0]
o, st = pe + 24, pe + 24 + opt
align, falign = struct.unpack_from("<II", b, o + 32)
secs = [struct.unpack_from("<8sIIIIIIHHI", b, st + 40 * i) for i in range(count)]
# The compiler puts plain resources in; a second section with the real ones takes their place.
assert st + 40 * (count + 1) <= min(s[4] for s in secs if s[4]), "no room for another section"
up = lambda x, a: (x + a - 1) // a * a
rva = up(max(s[2] + max(s[1], s[3]) for s in secs), align)
while len(b) % falign: b.append(0)
r = resources(rva); at = len(b)
b += r + b"\0" * (-len(r) % falign)
struct.pack_into("<8sIIIIIIHHI", b, st + 40 * count, b".rsrc", len(r), rva, len(b) - at, at, 0, 0, 0, 0, 0x40000040)
struct.pack_into("<H", b, pe + 6, count + 1)
struct.pack_into("<I", b, o + 56, up(rva + len(r), align))              # size of image
struct.pack_into("<I", b, o + 8, struct.unpack_from("<I", b, o + 8)[0] + len(b) - at)  # initialised data
struct.pack_into("<II", b, o + 112 + 8 * 2, rva, len(r))                # where resources are
struct.pack_into("<I", b, o + 64, 0)

# ── Fonts ───────────────────────────────────────────────────────────────────────────────────
rows = []
for n in "soft-r soft-b soft-x soft-i soft-z book-r book-b book-i book-z mono-r mono-b math".split():
    d = open(f"{fonts}/{n}.ttf", "rb").read(); rows.append(f"{n} {len(b)} {len(d)}"); b += pad(d, 16)
t = "\n".join(rows).encode(); at = len(b)
b += t + b"ATRIUMFT" + struct.pack("<QQ", at, len(t))
open(dst, "wb").write(b)
print(dst, len(b), "bytes")
