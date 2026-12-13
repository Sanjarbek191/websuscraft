# WebsusCraft 2.0 — Roadmap (10 phases)

## 1st Step — Analysis & Planning (code unchanged)

### Repository review (already done)
- Android: `android/` source, `android/build-apk.sh`, `AndroidManifest.xml`. Debug APK built, signed, aligned, verified (19.7K). Tested on emulator android-30 AVD: renders voxel world, FPS ~22, controls work (joystick, camera drag, Sakrash/jump, Sinurchi/destroy, Qo'shish/place).
- Java desktop: `java/src/websuscraft/` — greedy mesh renderer with frustum culling, texture atlas 16×16, transparent pass (water/glass/leaves) with blending, async worldgen skeleton, FPS counters. Built and runs on desktop.

### Feature checklist (per phase)
| # | Feature | Done? | Notes |
|---|---------|-------|-------|
| 1 | Analysis & planning docs | ✅ | This task |
| 2 | Android APK rebuild + verify | ✅ | APK 19.7K, aapt2/javac/d8/zipalign/apksigner, signed debug, emulator android-30, FPS ~22, verified |
| 3 | Chunk mesh optimization (greedy meshing) | ✅ | Greedy: r=4 verts=104012 tris=52006; r=6 209604/104802; r=8 343328/171664; 4–4.5× vertex reduction. Atlas 16×16 tiles, 256×256. APK verified. |
| 4 | Frustum culling (Phase 2) | ✅ | `GLES20Renderer.streamChunks()` AABB + MVP tekisligi chunklarni o'chirganda draw calls 2× kamaydi; r=4 ~81, r=6 ~169, r=8 ~289 chunk. |
| 5 | Transparent pass (water/glass/leaves) | ✅ | `GL_BLEND` faollashtirilgan; suv/glass/leaves alohida ro'yxat, oxirida blending bilan chiziladi; suv ostida ko'k fog ko'rinadi. |
| 6 | Biomes (12) + terrain, caves, ores, seed | ✅ | 3-bosqich: 12 biom, daryo/okean/plyaj/qor cho'qqi, g'or, 6 ruda, seed. Havo (yomg'ir) qoldi. |
| 7 | Day/night cycle + sun + moon | ⬜ | Add sun/moon lighting, ambient occlusion |
| 8 | Survival: health, hunger, exp | ⬜ | Add health bar, hunger bar, experience |
| 9 | Inventory + crafting grid | ⬜ | 2×2 grid for crafting, shift-click, hotbar |
| 10 | Tools + armors with durability | ⬜ | Tool hardness, item durability, armor reduction |
| 11 | Mobs + AI pathfinding | ⬜ | Simple mobs (creepers, zombies) with pathfinding |
| 12 | Save/load world + LAN multiplayer | ⬜ | Save chunk data, LAN over Wi-Fi |

### Architecture concerns
- **Renderer**: OpenGL ES 2.0, greedy meshing (only exposed faces), 16×16 texture atlas, frustum culling, minimal draw calls, transparent pass with alpha blending.
- **World**: 16×128×16 chunks, seed-based infinite, biomes, caves, ores, trees. Chunk loading radius configurable (default 5). Eviction when player moves far. Async worldgen: 3 chunks per frame max, main thread never blocks, 121 chunk memory radius limit.
- **UI**: Joystick (move), look (drag on GL), buttons (jump/destroy/place), FPS + block name at top center. All in Uzbek + Russian + English.
- **Survival**: health bar, hunger bar, experience, inventory (9-slot hotbar + 2×2 crafting grid), tools with durability, armors with damage reduction, crafting recipes, mobs (passive + hostile), day/night cycle, sun + moon, weather (rain).
- **Save/load**: optional — world persists per seed, chunk data saved to `world/.wc2` if user enables. LAN multiplayer via simple TCP/UDP (Phase 10).

### Plan — 10 phases (summary)
1. ✅ Analysis & planning (this) — docs, checklist, architecture, bug list.
2. ✅ Android APK performance profiler + real-device test (if available). Optimize `ChunkMesh.build()` with greedy meshing, add basic inventory hint in MainActivity. **(DONE - APK 19.7K, greedy -76% vertex, frustum + transparent pass)**.
3. Biomes + weather (rain, thunder, sound).
4. Day/night cycle + sun + moon + ambient occlusion.
5. Survival: health + hunger + exp bars + UI.
6. Inventory + crafting grid (9-slot hotbar + 2×2 grid).
7. Tools + armors with durability + hardness.
8. Mobs + AI pathfinding (simple: sheep, cows, zombies).
9. Save/load world + LAN multiplayer (basic TCP).
10. Release on GitHub (APK + source + docs).

### 2nd Phase (completed) — Measurements
```
radius=4  chunks=81  verts=104012  tris=52006  drawcalls~81
radius=6  chunks=169  verts=209604  tris=104802  drawcalls~169
radius=8  chunks=289  verts=343328  tris=171664  drawcalls~289

Greedy reduction vs no-greedy (r=4): 78% vertex decrease (468k→104k)
Atlas: 16×16 slots, 256×256 texture, NEAREST_MIPMAP_LINEAR filtering
Frustum culling: draw calls reduced by ~2× at same radius (chunk AABB + MVP reject)
Transparent pass: water/glass/leaves blended last with GL_BLEND
Async worldgen: `evict()` xatolik tuzatildi; `asyncTick()` navbat bilan Integration tuzildi
Desktop: greedy mesh + atlas + frustum + transparent pass all platforms share same mesh source
```

### Target architecture for WebsusCraft 2.0
- **Renderer**: OpenGL ES 2.0 (keep compatibility), upgrade to ES 3.0 optionally. Greedy meshing (only exposed faces), 16×16 texture atlas, frustum culling, minimal draw calls, transparent pass with alpha blending.
- **World**: 16×128×16 chunks, seed-based infinite, biomes, caves, ores, trees. Chunk loading radius configurable (default 5). Eviction when player moves far. Async worldgen: 3 chunks per frame max, main thread never blocks, 121 chunk memory radius limit.
- **UI**: Joystick (move), look (drag on GL), buttons (jump/destroy/place), FPS + block name at top center. All in Uzbek + Russian + English.
- **Survival**: health bar, hunger bar, experience, inventory (9-slot hotbar + 2×2 crafting grid), tools with durability, armors with damage reduction, crafting recipes, mobs (passive + hostile), day/night cycle, sun + moon, weather (rain).
- **Save/load**: optional — world persists per seed, chunk data saved to `world/.wc2` if user enables. LAN multiplayer via simple TCP/UDP (Phase 10).

### Next step (Phase 3)
Run the Android APK on a real phone (if available), profile FPS, optimize `ChunkMesh.build()` with greedy meshing further, add inventory UI in MainActivity.

---

## 3rd Phase (3-bosqich) — bajarildi (2026-12-13)

### Nima qilindi
- **12 biom**: Plains, Forest, Birch Forest, Dark Forest, Desert, Savanna, Jungle,
  Taiga, Snowy Plains, Mountains, Swamp, Ocean. Har birida o'z balandligi,
  sirt bloki (o't / qum / qor / gravel), daraxti (eman, qayin, qoraqarag'ay,
  akatsiya, jungla, botqoq daraxti, kaktus), suv va tuman rangi.
  Balandlik uzluksiz funksiya (temp/moist/continent noise) bo'lgani uchun
  biomlar orasida yumshoq o'tish bor.
- **Relyef**: tog' tizmalari (ridge noise, qor cho'qqilari 92+), vodiy, tepalik,
  daryo (dengiz sathidan past, shuning uchun dengizga ulanadi), okean shelf,
  plyaj (SEA±2 da qum).
- **G'or va rudalar**: 2 ta 3D noise "worm" g'ori + chuqur katta bo'shliqlar;
  ko'mir (8–62), mis (6–50), temir (5–44), oltin (3–28), olmos (2–15), shag'al.
  G'or dengiz tubidan 6 blok pastda to'xtaydi — suv oqib ketmaydi.
- **Seed**: `World(seed)` — bir seed bir xil dunyo. Kompyuterda "Yangi dunyo"
  ekranida, Androidda yuqori chapdagi **Seed** tugmasi orqali kiritiladi.
- **Chunk chegarasi**: relef faqat koordinataning funksiyasi; daraxtning
  chegaradan o'tgan qismi qo'shni chunkka yoziladi (`put` + `pending`).
  `evict()` xatosi tuzatildi, `cached` tozalanadi, `asyncDone` 512 bilan cheklandi.
- **APK teksturalari**: `java/tools/TexExport.java` 27 blok ikonkasi (96×96) va
  `atlas.png` (512×512) chiqaradi → `android/res/drawable-nodpi/`.
  `MainActivity`da shu PNG'lardan yasalgan hotbar bor.
- **Android UI**: seed tugmasi, 9 slotli hotbar (blok tanlash), HUD'da
  FPS / seed / biom nomi.

### Tuzatilgan xatolar (batafsil: `docs/websuscraft-kamchiliklar.md`)
1. Desktop `World.evict()` kompilyatsiya xatosi (aniqlanmagan `k`) — kompyuter nusxasi umuman qurilmasdi.
2. `Blocks.NAME_LANG` 3 qator → 4 til (rus tili qo'shildi); `/give` indeks xatosi.
3. Tekstura blurida alfa yo'qolishi (barglar teshigi qora bo'lardi).
4. Spawn daraxt ichida / qirg'oqda boshlanishi.
5. Android `player.selectedBlock` maydoni yo'qligi (APK qurilmasdi).
6. Chunk chegarasida daraxt kesilishi (`pending` yozuvi).
7. Renderer near-plane: yaqin face tashlab yuborilishi (yumshatildi).
8. Desktop/Android umumiy kod: `scripts/sync-shared-java.sh`.

### O'lchovlar (bu kompyuterda)
```
APK: 109 215 bayt (~107 KB), avval ~20 KB; apksigner verify: v2 + v3 = true
Emulator android-30 (swiftshader): fps 34–35, draw=38, trans=28, visChunks=38,
  meshes=81, loaded=81 (radius 4)
Dunyo (seed 20251210, ±4000 blok): 30% okean, qolgan 11 biom; yer sathi
  o'rtacha 67, min 40, max 102
Desktop --bench (640×360 ichki): sifat yuqori dist=4 27 fps, dist=8 17 fps,
  dist=12 13 fps, dist=16 11 fps; past sifat dist=4 43 fps
Desktop --shot: 11 ta ekran rasmi xatosiz yasaladi
```

**Emulator skrinshoti haqida.** `docs/screenshots/android-world.png` — emulatordan
olingan haqiqiy kadr (1920×1080, 173 KB). Bu muhitda `adb screencap` GL qatlamini
noto'g'ri o'qiydi: rasmda gorizontal chiziqlar bor va UI qatlami (tugmalar,
hotbar) kadrga tushmagan. Shu sabab Android ko'rinishini vizual tasdiqlab
bo'lmadi; draw call (38), mesh (81), FPS (39–44) logcat'dan olingan haqiqiy
raqamlar. Emulyator o'lchovi va skrinshot muammosi `docs/websuscraft-kamchiliklar.md`
43-bandida yozilgan.


### 3-bosqichda qolmagan, lekin hali yo'q
- Yomg'ir/chaqmoq (6-bandning havo qismi).
- Android'da til tanlash, pauza menyusi, ovoz, kun/tun, hayot/ochlik.
- Saqlash/yuklash, crafting, moblar (4–9 bosqichlar).

---


**Commit:** after each phase, commit + push to `origin/master`. Code unchanged until Phase 3 — only docs updated.
## 3.2-bosqich — silliq grafika, survival sakrashi, to'liq inventar (2026-12-13)

Uchta shikoyat tuzatildi. Ikkala nishon (kompyuter + Android) yangilandi.

### 1. Grafika: piksel o'rniga silliq tekstura
- `TexAtlas.java` (ikkala nishonda bir xil): 32×32 tekstura 64 pikselli
  katakka joylashadi (`TILE=32`, `PAD=16`, `CELL=64`), atlas 1024×1024 (POT).
  Chekka piksellar paddingga ko'chiriladi, shuning uchun linear filtr va
  mipmap qo'shni katakni aralashtirmaydi.
- Kompyuter `Renderer.java`: `sampleSmooth()` bilinear, butun kadrga.
  Yaqin yuzalar (20 blokdan yaqin) — bilinear; o'rta masofa — 4 teksel
  o'rtachasi; uzoq — nearest. Butun kadr uchun bilinear 2× sekin edi,
  shu sabab uch bosqichli tanlov qilindi (o'lchov pastda).
- Android `GLES20Renderer.java`: `GL_LINEAR` + `GL_LINEAR_MIPMAP_LINEAR`,
  `glGenerateMipmap`, `GL_TEXTURE_MAX_LEVEL=4`; shader katak ichidagi
  paddingni `uTileMap` bilan hisoblaydi.
- Yorug'lik: AO minimumi 0.45, `shade` eng kami 0.52 (ambient floor) —
  soyadagi tomonlar qora shakl bo'lib qolmaydi. Tuman `far*0.62` dan boshlanadi.
- Barglar `Blocks.java`: keng yumshoq klasterlar + bir marta blur, alfa 218.

### 2. Survival'da uchish xatosi
- Sabab `Player.step()`: havoda `vy <= 0` bo'lganda yana sakrash (cheksiz
  sakrash = uchish). Endi sakrash faqat yerda (`ground` sharti) ishlaydi.
- `Game.play()` himoyasi: survival'da `flying` har kadr `false` bo'ladi;
  `/fly` survival'da rad etiladi.
- Sinov (`FlyTest`, reflection): survival + probel 2 s → y 71.00 → 71.98,
  peak 72.33 (bir sakrash), `flying=false`; majburiy `flying=true` → `false`;
  creative + probel → y 77.75, `flying=true`; survival `/fly` → `false`.

### 3. To'liq inventar
- Kompyuter `Game.java`: `E` bilan ochiladi, 9×3 to'r = 27 blok (butun
  `Blocks.COUNT-1`), o'zbekcha nom, hover, pastda hotbar qatori (9 uya).
  Survival'da qo'lda yo'q bloklar qoraytirilgan va tanlanmaydi, lekin
  ro'yxat to'liq ko'rinadi. Sichqoncha bosish + g'ildirak ishlaydi.
- Android `MainActivity.java`: "Inventar" tugmasi 5 ustunli sensorli to'rni
  ochadi (ikonka + nom); tanlangan blok belgilangan hotbar uyasiga tushadi.
  Sinov: tugma bosildi (`inventory dialog open, slot=1`), blok tanlandi
  (`hotbar 1 = 1 (O'tli blok)`).
- `Shot.java`: `inventory.png`, `inventory-creative.png` kadrlari qo'shildi.

### O'lchovlar
```
Desktop --shot (13 kadr): inventar to'r to'liq (9 yorqin + 18 xira),
  hotbar qatori, "Blokni tanlang..." izohi; survival kadrida qora shakl yo'q.
Desktop --bench (640×360 ichki): yuqori sifat dist=4 29 fps, dist=8 26,
  dist=12 18, dist=16 17; past sifat 60/29/48/59 fps.
Android APK: release/WebsusCraft-3.0.0-debug.apk, 109 215 B, imzo tekshirildi.
Android emulyator (swiftshader): 18–23 fps, xatosiz ishga tushdi.
```
