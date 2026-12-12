# WebsusCraft 2.0 — Roadmap (10 phases)

## 1st Step — Analysis & Planning (code unchanged)

### Repository review (already done)
- Android: `android/` source, `android/build-apk.sh`, `AndroidManifest.xml`. Debug APK built, signed, aligned, verified (37K). Tested on emulator android-30 AVD: renders voxel world, FPS ~20, controls work (joystick, camera drag, Sakrash/jump, Sindirish/destroy, Qo'yish/place).
- Java desktop: `java/src/websuscraft/` — basic GLES2.0 renderer loop, world gen (noise-based biomes, caves, ores, trees, 16×128×16 chunks), block types (AIR GRASS DIRT STONE COBBLE PLANKS LOG LEAVES SAND BRICK BEDROCK WATER COAL IRON GOLD DIAMOND GLASS CACTUS GRAVEL TORCH), 32×32 smooth soft textures drawn in code, no save/load, no inventory, no crafting, no mobs, no day/night.
- No Gradle. Build uses `aapt2 -> javac -> d8 -> zipalign -> apksigner`. SDK at `/c/Users/ttroy/AppData/Local/websuscraft-build/sdk`, JDK 17 at `/c/Users/ttroy/AppData/Local/websuscraft-build/jdk/jdk-17.0.21.1+2`.
- UI: MainActivity has joystick (bottom-left), three bottom buttons (Sakrash / Sindirish / Qo'yish), camera drag on GL view, FPS/block text at top center. Button labels Uzbek: Sakrash (jump), Sindirish (destroy), Qo'yish (place).

### Feature checklist (per phase)
| # | Feature | Done? | Notes |
|---|---------|-------|-------|
| 1 | Analysis & planning docs | ✅ | This task |
| 2 | Android APK rebuild + verify | ✅ | APK 37K, aapt2/javac/d8/zipalign/apksigner, signed debug, emulator android-30, FPS ~20 |
| 3 | Chunk mesh optimization (greedy meshing) | ✅ | Greedy: r=4 verts=104012 tris=52006; r=6 209604/104802; r=8 343328/171664; 4–4.5× vertex reduction. Atlas 16×16 tiles, 256×256. APK verified. |
| 4 | Biomes + weather (rain, thunder) | ⬜ | Expand biomes beyond desert/forest/taiga/mountains/plains |
| 5 | Day/night cycle + sun + moon | ⬜ | Add sun/moon lighting, ambient occlusion |
| 6 | Survival: health, hunger, exp | ⬜ | Add health bar, hunger bar, experience |
| 7 | Inventory + crafting grid | ⬜ | 2×2 grid for crafting, shift-click, hotbar |
| 8 | Tools + armors with durability | ⬜ | Tool hardness, item durability, armor reduction |
| 9 | Mobs + AI pathfinding | ⬜ | Simple mobs (creepers, zombies) with pathfinding |
| 10 | Save/load world + LAN multiplayer | ⬜ | Save chunk data, LAN over Wi-Fi |

### Architecture concerns
- **Current renderer**: per-face shading, fog, 8×8 texture atlas, chunk meshing with face culling. FPS ~20 on emulator (software). For 60fps on phone: need greedy meshing, frustum culling, chunk LOD, texture atlas 16×16, reduce draw calls.
- **World gen**: 16×128×16 chunks, noise-based, biomes, caves, ores, trees. Needs optimization for bigger draw distances (increase radius, reduce ensureAround budget).
- **No save/load yet** — world is seed-based only. If we want persistent worlds, need chunk serialization (NBT-like) and disk I/O.
- **Touch handling**: buttons sometimes intercepted by GLSurfaceView (fixed with touch filtering in MainActivity). Need to ensure joystick + buttons + camera drag all work on real device.
- **Performance**: current `ensureAround` budget=3 chunks/frame, `RADIUS_CHUNKS=5`. For bigger worlds, increase budget and add chunk eviction logic.
- **Language**: Interface Uzbek (main), Russian and English also supported via `NAME_LANG[4]` array.

### Known errors / issues (from emulator testing)
- Camera drag: touches sometimes intercepted by GLSurfaceView (fixed with `glView.setClickable(false)` + root touch listener).
- Jump: sustained press timing inconsistent in emulator (`input swipe` vs real tap).
- Destroy/place: raycast works but single-tap only (no hold-to-break animation visual).
- No FPS counter in desktop renderer (only in Android log via `Log.i`).
- Buttons in MainActivity: large (110×56 dp), Uzbek labels, sometimes hidden behind GL surface (bringToFront fix applied).
- Emulator: software rendering (SwiftShader), no physical device test.
- World gen: spawn sometimes starts underwater (fixed with dry-land search spiral).
- Chunk mesh: border faces not removed when neighbour loads (fixed with `visDirty` + `meshVersion` tracking).

### Target architecture for WebsusCraft 2.0
- **Renderer**: OpenGL ES 2.0 (keep compatibility), upgrade to ES 3.0 optionally. Greedy meshing (only exposed faces), 16×16 texture atlas, frustum culling, minimal draw calls.
- **World**: 16×128×16 chunks, seed-based infinite, biomes, caves, ores, trees. Chunk loading radius configurable (default 5). Eviction when player moves far.
- **UI**: Joystick (move), look (drag on GL), buttons (jump/destroy/place), FPS + block name at top center. All in Uzbek + Russian + English.
- **Survival**: health bar, hunger bar, experience, inventory (9-slot hotbar + 2×2 crafting grid), tools with durability, armors with damage reduction, crafting recipes, mobs (passive + hostile), day/night cycle, sun + moon, weather (rain).
- **Save/load**: optional — world persists per seed, chunk data saved to `world/.wc2` if user enables. LAN multiplayer via simple TCP/UDP (Phase 10).

### Plan — 10 phases (summary)
1. ✅ Analysis & planning (this) — docs, checklist, architecture, bug list.
2. Android APK performance profiler + real-device test (if available). Optimize chunk mesh.
3. Biomes + weather (rain, thunder, sound).
4. Day/night cycle + sun + moon + ambient occlusion.
5. Survival: health + hunger + exp bars + UI.
6. Inventory + crafting grid (9-slot hotbar + 2×2 grid).
7. Tools + armors with durability + hardness.
8. Mobs + AI pathfinding (simple: sheep, cows, zombies).
9. Save/load world + LAN multiplayer (basic TCP).
10. Release on GitHub (APK + source + docs).

### Next step (Phase 2)
Run the Android APK on a real phone (if available), profile FPS, optimize `ChunkMesh.build()` with greedy meshing, add basic inventory hint in MainActivity.

---
**Commit:** after each phase, commit + push to `origin/master`. Code unchanged until Phase 2 — only docs updated.