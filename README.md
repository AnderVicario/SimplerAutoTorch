SimplerAutoTorch
================

SimplerAutoTorch is a lightweight, client-side, mixin-free Fabric mod for Minecraft 26.4+ that automatically places torches when the light level drops below a configurable threshold. It works in both singleplayer and multiplayer without requiring server-side installation.


Key Features
------------

- **Automatic Torch Placement**: Places torches automatically from your **Secondary Hand** (offhand) and optionally your **Main Hand**.
- **Placement Modes**: Choose between **Floor**, **Wall**, or **Floor & Wall** (tries the floor first, then falls back to adjacent walls).
- **Light Modes**: Switch between **Total** (respects daylight) and **Block Only** (ignores sky light, ideal for spawn-proofing outdoors during the day).
- **Configurable Light Threshold**: Adjust the trigger level from `< 1` to `< 15` (default: `< 7`).
- **Multiple Torch Types**: Supports regular **Torches**, **Soul Torches**, and **Copper Torches**.
- **Smart Safety Checks**: Avoids fluids, mid-air placement, and interactive blocks or containers (chests, furnaces, crafting tables, trapdoors, doors, beds, etc.).
- **Clean In-Game GUI**: Press `K` in-game to open settings (rebindable in Controls) or access it via **Mod Menu** (optional).
- **Client-Side & Mixin-Free**: Zero mixins, lightweight code, works on vanilla servers.


In-Game GUI & Controls
----------------------

- Press **`K`** in-game to open the configuration screen (rebindable under *Controls → SimplerAutoTorch*).
- Or access it via **Mod Menu**:
  - Go to the Mods menu
  - Find "SimplerAutoTorch"
  - Click the config icon to open the settings interface


Default Values
--------------

- Auto Torch: `true`
- Secondary Hand: `true`
- Main Hand: `false`
- Placement: `Floor`
- Light Mode: `Total`
- Light Level: `< 7`

Settings are saved to `config/simplerautotorch.json`.


Requirements
------------

- **Minecraft**: `26.4+`
- **Fabric Loader**: `>= 0.20.1`
- **Fabric API**
- **Java**: `25+`
- **Optional**: Mod Menu


## Available Languages

| Language | Code | Status | Contributor |
| :--- | :---: | :---: | :--- |
| 🇺🇸 English | `en_us` | 🟢 100% | @AnderVicario |
| 🇪🇸 Spanish | `es_es` | 🟢 100% | @AnderVicario |


Building from Source
--------------------

```bash
./gradlew build
```

The compiled jar will be placed in `build/libs/`.
