---
tags: [guide]
---
- **Ctrl + P** finds a cell by name. It forgives typing errors and skipped letters.
- **Ctrl + Shift + A** opens the *Assay*, which searches the text of every cell.
- **Ctrl + F** finds inside the open cell, in Write, Source and Read, and in a PDF or slides. **Enter** or **F3** goes to the next match, with **Shift** to the one before. The arrow beside the field opens *Replace*.

## Asking precisely

| Write | To find |
| --- | --- |
| `heart valve` | cells with both words |
| `"cardiac output"` | exactly that phrase |
| `heart -valve` | the first word but not the second |
| `aorta OR vein` | either |
| `tag:#physiology` | cells with a tag, or a tag below it |
| `path:Guide` | cells in a vessel |
| `todo:` | tasks that are not finished |
| `[status:draft]` | a property with a value |
| `/\d+ mm/` | a regular expression |

Tags are under *Markers* on the left. Places you return to often can be *Pulse points*, which are bookmarks for cells and for pages of a PDF.
