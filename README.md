# Powerboats (Fabric, NeoForge and Forge, Minecraft 26.4)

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
4. When it shows a green check, open the run and scroll to **Artifacts** → download **powerboats-jars**.
   Unzip it: inside are three jars, one per mod loader. Upload each to CurseForge as its own
   file and tag it with its loader:
   - `powerboats-fabric-1.0.2+26.4.jar`: Fabric
   - `powerboats-neoforge-1.0.2+26.4.jar`: NeoForge
   - `powerboats-forge-1.0.2+26.4.jar`: Forge

If the Actions tab is empty, the `.github` folder didn't upload. Use **Add file → Create new file**, name it
`.github/workflows/build.yml`, paste the contents of that file from this folder, and commit.

If the build fails (red X), open the run, click the failed **build** step, and copy the error lines.

## Requirements

Minecraft 26.4 and Java 25, plus one of:

- **Fabric:** Fabric Loader 0.20.1 or newer and [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api)
- **NeoForge:** NeoForge 26.4.0.0-beta or newer
- **Forge:** Forge 67.0.5 or newer

Install the jar for your loader on both the client and the server.

## License

MIT. See `LICENSE`.

## Project layout

The mod is written once and packaged for three mod loaders. Almost all the code is shared; each loader
folder only holds the few lines that hook it into that loader.

- `common/`: the mod itself, used by every loader
  - `src/main/java/com/zacmods/powerboats/`: boats, engine/fuel logic and what gets registered
    - `PowerBoats.java`: the speed, handling and tank numbers for each boat are in the `*_SPEC` lines at the top
    - `PowerBoatEngine.java`: thrust, drift, turning, fuel, sound, wake and fuel gauge
    - `client/`: rendering and the cruise control key (`BoatModels.java` is generated)
  - `src/main/resources/`: textures, sounds, recipes, language file
- `fabric/`, `neoforge/`, `forge/`: each loader's entry point and mod info file
  (`fabric.mod.json`, `neoforge.mods.toml`, `mods.toml`)
- `gradle.properties`: the mod version and the Minecraft/loader versions, all in one place
- `tools/`: Python scripts that generate the boat models and textures
  (`python3 tools/gen.py && python3 tools/icons.py`; they need Pillow and numpy).
  Edit `tools/boats.py` to reshape or recolor a boat.

## Building locally (optional)

Install a Java 25 JDK, then run `./gradlew build` (or `gradlew.bat build` on Windows). The jars end up in
`fabric/build/libs/`, `neoforge/build/libs/` and `forge/build/libs/`. To try the mod in a game, run
`./gradlew :fabric:runClient` (or `:neoforge:runClient`, `:forge:runClient`).

## Minecraft versions

Each jar works with one Minecraft version (and that version's hotfixes, like 26.4.1). The jar name ends in the version it's for.

| Minecraft | Fabric | NeoForge | Forge |
|---|---|---|---|
| 26.4 | `main` (or `multiloader`) | `multiloader` | `multiloader` |
| 26.3 | `26.3` | `neoforge-26.3` | none |
| 26.2 | `26.2` | `neoforge-26.2` | none |
| 26.1 | `26.1` | `neoforge-26.1` | none |

To build another version, run the build on its branch (Actions tab → pick the branch), or check it out and run `./gradlew build`.

When the next Minecraft version comes out, first copy `main` to a branch named after the current version (for example `26.4`), then update `main` to the new version. Players on older versions can keep using the older files on CurseForge.
