"""Stops the build when the program asks Windows for a function real Windows does not have:
  python3 tools/winlibs/check.py program.exe
Wine and MinGW are more generous than Windows, so a program can run there and still not start on Windows.
known.txt lists every function used, each checked against Microsoft's own files (the import list of the
windows_x86_64_msvc crate and the ucrtbase.dll of the Windows SDK). Before adding a line, check it there."""
import os, struct, sys

b = open(sys.argv[1], "rb").read()
known = set(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "known.txt")).read().split("\n"))
pe = struct.unpack_from("<I", b, 0x3C)[0]
count, opt = struct.unpack_from("<H", b, pe + 6)[0], struct.unpack_from("<H", b, pe + 20)[0]
parts = [struct.unpack_from("<IIII", b, pe + 24 + opt + 40 * i + 8) for i in range(count)]
def at(rva): return next(rva - a + off for size, a, raw, off in parts if a <= rva < a + max(size, raw))
def text(o): return b[o:b.index(b"\0", o)].decode()
asked, o = set(), at(struct.unpack_from("<I", b, pe + 24 + 120)[0])
while any(b[o:o + 20]):
    names, _, _, dll, _ = struct.unpack_from("<5I", b, o)
    t, dll, o = at(names), text(at(dll)).lower(), o + 20
    while (v := struct.unpack_from("<Q", b, t)[0]): asked.add(f"{dll} {text(at(v) + 2) if v < 1 << 63 else v & 65535}"); t += 8
if "--list" in sys.argv: print("\n".join(sorted(asked))); sys.exit()
new = sorted(asked - known)
if new: sys.exit("Not known to exist in real Windows:\n  " + "\n  ".join(new))
print(len(asked), "Windows functions, all known")
