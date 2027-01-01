#!/bin/sh
# Builds everything on Linux: the Windows program, its installer, the portable version, and the Android app.
#   ./build.sh            all of it
#   ./build.sh windows    only what is for Windows
#   ./build.sh android    only the Android app
# See BUILDING.md.
set -e
cd "$(dirname "$0")"
VERSION=$(sed -n 's/^pub const VERSION: str = "\(.*\)"$/\1/p' body/app/state.blood)
OUT=${OUT:-$PWD/out}
export PATH="$HOME/.blood/bin:$PATH" BLOOD_CC=${BLOOD_CC:-$(command -v clang-20)}
mkdir -p "$OUT/work"
# Brings the packages from Blood's own collection, as package.lock names them.
blood pkg fetch
if [ "$1" != android ]; then
  [ -f "$OUT/work/lib/user32.lib" ] || python3 tools/winlibs/make.py "$OUT/work/lib"
  LIB="$OUT/work/lib" blood build atrium.win.main --target windows-x64 -o "$OUT/work/atrium.exe"
  python3 tools/winlibs/check.py "$OUT/work/atrium.exe"
  python3 tools/pack.py "$OUT/work/atrium.exe" "$OUT/Atrium.exe" fonts icons "$VERSION"
  # The search engine, a program of its own beside it.
  LIB="$OUT/work/lib" blood build autopsy.beside.main --release --target windows-x64 -o "$OUT/Autopsy.exe"
  python3 tools/winlibs/check.py "$OUT/Autopsy.exe"
  python3 tools/licences.py "$OUT/work/licences.md"
  makensis -V2 -DVERSION="$VERSION" -DEXE="$OUT/Atrium.exe" -DAUTOPSY="$OUT/Autopsy.exe" -DLICENCES="$OUT/work/licences.md" -DOUT="$OUT/Atrium Setup.exe" installer/atrium.nsi
  P="$OUT/work/Atrium"
  mkdir -p "$P/Atrium data"
  cp "$OUT/Atrium.exe" "$OUT/Autopsy.exe" "$P/"
  cp MANUAL.md "$P/Manual.md"
  cp "$OUT/work/licences.md" "$P/Third-party licences.md"
  echo "Settings and earlier versions are kept in this folder, so the whole folder can travel on a stick." > "$P/Atrium data/About this folder.txt"
  (cd "$OUT/work" && zip -q -r -X "$OUT/Atrium Portable.zip" Atrium)
fi
if [ "$1" != windows ]; then
  python3 tools/android.py -o "$OUT/Atrium.apk"
fi
ls -l "$OUT"
