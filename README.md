<div align="center">

# ​⛏️ WebsusCraft

**Blokli o'yin — PC uchun. O'zbek tilida.**

🌐 **Til / Язык / Language:** [🇺🇿 O'zbek](README.md) · [🇷🇺 Русский](README.ru.md) · [🇬🇧 English](README.en.md)

![Versiya](https://img.shields.io/badge/versiya-2.2.1-brightgreen?style=for-the-badge)
![Java](https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=openjdk)
![Litsenziya](https://img.shields.io/badge/litsenziya-MIT-blue?style=for-the-badge)
![Platforma](https://img.shields.io/badge/platforma-Windows-0078D6?style=for-the-badge&logo=windows)

</div>

---

## ✨ Nima bor

| | Xususiyat | Tavsif |
|---|---|---|
| 🌍 | **Cheksiz dunyo** | Dunyo siz yurgan sari yaratiladi, chegarasi yo'q |
| 🎮 | **3 rejim** | Survival, Creative, Hardcore |
| 🧱 | **83 blok va 15 narsa** | Toifa bo'yicha inventar: tabiat, daraxt, ruda, qurilish, jun, narsalar |
| 🎨 | **Grafika** | Yorug'lik, soya, ambient occlusion, gradient osmon, shaffof suv |
| ⚙️ | **Sifat darajalari** | Past / O'rta / Yuqori — eski kompyuterda ham ishlaydi |
| 🧩 | **Mod va shader** | `mods/` va `shaders/` papkasiga o'z faylingizni tashlang |
| 🌐 | **4 til** | O'zbek (lotin), o'zbek (kirill), rus, ingliz |
| 💬 | **Komandalar** | `/gamemode`, `/give`, `/tp`, `/time`, `/seed`, `/heal` va boshqalar |
| 🖥️ | **Multiplayer** | LAN va IP orqali birga o'ynash |
| 💾 | **Saqlash va pauza** | Har 30 sekundda avtosaqlash, `Esc` pauza menyusi, "Davom etish" |

---

## 🚀 O'rnatish

### 1. Yuklab olish

3.4.1 versiyasini bu yerdan oling: **[Releases v3.4.1](../../releases/tag/v3.4.1)**

- **`WebsusCraft-Setup-3.4.1.exe`** — oddiy o'rnatuvchi (tavsiya etiladi)
- **`WebsusCraft-3.4.1-portable.zip`** — o'rnatmasdan ishlatish uchun
- **`WebsusCraft-3.4.1.jar`** — o'z Java 17 nuszangiz bilan o'ynash uchun
- **`WebsusCraft-3.4.1.apk`** — Android telefon yoki planshet uchun

### 2. Ishga tushirish

Setup faylini ishga tushiring va **O'rnatish** tugmasini bosing. O'yin shu joyga tushadi:
`%LOCALAPPDATA%\Programs\WebsusCraft`. Ish tugagach o'yin o'zi ochiladi, ish stolida va
Start menyusida `WebsusCraft` yorlig'i paydo bo'ladi.

Yoki zip ni ochib, `WebsusCraft.exe` ni ishga tushiring.

> **Talab:** Windows 10/11. Java 17 setup va zip ichida keladi, alohida Java o'rnatish kerak emas.

---

## 🧩 Mod qo'shish

O'yin papkasida `mods/` papkasi bor. Har mod — o'z papkasi, ichida `mod.json`:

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

O'yinni qayta ishga tushiring — mod menyuda **Modlar** bo'limida ko'rinadi.

---

## 🎨 Shader qo'shish

`shaders/` papkasiga yangi papka yarating, ichida `shader.json`:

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

Shader menyudan tanlanadi yoki o'chiriladi.

---

## 💻 Komandalar

| Komanda | Vazifasi |
|---|---|
| `/gamemode <0\|1\|2>` | Rejimni almashtirish |
| `/give <blok> <soni>` | Blok olish |
| `/tp <x> <y> <z>` | Boshqa joyga o'tish |
| `/time <kun\|tun>` | Vaqtni o'zgartirish |
| `/seed` | Dunyo urug'ini ko'rish |
| `/heal` | Jonni to'ldirish |
| `/spawn` | Boshlanish nuqtasiga qaytish |
| `/fly` | Uchish rejimi |
| `/yordam` | Barcha komandalar |

---

## 🛠️ Manbadan yig'ish

```bash
git clone https://github.com/Sanjarbek191/websuscraft.git
cd websuscraft
javac -encoding UTF-8 -d java/build/classes java/src/websuscraft/*.java
java -cp java/build/classes websuscraft.Main
```

Jar yasash:

```bash
cd java/build/classes
jar cfe ../../release/WebsusCraft.jar websuscraft.Main websuscraft sounds
```

---

## 📊 Tezlik

O'lchangan FPS (Render distance = 8):

| Sifat | FPS |
|---|---|
| Past | ~60 |
| O'rta | ~60 |
| Yuqori | ~39 |

---

## 🗺️ Reja

- [x] Cheksiz dunyo, 3 rejim, crafting
- [x] Ambient occlusion va sifat darajalari
- [x] 4 tilli menyu
- [x] Tezlik optimizatsiyasi
- [ ] Mod va shader tizimi (2.3.0)
- [x] Android versiyasi (APK) — qurilib, emulorda sinov o'tkazildi
- [ ] PC ↔ Android crossplay

---
## 🆕 WebsusCraft 2.0 — holat

Bu loyihada **1-bosqich** (tahlil va reja) tugadi. Qolgan 9 bosqichda quyidagilar amalga oshiriladi:

- Dunyo generatsiyasi va bog'lanish optimizatsiyasi-Chunk meshing (greedy meshing) va FPS yaxshilash
- Biome expansion va hava holdurlari (yaob, thunder)
- Kun/tun tsikli va oy bilan o'zgarishlar
- Survival: o'simlik, sog'lig'ini, tajriba
- Inventar + crafting grid (9-slot hotbar + 2x2 grid)
- Toolar va armoralar with durability
- Moblar va AI pathfinding
- Save/load dunyo + LAN multiplayer

Har bosqich oxirida APK qayta qurib, GitHub Release'ga chiqariladi.

---

## 📄 Litsenziya

MIT — o'zgartiring, tarqating, o'rganing.

<div align="center">

**Websus Studio tomonidan yaratilgan** ❤️

</div>
