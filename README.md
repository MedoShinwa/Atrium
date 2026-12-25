<p align="center"><img src="docs/logo.png" width="148" alt=""></p>
<h1 align="center">Atrium</h1>
<p align="center">
A home for everything you study: notes, PDFs, slides, drawings, and an AI that has read them.<br>
One small native program for Windows, written in <a href="https://github.com/anomalyco/blood">Blood</a>.
</p>
<p align="center"><b><a href="../../releases/latest">Download for Windows</a></b></p>

<p align="center"><a href="docs/atrium-film.mp4"><img src="docs/film.webp" width="800" alt="Short film: a syringe falls into a pool of blood, and with every heartbeat a light shows what Atrium does"></a></p>
<p align="center"><a href="docs/atrium-film.mp4">Watch the film with sound</a> (50 seconds). It is made in Blood too, picture and sound: see <a href="film">film</a>.</p>

The atrium is the chamber of the heart that everything flows into, and the hall of a house that every room opens onto. Atrium works on an ordinary folder of Markdown files. An Obsidian vault opens as it is.

![A note with a diagram, its links on the right](docs/atrium.png)

## Next to Obsidian and llama.cpp

Atrium does in one program what otherwise takes a note app and a browser with the chat page of a local model. The same 500 notes, one note open, one question asked:

| | Obsidian + llama.cpp's page | Atrium |
| --- | ---: | ---: |
| Memory | 494 MB | **30 MB** |
| Processor time to start, open a note and chat | 9.0 s | **1.2 s** |
| Processor use at rest | 3.5% of a core | **1.4%** |
| Processes | 18 | **1** |
| Installer | 250 MB (Obsidian alone) | **4 MB** |

Obsidian 1.16.2 and Chrome 159 ran on Linux, Atrium's Windows program ran on the same machine under Wine. The model itself runs in `llama-server` either way and is not counted. [How it was measured](docs/measurements.md).

## What it does

**Writing.** A live Markdown editor with tables, tasks, callouts, code, LaTeX formulas and Mermaid flowcharts. Links in both directions, tags, properties, templates, daily notes, canvases, full-text search, and a map of everything. Earlier versions of every note, and a bin. Arabic and other right-to-left scripts are laid out properly.

**Reading.** PDFs with highlights that are saved as Markdown, search and thumbnails. PowerPoint files can be read, searched and presented on the whole screen with laser, pen and overview. Handwritten notes on PDFs go through the PDF app of your choice.

**Asking.** A chat that can look things up in your notes and PDFs, file them, and write new notes and PDFs. It works with `llama.cpp` the way its own page does, with Gemini, Claude, and other servers. Any number of MCP servers can be added as tools, and Atrium is an MCP server itself, so a model elsewhere can use your notes. One switch turns all of it off.

**Touch.** Made for finger, pen, mouse and keyboard. Tabs can be carried, and the window split in any direction.

| | |
| --- | --- |
| ![Chat](docs/chat.png) | ![Map of links](docs/map.png) |
| ![PDF viewer](docs/pdf.png) | ![Canvas](docs/canvas.png) |

These are the sample notes that come with Atrium; the answer in the chat is an example. The [manual](MANUAL.md) explains everything.

## Install

1. Open [the latest release](../../releases/latest).
2. Take **Atrium-Setup.exe**, or **Atrium-Portable.zip** if it should live on a stick and leave nothing on the computer.
3. Windows warns about it, because the program is not signed with a paid certificate: *More info*, then *Run anyway*.

Windows 10 or 11, 64-bit.

## What it does not do

- Run Obsidian's community plugins or CSS themes. They are JavaScript and web code.
- Sync. The folder is an ordinary one, so OneDrive, Dropbox, Syncthing or Git can do that.
- Draw Mermaid diagrams other than flowcharts; those show their source.
- Change PowerPoint files, or play their animations.
- Play sound and video itself. They open in their own program.
- Check spelling.

## Build it yourself

```sh
sudo apt install clang-20 lld-20 llvm-20 mingw-w64-x86-64-dev binutils nsis zip python3
# and Blood 0.0.20, see BUILDING.md
./build.sh
```

makes the program, the installer and the portable zip on Ubuntu 24.04. [BUILDING.md](BUILDING.md) has the details, the tests, and how to render the film.

A push to `main` runs [the release workflow](.github/workflows/release.yml): it builds the version named in the source and publishes it, once for each version.

## How it is put together

| Folder | What is in it |
| --- | --- |
| `heart` | Thinking without a screen: Markdown, the index of links, search, the map, canvas files, editing commands |
| `vein` | Drawing: pixels, anti-aliased shapes, fonts, text layout in both directions, formulas |
| `lens` | PDF and PowerPoint: file formats, fonts, colours, pictures, page drawing, and making PDFs |
| `nerve` | What goes over a wire: HTTP, the MCP server and client, the languages of the AI services |
| `glass` | The only part that names functions of Windows |
| `body` | The app: state, screens, hands and keys, disk, and `win/`, the window itself |
| `film` | The film: a small ray tracer, its script, and its sound |
| `samples` | The sample notes, packed into the program by `tools/sample.py` |
| `tools`, `installer` | Build scripts |

There is no browser inside and no graphics card needed. Every frame is first described as a list, the list is compared with the last one in squares of 64 pixels, and only squares that differ are painted. Little is kept in memory: only the pages of a PDF that are in sight, one picture at a time of a GIF, and the letters of Windows' own fonts one by one as they are met.

## Thanks

Fonts, icons and formats made by others are listed in [THIRD-PARTY.md](THIRD-PARTY.md). Atrium is not affiliated with Obsidian, Microsoft, Google, Anthropic or the llama.cpp project.
