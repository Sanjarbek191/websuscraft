<div align="center">

# ​⛏️ WebsusCraft

**A block game for PC. Built in Uzbek first.**

🌐 **Til / Язык / Language:** [🇺🇿 O'zbek](README.md) · [🇷🇺 Русский](README.ru.md) · [🇬🇧 English](README.en.md)

![Version](https://img.shields.io/badge/version-2.2.1-brightgreen?style=for-the-badge)
![Java](https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=openjdk)
![License](https://img.shields.io/badge/license-MIT-blue?style=for-the-badge)
![Platform](https://img.shields.io/badge/platform-Windows-0078D6?style=for-the-badge&logo=windows)

</div>

---

## ✨ Features

| | Feature | Details |
|---|---|---|
| 🌍 | **Endless world** | Generated as you walk, no borders |
| 🎮 | **3 modes** | Survival, Creative, Hardcore |
| 🧱 | **83 blocks and 15 items** | Inventory groups: nature, wood, ores, building, wool, items |
| 🎨 | **Graphics** | Sun light, shadows, ambient occlusion, sky gradient, clear water |
| ⚙️ | **Quality levels** | Low / Medium / High — runs on older PCs |
| 🧩 | **Mods and shaders** | Drop your files into `mods/` and `shaders/` |
| 🌐 | **4 languages** | Uzbek (Latin), Uzbek (Cyrillic), Russian, English |
| 💬 | **Commands** | `/gamemode`, `/give`, `/tp`, `/time`, `/seed`, `/heal` and more |
| 🖥️ | **Multiplayer** | Play over LAN or by IP |
| 💾 | **Saves and pause** | Autosave every 30 seconds, `Esc` pause menu, "Continue" |

---

## 🚀 Install

### 1. Download

Download 3.4.1: **[Releases v3.4.1](../../releases/tag/v3.4.1)**

- **`WebsusCraft-Setup-3.4.1.exe`** — installer (recommended)
- **`WebsusCraft-3.4.1-portable.zip`** — no install needed
- **`WebsusCraft-3.4.1.jar`** — for your own Java 17 runtime
- **`WebsusCraft-3.4.1.apk`** — for an Android phone or tablet

### 2. Run

Start the Setup file and press **O'rnatish** (Install). The game goes to
`%LOCALAPPDATA%\Programs\WebsusCraft`. It opens when the install finishes, and a
`WebsusCraft` shortcut appears on the desktop and in the Start menu.
Or unpack the zip and run `WebsusCraft.exe`.

> **Requires:** Windows 10/11. Java 17 is included in the setup and the zip; do not install Java separately.

---

## 🧩 Add a mod

The game folder has a `mods/` folder. Each mod is its own folder with a `mod.json`:

```json
{
  "id": "building_mod",
  "name": "Building Mod",
  "version": "1.0",
  "blocks": [
    { "id": "marble", "name": "Marble", "color": "#E8E4DC", "hardness": 2 }
  ],
  "items": [
    { "id": "marble_brick", "name": "Marble Brick", "color": "#DDD8CF" }
  ],
  "recipes": [
    { "out": "marble_brick", "count": 4, "in": ["marble"] }
  ]
}
```

Restart the game — the mod shows up under **Mods**.

---

## 🎨 Add a shader

Make a folder inside `shaders/` with a `shader.json`:

```json
{
  "name": "Cinematic",
  "tint": [1.05, 1.0, 0.92],
  "saturation": 1.15,
  "brightness": 1.02,
  "fog": [0.75, 0.82, 0.92],
  "fogStart": 0.35,
  "waterWave": 0.3,
  "vignette": 0.25,
  "shadows": true
}
```

Pick the shader in the menu.

---

## 💻 Commands

| Command | What it does |
|---|---|
| `/gamemode <0\|1\|2>` | Change game mode |
| `/give <block> <count>` | Get blocks |
| `/tp <x> <y> <z>` | Teleport |
| `/time <day\|night>` | Change time |
| `/seed` | Show world seed |
| `/heal` | Restore health |
| `/spawn` | Return to spawn |
| `/fly` | Toggle flight |
| `/yordam` | List all commands |

---

## 🛠️ Build from source

```bash
git clone https://github.com/Sanjarbek191/websuscraft.git
cd websuscraft
javac -encoding UTF-8 -d java/build/classes java/src/websuscraft/*.java
java -cp java/build/classes websuscraft.Main
```

Build the jar:

```bash
cd java/build/classes
jar cfe ../../release/WebsusCraft.jar websuscraft.Main websuscraft sounds
```

---

## 📊 Performance

Measured FPS (render distance 8):

| Quality | FPS |
|---|---|
| Low | ~60 |
| Medium | ~60 |
| High | ~39 |

---

## 🗺️ Roadmap

- [x] Endless world, 3 modes, crafting
- [x] Ambient occlusion and quality levels
- [x] Four-language menu
- [x] Speed optimisation
- [ ] Mod and shader system (2.3.0)
- [ ] Android version (APK)
- [ ] PC ↔ Android crossplay

---

## 📄 License

MIT — change it, share it, learn from it.

<div align="center">

**Made by Websus Studio** ❤️

</div>
