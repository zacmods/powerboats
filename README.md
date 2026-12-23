# Powerboats (Forge, Minecraft 26.1)

Fuel-powered boats for Minecraft: a runabout speedboat, a racing hydroplane, a water scooter and a cargo motorboat.
By **ZacMods**. Published on CurseForge.

![The four powerboats](docs/lineup.png)

## Getting the .jar (GitHub builds it for you)

1. Create a new repository on GitHub (e.g. `powerboats`).
2. On the empty repo's page, click **uploading an existing file** and drag in **everything inside this folder**,
   including the hidden **`.github`** folder (that's the build script).
   - Mac: in Finder press **Cmd + Shift + .** to show hidden folders.
   - Windows: it's visible by default.
   Click **Commit changes**.
3. Open the **Actions** tab. A run called **build** starts automatically and takes about 5–10 minutes.
4. When it shows a green check, open the run and scroll to **Artifacts** → download **powerboats-forge-jar**.
   Unzip it: inside is `powerboats-forge-1.0.2+26.1.jar`. Upload it to CurseForge tagged as Forge.

If the Actions tab is empty, the `.github` folder didn't upload. Use **Add file → Create new file**, name it
`.github/workflows/build.yml`, paste the contents of that file from this folder, and commit.

If the build fails (red X), open the run, click the failed **build** step, and copy the error lines.

## Requirements

Minecraft 26.1.2 and Java 25, with Forge 64.1.8 or newer. (Forge builds for 26.1 and 26.1.1 are separate and won't load this jar.)

Install the jar on both the client and the server.

## License

MIT. See `LICENSE`.

## Project layout

This branch has the same layout as the `multiloader` branch, with only the Forge part. Almost all the
code is in `common/`; `forge/` only holds the few lines that hook it into Forge.

- `common/`: the mod itself
  - `src/main/java/com/zacmods/powerboats/`: boats, engine/fuel logic and what gets registered
    - `PowerBoats.java`: the speed, handling and tank numbers for each boat are in the `*_SPEC` lines at the top
    - `PowerBoatEngine.java`: thrust, drift, turning, fuel, sound, wake and fuel gauge
    - `client/`: rendering and the cruise control key (`BoatModels.java` is generated)
  - `src/main/resources/`: textures, sounds, recipes, language file
- `forge/`: the Forge entry point and mod info file (`mods.toml`)
- `gradle.properties`: the mod version and the Minecraft/Forge versions, all in one place
- `tools/`: Python scripts that generate the boat models and textures
  (`python3 tools/gen.py && python3 tools/icons.py`; they need Pillow and numpy).
  Edit `tools/boats.py` to reshape or recolor a boat.

## Building locally (optional)

Install a Java 25 JDK, then run `./gradlew build` (or `gradlew.bat build` on Windows). The jar ends up in
`forge/build/libs/`. To try the mod in a game, run `./gradlew :forge:runClient`.

## Minecraft versions

Each jar works with one Minecraft version (and that version's hotfixes). The jar name ends in the version it's for.

| Minecraft | Fabric | NeoForge | Forge |
|---|---|---|---|
| 26.4 | `main` (or `multiloader`) | `multiloader` | `multiloader` |
| 26.3 | `26.3` | `neoforge-26.3` | `forge-26.3` |
| 26.2 | `26.2` | `neoforge-26.2` | `forge-26.2` |
| 26.1 | `26.1` | `neoforge-26.1` | `forge-26.1` |

To build another version, run the build on its branch (Actions tab → pick the branch), or check it out and run `./gradlew build`.
