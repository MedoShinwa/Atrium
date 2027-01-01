#!/usr/bin/env python3
"""Builds the Android package: the app in Blood as a library, Autopsy as a program beside it, the thin
shell of Java around them, letters and signs, all in one signed file.

    tools/android.py [-o OUT.apk]

Needs clang-20, lld-20, a JDK, an Android NDK (for its libraries only) and Android's own `android.jar`.
Where they are is found out by itself, or said with these:

    ANDROID_NDK_HOME   the NDK, for example /opt/android-ndk-r27c
    ANDROID_JAR        android.jar of version 34 or later
    ANDROID_HOME       an SDK that has both, and the tools too

The package is signed with android/atrium.keystore, or with a key of your own:

    ATRIUM_KEYSTORE, ATRIUM_KEYSTORE_PASSWORD, and ATRIUM_KEY_ALIAS if it holds more than one
"""
import glob
import os
import re
import shutil
import subprocess
import sys
import zipfile

import licences

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
WORK = os.path.join(ROOT, "out", "android")
LEAST, MOST = 28, 34


def run(*a, **k):
    r = subprocess.run([str(x) for x in a], **k)
    if r.returncode:
        sys.exit(f"{os.path.basename(str(a[0]))} failed")
    return r


def newest(pattern):
    """The path with the highest numbers in it."""
    v = glob.glob(pattern)
    return max(v, key=lambda p: [int(n) for n in re.findall(r"\d+", p)], default="")


def sdk():
    return os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT") or ""


def tool(*names):
    """A tool of the system or of the SDK; the first name that is found."""
    for n in names:
        p = shutil.which(n) or (newest(f"{sdk()}/build-tools/*/{n}") if sdk() else "")
        if p:
            return p
    sys.exit(f"{' or '.join(names)} is missing")


def jar():
    # The one the package is made for, before newer ones, which older tools can't always read.
    fit = f"{sdk()}/platforms/android-{MOST}/android.jar"
    p = os.environ.get("ANDROID_JAR") or (fit if os.path.isfile(fit) else newest(f"{sdk()}/platforms/android-[0-9]*/android.jar"))
    if not os.path.isfile(p):
        sys.exit("android.jar is missing: set ANDROID_JAR or ANDROID_HOME")
    return p


def ndk():
    for p in (os.environ.get("ANDROID_NDK_HOME"), os.environ.get("ANDROID_NDK_ROOT"), newest(f"{sdk()}/ndk/*") if sdk() else ""):
        if p and os.path.isdir(f"{p}/toolchains/llvm/prebuilt"):
            return glob.glob(f"{p}/toolchains/llvm/prebuilt/*")[0]
    sys.exit("the NDK is missing: set ANDROID_NDK_HOME")


def compiler(n):
    """The clang of this machine with the libraries of the NDK. Blood gets it as its C compiler."""
    clang = tool("clang-20", "clang")
    own = subprocess.run([clang, "-print-resource-dir"], capture_output=True, text=True).stdout.strip()
    res = f"{WORK}/clang"
    shutil.rmtree(res, ignore_errors=True)
    os.makedirs(f"{res}/lib")
    os.symlink(f"{own}/include", f"{res}/include")
    os.symlink(newest(f"{n}/lib/clang/*/lib/linux") or newest(f"{n}/lib64/clang/*/lib/linux"), f"{res}/lib/linux")
    p = f"{WORK}/cc.sh"
    with open(p, "w") as f:
        # Phones with memory pages of 16 KB need libraries that are cut at such places.
        f.write(f'''#!/bin/sh
case " $* " in
*android*) exec "{clang}" --sysroot="{n}/sysroot" -resource-dir="{res}" -fuse-ld=lld -rtlib=compiler-rt -unwindlib=none -Wno-unused-command-line-argument -Wl,-z,max-page-size=16384 "$@" ;;
*) exec "{clang}" "$@" ;;
esac
''')
    os.chmod(p, 0o755)
    return p


def version():
    v = re.search(r'pub const VERSION: str = "([^"]*)"', open(f"{ROOT}/body/app/state.blood").read()).group(1)
    a, b, c = (int(x) for x in v.split("."))
    return v, a * 10000 + b * 100 + c


def main():
    out = sys.argv[sys.argv.index("-o") + 1] if "-o" in sys.argv else f"{ROOT}/out/Atrium.apk"
    os.makedirs(WORK, exist_ok=True)
    os.makedirs(os.path.dirname(os.path.abspath(out)), exist_ok=True)
    name, code = version()

    # The app.
    lib = f"{WORK}/libatrium.so"
    env = dict(os.environ, BLOOD_CC=compiler(ndk()))
    run("blood", "build", "droid", "--release", "--emit", "cdylib", "--target", "aarch64-linux-android", "-o", lib, cwd=ROOT, env=env)
    run(tool("llvm-strip-20", "llvm-strip", "aarch64-linux-gnu-strip"), "--strip-unneeded", lib)

    # The search engine, a program of its own. Android unpacks only what is called a library, and lets an
    # app start programs from nowhere else.
    side = f"{WORK}/libautopsy.so"
    run("blood", "build", "autopsy.beside.main", "--release", "--target", "aarch64-linux-android", "-o", side, cwd=ROOT, env=env)
    run(tool("llvm-strip-20", "llvm-strip", "aarch64-linux-gnu-strip"), "--strip-unneeded", side)

    # The shell.
    classes = f"{WORK}/classes"
    shutil.rmtree(classes, ignore_errors=True)
    os.makedirs(classes)
    run("javac", "-nowarn", "-Xlint:-options", "-encoding", "UTF-8", "-source", "8", "-target", "8", "-bootclasspath", jar(), "-d", classes, *sorted(glob.glob(f"{ROOT}/android/java/app/atrium/*.java")))
    dex = f"{WORK}/classes.dex"
    if shutil.which("dalvik-exchange"):
        run("dalvik-exchange", "--dex", f"--min-sdk-version={LEAST}", f"--output={dex}", classes)
    else:
        run(tool("d8"), "--release", "--min-api", LEAST, "--lib", jar(), "--output", WORK, *sorted(glob.glob(f"{classes}/app/atrium/*.class")))

    # Letters, signs, and what the system needs to know.
    assets = f"{WORK}/assets"
    shutil.rmtree(assets, ignore_errors=True)
    os.makedirs(f"{assets}/fonts")
    for f in glob.glob(f"{ROOT}/fonts/*.ttf") + glob.glob(f"{ROOT}/android/fonts/*.ttf"):
        shutil.copy(f, f"{assets}/fonts")
    with open(f"{assets}/licences.md", "w", encoding="utf-8") as f:
        f.write(licences.text())
    aapt, bare = tool("aapt2"), f"{WORK}/bare.apk"
    run(aapt, "compile", "--dir", f"{ROOT}/android/res", "-o", f"{WORK}/res.zip")
    run(aapt, "link", "-o", bare, "-I", jar(), "--manifest", f"{ROOT}/android/AndroidManifest.xml", "-A", assets, "-0", "ttf", "--min-sdk-version", LEAST, "--target-sdk-version", MOST,
        "--version-code", code, "--version-name", name, f"{WORK}/res.zip")
    with zipfile.ZipFile(bare, "a", zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        z.write(dex, "classes.dex")
        z.write(lib, "lib/arm64-v8a/libatrium.so")
        z.write(side, "lib/arm64-v8a/libautopsy.so")

    # Its seal. Android takes an update only when it carries the same one.
    flat = f"{WORK}/flat.apk"
    run(tool("zipalign"), "-f", "-p", "4", bare, flat)
    store, word, alias = os.environ.get("ATRIUM_KEYSTORE"), os.environ.get("ATRIUM_KEYSTORE_PASSWORD"), os.environ.get("ATRIUM_KEY_ALIAS")
    if not store or not word:
        store, word, alias = f"{ROOT}/android/atrium.keystore", "atrium-notes", "atrium"
    run(tool("apksigner"), "sign", "--ks", store, "--ks-pass", "env:WORD", *(["--ks-key-alias", alias] if alias else []), "--min-sdk-version", LEAST, "--v1-signing-enabled", "false",
        "--v2-signing-enabled", "true", "--v3-signing-enabled", "true", "--out", out, flat, env=dict(os.environ, WORD=word))
    run(tool("apksigner"), "verify", "--min-sdk-version", LEAST, out)
    for x in (out + ".idsig",):
        if os.path.exists(x):
            os.remove(x)
    print(out, os.path.getsize(out), "bytes")


main()
