#!/usr/bin/env bash
# Builds the Windows package for WebsusCraft: app folder with its own Java
# runtime, portable zip, setup exe and the plain jar.
set -e

VERSION=3.4.0
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
JDK="${JDK_HOME:-/c/Users/ttroy/AppData/Local/websuscraft-build/jdk/jdk-17.0.21.1+2}"
export PATH="$JDK/bin:$PATH"
CSC="/c/Windows/Microsoft.NET/Framework64/v4.0.30319/csc.exe"
OUT="$ROOT/release"
WORK="$ROOT/build/app-$VERSION"
APP="$WORK/WebsusCraft"

rm -rf "$WORK"
mkdir -p "$WORK" "$APP/game" "$OUT"

echo "== jar"
rm -rf "$ROOT/java/build/classes"
mkdir -p "$ROOT/java/build/classes"
javac -encoding UTF-8 --release 17 -d "$ROOT/java/build/classes" \
  "$ROOT"/java/src/websuscraft/*.java "$ROOT/java/tools/TexExport.java"
jar --create --file "$OUT/WebsusCraft-$VERSION.jar" --main-class websuscraft.Main \
  -C "$ROOT/java/build/classes" . -C "$ROOT/java/resources" .
cp "$OUT/WebsusCraft-$VERSION.jar" "$APP/game/"

echo "== Java runtime (jlink)"
jlink --add-modules java.base,java.desktop,java.datatransfer,java.logging,java.management,java.naming,java.net.http,java.prefs,java.rmi,java.scripting,java.security.jgss,java.security.sasl,java.sql,java.sql.rowset,java.transaction.xa,java.xml,java.xml.crypto,jdk.crypto.ec,jdk.localedata,jdk.unsupported \
  --strip-debug --no-header-files --no-man-pages --compress=2 --output "$APP/game/jre"

echo "== launcher"
MSYS2_ARG_CONV_EXCL='*' "$CSC" -nologo -target:winexe -out:"$(cygpath -w "$APP/WebsusCraft.exe")" \
  -win32icon:"$(cygpath -w "$ROOT/build/icon.ico")" \
  -reference:System.Windows.Forms.dll -reference:System.Drawing.dll \
  "$(cygpath -w "$ROOT/installer/Launcher.cs")"
cp "$ROOT/build/icon.ico" "$APP/game/icon.ico" 2>/dev/null || true

echo "== installer stub"
MSYS2_ARG_CONV_EXCL='*' "$CSC" -nologo -target:winexe -out:"$(cygpath -w "$WORK/installer-stub.exe")" \
  -win32icon:"$(cygpath -w "$ROOT/build/icon.ico")" \
  -reference:System.Windows.Forms.dll -reference:System.Drawing.dll \
  -reference:System.IO.Compression.dll -reference:System.IO.Compression.FileSystem.dll \
  "$(cygpath -w "$ROOT/installer/Installer.cs")"

echo "== payload"
(cd "$WORK" && jar --create -M --file payload.zip -C WebsusCraft .)

echo "== setup exe"
SETUP="$OUT/WebsusCraft-Setup-$VERSION.exe"
cp "$WORK/installer-stub.exe" "$SETUP"
STUB_SIZE=$(stat -c %s "$WORK/installer-stub.exe")
cat "$WORK/payload.zip" >> "$SETUP"
printf 'WSC-PAYLOAD-0032' >> "$SETUP"
perl -e 'print pack("q<", $ARGV[0])' "$STUB_SIZE" >> "$SETUP"

echo "== portable zip"
rm -f "$OUT/WebsusCraft-$VERSION-portable.zip"
(cd "$WORK" && jar --create -M --file "$OUT/WebsusCraft-$VERSION-portable.zip" -C . WebsusCraft)

ls -l "$SETUP" "$OUT/WebsusCraft-$VERSION-portable.zip" "$OUT/WebsusCraft-$VERSION.jar"
du -sh "$APP/game/jre"
