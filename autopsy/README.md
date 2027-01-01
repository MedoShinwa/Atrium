# Autopsy, as it comes with Atrium

Autopsy is a search engine that asks many others at once, merges what they find, and can read the pages. It is a project of its own, written in Blood. This is its version 1.2.0, cut down to what an AI needs: the tools `web_search` and `read_page` over MCP.

It is a program beside Atrium, not a part of it. Atrium starts it when a talk is open and *Settings*, *Plugins*, *Autopsy* is on, speaks to it over this device's own network, and ends it ten minutes after the last talk.

## What is different from Autopsy 1.2.0

- `src/beside.blood` is new: the way in for an app that starts it. It answers only `127.0.0.1`, and only to those who know a word that the app made up for it; web pages are turned away. It writes the port it got to a file, tries the engines on request, and ends when the app does.
- The window, the start from the desktop, and the parts for the iPhone are left out (`main`, `windows`, `phone`, `shield`).
- `src/config.blood`, `src/heart.blood`, `src/mcp.blood`: three more settings, `safe_search`, `language` and `results`, for searches where the AI doesn't say.
- `src/net_live.blood`: moved to Blood 0.0.29, and where a system doesn't hand out its list of certificates, Mozilla's list inside the program is used.

## Build and try it

```sh
blood build autopsy.beside.main --release -o autopsy
mkdir folder && printf 'port = 8867\n' > folder/autopsy.conf
AUTOPSY_TOKEN=a-word-of-sixteen-or-more ./autopsy folder &
curl -H "Authorization: Bearer a-word-of-sixteen-or-more" -d '{"jsonrpc":"2.0","id":1,"method":"tools/list"}' http://127.0.0.1:8867/mcp
```

`blood test autopsy` runs its tests. The names and groups of the engines stand in `src/donors.blood` and once more in `body/app/web.blood`, where the settings show them; `tools/engines.py` says if the two differ.

## Licence

GNU Affero General Public License, version 3 or later, see `LICENSE`. What it uses of others is in `NOTICES.txt`.
