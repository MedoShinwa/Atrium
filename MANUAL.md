# Atrium manual

Atrium is a note app for Windows, and for phones and tablets with Android. Your notes are plain Markdown files in a folder you choose, so any other program can read them, Obsidian included.

## First steps

The first time, a few cards ask what you want: which folder holds your notes, what things are called, how it should look, and whether you want AI. Throw a card to the side to get to the next one, or pull it back from the left for the one before; **Next**, the arrow keys and two fingers on the touchpad do the same. *Settings*, *About and updates*, **Show the welcome cards** brings them back. They end with **Skip** or the last card, and with nothing else.

1. Press **Choose a folder**. A *vault* is an ordinary folder with notes in it; choose the folder itself, not a file in it. An Obsidian vault opens as it is. **Look around in a sample** makes a small one in your Documents folder, with a guide inside.
2. Click a note in the list of files, or press **Ctrl + P** and type part of its name.
3. Write. A moment after you stop, the file is saved.

You can have several vaults. **Ctrl + O** opens another; the start screen remembers the ones you have used.

**The strip at the left** is always there. At the top are your files and the chat with AI. The arrow below them unfolds the rest: tags, search, bookmarks, today's note, a new canvas, templates, every command, a handwritten note and the map. At the bottom are the trash and the settings, and above them an arrow when there is a newer version. The name of the vault at the top shows and hides the files.

## On a phone or a tablet

Android 9 or later, with a 64-bit ARM processor, which nearly every device of the last years has.

1. Download **Atrium-Android.apk** and open it. Android asks once whether your browser or file app may install apps: allow it.
2. To open a folder, Android wants to know that Atrium may use files: it shows a page with a switch. Without it only a private folder of the app can be used, which is deleted together with the app.

Everything in this manual works there too. What is different:

- **The bar at the bottom** finds a note, makes a new one and has every command. While you write it has the tools for writing; push it sideways for more.
- **Hold** something for the menu a right-click would give. **Share** in that menu sends a file to another app.
- **Two fingers** make text, PDFs, slides, canvases and the map larger or smaller.
- **Back** closes what is on top, then goes to the page before, then leaves the app.
- **Sharing to Atrium** from another app turns a text into a note and puts a file into the vault.
- **Print or save as PDF** uses Android's own page for printing, where *Save as PDF* is one of the printers.
- Keys for AI services are kept encrypted by the device. The MCP server answers while Atrium is on the screen; in the background Android stops it.
- A keyboard, a mouse and a pen work as on a computer.

Atrium doesn't sync by itself. If the folder is the same on your computer and your phone, for example through Syncthing, so are your notes.

## Looks

*Settings*, *Appearance* has nine themes, two of them in pink: **Pink white** and **Pink black**. *Custom* takes any colour. **Ctrl + Shift + L** switches between light and dark.

**When the theme changes**, the new one doesn't just appear: it pours down the window, splashes from where you pressed, beats like a heart, grows in cells, runs in as a heart line, falls as petals, opens as a flower, turns like blinds, or fades. *Each its own* gives every theme its own way, *Surprise me* a different one each time, and **None** switches it off. Press one to watch it.

*Settings*, *Heartbeat and drops* sets how much else moves by itself. **Off** at the top takes all of it away: the pulse, the heart line and the drops beside the page. With everyday names the pulse is off from the start.

## Tabs and panes

Carry a tab with the mouse or a finger, as in Obsidian:

- **Along the row** to change its place. A red line shows where it will go.
- **To the right, left, top or bottom of a page** to split it there. The half that lights up is where the tab will stand.
- **Into the row of another pane**, or onto the middle of its page, to join the two again. A pane whose last tab leaves is closed.

Files can be carried from the list in the same way. With a finger, press on the file until its menu opens, then move on.

Pull the line between two panes to change their sizes, and double-click it to make them equal. The tab's right-click menu has *Split to the right* and *Split downwards*, which show the same file twice. In a narrow window all tabs stand in one row, and the panes come back when there is room again.

## Files

Right-click a file in the tree, a tab, a link, a picture or a page of a PDF:

- **Open in default app** starts the program Windows uses for that kind of file.
- **Copy** puts the file itself on the clipboard, for a mail or a folder.
- **Copy path**, **Show in the tree**, **Show in Explorer**, and the usual duplicate, rename, move and delete.

If the tree shouldn't unfold by itself when you open a file, turn off *Reveal the open note in the file list* in *Settings*, *Appearance*.

## Writing

The three buttons above a note choose between **Write** (Markdown takes shape as you type), **Source** (plain Markdown) and **Read**.

What is understood: headings, bold, italic, strikethrough, `==highlights==`, lists, tasks, tables, quotes, callouts, code with colouring, formulas in LaTeX between `$` or `$$`, flowcharts in Mermaid, footnotes, comments between `%%`, pictures, embeds and a safe part of HTML.

- **Pictures and files:** paste a picture, drop a file on the page, or use *Insert a picture or file*. The file is copied into the *Attachments* folder. `![[picture.png|300]]` shows a picture 300 wide. GIFs move, while you write as well as when you read.
- **Properties:** the lines between `---` at the top. Edit them there or in the right panel under *Properties*.
- **Right to left:** Arabic, Hebrew and other scripts that run to the left are laid out from the right by themselves, line by line, also in lists, tables and callouts.
- **Templates:** put notes into the *Templates* folder and insert one with **Ctrl + Shift + N**. `{{title}}`, `{{date}}`, `{{time}}`, `{{date:DD MMMM YYYY}}`, `{{yesterday}}`, `{{tomorrow}}` and `{{cursor}}` are filled in.
- **Daily notes:** **Ctrl + Shift + D** opens today's note and makes it if needed. Its folder, name and template are in *Settings*, *This vault*.
- **Print or PDF:** *Print or save as PDF* in the three-dot menu. Choose "Microsoft Print to PDF" as the printer to get a file.

## Linking

Type `[[` and pick a note, a PDF or a picture; what you changed or added last is at the top, and typing part of a name narrows the list. `[[Note|other words]]` shows other words, `[[Note#Heading]]` goes to a heading, `![[Note]]` shows the other note in place. A link to a note that does not exist is dashed; clicking it makes the note.

When you rename or move something, every link to it is changed, also inside canvases.

The right panel lists the links in both directions, and places that mention the note without linking to it.

## Finding

**Ctrl + Shift + A** searches everything. Words must all appear; narrow it with

`"exact words"`, `-not`, `one OR other`, `tag:#name`, `path:folder`, `file:name`, `todo:`, `done:`, `[property:value]`, `/regular expression/`

**Ctrl + F** finds in the open note, whether you look at it in Write, Source or Read, and in an open PDF or open slides. Every match is marked and counted. **Enter** or **F3** goes to the next one, **Shift + Enter** or **Shift + F3** to the one before, **Escape** closes the search. Words you have selected are looked for right away. The arrow at the left of the field opens *Replace*, in Write and Source.

## The map

**Ctrl + G**. Drag to move, turn the wheel or use two fingers to zoom, drag a dot to pull it about, click it to open it. The blood keeps its pace however far you pull. The button at the top right filters what is shown.

## Canvases

Double-click an empty place for a new card and drag files in from the tree. Click a card and pull one of the dots on its edge to connect it to another. Hold Shift to pick several. The tools at the bottom add cards and groups, colour, undo and zoom. The files are ordinary `.canvas` files.

## PDFs

- Scroll with the wheel, zoom with **Ctrl** and the wheel, or with two fingers on the touchpad or the screen.
- Above the page are the arrows back and forward, the page number, the star, **Annotate** and the search. The **…** beside them has everything else: the side strip with small pages, the table of contents and your highlights, the size of the pages, printing, and opening the file elsewhere. On a phone the search may be in there too.
- Type a page number in the field and press Enter to go there.
- Pick words and choose a colour to **highlight** them. The words are saved as a quote with a link in a note beside the PDF, called *name highlights*. The PDF is never changed. Write what you like under the quote; delete the quote and the highlight is gone.
- The two buttons beside the colours copy the words, or copy them as a quote with a link to the page.
- Right-click for a link to the page, a bookmark, or to save the page as a picture.
- *Settings*, *Appearance*, **Match the theme** turns white paper dark.

A page of a PDF can stand in a note: `![[lecture.pdf#page=3]]`.

### Asking about the page: the star

The **star** beside the page number, or **Ctrl + Shift + J**, opens a small window in which you ask the AI about the page you are on. It works for slides as well. An AI has to be set up first, see [AI](#ai).

- The AI gets a picture of that page, so it sees drawings, tables and handwriting too, and the name of the file, so it can read the rest of it if it has to. All its tools are there: your notes, the web if Autopsy is on, and the servers you connected.
- The window shows your questions and the answers, nothing else. Everything in between is in the chat under *Recent talks*, where the question stands as *page 5 of [[lecture.pdf]] what hormone is this?* and below it every step, as always. The round face at the top of the window goes there.
- Scroll on while it is open, or go to another page: the next question is about that one. Links to a page in an answer take you to it.
- A click anywhere else, **Esc** or the star closes it. An answer that is still coming goes on; the star turns violet and gets a dot when it is there.
- Each file has its own talk while Atrium is open. The sheet with the plus begins a new one.
- *Ask AI at the side* in the **…** menu, or *Settings*, *AI*, *Beside a PDF*, puts it beside the pages instead, where it stays open while you read. On a phone it stands below the page.

A model that can't see pictures gets the words of the page instead.

### Writing on PDFs

*Settings*, *Plugins*, **Handwritten Notes** does what the Obsidian plugin of that name does:

- **Annotate** at the top right of a PDF, and the pen above a PDF inside a note, opens it in your default PDF app. Write on it there and save; the page here follows.
- The **…** beside it adds a page at the end: blank, lined, squared, or a template of your own.
- *Pen: new handwritten note* among the commands makes a PDF to write on, by itself or placed in the open note. The *quick* ones ask nothing and use the template with the star.
- Any PDF you put into the templates folder becomes a template. Templates and settings of the plugin are taken over from the vault.

On the page of plugins the arrow beside each one opens its settings, and closes them again.

PDFs that need a password can't be opened. Pictures stored as JPEG 2000 or JBIG2, which some scanners use, show as a pale area.

## Slides

PowerPoint files (`.pptx`, `.ppsx`, `.pptm`, `.potx`) open like PDFs, with the same side strip, search, zoom and links to a page. `![[lecture.pptx#page=3]]` puts a slide into a note.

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

## AI

The round face at the left, or **Ctrl + J**. *Settings*, *AI* has the settings. **Off** takes away the button, the talks and the server; then no model can be reached and none can reach Atrium.

### Talking here

Choose who answers in *Settings*, *AI*:

- **Your own server:** the address of llama.cpp's `llama-server`, for example `http://192.168.1.20:8080`. Ollama, LM Studio, vLLM and others that speak the OpenAI API work too, without the parts that only llama.cpp has.
- **Gemini:** open [aistudio.google.com/api-keys](https://aistudio.google.com/api-keys), sign in, press **Create API key** and copy the key. In *Settings*, *AI*, press **Paste** beside the field, or do it in the welcome card. It is kept at once. Then pick a model. There is a free plan with limits, and on it Google may use what you send to improve its products. Older keys begin with `AIza`, newer ones with `AQ.`; both work.
- **Claude:** paste a key from platform.claude.com and pick a model. Anthropic charges for use.

With llama.cpp the talk works like llama.cpp's own page, but it is drawn by Atrium and needs no browser.

**At the left** are your earlier talks. Search looks through their names and what was said in them. The three dots, or a right-click, rename a talk, keep it at the top, make a note of it or forget it. The first button folds the list away. In a narrow window the list lies behind the same button.

**Under the writing** are three buttons:

| Button | What it opens |
| --- | --- |
| *Auto* | Whether a model asks before it uses a tool: for tools of other servers until you allow them for good, always, or never |
| The name of the model | All models of the server. A green light means it is in memory. The power button loads a model or takes it out again, the star keeps it at the top. *Thinking* sets how long it may think |
| The ring | How full the model's memory is, what fills it, and how fast it reads and writes |

**The memory of a model (its context)** is as large as it was set on the computer where the model runs; Atrium asks the server for it. When a talk fills 80% of it, the model puts what came before into few words and goes on from there. You still see everything, and the line *Made room* opens the summary. In *Settings*, *AI*, *What it keeps in mind* you can change when this happens, how many of the latest steps stay word for word, or switch it off. A tool never gives more pages at a time than there is room for.

**Asking.** Enter sends, Shift + Enter makes a new line. While an answer is coming you can already write what you want to say next. Esc stops the answer.

**Attaching.** The **+** attaches what is open, chosen pages of a PDF, any file of the vault or a file from your device. Pictures and files can also be dropped or pasted, and a long text that is pasted is attached as a file. The model can look by itself as well: it lists folders, finds files, and reads the pages it needs, for example *Look for the cardiology section from page 50 to 60*, or *Read all of it*.

**Links.** Names of your files in an answer are links: `[[Pediatrics.md]]`, `[[Typhoid.pdf]]`, or one page with `[[Typhoid.pdf#page=12]]`. Click one and it opens in the other pane, in a new tab, or where it is open already. A name the model wrote without brackets becomes a link too when there is such a file.

**Under an answer** you can copy it, make a note of it, ask for another one, go on from there in a talk of its own, or take away everything from there on. Under your question you can also change it and send it once more. The answers you had before are kept: the arrows beside *2/3* go through them.

**Typing by voice.** With a key for Gemini there is a microphone beside the writing. Press it and speak: the words appear while you say them, and are corrected as the sentence goes on. Press it again, or **Esc**, to stop. Languages are recognised by themselves, also two in one sentence, such as Arabic and English. You can go on typing meanwhile; what you typed is never changed, and nothing is sent until you send it. The microphone is let go when you send, leave the talk or put the app in the background, and after a while without words.

Your voice goes to Google (the model is `gemini-transcribe-live-1`) straight from your device, with your own key, and only while the microphone is red. On the free plan there are limits, and Google may use it to improve its products.

If you talk with a llama.cpp server that has a model for speech, such as Qwen3-ASR, that one listens instead and nothing leaves your house: press the microphone, speak, press it again, and the words appear.

**How it answers.** Temperature, Top K and the like are under *Settings*, *AI*. An empty field leaves the choice to the server, and shows what that is.

*Your own instructions* opens a note whose text every talk begins with.

What you write, and the pages that are attached or read, go to the server you chose. A tool of another MCP server gets what the model gives it.

### Searching the web: Autopsy

A model knows nothing of what happened after it was made. With **Autopsy** it can look things up. Switch it on in *Settings*, *Plugins*; it is off until you do.

Autopsy is a search engine that runs on your own device, as a small program beside Atrium, and is used as an MCP server. It asks several engines at once, puts together what they find, and reads the pages. The model decides when to use it, or you say so: *Look it up*, *What is new about …*, *Read this page: …*. An answer names the pages it used as links.

The arrow beside *Autopsy* opens its settings:

| Setting | What it does |
| --- | --- |
| Results for each search | 3 to 30. More take more room in the model's memory |
| Engines asked at once | 1 to 8. One that refuses is replaced in the same search |
| Safe search, Language of results | For every search, unless the model asks for another language |
| Engines | 50 of them, for the web, pictures, videos, news, code, science and more. Tap one to switch it off. **Try the engines** asks each one and shows which answer from your connection |
| Keys | Brave Search and Marginalia answer only with a key of yours. They are kept encrypted |
| Proxies | For when engines have had enough of your connection: `socks5://127.0.0.1:9050` is Tor, most VPN apps offer one too |
| Port | 8867. If another program has it, the next free one is taken |
| An Autopsy of your own elsewhere | The address of an Autopsy on another computer, such as `http://192.168.1.20:8866`. Then that one searches, as it is set up there |

**What leaves your device:** the words the model searches for go to the engines, and pages are fetched from where they are. Nothing goes to anybody else. Atrium asks you before a page is read at an address that neither you nor a search has named, because such an address could carry something out of your notes. *Never ask* under the writing switches that off.

It starts when a talk is open, needs about 10 MB, and ends ten minutes after the last talk, or with Atrium. Only Atrium can use it.

### More tools: other MCP servers

*Settings*, *Tools and MCP*, or *Tools and MCP* beside the talk. Press *Add a server* and enter its address, such as `http://192.168.1.20:3000/mcp`. Any number of servers can be added, also ones that speak the older way (an address that ends in `/sse`). For each you can

- give it a name and a key, or whole headers such as `X-Api-Key: abc`; they are kept encrypted
- switch single tools off, and say which ones may run without asking
- reach it *through llama-server*, for servers only that computer can reach. `llama-server` has to be started with `--ui-mcp-proxy` for this

If `llama-server` was started with tools of its own (`--tools`), they are listed there too. They work on the computer the model runs on, so they ask first.

### Letting a local model in

*Settings*, *MCP server* starts a server that gives a model elsewhere the same tools. With llama.cpp:

1. Switch the server on. Windows asks once whether Atrium may accept connections: allow private networks.
2. Copy the address for your network, or the one for Tailscale when both computers are in it.
3. Open the page of `llama-server`, choose *MCP* at the left, then *Add New Server*, and paste the address.
4. Copy the *System message* there too and paste it into llama.cpp's settings.

If the page can't connect, start `llama-server` with `--ui-mcp-proxy --ui-mcp-proxy-allow-private-urls` and switch on the proxy for this server.

The address contains a key. Whoever has it can read your vault, so treat it like a password. *Make a new key* locks the old one out.

| Tool | What it does |
| --- | --- |
| `list_vault`, `find_file`, `search_notes` | Lists folders, notes, PDFs, slides and pictures; finds a file by name; searches the text of notes |
| `document_info`, `search_pages`, `read_pages` | Contents of a PDF or of slides, pages that contain some words, and chosen pages as words or pictures |
| `read_note`, `view_image`, `current_file` | Reads a note, looks at a picture, says what is open |
| `make_pdf`, `find_pictures`, `fetch_picture` | Writes a PDF into a folder and links it in a note; looks for free pictures and fetches them for it |
| `save_pdf`, `link_in_note` | Puts a PDF another tool made into a folder and links it in a note |
| `create_note`, `append_to_note`, `edit_note`, `make_vault_folder` | Writes |

No tool can delete anything, and none reaches outside the vault. *What they may do* can take the writing ones away.

### PDFs that a model makes

Ask the model, whoever answers: *Make a PDF about heart failure for L1 and put it with cardiology.* Atrium makes the PDF itself, on your device; no other program or server is needed. It goes into the folder, and the note gets

```markdown
# L1
## [[L1(Heart failure).pdf]]
```

Without a folder it goes beside the note, or into *PDFs*. Say what you want changed, and the model makes it again in place of the old one; the old one waits in the trash.

**How it looks.** There are eleven designs, and the model picks one that suits the document, with a colour to go with it. Name one if you want it: *Make it a cheatsheet*, *the same in dark green*.

| Design | For |
| --- | --- |
| Lecture | A handout with numbered sections |
| Magazine | An article to read, with a large first letter |
| Bold | A large title on colour |
| Clean | Much white, headings in the margin |
| Notebook | Study notes on dotted paper, with a marking pen |
| Cards | One card for each section, for revision |
| Report | A cover, contents and numbers |
| Paper | Two columns, as in a journal |
| Cheatsheet | Three dense columns on a sheet that lies |
| Night | Light on dark, for a screen |
| Classic | Plain |

**What can be in it:** headings, lists, tables that go on over pages, steps and chains with arrows, maps of ideas, cards, large numbers, comparisons, timelines, lists of terms, charts (bars, columns, lines, rings), boxes for tips, warnings and key points, questions with their answers at the end, code, formulas, links, and pictures, also two side by side. Ask for what you miss: *Add a quiz*, *Show that as a chart*. Arabic is set from right to left. Words can be searched and copied.

**Pictures** come from your vault, from a page of one of your documents (*put page 12 of lecture 3 into it*), or from Wikimedia Commons, where free ones are looked for with a few words. Fetching a picture from any other place on the web asks you first.

*Settings*, *AI* chooses, under PDFs, one design for all of them, the letters and the paper. If you connected a server that makes PDFs with `create_pdf`, you choose there which of the two does it.

## Touch

Everything grows when you use a finger or a pen. Press and hold for the menu, swipe from the edges for the panels (on Android that gesture leads back). Two fingers zoom a PDF, slides, a canvas or the map, and make the text of a note larger or smaller; on a touchpad too. In text, press and hold to pick a word, then pull the handles. The bar at the bottom has the writing tools and a button for the on-screen keyboard.

## Keeping things safe

- **Saving** happens by itself, also when you close the window or switch away.
- **File recovery:** the previous text is put aside every few minutes while you write, up to 60 versions of each note. They are kept on your device outside the vault. Open *Earlier versions* from the three-dot menu.
- **Trash:** deleted files go to the `.trash` folder of the vault, and can be brought back. In the settings you can choose the Windows Recycle Bin instead.
- **Changed elsewhere:** if another program changes a file you are editing, both texts are kept, the other one as "name (other copy)".

Atrium has no account and collects nothing. It makes a connection when you use the AI, and then only to the servers you set up, and to search engines and web pages if you switched on Autopsy. When it opens it also asks GitHub which version is the newest; that can be switched off, see below. To have the same notes on two devices, put the folder into OneDrive, Dropbox, Syncthing or Git; on Android, Syncthing does it best, because it keeps real files.

## Updates

Each time Atrium opens, it asks GitHub whether there is a newer version. If there is one, an arrow appears at the bottom of the strip at the left. Press it: a ring shows how much has arrived, the file is checked against the sum that was published with it, and then the update starts by itself.

- **Windows, installed:** the new version is put in place without questions, and Atrium opens again. Everything is saved first.
- **Windows, portable:** the programs in the folder are changed, and Atrium opens again. `Atrium data` stays as it is.
- **Android:** Android asks whether Atrium may be updated, and the first time whether Atrium may install apps. Allow both.

*Settings*, *About and updates* switches the check at the start off, and below that **Check now** looks at once. If there is no internet, or the check fails for another reason, Atrium doesn't bother you with it; it is only written in the log. **Show the log** on the same page opens that.

## Settings

**Ctrl + ,** opens them: nine themes and the way they change, movement (full, calm or still), the heart rate, blood cells beside the page, sounds, text size and typeface, folders, and every shortcut. Choose the **Obsidian** key set if your fingers know that one.

Under *About and updates* you can save all settings to a file and load them on another computer.

## Where things are

| What | Where |
| --- | --- |
| Your notes | The folder you opened |
| Settings of that vault, open tabs | `.atrium` inside it |
| Your settings, earlier versions, talks and their pictures, keys, the log (`log.txt`) | `%APPDATA%\Atrium`, or `Atrium data` beside the program in the portable version. On Android inside the app, where no other app can read it |

`.obsidian` is read once for your folders, bookmarks and link style, and never written.

Atrium was called Sanguine up to version 1.4.1. When it starts for the first time it copies the settings, talks and keys of Sanguine, and leaves the old folder as it is. The installer removes the old program.

## The names of the body

Atrium can also speak the language of the body, as its first versions did. *Settings*, *Appearance*, *Names of things*, **Body** switches it on. Only the words in the app change.

| Names of the body | Everyday names |
| --- | --- |
| Corpus | Vault, a folder of notes |
| Cell, vessel | Note, folder |
| Petri dish | Canvas |
| Vascular tree | Files |
| Circulation, Capillaries | The map of all links, and of those near one note |
| Venous return, Arterial flow | Backlinks, outgoing links |
| Markers, Bloodwork, Spine | Tags, properties, outline |
| Daily draw, Stem cells | Daily notes, templates |
| Vein finder, Assay, Reflexes | Quick finder, search, command palette |
| Lightbox, Stains | The PDF viewer and its highlights |
| Pulse points | Bookmarks |
| Blood bank, Spleen | File recovery, trash |
| Tourniquet | Focus mode |
| Vitals, Prosthetics, Cyborgs | Settings, plugins, AI |

## If something is wrong

- **Windows warns when you start it.** The program is not signed with a paid certificate. Choose *More info*, then *Run anyway*.
- **Android asks about unknown apps, or Play Protect warns.** The app doesn't come from the Play Store. Allow it once for the browser or file app you open it with.
- **Android says "App not installed".** An older Atrium from another source is on the device. Your notes are safe in their folder, but the settings go when you remove the old one.
- **It closed by itself.** The next start tells you where the report is: `crash report.txt`, beside your settings. Your text up to a second or two before is saved.
- **A file does not show up.** Only folders and files that do not start with a dot are listed.
- **The date was wrong on Android.** Versions 1.2 and 1.3 thought it was 1970. Daily notes made with them are called `1970-01-01`; rename them, or move their text. Times of talks and earlier versions are put right by themselves.
- **A model can't be loaded.** The talk says what the server answered. Often another program is using the model that is in memory, or the graphics card has no room.
- **Autopsy doesn't start.** Its settings say why. In the portable version `Autopsy.exe` has to lie beside `Atrium.exe`. Some virus scanners stop programs they don't know; allow it there.
- **Searches find nothing.** Press *Try the engines* in the settings of Autopsy. Engines sometimes refuse a connection for a while; those that answer are enough.
- **The microphone button says "Google's limit is reached".** The free plan allows only so much at a time. Wait a little, or look at the limits in Google AI Studio.
- **The microphone is not allowed.** On Windows: *Settings*, *Privacy*, *Microphone*, and allow desktop apps. On Android: *Settings*, *Apps*, *Atrium*, *Permissions*.
- **No arrow for an update, though there is one.** Press *Check now* in *About and updates* and look into the log. Versions before 1.4 can't update themselves: get 1.4 from the release page once.
- **It feels heavy on an old computer.** *Settings*, *Heartbeat and drops*: **Off**.
