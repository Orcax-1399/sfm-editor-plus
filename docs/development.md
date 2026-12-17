# Build and test

The offline build uses Python 3.11+, JDK 21 and the named game libraries installed by PrismLauncher on Linux. Launch a Minecraft 1.21.1 instance with NeoForge 21.1.267 and LWJGL 3.3.3 once to populate the cache. The build reads Prism component metadata and cached JARs. It never needs an account token.

Set `PRISM_ROOT` if Prism is elsewhere than `~/.local/share/PrismLauncher`. Set `JAVA_HOME` to a JDK 21 if you do not use Prism's java-runtime-delta. Set `SFM_MODS` to a directory containing the following build dependencies in their original filenames.

- Super Factory Manager 4.34.0 for MC 1.21.1
- Mekanism 10.7.19.85 for MC 1.21.1
- Just Enough Characters 4.5.30 with embedded PinIn 1.6.0

Mekanism and PinIn are needed at compile time for optional integrations. The release JAR contains only the add-on, resources and license.

```bash
export SFM_MODS="/path/to/instance/minecraft/mods"
python tools/prism.py
python tools/smoke.py --minimal --english
python tools/smoke.py --minimal
```

The build checks SFML label parsing, quoting, resource filtering, pinyin, and translation key and placeholder parity. The output is in `build/libs/`. The smoke tests additionally need Xvfb, Mesa and the downloaded Minecraft assets. Minimal launches load SFM, this add-on and a test harness. The harness uses a synthetic program disk, dispatches input events through NeoForge, takes screenshots, verifies key rebinding and shuts down. It does not load player worlds.

For integration checks, `python tools/smoke.py` also loads JEI, SFM GUI 1.0.5, SFM Factory Studio, Mekanism and Just Enough Characters. Use `python tools/smoke.py --pack` only with a trusted modpack. It uses rsync to stage local mods, configuration and startup scripts in an isolated directory, then executes them. Test artifacts are in `build/smoke-*/`. Keep those folders private. Never install the test harness in a normal game.
