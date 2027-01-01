# How the numbers were measured

On 25 December 2026, on one Linux machine (Ubuntu 24.04, two processor cores, no graphics card), three times over.

**The notes.** The same folder for both: 500 Markdown notes in eight folders, each with a few links to others, and one note with links to 40 of them.

**Obsidian + llama.cpp.** Obsidian 1.16.2 for Linux from its release page, started on that folder, one note opened. Next to it Chrome 159 with an empty profile, showing the web page that `llama-server` serves, one question asked there.

**Atrium.** The Windows program of version 1.0 under Wine on the same machine, the same note opened, the same kind of question asked in its own chat, to the same `llama-server`.

**Not counted.** `llama-server` and the model, which are the same in both cases, and the parts of Wine that run beside every program.

**What was counted.** For every process that belongs to a program: private memory (`Private_Clean` + `Private_Dirty` in `/proc/PID/smaps_rollup`), processor time since the start (`/proc/PID/stat`), and processor time during 25 seconds in which nobody touched anything.

| | Run 1 | Run 2 | Run 3 |
| --- | --- | --- | --- |
| **Memory:** Obsidian | 220 MB | 220 MB | 219 MB |
| Chrome with the chat page | 274 MB | 273 MB | 274 MB |
| Atrium | 30 MB | 30 MB | 30 MB |
| **Processor time so far:** Obsidian | 3.6 s | 3.7 s | 3.4 s |
| Chrome | 5.5 s | 5.3 s | 5.2 s |
| Atrium | 1.2 s | 1.1 s | 1.1 s |
| **At rest, of one core:** Obsidian | 1.9% | 1.8% | 1.8% |
| Chrome | 1.6% | 1.6% | 1.9% |
| Atrium, its heartbeat moving | 1.4% | 1.3% | 1.4% |

The README gives the middle run for Obsidian and Chrome, and the highest one for Atrium.

**Version 1.2** was measured on 1 January 2027 on the same machine, three times in turn with version 1.1, with the same notes and a stand-in for the server that always gives the same answer. Both used 30 MB, 0.8 s of the processor so far, and 1.0 to 1.1% of a core at rest.

**Processes:** Obsidian 6, Chrome 12, Atrium 1. **Installers** for Windows: Obsidian 1.16.2 has 250,394,528 bytes; Atrium's about 4 million.

What this does not say: how the programs compare on Windows itself, with a graphics card, with plugins, or with a browser that is open anyway. Someone who keeps Chrome running all day pays for the chat page only what one more tab costs.
