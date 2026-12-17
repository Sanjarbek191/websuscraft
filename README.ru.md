<div align="center">

# ​⛏️ WebsusCraft

**Блочная игра — для ПК. С узбекским языком внутри.**

🌐 **Til / Язык / Language:** [🇺🇿 O'zbek](README.md) · [🇷🇺 Русский](README.ru.md) · [🇬🇧 English](README.en.md)

![Версия](https://img.shields.io/badge/версия-2.2.1-brightgreen?style=for-the-badge)
![Java](https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=openjdk)
![Лицензия](https://img.shields.io/badge/лицензия-MIT-blue?style=for-the-badge)
![Платформа](https://img.shields.io/badge/платформа-Windows-0078D6?style=for-the-badge&logo=windows)

</div>

---

## ✨ Возможности

| | Возможность | Описание |
|---|---|---|
| 🌍 | **Бесконечный мир** | Мир создаётся по мере движения, без границ |
| 🎮 | **3 режима** | Survival, Creative, Hardcore |
| 🧱 | **83 блока и 15 предметов** | Инвентарь по группам: природа, дерево, руда, стройка, шерсть, предметы |
| 🎨 | **Графика** | Свет, тени, ambient occlusion, градиентное небо, прозрачная вода |
| ⚙️ | **Уровни качества** | Низкое / Среднее / Высокое — работает и на старых ПК |
| 🧩 | **Моды и шейдеры** | Кладите свои файлы в папки `mods/` и `shaders/` |
| 🌐 | **4 языка** | Узбекский (латиница), узбекский (кириллица), русский, английский |
| 💬 | **Команды** | `/gamemode`, `/give`, `/tp`, `/time`, `/seed`, `/heal` и другие |
| 🖥️ | **Мультиплеер** | Игра по локальной сети и по IP |
| 💾 | **Сохранение и пауза** | Автосохранение каждые 30 секунд, меню паузы по `Esc`, «Продолжить» |

---

## 🚀 Установка

### 1. Скачать

Скачать 3.4.1: **[Releases v3.4.1](../../releases/tag/v3.4.1)**

- **`WebsusCraft-Setup-3.4.1.exe`** — установщик (рекомендуется)
- **`WebsusCraft-3.4.1-portable.zip`** — без установки
- **`WebsusCraft-3.4.1.jar`** — для своей Java 17
- **`WebsusCraft-3.4.1.apk`** — для телефона или планшета на Android

### 2. Запустить

Запустите Setup и нажмите **O'rnatish** (установить). Игра ставится в
`%LOCALAPPDATA%\Programs\WebsusCraft`, запускается сама и создаёт ярлык на рабочем столе и в меню «Пуск».
Или распакуйте zip и запустите `WebsusCraft.exe`.

> **Требования:** Windows 10/11. Java 17 уже есть в setup и zip, отдельно ставить не нужно.

---

## 🧩 Добавить мод

В папке игры есть `mods/`. Каждый мод — своя папка с файлом `mod.json`:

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

Перезапустите игру — мод появится в разделе **Моды**.

---

## 🎨 Добавить шейдер

Создайте папку в `shaders/` с файлом `shader.json`:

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

Шейдер выбирается в меню.

---

## 💻 Команды

| Команда | Действие |
|---|---|
| `/gamemode <0\|1\|2>` | Сменить режим |
| `/give <блок> <кол-во>` | Получить блок |
| `/tp <x> <y> <z>` | Телепорт |
| `/time <день\|ночь>` | Сменить время |
| `/seed` | Показать сид мира |
| `/heal` | Восстановить здоровье |
| `/spawn` | Вернуться на спавн |
| `/fly` | Режим полёта |
| `/yordam` | Все команды |

---

## 🛠️ Сборка из исходников

```bash
git clone https://github.com/Sanjarbek191/websuscraft.git
cd websuscraft
javac -encoding UTF-8 -d java/build/classes java/src/websuscraft/*.java
java -cp java/build/classes websuscraft.Main
```

Сборка jar:

```bash
cd java/build/classes
jar cfe ../../release/WebsusCraft.jar websuscraft.Main websuscraft sounds
```

---

## 📊 Производительность

Измеренный FPS (Render distance = 8):

| Качество | FPS |
|---|---|
| Низкое | ~60 |
| Среднее | ~60 |
| Высокое | ~39 |

---

## 🗺️ План

- [x] Бесконечный мир, 3 режима, крафт
- [x] Ambient occlusion и уровни качества
- [x] Меню на 4 языках
- [x] Оптимизация скорости
- [ ] Система модов и шейдеров (2.3.0)
- [ ] Версия для Android (APK)
- [ ] PC ↔ Android crossplay

---

## 📄 Лицензия

MIT — изменяйте, распространяйте, изучайте.

<div align="center">

**Сделано Websus Studio** ❤️

</div>
