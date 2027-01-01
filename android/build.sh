#!/usr/bin/env bash
# Gera o APK assinado a partir do index.html do site. Uso e chave: veja android/README.md.
set -euo pipefail
cd "$(dirname "$0")"
: "${KEYSTORE:?caminho do arquivo .jks}" "${KEYSTORE_PASS:?senha da chave}"
VERSION_CODE=${VERSION_CODE:-1} VERSION_NAME=${VERSION_NAME:-1.0}
JAR=${ANDROID_JAR:-/usr/lib/android-sdk/platforms/android-23/android.jar}
B=build; rm -rf $B; mkdir -p $B/assets $B/classes $B/gen

cp -r web/. $B/assets/; cp ../favicon.svg $B/assets/
python3 - ../index.html $B/assets/index.html <<'P'
import re, sys
h = open(sys.argv[1], encoding="utf-8").read()
h, a = re.subn(r'<link rel="stylesheet" href="https://fonts\.googleapis\.com[^>]*>', '<link rel="stylesheet" href="fonts.css">\n<script src="sensor.js"></script>', h)
h, b = re.subn(r'</body>', '<script src="app.js"></script>\n</body>', h)
assert (a, b) == (1, 1), "index.html mudou: confira as fontes e o </body>"
open(sys.argv[2], "w", encoding="utf-8").write(h)
P

aapt2 compile --dir res -o $B/res.zip
aapt2 link -I "$JAR" --manifest AndroidManifest.xml -A $B/assets --java $B/gen \
  --min-sdk-version 26 --target-sdk-version 35 --version-code "$VERSION_CODE" --version-name "$VERSION_NAME" \
  -o $B/base.apk $B/res.zip
javac -nowarn --release 8 -cp "$JAR" -d $B/classes $(find src -name '*.java')
dalvik-exchange --dex --min-sdk-version=26 --output=$B/classes.dex $B/classes
(cd $B && zip -qj base.apk classes.dex)
zipalign -f -p 4 $B/base.apk $B/aligned.apk
apksigner sign --ks "$KEYSTORE" --ks-pass env:KEYSTORE_PASS --out $B/jogos-de-festa.apk $B/aligned.apk
apksigner verify $B/jogos-de-festa.apk
ls -l $B/jogos-de-festa.apk
