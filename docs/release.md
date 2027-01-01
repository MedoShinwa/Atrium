Repairs for version 1.3.

### Please check your notes

**If you pasted an API key in the settings and it "didn't work", it may be in a note.** With *Paste* from the menu (a right-click, or a finger held on the field) the key went into the note that was open behind the settings, and was saved there as plain text. Search your vault for `AIza`, `AQ.` or `sk-ant`, and delete what you find. If that vault is shared or synced, delete the key at Google or Anthropic too, and make a new one.

### Repaired

- **Pasting into fields.** What you choose in the menu of a field now goes into that field, everywhere in the settings. While a window of Atrium is open, nothing can slip into the note behind it any more.
- **Android: the date.** Atrium counted from the last start of the phone instead of from 1970, so the calendar, daily notes, the times of talks and the date the AI was told were wrong, in 1.2 and 1.3. The times of talks and earlier versions are put right by themselves. A daily note named `1970-01-01` has to be renamed by hand.
- **The logo in the panel of the vault was there twice** when the panel was scrolled: one stood still on the page, the beating one stayed where it was. It is one again, and scrolls along. The same goes for the small hearts in the chat.

### New

- **A Paste button beside every field for a key,** on Windows and Android: for Gemini, Claude, your own server, Brave, Marginalia, and other MCP servers. A pasted key is kept at once, and spaces or line breaks that were copied with it are left out. Ctrl + V does the same.

### What came with 1.3

Autopsy, a search engine with which the AI looks things up on the web (*Settings*, *Plugins*), plugins that fold, a window that starts maximized, cards that end only with *Skip*, folders that look like folders, and the newest files first after `[[`. [All about 1.3](../../releases/tag/v1.3)

### Files

- **Atrium-Setup.exe** installs Atrium for you alone, without administrator rights. It goes over older versions; notes and settings stay as they are. Windows 10 or 11, 64-bit.
- **Atrium-Portable.zip** runs from any folder or stick. Unpack it and start `Atrium.exe`. To update, replace `Atrium.exe` and `Autopsy.exe`, and keep the folder `Atrium data`.
- **Atrium-Android.apk** is for Android 9 or later on 64-bit ARM. Open it on the device and allow your browser or file app to install it. It goes over the version you have.

Windows warns when you start it, because the program is not signed with a paid certificate: *More info*, then *Run anyway*. Android warns because it doesn't come from the Play Store.
