# Atrium manual

Atrium is a note app for Windows. Your notes are plain Markdown files in a folder you choose, so any other program can read them, Obsidian included.

## Words you will meet

Every command shows the plain meaning beside its name. If you would rather have notes, folders and Settings, open *Vitals*, *Look*, *Names of things*, and choose **Normal**.

| In Atrium | In plain words |
| --- | --- |
| Corpus | A folder of notes (Obsidian calls it a vault) |
| Cell | A note, one `.md` file |
| Vessel | A folder inside the corpus |
| Petri dish | A canvas, one `.canvas` file |
| Vascular tree | The list of files |
| Circulation, Capillaries | The map of all links, and of those near one cell |
| Venous return, Arterial flow | Links coming in, links going out |
| Markers, Bloodwork, Spine | Tags, properties, outline |
| Daily draw, Stem cells | Daily notes, templates |
| Vein finder, Assay, Reflexes | Jump to a file, search the text, run a command |
| Lightbox, Stains | The PDF viewer and its highlights |
| Pulse points | Bookmarks |
| Blood bank, Spleen | Earlier versions, deleted files |
| Tourniquet | Nothing but the page |
| Vitals | Settings |
| Prosthetics | Built-in parts that can be taken off, like plugins |
| Cyborgs | AI models: a chat, and tools for them. Off with one switch |

## First steps

1. Start Atrium and choose **Open a folder**. An Obsidian vault opens as it is. **Try the sample corpus** makes a small one in your Documents folder, with a guide inside.
2. Click a cell in the tree, or press **Ctrl + P** and type part of its name.
3. Write. A moment after you stop, the file is saved.

You can have several corpora. **Ctrl + O** opens another; the start screen remembers the ones you have used.

## Tabs and panes

Carry a tab with the mouse or a finger, as in Obsidian:

- **Along the row** to change its place. A red line shows where it will go.
- **To the right, left, top or bottom of a page** to split it there. The half that lights up is where the tab will stand.
- **Into the row of another pane**, or onto the middle of its page, to join the two again. A pane whose last tab leaves is closed.

Files can be carried from the tree in the same way. With a finger, press on the file until its menu opens, then move on.

Pull the line between two panes to change their sizes, and double-click it to make them equal. The tab's right-click menu has *Split to the right* and *Split downwards*, which show the same file twice. In a narrow window all tabs stand in one row, and the panes come back when there is room again.

## Files

Right-click a file in the tree, a tab, a link, a picture or a page of a PDF:

- **Open in default app** starts the program Windows uses for that kind of file.
- **Copy** puts the file itself on the clipboard, for a mail or a folder.
- **Copy path**, **Show in the tree**, **Show in Explorer**, and the usual duplicate, rename, move and delete.

If the tree shouldn't unfold by itself when you open a file, turn off *Unfold the tree to the open cell* in *Vitals*, *Look*.

## Writing

The three buttons above a cell choose between **Write** (Markdown takes shape as you type), **Source** (plain Markdown) and **Read**.

What is understood: headings, bold, italic, strikethrough, `==highlights==`, lists, tasks, tables, quotes, callouts, code with colouring, formulas in LaTeX between `$` or `$$`, flowcharts in Mermaid, footnotes, comments between `%%`, pictures, embeds and a safe part of HTML.

- **Pictures and files:** paste a picture, drop a file on the page, or use *Insert a picture or file*. The file is copied into the *Attachments* vessel. `![[picture.png|300]]` shows a picture 300 wide. GIFs move, while you write as well as when you read.
- **Properties:** the lines between `---` at the top. Edit them there or in the right panel under *Bloodwork*.
- **Right to left:** Arabic, Hebrew and other scripts that run to the left are laid out from the right by themselves, line by line, also in lists, tables and callouts.
- **Templates:** put cells into the *Stem cells* vessel and insert one with **Ctrl + Shift + N**. `{{title}}`, `{{date}}`, `{{time}}`, `{{date:DD MMMM YYYY}}`, `{{yesterday}}`, `{{tomorrow}}` and `{{cursor}}` are filled in.
- **Daily draw:** **Ctrl + Shift + D** opens today's cell and makes it if needed. Its folder, name and template are in *Vitals*, *This corpus*.
- **Print or PDF:** *Print or save as PDF* in the three-dot menu. Choose "Microsoft Print to PDF" as the printer to get a file.

## Linking

Type `[[` and pick a cell. `[[Cell|other words]]` shows other words, `[[Cell#Heading]]` goes to a heading, `![[Cell]]` shows the other cell in place. A link to a cell that does not exist is dashed; clicking it makes the cell.

When you rename or move something, every link to it is changed, also inside Petri dishes.

The right panel lists the links in both directions, and places that mention the cell without linking to it.

## Finding

**Ctrl + Shift + A** searches everything. Words must all appear; narrow it with

`"exact words"`, `-not`, `one OR other`, `tag:#name`, `path:folder`, `file:name`, `todo:`, `done:`, `[property:value]`, `/regular expression/`

**Ctrl + F** finds in the open cell, whether you look at it in Write, Source or Read, and in an open PDF or open slides. Every match is marked and counted. **Enter** or **F3** goes to the next one, **Shift + Enter** or **Shift + F3** to the one before, **Escape** closes the search. Words you have selected are looked for right away. The arrow at the left of the field opens *Replace*, in Write and Source.

## The map

**Ctrl + G**. Drag to move, turn the wheel or use two fingers to zoom, drag a cell to pull it about, click it to open it. The blood keeps its pace however far you pull. The button at the top right filters what is shown.

## Petri dishes

Double-click an empty place for a new card and drag files in from the tree. Click a card and pull one of the dots on its edge to connect it to another. Hold Shift to pick several. The tools at the bottom add cards and groups, colour, undo and zoom. The files are ordinary `.canvas` files.

## PDFs

- Scroll with the wheel, zoom with **Ctrl** and the wheel, or with two fingers on the touchpad or the screen.
- The first button opens the side strip: small pages, the table of contents, your stains.
- Type a page number in the field and press Enter to go there.
- Pick words and choose a colour to **stain** them. The words are saved as a quote with a link in a cell beside the PDF, called *name stains*. The PDF is never changed. Write what you like under the quote; delete the quote and the stain is gone.
- The two buttons beside the colours copy the words, or copy them as a quote with a link to the page.
- Right-click for a link to the page, a pulse point, or to save the page as a picture.
- *Vitals*, *Look*, **Match the theme** turns white paper dark.

A page of a PDF can stand in a cell: `![[lecture.pdf#page=3]]`.

### Writing on PDFs

*Vitals*, *Prosthetics*, **Handwritten Notes** does what the Obsidian plugin of that name does:

- The **pen** at the top right of a PDF, and above a PDF inside a cell, opens it in your default PDF app. Write on it there and save; the page here follows.
- The button beside it adds a page at the end: blank, lined, squared, or a template of your own.
- *Pen: new handwritten note* among the commands makes a PDF to write on, by itself or placed in the open cell. The *quick* ones ask nothing and use the template with the star.
- Any PDF you put into the templates folder becomes a template. Templates and settings of the plugin are taken over from the vault.

PDFs that need a password can't be opened. Pictures stored as JPEG 2000 or JBIG2, which some scanners use, show as a pale area.

## Slides

PowerPoint files (`.pptx`, `.ppsx`, `.pptm`, `.potx`) open like PDFs, with the same side strip, search, zoom and links to a page. `![[lecture.pptx#page=3]]` puts a slide into a cell.

**Present** at the top right, or **F5**, fills the whole screen, beginning with the slide you are on. PDFs can be presented too.

| To do this | |
| --- | --- |
| Next slide | Click, Right, Down, Space, Enter, Page Down, wheel, or swipe to the left |
| Previous slide | Left, Up, Backspace, Page Up, wheel, or swipe to the right |
| Go to slide 12 | Type 12, then Enter. Home and End go to the first and the last |
| See all slides | G, or the squares in the bar |
| Laser pointer, pen, marker, eraser | L, P, M, E. What you draw is gone when you stop presenting; the file isn't changed |
| Black or white screen | B, W |
| Menu | Right-click, or press and hold |
| Stop | Esc |

The bar with the buttons, the slide number and a clock appears when you move the mouse or tap the lower edge. Hidden slides are skipped. The screen stays awake.

Slides are for looking at, not for changing. Animations and transitions aren't played: every slide shows with everything on it. 3-D charts are drawn flat, words bent along a curve are drawn straight, and sound and video show as their picture. A font that isn't on your computer is replaced by a similar one. Old `.ppt` files have to be saved as `.pptx` first.

*Print or save as PDF* puts two slides on an upright sheet, or one on a sheet that lies.

## Cyborgs

*Chat with cyborgs*, under the pencil at the left, or **Ctrl + J**. *Vitals*, *Cyborgs* has the settings. **Off** takes away the button, the talks and the server; then Atrium makes no connections at all.

### Talking here

Choose who answers in *Vitals*, *Cyborgs*:

- **Your own server:** the address of llama.cpp's `llama-server`, for example `http://192.168.1.20:8080`. Ollama, LM Studio, vLLM and others that speak the OpenAI API work too, without the parts that only llama.cpp has.
- **Gemini:** paste a key from [aistudio.google.com/api-keys](https://aistudio.google.com/api-keys) and pick a model. There is a free plan with limits, and on it Google may use what you send to improve its products. Older keys begin with `AIza`, newer ones with `AQ.`; both work.
- **Claude:** paste a key from platform.claude.com and pick a model. Anthropic charges for use.

With llama.cpp the talk works like llama.cpp's own page, but it is drawn by Atrium and needs no browser.

**At the left** are your earlier talks. Search looks through their names and what was said in them. The three dots, or a right-click, rename a talk, keep it at the top, make a cell of it or forget it. The first button folds the list away. In a narrow window the list lies behind the same button.

**Under the writing** are three buttons:

| Button | What it opens |
| --- | --- |
| *Auto* | Whether a model asks before it uses a tool: for tools of other servers until you allow them for good, always, or never |
| The name of the model | All models of the server. A green light means it is in memory. The power button loads a model or takes it out again, the star keeps it at the top. *Thinking* sets how long it may think |
| The ring | How full the model's memory is, what fills it, and how fast it reads and writes |

**The memory of a model (its context)** is as large as it was set on the computer where the model runs; Atrium asks the server for it. When a talk fills 80% of it, the model puts what came before into few words and goes on from there. You still see everything, and the line *Made room* opens the summary. In *Vitals*, *Cyborgs*, *What it keeps in mind* you can change when this happens, how many of the latest steps stay word for word, or switch it off. A tool never gives more pages at a time than there is room for.

**Asking.** Enter sends, Shift + Enter makes a new line. While an answer is coming you can already write what you want to say next. Esc stops the answer.

**Attaching.** The **+** attaches what is open, chosen pages of a PDF, any file of the corpus or a file from your computer. Pictures and files can also be dropped or pasted, and a long text that is pasted is attached as a file. The model can look by itself as well: it lists folders, finds files, and reads the pages it needs, for example *Look for the cardiology section from page 50 to 60*, or *Read all of it*.

**Links.** Names of your files in an answer are links: `[[Pediatrics.md]]`, `[[Typhoid.pdf]]`, or one page with `[[Typhoid.pdf#page=12]]`. Click one and it opens in the other pane, in a new tab, or where it is open already. A name the model wrote without brackets becomes a link too when there is such a file.

**Under an answer** you can copy it, make a cell of it, ask for another one, go on from there in a talk of its own, or take away everything from there on. Under your question you can also change it and send it once more. The answers you had before are kept: the arrows beside *2/3* go through them.

**Speaking.** If the server has a model that writes down speech, such as Qwen3-ASR, there is a microphone beside the writing. Press it, speak, and press it again. The words are put where you write, so you can still change them.

**How it answers.** Temperature, Top K and the like are under *Vitals*, *Cyborgs*. An empty field leaves the choice to the server, and shows what that is.

*Your own instructions* opens a cell whose text every talk begins with.

What you write, and the pages that are attached or read, go to the server you chose. A tool of another MCP server gets what the model gives it.

### More tools: other MCP servers

*Vitals*, *Tools and MCP*, or *Tools and MCP* beside the talk. Press *Add a server* and enter its address, such as `http://192.168.1.20:3000/mcp`. Any number of servers can be added, also ones that speak the older way (an address that ends in `/sse`). For each you can

- give it a name and a key, or whole headers such as `X-Api-Key: abc`; Windows keeps them encrypted
- switch single tools off, and say which ones may run without asking
- reach it *through llama-server*, for servers only that computer can reach. `llama-server` has to be started with `--ui-mcp-proxy` for this

If `llama-server` was started with tools of its own (`--tools`), they are listed there too. They work on the computer the model runs on, so they ask first.

### Letting a local model in

*Vitals*, *MCP server* starts a server that gives a model elsewhere the same tools. With llama.cpp:

1. Switch the server on. Windows asks once whether Atrium may accept connections: allow private networks.
2. Copy the address for your network, or the one for Tailscale when both computers are in it.
3. Open the page of `llama-server`, choose *MCP* at the left, then *Add New Server*, and paste the address.
4. Copy the *System message* there too and paste it into llama.cpp's settings.

If the page can't connect, start `llama-server` with `--ui-mcp-proxy --ui-mcp-proxy-allow-private-urls` and switch on the proxy for this server.

The address contains a key. Whoever has it can read your corpus, so treat it like a password. *Make a new key* locks the old one out.

| Tool | What it does |
| --- | --- |
| `list_vault`, `find_file`, `search_notes` | Lists folders, notes, PDFs, slides and pictures; finds a file by name; searches the text of notes |
| `document_info`, `search_pages`, `read_pages` | Contents of a PDF or of slides, pages that contain some words, and chosen pages as words or pictures |
| `read_note`, `view_image`, `current_file` | Reads a note, looks at a picture, says what is open |
| `make_pdf`, `find_pictures`, `fetch_picture` | Writes a PDF into a folder and links it in a note; looks for free pictures and fetches them for it |
| `save_pdf`, `link_in_note` | Puts a PDF another tool made into a folder and links it in a note |
| `create_note`, `append_to_note`, `edit_note`, `make_vault_folder` | Writes |

No tool can delete anything, and none reaches outside the corpus. *What they may do* can take the writing ones away.

### PDFs that a model makes

Ask any cyborg, whoever answers: *Make a PDF about heart failure for L1 and put it with cardiology.* Atrium makes the PDF itself, on this computer; no other program or server is needed. It goes into the folder, and the note gets

```markdown
# L1
## [[L1(Heart failure).pdf]]
```

Without a folder it goes beside the note, or into *PDFs*. Say what you want changed, and the model makes it again in place of the old one; the old one waits in the Spleen.

What can be in it: headings, which also stand in the contents beside the document, lists, tables that go on over pages, numbered steps, chains with arrows, shaded boxes, code, formulas, links, and pictures. Arabic is set from right to left. Words can be searched and copied.

**Pictures** come from your corpus, from a page of one of your documents (*put page 12 of lecture 3 into it*), or from Wikimedia Commons, where free ones are looked for with a few words. Fetching a picture from any other place on the web asks you first.

*Vitals*, *Cyborgs*, *PDFs they make* chooses the letters and the paper. If you connected a server that makes PDFs with `create_pdf`, you choose there which of the two does it.

## Touch

Everything grows when you use a finger or a pen. Press and hold for the menu, swipe from the edges for the panels. Two fingers zoom a PDF, slides, a dish or the map, and make the text of a cell larger or smaller; on a touchpad too. In text, press and hold to pick a word, then pull the handles. The bar at the bottom has the writing tools and a button for the on-screen keyboard.

## Keeping things safe

- **Saving** happens by itself, also when you close the window or switch away.
- **Blood bank:** the previous text is put aside every few minutes while you write, up to 60 versions of each cell. They are kept on your computer outside the corpus. Open *Earlier versions* from the three-dot menu.
- **Spleen:** deleted files go to the `.trash` folder of the corpus, and can be brought back. In *Vitals* you can choose the Windows Recycle Bin instead.
- **Changed elsewhere:** if another program changes a file you are editing, both texts are kept, the other one as "name (other copy)".

Atrium has no account and collects nothing. It only makes a connection when you use the cyborgs, and then only to the servers you set up. To have the same notes on two computers, put the folder into OneDrive, Dropbox, Syncthing or Git.

## Settings

**Ctrl + ,** opens *Vitals*: seven themes, movement (full, calm or still), the heart rate, cells beside the page, sounds, text size and typeface, folders, and every shortcut. Choose the **Obsidian** key set if your fingers know that one.

Under *About* you can save all settings to a file and load them on another computer.

## Where things are

| What | Where |
| --- | --- |
| Your notes | The folder you opened |
| Settings of that corpus, open tabs | `.atrium` inside it |
| Your settings, earlier versions, talks and their pictures, keys | `%APPDATA%\Atrium`, or `Atrium data` beside the program in the portable version |

`.obsidian` is read once for your folders, bookmarks and link style, and never written.

Atrium was called Sanguine up to version 1.4.1. When it starts for the first time it copies the settings, talks and keys of Sanguine, and leaves the old folder as it is. The installer removes the old program.

## If something is wrong

- **Windows warns when you start it.** The program is not signed with a paid certificate. Choose *More info*, then *Run anyway*.
- **It closed by itself.** The next start tells you where the report is: `crash report.txt`, beside your settings. Your text up to a second or two before is saved.
- **A file does not show up.** Only folders and files that do not start with a dot are listed.
- **A model can't be loaded.** The talk says what the server answered. Often another program is using the model that is in memory, or the graphics card has no room.
- **It feels heavy on an old computer.** *Vitals*, *Heart and flow*, *Movement*: **Still**.
