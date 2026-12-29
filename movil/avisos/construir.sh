#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
B=$(ls -d "$ANDROID_HOME"/build-tools/3[56].* | sort -V | tail -1)
J="$ANDROID_HOME/platforms/android-36/android.jar"
rm -rf sal;mkdir -p sal/gen sal/cls
"$B/aapt2" compile --dir res -o sal/res.zip
"$B/aapt2" link -I "$J" --manifest AndroidManifest.xml --java sal/gen -o sal/base.apk sal/res.zip
javac -encoding UTF-8 -Xlint:-options -source 11 -target 11 -classpath "$J" -d sal/cls $(find src sal/gen -name '*.java')
"$B/d8" --release --min-api 26 --lib "$J" --output sal $(find sal/cls -name '*.class')
(cd sal && zip -qj base.apk classes.dex)
"$B/zipalign" -f -p 4 sal/base.apk sal/avisos-sin-firmar.apk
