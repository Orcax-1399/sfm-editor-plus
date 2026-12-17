# SFM Editor Plus

[简体中文](README.zh-CN.md) · [Download v0.2.0 beta](https://github.com/Orcax-1399/sfm-editor-plus/releases/tag/v0.2.0) · [Report a problem](https://github.com/Orcax-1399/sfm-editor-plus/issues)

Search items, fluids, chemicals and labels from the **Super Factory Manager V1** text editor. Press **Ctrl + I**, type `iron ingot`, then press **Enter** to insert `minecraft:iron_ingot` at the cursor. Select an existing ID first to replace it. Your clipboard stays untouched.

![Searching for an iron ingot in the SFM V1 editor](docs/en/search.png)

## Install

1. Use **Minecraft Java 1.21.1**, **NeoForge 21.1.x** and [Super Factory Manager](https://modrinth.com/mod/super-factory-manager) **4.34.0**. This build targets that exact SFM version.
2. Put one copy of `sfm-editor-plus-1.21.1-0.2.0.jar` in the client's `mods` directory. Move older copies out before starting the game. The server needs no extra add-on.
3. Open the manager's text editor. Use the **#** button to select **V1**. The add-on does not extend V2, Factory Studio or the node editor.

Mekanism adds chemical search. Just Enough Characters supplies PinIn for pinyin and initials. Both are optional. SFM GUI is no longer required. English and Simplified Chinese follow the Minecraft language setting.

## Keyboard shortcuts

Change these four actions in **Options → Controls → Key Binds → SFM Editor Plus**. They work only while the V1 code box has focus. Mouse buttons are supported. Minecraft may mark a shortcut red when another mod registers the same combination globally. Rebind it if that affects your setup.

| Default | Action |
| --- | --- |
| Ctrl + I | Search by name, ID or namespace. Try `@mekanism oxygen`. |
| Ctrl + L | Find labels on the disk and in the current program. |
| Ctrl + Space | Request keyword and label suggestions. |
| Tab | Accept a suggestion. Without a suggestion, Tab still indents. |

In the search popup, **Tab** and **Shift + Tab** cycle resource types. Use arrow keys or the wheel to select a row. Press **Enter** to insert or **Esc** to cancel. These popup controls are fixed.

![Disk labels with block counts and unbound source labels](docs/en/labels.png)

An unbound label is a name found in the source that has no assigned blocks. The parser may miss names in unfinished statements. Selecting a label quotes it when needed. Binding blocks and saving programs remain under your control.

If SFM's own suggestions are off, prefix suggestions are enabled by default. Set `autoComplete = false` in `config/sfmplus-client.toml` to disable this fallback. The old 0.1.0 shortcut settings are retired. Set any custom shortcuts again in [Key Binds](docs/en/controls.png). SFM's own accept key remains separate.

## Development

See [Build and test](docs/development.md). The code is [MIT licensed](LICENSE). This is an independent add-on. The implementation, tests, translations and documentation were generated with Codex from the project owner's design requests. Screenshots are captures of the running client.
