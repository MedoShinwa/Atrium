# Building Atrium

Both are built on Linux (Ubuntu 24.04). `./build.sh` builds all, `./build.sh windows` or `./build.sh android` only one. The results are in `out/`.

```sh
sudo apt install clang-20 lld-20 llvm-20 python3
curl -fsSL https://github.com/anomalyco/blood/raw/HEAD/tools/install/install.sh | sh -s -- --version 0.0.29
```

are needed for both.

## For Windows

```sh
sudo apt install mingw-w64-x86-64-dev binutils nsis zip
./build.sh windows
```

makes the two programs, the installer and the portable zip. `build.sh` fetches the packages of Blood that `package.lock` names, and then does six things:

1. `tools/winlibs/make.py` makes the import libraries the linker needs, so that Microsoft's SDK isn't. Its start-up file is about 60 lines of C; everything else in the program is Blood.
2. `blood build atrium.win.main --target windows-x64` compiles the app.
3. `tools/winlibs/check.py` stops the build if the program asks Windows for a function real Windows does not have. Wine is more generous, so a test there would not show it.
4. `tools/pack.py` adds the icon, version and manifest and puts the fonts at the end of the program file.
5. `blood build autopsy.beside.main --target windows-x64` compiles the search engine, which lies beside the app as `Autopsy.exe`, and step 3 is done for it as well.
6. `makensis` builds the installer.

## For Android

```sh
sudo apt install openjdk-21-jdk-headless aapt zipalign apksigner dalvik-exchange
export ANDROID_NDK_HOME=/path/to/android-ndk-r30        # only its libraries are used
export ANDROID_JAR=/path/to/platforms/android-34/android.jar
./build.sh android
```

makes `out/Atrium.apk`. With an Android SDK that has build tools, platform 34 and an NDK, `ANDROID_HOME` alone is enough, and the tools of the SDK take the place of the four packages. That way has not been tried.

`tools/android.py` builds the app as a library for 64-bit ARM (`droid`), the shell in Java around it (`android/java`), puts the letters in `android/fonts` beside them, and signs the package. The search engine is in it as `libautopsy.so`: it is a program, but Android unpacks and starts only what is called a library.

**How the two halves talk.** Java calls one function of Blood, `Core.turn`, with everything that happened since the last time as bytes, and gets bytes back: where the picture changed, and what the system should do, such as showing the keyboard or asking for a folder. The numbers of these messages stand in `android/java/app/atrium/Core.java` and in `droid/main.blood`, and have to be the same.

**The key.** Android takes an update only when it is signed with the same key as the app that is there. So that every build goes over the last one, the key `android/atrium.keystore` lies in the repository, with its password in `tools/android.py`. That also means anyone can sign an app that Android takes for an update of this one. It is fine for yourself and a few friends. If you give Atrium to many people, make a key of your own before you do, and keep it safe:

```sh
keytool -genkeypair -v -keystore own.keystore -alias atrium -keyalg RSA -keysize 4096 -validity 20000
```

Use it with `ATRIUM_KEYSTORE` and `ATRIUM_KEYSTORE_PASSWORD` in the environment. For GitHub, put `base64 -w0 own.keystore` into the repository's secret `ATRIUM_KEYSTORE_BASE64` and the password into `ATRIUM_KEYSTORE_PASSWORD` (*Settings*, *Secrets and variables*, *Actions*). Whoever has an app signed with the old key has to remove it first; the notes stay, the settings don't.

## On GitHub

`.github/workflows/release.yml` does the same on GitHub's own machines whenever something is pushed to `main`. It reads the version from `body/app/state.blood` (`VERSION`), and if there is no release of that version yet, it builds one and publishes it with the text in `docs/release.md`. To publish the next version, change `VERSION` and that text, and push.

If a build does not work there, for example because a package has moved, it publishes the files in `dist/` instead, which were built and tried beforehand, and says so in the release. They belong to version 1.4.0; for a later version there is no such net, and the workflow fails. Put the files of that version into `dist/<version>/` if you want one.

## On Windows

With Blood and Microsoft's C++ build tools installed, this should do the same. It has not been tried:

```
blood build atrium.win.main -o atrium.exe
python tools\pack.py atrium.exe Atrium.exe fonts icons 1.5.0
blood build autopsy.beside.main --release -o Autopsy.exe
```

## Tests

```sh
blood test                                    # the unit tests
blood build atrium.drive.main -o drive            # the app without a window, driven by a script
./drive <vault> <script> <settings folder>
```

A script is lines such as `goto Start here.md`, `click 300 200`, `type hello`, `key B c`, `wait 500`, `shot page.png`. `haul 360 56 960 400` and `up 960 400` carry something from one place to another, and `plan` prints the panes. `sweep 300 400 120 40 8` turns the wheel 40 times by 120, 8 ms apart, and there and back; `flick 600 700 300 90` throws a page with a finger; `pinch 600 400 2.2 600 0 0` spreads two fingers and `spread` does it on a touchpad. They tell how far a page slipped from under the fingers, whether a list sprang back, and how long the slowest picture took. `set theme rose` sets a setting, `tour 3` shows a welcome card, and `snap now.png` takes a picture in the middle of a movement. `monkey 7 2000` presses 2000 random things, always the same ones for the same first number. Use a copy of a vault for that. Every picture, and every 25th thing pressed, is compared with the window painted anew, so a spot that was not repainted is reported as `STALE`.

The driver starts no other programs. For the search engine, `python3 tools/beside.py <settings folder> <autopsy>` does it beside it: `set ai_web on` switches it on, `plug autopsy` opens its settings, `onclip` puts something on the clipboard, `keyring` shows the keys that are kept, `live 20000` lets real time pass, and `naps 60000` counts how often the app wakes by itself.

`blood build atrium.sheet.main -o sheet` lays out a Markdown file the way the AI's PDFs are laid out: `./sheet lecture.md out.pdf "The title" notebook teal`. `./sheet fuzz 0 2000 lecture.md` does it with 2000 documents shuffled from the lines of that file, in every design.

For typing by voice and for updates there are stand-ins to write yourself: `set ai_google http://127.0.0.1:8096` sends the driver to a server of your own instead of Google, `speak 1` gives it sound while `live` runs, and `said` prints what stands in the chat. `fresh Atrium-Portable.zip http://127.0.0.1:8095/MedoShinwa/Atrium` lets it look for a newer version there.

`blood build atrium.press.main -o press` makes a tool that prints pages of a PDF to pictures, for comparing with other readers, and damages files on purpose (`press file.pdf 1 fuzz 0 500`) to see that the reader survives.

## What the update inside the app expects

The app asks for `releases/latest/download/SHA256.txt` and learns the newest version from where GitHub sends it. So a release needs a tag such as `v1.5`, the files `Atrium-Setup.exe`, `Atrium-Portable.zip` and `Atrium-Android.apk` under these names, and `SHA256.txt` with their sums, as `sha256sum` writes them. The workflow makes all of that. An Android app only goes over an older one that was signed with the same key. Where releases are looked for stands in `Fresh` in `body/app/state.blood`; whoever makes an app of their own from this has to change it.

## Changing things

- **The sample vault:** edit `samples/`, then `python3 tools/sample.py` (needs reportlab).
- **Icons:** `python3 tools/icons.py <lucide-static>/icons > body/app/icon.blood`
- **Fonts:** `fonts/make.py` cuts the source fonts down (needs fontTools). The source fonts are Rubik, Literata, JetBrains Mono and STIX Two Math from Google Fonts.
- **Fonts for Android:** `android/fonts/make.py` makes them from Liberation, Carlito and Noto Emoji. They stand in for the fonts Windows has and Android lacks.
- **Installer picture:** `python3 tools/side.py` (needs Pillow).
- **Shapes in slides:** `python3 tools/slide_shapes.py presetShapeDefinitions.xml` writes `lens/forms.blood`. The file is in Apache POI under `poi/src/main/resources/org/apache/poi/sl/draw/geom`.
- **Search engines:** they stand in `autopsy/src/donors.blood`, and for the settings once more in `body/app/web.blood`. `python3 tools/engines.py` says if the two differ.
- **PDF tables:** `python3 tools/pdf_tables.py > lens/table.blood` (needs fontTools and reportlab).
