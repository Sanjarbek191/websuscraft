#!/usr/bin/env bash
# Copies the shared game files (World, Blocks, ChunkMesh, Player, TexAtlas)
# from java/src/websuscraft to android/src/com/websus/websuscraft.
# Both targets use the same code; only the package line differs, and the
# Android copy of Blocks.java must not use java.awt (no BufferedImage icons).
# Regions between ICON-BEGIN / ICON-END are dropped for Android.
# Run: bash scripts/sync-shared-java.sh
set -e
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
SRC="$ROOT/java/src/websuscraft"
DST="$ROOT/android/src/com/websus/websuscraft"

for f in World Blocks ChunkMesh Player TexAtlas SaveGame Lang; do
  sed 's/^package websuscraft;/package com.websus.websuscraft;/' "$SRC/$f.java" > "$DST/$f.java"
  echo "wrote android/.../$f.java"
done

# No AWT on Android: drop the icon images.
sed -i '/^import java\.awt\.image\.BufferedImage;$/d' "$DST/Blocks.java"
sed -i '/\/\/ ICON-BEGIN/,/\/\/ ICON-END/d' "$DST/Blocks.java"
