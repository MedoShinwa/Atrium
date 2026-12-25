"""Makes what the linker needs to build a Windows program on Linux without Microsoft's SDK:
import libraries from the export lists MinGW-w64 publishes, and a very small start-up file.
  python3 tools/winlibs/make.py <out folder>
Needs clang-20, llvm-20 and binutils-mingw-w64 / mingw-w64-x86-64-dev."""
import os, re, subprocess, sys

HERE, OUT = os.path.dirname(os.path.abspath(__file__)), os.path.abspath(sys.argv[1])
SRC = "/usr/x86_64-w64-mingw32/lib"
os.makedirs(OUT, exist_ok=True)
run = lambda *a: subprocess.run(a, check=True, capture_output=True, text=True).stdout

# Only type I is a function the DLL itself has. The others (type D: snprintf and friends) are MinGW's
# own replacements for things the DLL lacks; asking Windows for one of those stops the program from starting.
def names(a): return sorted({l.split()[2][6:] for l in run("llvm-nm-20", "--defined-only", f"{SRC}/{a}").splitlines() if " I __imp_" in l})
def dll(a):
    m = re.findall(r"^([\w\-\.]+\.(?:dll|drv))$", run("strings", f"{SRC}/{a}"), re.M | re.I)
    return max(set(m), key=m.count)
def make(lib, name, ns):
    d = f"{OUT}/{lib}.def"
    with open(d, "w") as f: f.write(f'LIBRARY "{name}"\nEXPORTS\n' + "".join(f'"{n}"\n' for n in ns))
    run("llvm-dlltool-20", "-m", "i386:x86-64", "-d", d, "-l", f"{OUT}/{lib}.lib")
    os.remove(d)

for l in "advapi32 bcrypt comdlg32 crypt32 dwmapi gdi32 imm32 kernel32 ole32 oleaut32 secur32 shell32 synchronization ucrtbase user32 winmm ws2_32".split():
    make(l, dll(f"lib{l}.a"), names(f"lib{l}.a"))
make("ucrt", "ucrtbase.dll", names("libucrtbase.a"))
run("clang-20", "--target=x86_64-pc-windows-msvc", "-O2", "-fms-extensions", "-c", f"{HERE}/crt0.c", "-o", f"{OUT}/crt0.obj")
run("clang-20", "--target=x86_64-pc-windows-msvc", "-c", f"{HERE}/chkstk.s", "-o", f"{OUT}/chkstk.obj")
for l in ("libcmt", "msvcrt"): run("llvm-lib-20", f"/out:{OUT}/{l}.lib", f"{OUT}/crt0.obj", f"{OUT}/chkstk.obj")
for l in ("oldnames", "vcruntime", "legacy_stdio_definitions", "uuid"): run("llvm-lib-20", f"/out:{OUT}/{l}.lib", f"{OUT}/chkstk.obj")
print("Windows libraries in", OUT)
