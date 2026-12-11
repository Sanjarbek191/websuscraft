# WebsusCraft — Java nashri 2.1.0

Blokli o'yin, faqat Java'da. O'z kodimiz, o'z teksturalarimiz va o'z ovozlarimiz.
Minecraft'ning kodi yoki teksturasi ishlatilmaydi.

## Nima bor

- Cheksiz dunyo: 16 x 128 x 16 chunk'lar, balandlik 128. Biomlar, g'orlar, rudalar,
  daraxtlar, kaktuslar, suv, qishloqlar (uy, yo'l, mash'al). Uzoq chunk'lar xotiradan chiqadi.
- Uch rejim: Omon qolish, Ijodkor, Xardkor.
- 4 til: yangi o'zbek (lotin), eski o'zbek (kirill), rus, ingliz. Tanlov saqlanadi.
- Intro: "Websus Studio" logotipi, Space bilan o'tkazib yuboriladi.
- Buyruqlar: /yordam /gamemode /give /tp /time /seed /heal /kill /spawn /fly /clear /pos /say
- LAN: bir server, 25565-port, kech qo'shilgan o'yinchi dunyoni oladi.
- Sozlamalar: ko'rish masofasi 4/8/12/16 chunk, FOV 30-110, VSync, FPS chegarasi,
  zarrachalar, yorqinlik, tovush, sifat. C - zoom. Qo'lda mash'al bo'lsa atrof yorishadi.

## Yasash

```sh
J="$HOME/AppData/Local/websuscraft-build/jdk/jdk-17.0.21.1+2/bin"
"$J/javac" -encoding UTF-8 --release 17 -d java/build/classes $(find java/src -name '*.java')

# ovozlarni yasash (127 MB, bir marta)
"$J/javac" -encoding UTF-8 --release 17 -d java/build/tools java/tools/AssetGen.java
"$J/java" -cp java/build/tools AssetGen java/resources/sounds

"$J/jar" --create --file release/WebsusCraft-2.1.0.jar --main-class websuscraft.Main \
  -C java/build/classes . -C java/resources .
```

## Ishga tushirish

```sh
java -jar release/WebsusCraft-2.1.0.jar
```

Rasmlar: `java -jar release/WebsusCraft-2.1.0.jar --shot <papka>`
O'lchov: `java -cp java/build/classes websuscraft.Main --bench x`

## Olchov (shu kompyuterda, 640x360 ichki o'lcham)

| Sifat | 4 chunk | 8 chunk | 12 chunk | 16 chunk |
|---|---|---|---|---|
| Yuqori | 63 fps | 52 fps | 39 fps | 24 fps |
| Past | 123 fps | 81 fps | 48 fps | 50 fps |

Sanani ko'rish uchun `--bench` ni qayta ishga tushiring: raqamlar kompyuterga bog'liq.
