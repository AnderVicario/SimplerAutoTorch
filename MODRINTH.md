# SimplerAutoTorch

**SimplerAutoTorch** is a lightweight, client-side, mixin-free Fabric mod for Minecraft 26.2 that automatically places torches when the light level drops below a configurable threshold. It works in both singleplayer and multiplayer servers with no server-side installation required.

## Features

- **Hand Selection**: Automatically uses torches from your **Secondary Hand** (enabled by default) and optionally your **Main Hand**.
- **Placement Modes**:
  - **Floor** *(default)*: Places torches on the ground beneath your feet.
  - **Wall**: Places torches on adjacent horizontal walls (eye height first, then feet height).
  - **Floor & Wall**: Tries the floor first, falling back to an adjacent wall when the floor is not suitable.
- **Light Modes**:
  - **Total** *(default)*: Uses combined sky and block light, so torches are not placed outdoors during the day.
  - **Block Only**: Ignores daylight, making it easy to spawn-proof outdoor bases during the day.
- **Configurable Light Threshold**: Slide between `< 1` and `< 15` (default: `< 7`).
- **Torch Support**: Works with **Torch**, **Soul Torch**, and **Copper Torch**.
- **Safety Checks**: Skips fluids, invalid/mid-air spots, and interactive blocks or containers (chests, furnaces, crafting tables, trapdoors, doors, beds, etc.).
- **Zero Mixins**: Clean, minimal, client-only implementation.

## How to Configure

- Press **`K`** in-game to open the settings menu (rebindable under *Controls → SimplerAutoTorch*).
- If **Mod Menu** is installed, you can also open the settings screen from *Mods → SimplerAutoTorch → Config*.

Configuration is automatically saved to `config/simplerautotorch.json`.

### Default Settings

| Option | Default |
| :--- | :--- |
| Auto Torch | `ON` |
| Secondary Hand | `ON` |
| Main Hand | `OFF` |
| Placement | `Floor` |
| Light Mode | `Total` |
| Light Level | `< 7` |

## Requirements

- **Minecraft**: `26.2.x`
- **Fabric Loader**: `>= 0.19.3`
- **Fabric API**
- **Java**: `25+`
- **Optional**: [Mod Menu](https://modrinth.com/mod/modmenu)

## Languages

| Language | Code | Status | Contributor |
| :--- | :---: | :---: | :--- |
| 🇺🇸 English | `en_us` | 🟢 100% | @AnderVicario |
| 🇪🇸 Spanish | `es_es` | 🟢 100% | @AnderVicario |
