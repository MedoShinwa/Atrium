<p align="center"><img src="docs/logo.png" width="148" alt=""></p>
<h1 align="center">Atrium</h1>
<p align="center">
A home for everything you study: notes, PDFs, slides, drawings, and an AI that has read them.<br>
One small native program for Windows, and an app for Android, written in <a href="https://github.com/anomalyco/blood">Blood</a>.
</p>
<p align="center"><b><a href="../../releases/latest">Download for Windows and Android</a></b></p>

![A note with a diagram, its links on the right](docs/atrium.png)

The atrium is the chamber of the heart that everything flows into, and the hall of a house that every room opens onto. Atrium works on an ordinary folder of Markdown files. An Obsidian vault opens as it is.

## Next to Obsidian and llama.cpp

Atrium does in one program what otherwise takes a note app and a browser with the chat page of a local model. The same 500 notes, one note open, one question asked:

| | Obsidian + llama.cpp's page | Atrium |
| --- | ---: | ---: |
| Memory | 494 MB | **30 MB** |
| Processor time to start, open a note and chat | 9.0 s | **1.2 s** |
| Processor use at rest | 3.5% of a core | **1.4%** |
| Processes | 18 | **1** |
| Installer | 250 MB (Obsidian alone) | **5 MB** |

Obsidian 1.16.2 and Chrome 159 ran on Linux, Atrium's Windows program ran on the same machine under Wine. Version 1.2 was measured again and needed the same. Searching the web with Autopsy is switched off there; it is a second process with about 10 MB, and only runs while a talk is open. The model itself runs in `llama-server` either way and is not counted. [How it was measured](docs/measurements.md).

## What it does

**Writing.** A live Markdown editor with tables, tasks, callouts, code, LaTeX formulas and Mermaid flowcharts. Links in both directions, tags, properties, templates, daily notes, canvases, full-text search, and a map of everything. Earlier versions of every note, and a bin. Arabic and other right-to-left scripts are laid out properly.

**Reading.** PDFs with highlights that are saved as Markdown, search and thumbnails. PowerPoint files can be read, searched and presented on the whole screen with laser, pen and overview. Handwritten notes on PDFs go through the PDF app of your choice.

**Asking.** A chat that can look things up in your notes and PDFs, file them, and write new notes and PDFs. In a PDF, a star beside the page number asks about the page you are looking at, without leaving it. The PDFs come in eleven designs, with charts, maps of ideas, comparisons, timelines and questions. With a key for Gemini you can type by voice, in several languages at once. It works with `llama.cpp` the way its own page does, with Gemini, Claude, and other servers. [Autopsy](autopsy/README.md), a search engine that runs beside it on your own device, lets a model look things up on the web. Any number of MCP servers can be added as tools, and Atrium is an MCP server itself, so a model elsewhere can use your notes. One switch turns all of it off.

**Looking.** Nine themes, two of them in pink, and a new one arrives in its own way: poured, as petals, with a heartbeat, or plainly, as you like. Names can be everyday ones or those of the body, where a note is a cell and a folder a vessel.

**Touch.** Made for finger, pen, mouse and keyboard. Tabs can be carried, and the window split in any direction.

**On the way.** The same app is there for Android phones and tablets, with everything above.

**Up to date.** When there is a newer version, a small arrow appears at the left. One press brings it. It can be switched off.

| | |
| --- | --- |
| ![Chat](docs/chat.png) | ![Asking about the page one is on](docs/star.png) |
| ![PDF viewer](docs/pdf.png) | ![Some of the designs for PDFs](docs/pdfs.png) |
| ![The cards at the first start](docs/welcome.png) | ![Themes on their way in](docs/turns.png) |
| ![Themes](docs/looks.png) | ![On a phone](docs/phone.png) |
| ![Web search for the AI](docs/plugin.png) | ![A link while it is typed](docs/links.png) |
| ![Map of links](docs/map.png) | ![Canvas](docs/canvas.png) |

These are the sample notes that come with Atrium; the answers of the AI are examples. The [manual](MANUAL.md) explains everything.

## Install

Everything is in [the latest release](../../releases/latest).

**Windows 10 or 11, 64-bit.** Take **Atrium-Setup.exe**, or **Atrium-Portable.zip** if it should live on a stick and leave nothing on the computer. Windows warns about it, because the program is not signed with a paid certificate: *More info*, then *Run anyway*.

**Android 9 or later, 64-bit ARM.** Open **Atrium-Android.apk** on the phone or tablet, and allow your browser or file app to install it. To open a folder, Atrium asks for access to files.

The first time, a few cards help you choose a folder, a look, and whether you want AI.

## What it does not do

- Run Obsidian's community plugins or CSS themes. They are JavaScript and web code.
- Sync. The folder is an ordinary one, so OneDrive, Dropbox, Syncthing or Git can do that; between a computer and a phone, Syncthing.
- Draw Mermaid diagrams other than flowcharts; those show their source.
- Change PowerPoint files, or play their animations.
- Play sound and video itself. They open in their own program.
- Check spelling.

## Build it yourself

```sh
sudo apt install clang-20 lld-20 llvm-20 mingw-w64-x86-64-dev binutils nsis zip python3
# and Blood 0.0.29, see BUILDING.md
./build.sh windows
```

makes the program, the installer and the portable zip on Ubuntu 24.04. `./build.sh android` makes the `.apk`; what it needs, and the tests, are in [BUILDING.md](BUILDING.md).

A push to `main` runs [the release workflow](.github/workflows/release.yml): it builds the version named in the source, for Windows and Android, and publishes it, once for each version.

## How it is put together

| Folder | What is in it |
| --- | --- |
| `heart` | Thinking without a screen: Markdown, the index of links, search, the map, canvas files, editing commands |
| `vein` | Drawing: pixels, anti-aliased shapes, fonts, text layout in both directions, formulas |
| `lens` | PDF and PowerPoint: file formats, fonts, colours, pictures, page drawing, and making PDFs |
| `nerve` | What goes over a wire: HTTP, the MCP server and client, the languages of the AI services |
| `body` | The app: state, screens, hands and keys, disk. It knows no system |
| `glass`, `win` | Functions of Windows, and the window there |
| `droid`, `android` | The same for Android: a library in Blood, and a thin shell in Java for what only Java may ask of the system |
| `autopsy` | The search engine for the AI, a program of its own that comes along |
| `bench` | The app without a window, driven by scripts, for tests and pictures |
| `samples` | The sample notes, packed into the program by `tools/sample.py` |
| `tools`, `installer` | Build scripts |

There is no browser inside and no graphics card needed. Every frame is first described as a list, the list is compared with the last one in squares of 64 pixels, and only squares that differ are painted. Of a note, a list or a PDF only what is in sight is laid out and drawn. Little is kept in memory: only the pages of a PDF that are in sight, one picture at a time of a GIF, and the letters of the system's own fonts one by one as they are met.

## Thanks

Fonts, icons and formats made by others are listed in [THIRD-PARTY.md](THIRD-PARTY.md). Autopsy has a licence of its own, the AGPL, in [its folder](autopsy/LICENSE). Atrium is not affiliated with Obsidian, Microsoft, Google, Anthropic or the llama.cpp project.
