# Building Atrium

## On Linux, for Windows

This is how the released program was made (Ubuntu 24.04):

```sh
sudo apt install clang-20 lld-20 llvm-20 mingw-w64-x86-64-dev binutils nsis zip python3
curl -fsSL https://github.com/anomalyco/blood/raw/HEAD/tools/install/install.sh | sh -s -- --version 0.0.20
./build.sh
```

The results are in `out/`: the program, the installer and the portable zip.

`build.sh` fetches the packages of Blood that `package.lock` names, and then does five things:

1. `tools/winlibs/make.py` makes the import libraries the linker needs, so that Microsoft's SDK isn't. Its start-up file is about 60 lines of C; everything else in the program is Blood.
2. `blood build atrium.win.main --target windows-x64` compiles the app.
3. `tools/winlibs/check.py` stops the build if the program asks Windows for a function real Windows does not have. Wine is more generous, so a test there would not show it.
4. `tools/pack.py` adds the icon, version and manifest and puts the fonts at the end of the program file.
5. `makensis` builds the installer.

## On GitHub

`.github/workflows/release.yml` does the same on GitHub's own machines whenever something is pushed to `main`. It reads the version from `body/app/state.blood` (`VERSION`), and if there is no release of that version yet, it builds one and publishes it with the text in `docs/release.md`. To publish the next version, change `VERSION` and that text, and push.

If the build does not work there, for example because a package has moved, it publishes the files in `dist/` instead, which were built and tried beforehand, and says so in the release. They belong to version 1.1.0; for a later version there is no such net, and the workflow fails.

## On Windows

With Blood and Microsoft's C++ build tools installed, this should do the same. It has not been tried:

```
blood build atrium.win.main -o atrium.exe
python tools\pack.py atrium.exe Atrium.exe fonts icons 1.1.0
```

## Tests

```sh
blood test                                    # the unit tests
blood build atrium.drive.main -o drive            # the app without a window, driven by a script
./drive <corpus> <script> <settings folder>
```

A script is lines such as `goto Start here.md`, `click 300 200`, `type hello`, `key B c`, `wait 500`, `shot page.png`. `haul 360 56 960 400` and `up 960 400` carry something from one place to another, and `plan` prints the panes. `sweep 300 400 120 40 8` turns the wheel 40 times by 120, 8 ms apart, and there and back; `flick 600 700 300 90` throws a page with a finger; `pinch 600 400 2.2 600 0 0` spreads two fingers and `spread` does it on a touchpad. They tell how far a page slipped from under the fingers, whether a list sprang back, and how long the slowest picture took. `monkey 7 2000` presses 2000 random things, always the same ones for the same first number. Use a copy of a corpus for that. Every picture, and every 25th thing pressed, is compared with the window painted anew, so a spot that was not repainted is reported as `STALE`.

`blood build atrium.press.main -o press` makes a tool that prints pages of a PDF to pictures, for comparing with other readers, and damages files on purpose (`press file.pdf 1 fuzz 0 500`) to see that the reader survives.

## The film

`tools/film.sh` renders the film in `docs/atrium-film.mp4` anew (needs ffmpeg). See `film/README.md`.

## Changing things

- **The sample corpus:** edit `samples/`, then `python3 tools/sample.py` (needs reportlab).
- **Icons:** `python3 tools/icons.py <lucide-static>/icons > body/app/icon.blood`
- **Fonts:** `fonts/make.py` cuts the source fonts down (needs fontTools). The source fonts are Rubik, Literata, JetBrains Mono and STIX Two Math from Google Fonts.
- **Installer picture:** `python3 tools/side.py` (needs Pillow).
- **Shapes in slides:** `python3 tools/slide_shapes.py presetShapeDefinitions.xml` writes `lens/forms.blood`. The file is in Apache POI under `poi/src/main/resources/org/apache/poi/sl/draw/geom`.
- **PDF tables:** `python3 tools/pdf_tables.py > lens/table.blood` (needs fontTools and reportlab).
