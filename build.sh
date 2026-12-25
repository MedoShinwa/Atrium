#!/bin/sh
# Builds the Windows program, its installer and the portable version on Linux. See BUILDING.md.
set -e
cd "$(dirname "$0")"
VERSION=$(sed -n 's/^pub const VERSION: str = "\(.*\)"$/\1/p' body/app/state.blood)
OUT=${OUT:-$PWD/out}
export PATH="$HOME/.blood/bin:$PATH" BLOOD_CC=${BLOOD_CC:-$(command -v clang-20)}
mkdir -p "$OUT/work"
[ -f "$OUT/work/lib/user32.lib" ] || python3 tools/winlibs/make.py "$OUT/work/lib"
# Brings the packages from Blood's own collection, as package.lock names them.
blood pkg fetch
LIB="$OUT/work/lib" blood build atrium.win.main --target windows-x64 -o "$OUT/work/atrium.exe"
python3 tools/winlibs/check.py "$OUT/work/atrium.exe"
python3 tools/pack.py "$OUT/work/atrium.exe" "$OUT/Atrium.exe" fonts icons "$VERSION"
makensis -V2 -DVERSION="$VERSION" -DEXE="$OUT/Atrium.exe" -DOUT="$OUT/Atrium Setup.exe" installer/atrium.nsi
P="$OUT/work/Atrium"
mkdir -p "$P/Atrium data"
cp "$OUT/Atrium.exe" "$P/"
cp MANUAL.md "$P/Manual.md"
cp THIRD-PARTY.md "$P/Third-party licences.md"
echo "Settings and earlier versions are kept in this folder, so the whole folder can travel on a stick." > "$P/Atrium data/About this folder.txt"
(cd "$OUT/work" && zip -q -r -X "$OUT/Atrium Portable.zip" Atrium)
ls -l "$OUT"
