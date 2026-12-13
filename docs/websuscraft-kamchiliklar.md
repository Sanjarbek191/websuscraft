# WebsusCraft — kamchiliklar ro'yxati

Bu fayl kodni o'qib chiqib yozildi (2026-12-13, 3-bosqich boshi). Har bir band
kodda ko'rilgan narsaga asoslanadi. "Holat" ustunida shu bosqichda tuzatilgani
belgilangan: ✅ tuzatildi, ⬜ qoldi.

## 1. Xatolar (bug)

| № | Kamchilik | Qayerda (fayl) | Foydalanuvchiga qanday bilinadi | Muhimlik | Holat |
|---|-----------|----------------|----------------------------------|----------|-------|
| 1 | `evict()` ichida e'lon qilinmagan `k` ishlatilgan — kompyuter nusxasi umuman kompilyatsiya bo'lmasdi | `java/src/websuscraft/World.java` | Kompyuter versiyasi qurilmaydi, `javac` xato beradi | yuqori | ✅ |
| 2 | `Blocks.NAME_LANG` 3 qatorli, lekin `Lang.block()` va `blockId()` 4 tilni indekslaydi | `Blocks.java`, `Lang.java` | Rus tilida blok nomlari inglizcha chiqadi; `/give` ba'zi nomlarda `ArrayIndexOutOfBounds` berishi mumkin | yuqori | ✅ |
| 3 | Tekstura blurida alfa kanali tashlab yuboriladi | `Blocks.java` (`blurOnce`) | Barglar, shisha va mash'al teshiklari qora nuqta bo'lib ko'rinadi | yuqori | ✅ |
| 4 | Renderer bir burchagi kamera orqasida qolgan face'ni butunlay tashlaydi (near-plane clipping yo'q) | `Renderer.java` (`drawFace`, `project`) | Yaqin yerga qaraganda yerdа "teshik" va cho'zilgan dog'lar ko'rinadi | yuqori | ⚠️ qisman (NEAR=0.75 bilan yumshatildi) |
| 5 | Spawn birinchi topilgan o'tli ustunni oladi, daraxt yoki qirg'oqqa tushishi mumkin | `Game.java` (`spawnPlayer`), `GLES20Renderer.java` | O'yin suv ostida yoki daraxt ichida boshlanadi, atrofda faqat okean | yuqori | ✅ |
| 6 | Android `Player.selectedBlock` maydoni renderer bilan mos emas | `android/.../GLES20Renderer.java` | APK qurilmaydi (`cannot find symbol`) | yuqori | ✅ |
| 7 | `put()` yuklangan qo'shni chunk bo'lsa ham blokni `pending`da qoldiradi | `World.java` | Chunk chegarasida daraxt yarmi kesiladi, "teshik" ko'rinadi | yuqori | ✅ |
| 8 | `evict()` `cached` chunk havolasini tozalamaydi | `World.java` | Xotiradan chiqarilgan chunkdan eski blok o'qiladi (з-fighting/xato blok) | o'rta | ✅ |
| 9 | `asyncDone` navbati cheksiz o'sadi | `World.java` | Uzoq o'yinda xotira oshib ketadi | o'rta | ✅ |
| 10 | `chunk()` `pending` bloklarni qo'llagach `top`ni qayta hisoblamaydi | `World.java` | `skyAt()` noto'g'ri, yorug'lik/soya xato | o'rta | ✅ |
| 11 | Render masofasi sozlamasi `renderDist`ni o'zgartiradi, o'yin esa `renderDistChunks`ni o'qiydi | `Game.java` (`changeSetting`, `play`) | Sozlamalarda masofa o'zgaradi, lekin o'yinda hech narsa o'zgarmaydi | yuqori | ⬜ |
| 12 | Sozlamalar jadvalida qatorlar aralash: "VSync" qatori fullscreen'ni, "Yorqinlik" qatori masterVolume'ni o'zgartiradi | `Game.java` (`changeSetting` case 0) | Tugma noto'g'ri sozlamani o'zgartiradi | o'rta | ⬜ |
| 13 | `keyBindings[]` saqlanadi va ko'rsatiladi, lekin harakat W/S/A/D va Space'ga qattiq bog'langan | `Game.java` (`play`) | Klavishani o'zgartirish hech narsa qilmaydi | o'rta | ⬜ |
| 14 | `Player.step()` 1 blokli zinapoyaga chiqmaydi | `Player.java` | Uy eshigi yoki 1 blokli tepalikka kelib to'xtab qoladi | yuqori | ⬜ |
| 15 | `Player.step()` suvda suzishni bilmaydi (ko'tarilish yo'q) | `Player.java` | Suvga tushsa, cho'kib tubda qoladi | o'rta | ⬜ |
| 16 | `TexAtlas.pack()` 32×32 teksturaning faqat yuqori chap 16×16 qismini oladi | `TexAtlas.java` | Tekstura detali 4 barobar yo'qoladi, bloklar "yuvilgan" ko'rinadi | yuqori | ✅ (endi 16×16 uslub saqlanadi, lekin detal yo'qolishi qoldi — pastga qarang) |
| 17 | `TexAtlas.uvs()` `slot / ROWS` ishlatadi (`COLS` bo'lishi kerak) | `TexAtlas.java` | Hozir COLS=ROWS=16 da bilinmaydi; atlas o'lchami o'zgarsa buziladi | past | ⬜ |
| 18 | `ChunkMesh` blok id va slotni 6 bitga siqadi | `ChunkMesh.java` | 64 dan ortiq blok qo'shilsa, noto'g'ri tekstura | past | ⬜ |
| 19 | `World.inside()` har doim `true` qaytaradi (o'lik kod) | `World.java` | To'g'ridan-to'g'ri bilinmaydi | past | ⬜ |
| 20 | `mine()` faqat chap tugma bosilganda ishlaydi, lekin `breakTime` nishon o'zgarsa nolga tushadi | `Game.java` | Uzoq blokni sindirishda progress "sakraydi" | past | ⬜ |
| 21 | Inventar to'ri 18 blokni ko'rsatadi, bloklar 27 ta | `Game.java` (`drawInventory`) | Yangi bloklar (mis, qor, qayin, qoraqarag'ay) inventardan tanlanmaydi | o'rta | ⬜ |
| 22 | `Renderer` 72 blokdan uzoqda faqat yuqori face'ni chizadi | `Renderer.java` (`sideOnly`) | Uzoq relef yassi, "qog'oz" ko'rinadi | o'rta | ⬜ |
| 23 | `Renderer.tri()` tekstura koordinatalarini perspektivasiz interpolyatsiya qiladi | `Renderer.java` | Qiya yuzalarda tekstura "suzadi" | past | ⬜ |
| 24 | `drawClouds()` har bulut uchun 1024 int massiv yaratadi | `Renderer.java` | Har kadrda axlat yig'iladi, FPS sakraydi | past | ⬜ |
| 25 | Suv/glass/barglar alfa tartibi faqat chunk darajasida | `GLES20Renderer.java`, `Renderer.java` | Bir chunk ichida shaffof bloklar noto'g'ri tartibda chiziladi | o'rta | ⬜ |
| 26 | `GLES20Renderer` VBO ishlatmaydi, evict'da `glDeleteBuffers` chaqirmaydi | `GLES20Renderer.java` | GPU xotirasi asta oshadi, uzoq o'yinda sekinlashadi | o'rta | ⬜ |

## 2. Yo'q funksiyalar

| № | Kamchilik | Qayerda (fayl) | Foydalanuvchiga qanday bilinadi | Muhimlik | Holat |
|---|-----------|----------------|----------------------------------|----------|-------|
| 27 | Saqlash/yuklash yo'q | `World.java` (izohda "Nothing is saved on disk") | O'yinni yopganda qurilgan hamma narsa yo'qoladi | yuqori | ⬜ |
| 28 | Crafting yo'q | `Game.java` | Inventar faqat tayyor bloklardan iborat | o'rta | ⬜ |
| 29 | Moblar yo'q | — | Dunyo bo'sh, jonli narsa yo'q | o'rta | ⬜ |
| 30 | Android'da til tanlash yo'q, `Lang` klassi umuman yo'q | `android/src/...` | Android faqat o'zbekcha (lotin), rus/ingliz tilini tanlab bo'lmaydi | yuqori | ⬜ |
| 31 | Android'da pauza/menyu/sozlamalar ekrani yo'q | `MainActivity.java` | Ko'rish masofasi, sezgirlik, ovozni o'zgartirib bo'lmaydi | yuqori | ⬜ |
| 32 | Android'da ovoz yo'q | `android/src/...` | O'yin butunlay jim | past | ⬜ |
| 33 | Android'da kun/tun, quyosh/oy yo'q (osmon doim bir xil) | `GLES20Renderer.java` (`SKY`) | Doim kunduz, soya yo'q | o'rta | ⬜ |
| 34 | Android'da hayot/ochlik yo'q | — | Survival hissi yo'q, o'lish mumkin emas | o'rta | ⬜ |
| 35 | Android'da seed kiritish yo'q edi (1337 qattiq kod) | `GLES20Renderer.java` | Har o'yin bir xil dunyo | yuqori | ✅ |
| 36 | Android'da blok tanlash yo'q edi (faqat o't qo'yiladi) | `GLES20Renderer.java` (`Blocks.GRASS`) | Faqat bitta blok qo'yish mumkin | yuqori | ✅ |
| 37 | Biom nomi foydalanuvchiga ko'rinmaydi | `World.java` (endi `biomeAt`) | Qaysi biomdaligini bilish yo'li yo'q | past | ✅ (Android HUD'da, kompyuterda F3'da emas) |

## 3. Sekin ishlaydigan joylar

| № | Kamchilik | Qayerda (fayl) | Foydalanuvchiga qanday bilinadi | Muhimlik | Holat |
|---|-----------|----------------|----------------------------------|----------|-------|
| 38 | Android'da chunk mesh GL threadda quriladi | `GLES20Renderer.java` (`streamChunks`) | Har yangi chunk'da kadr sakraydi (mikro-lag) | yuqori | ⬜ |
| 39 | Kompyuter rendererida 16 chunk'da 90 ms/kadr (11 fps o'lchandi) | `Renderer.java` (sof Java rasterizator) | Katta masofada o'yin sekinlashadi | yuqori | ⬜ |
| 40 | `heightAt()` har ustun uchun 6-8 marta noise hisoblaydi | `World.java` | Dunyo generatsiyasi sekinroq, telefonda "pop-in" | o'rta | ⬜ |
| 41 | `chunkAt()` faqat 1 chunk kesh saqlaydi | `World.java` | Aralash o'qishlarda `HashMap` qidiruvi ko'p | past | ⬜ |
| 42 | `ensureAround()` va `buildVis()` har kadrda butun ro'yxatni aylanadi | `World.java` | Chunk yuklashda FPS tushadi | past | ⬜ |
| 43 | Emulator `adb screencap` GL qatlamini buzib o'qiydi (gorizontal chiziqlar, UI qatlami kadrda yo'q) | emulyator, kod emas | Skrinshotdan Android ko'rinishini tasdiqlab bo'lmaydi; FPS logcat'dan olinadi | o'rta | ⬜ |
| 43a | Emulatorda FPS ~39–44 (software GPU), real telefonda tekshirilmagan | `GLES20Renderer.java` | Emulatorda o'ynash qiyin | o'rta | ⬜ |

## 4. Ko'rinish / UI muammolari

| № | Kamchilik | Qayerda (fayl) | Foydalanuvchiga qanday bilinadi | Muhimlik | Holat |
|---|-----------|----------------|----------------------------------|----------|-------|
| 44 | Kompyuter oynasi 800×450 kadrni oynaga cho'zadi, `guiScale` ishlatilmaydi | `Game.java` (`paintComponent`) | Katta ekranda yozuv va HUD xira | o'rta | ⬜ |
| 45 | Android'da "FPS: -- / Block: --" matni faqat o'zbekcha, biom ko'rsatilmaydi | `MainActivity.java` | Ma'lumot kam | past | ✅ (seed/biom qo'shildi) |
| 46 | Android tugmalari standart `Button` — o'yin uslubiga mos emas | `MainActivity.java` | Ko'rinish "xom" | past | ⬜ |
| 47 | Suv yuzasi juda yassi, to'lqin/chuqurlik rangi yo'q | `Renderer.java`, `Blocks.java` | Suv "plastinka" kabi ko'rinadi | o'rta | ⬜ |
| 48 | Tuman juda erta boshlanadi (`(dist-30)/far`) | `Renderer.java` | Uzoqdagi suv osmonga o'xshab ketadi, chegara ko'rinadi | o'rta | ⬜ |
| 49 | Biom rangi faqat tuman va suvda; o't va barg rangi alohida blok bilan | `World.java` | Biomlar orasidagi o'tish keskin ko'rinadi | past | ⚠️ |
| 50 | Intro ekrani va logotip faqat kompyuterda | `Game.java` | Android'da intro yo'q | past | ⬜ |

## 5. Build / APK muammolari

| № | Kamchilik | Qayerda (fayl) | Foydalanuvchiga qanday bilinadi | Muhimlik | Holat |
|---|-----------|----------------|----------------------------------|----------|-------|
| 51 | **APK hajmi juda kichik (~20 KB)** — ichida birorta tekstura/asset fayl yo'q, hamma tekstura kodda chiziladi | `android/build-apk.sh`, `android/res/` | Foydalanuvchi "bu virus, ichi bo'sh" deb o'ylaydi | yuqori | ✅ (107 KB, teksturalar qo'shildi) |
| 52 | Avvalgi APK'da tekstura fayllari umuman yo'q edi: `android/res/` ichida faqat ikonka va strings | `android/res/` | APK 20 KB, do'konlar va foydalanuvchilar ishonmaydi | yuqori | ✅ |
| 53 | `build-apk.sh` build-tools 35.0.0 va android-35 yo'lini qattiq yozgan | `android/build-apk.sh` | Boshqa kompyuterda SDK versiyasi boshqa bo'lsa qurilmaydi | o'rta | ⬜ |
| 54 | `d8` ga klasslar bitta satrda beriladi, yo'lda probel bo'lsa buziladi | `android/build-apk.sh` | "C:\Users\My Name\..." papkada build yiqiladi | past | ⬜ |
| 55 | Faqat debug kalit bilan imzolanadi, release kalit yo'q | `android/build-apk.sh` | APK'ni do'konga qo'yib bo'lmaydi | o'rta | ⬜ |
| 56 | `android/app` va Gradle fayllari qolgan, lekin build ularni ishlatmaydi | `android/app/`, `build.gradle`, `settings.gradle` | Ikki xil build tizimi bir-biridan ajralib ketadi | past | ⬜ |
| 57 | Kompyuter JAR'i 115 MB (ovozlar 127 MB xom WAV) | `java/resources/sounds`, `java/README.md` | Yuklab olish sekin, diskda ko'p joy | o'rta | ⬜ |
| 58 | Desktop va Android uchun `World`/`Blocks` ikki nusxada; qo'lda sinxronlanadi | `java/src/websuscraft`, `android/src/...` | Bir tomonda tuzatilgan xato ikkinchisida qoladi | yuqori | ✅ (`scripts/sync-shared-java.sh`) |

## Alohida band: APK nega juda kichik edi va nima qilindi

**Sabab.** APK ichida faqat `classes.dex`, `AndroidManifest.xml`, bitta XML
ikonka va `resources.arsc` bor edi. Hamma tekstura `Blocks.java` ichida kod
bilan chiziladi, shuning uchun `android/res/` deyarli bo'sh edi. Natija: ~20 KB
APK. Ko'p foydalanuvchi shunday hajmdagi faylni "bo'sh/virus" deb o'ylaydi,
Google Play ham bunday APK'ni "asset yo'q" deb rad etishi mumkin.

**Yechim (bajarildi).**
1. `java/tools/TexExport.java` — o'yinning o'z teksturalarini PNG qilib chiqaradi.
2. `android/res/drawable-nodpi/` ichiga 27 ta blok ikonkasi (96×96, 16×16 piksel
   uslubida chizilgan, 3× kattalashtirilgan) va to'liq `atlas.png` (512×512)
   qo'shildi — 136 KB xom PNG.
3. `MainActivity` pastda hotbar qo'shdi: ikonkalar shu PNG fayllardan yuklanadi
   (`R.drawable.block_<id>`), ya'ni fayllar haqiqatan ishlatiladi.
4. Natija: APK **20 KB → 107 KB**, `apksigner verify` o'tadi (v2+v3).
   Keyingi qadam (qoldi): ovoz fayllarini ham APK'ga qo'shish — hajm ~1 MB
   bo'ladi va "virus" shubhasi butunlay yo'qoladi, lekin ovoz tizimi hali
   Android'da yo'q.

## Bu bosqichda tuzatilgan yuqori muhimlikdagi bandlar

1, 2, 3, 5, 6, 7, 35, 36, 51, 52, 58 — jami **11 ta yuqori** band.
4-band qisman (near-clip yumshatildi, haqiqiy triangle clipping qolmagan).

## Qolgan eng muhim ishlar (keyingi bosqich)

- 11, 14, 30, 31, 38 — render masofasi xatosi, zinapoyaga chiqish, Android
  til/menyu, mesh qurishni fon oqimiga ko'chirish.
- 27 — saqlash/yuklash (chunk fayllari).
- 34, 39 — Android'da survival, kompyuter rendererini tezlashtirish.
