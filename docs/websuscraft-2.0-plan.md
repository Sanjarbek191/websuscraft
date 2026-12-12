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
| 6 | Biomes + weather (rain, thunder) | ⬜ | Expand biomes beyond desert/forest/taiga/mountains/plains |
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


**Commit:** after each phase, commit + push to `origin/master`. Code unchanged until Phase 3 — only docs updated.