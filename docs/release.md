Atrium can look things up on the web, and it no longer closes on Android when you go to the chat while writing.

### Repaired

- **Android: Atrium closed when you opened the chat while the cursor was blinking in a note.** The keyboard still held the text of the note when the empty line of the chat took its place, and Atrium compared the two past the end of the shorter one. Android ends an app for that. Atrium now compares only what is there. If something ever goes wrong in this part again, your text is saved first, and the next start tells you where the report is.
- **Windows: the cards of the first start went away** when you maximized or minimized the window, or touched its top bar. Now only **Skip** and the last card end them.

### New

- **Autopsy, a search engine for the AI.** *Settings*, *Plugins*, **Autopsy**: switch it on, and the model can search the web and read pages, with any AI you use, on Windows and Android. It runs on your own device as an MCP server that only Atrium can use, asks several of 50 engines at once, and ends when you don't need it. You choose the engines, how many results, safe search, language, keys, proxies, or an Autopsy on another computer. It is off until you switch it on, because what the model searches for goes to the engines.
- **Plugins are folded away.** Each is one line with a switch. The arrow beside it opens its settings and closes them again.
- **The window starts maximized** on Windows.
- **Long cards scroll first.** On a phone the card about AI goes on below the edge. Its button now says *More* and takes you to the end; pressed again, it goes on.
- **Folders look like folders.** The tree and its button have new icons. Notes keep theirs.
- **Links: the newest files come first.** Type `[[` and what you changed or added last is at the top, PDFs and pictures too. The whole list can be scrolled, and every kind of file has its icon.

### Not tried yet

The Android app was tested piece by piece on a computer, the search engine in it too, but not on a phone. If Autopsy doesn't start there, its settings say why; please tell.

### Files

- **Atrium-Setup.exe** installs Atrium for you alone, without administrator rights. It goes over older versions; notes and settings stay as they are. Windows 10 or 11, 64-bit.
- **Atrium-Portable.zip** runs from any folder or stick. Unpack it and start `Atrium.exe`. To update, replace `Atrium.exe`, put `Autopsy.exe` beside it, and keep the folder `Atrium data`.
- **Atrium-Android.apk** is for Android 9 or later on 64-bit ARM. Open it on the device and allow your browser or file app to install it. It goes over version 1.2.

Windows warns when you start it, because the program is not signed with a paid certificate: *More info*, then *Run anyway*. Android warns because it doesn't come from the Play Store.
