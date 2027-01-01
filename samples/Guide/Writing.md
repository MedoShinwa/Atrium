---
tags: [guide]
---
You write Markdown and it takes shape as you go. The marks of a line show only while the caret is in it. Switch between **Write**, **Source** and **Read** at the top right, or press **Ctrl + E**.

## Text

**Bold**, *italic*, ~~struck out~~, ==highlighted==, `code`, and a [web link](https://en.wikipedia.org/wiki/Circulatory_system). A footnote goes at the bottom.[^1]

[^1]: Like this one. Click the number to jump here.

## Lists

1. Numbered
2. In order
    - With a list inside
- [x] A finished task
- [ ] A task for tomorrow

## Callouts

> [!note] Note
> Start a quote with `[!note]`, `[!tip]`, `[!warning]`, `[!question]` or `[!example]`.

> [!warning]- Folded until you click
> A minus sign after the brackets keeps it closed.

## Tables

| Vessel | Diameter | Carries blood |
| :-- | --: | :-- |
| Aorta | 25 mm | away from the heart |
| Capillary | 8 µm | past every cell |
| Vena cava | 30 mm | back to the heart |

## Formulas

Inside a line: $CO = HR \times SV$. On its own:

$$
Q = \frac{\pi r^4 \, \Delta P}{8 \mu L}
$$

## Code

```python
def mean_arterial_pressure(systolic, diastolic):
    return diastolic + (systolic - diastolic) / 3
```

## Diagrams

Flowcharts in Mermaid are drawn as you write them.

```mermaid
flowchart LR
  A[Body] -->|veins| B[Right heart]
  B --> C[Lungs]
  C --> D[Left heart]
  D -->|arteries| A
```

## Properties

The lines between `---` at the top of a note are its properties. Edit them in the right panel under *Properties*.

## Pictures and files

Paste a picture, or drop a file on the page. It is copied into the *Attachments* folder and linked where you dropped it. GIFs move, also while you write.

## Earlier versions

Cells save themselves a moment after you stop typing. Earlier versions are kept in the *Blood bank*: open the three-dot menu and choose **Earlier versions**.
