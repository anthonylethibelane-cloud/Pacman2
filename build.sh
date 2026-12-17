#!/usr/bin/env bash
set -euo pipefail
# Usage: ANDROID_SDK_ROOT=/path/to/sdk ECJ_JAR=/path/to/ecj.jar ./build.sh
# Native Android SDK build without Gradle or external app dependencies.
: "${ANDROID_SDK_ROOT:?Set ANDROID_SDK_ROOT}"
: "${ECJ_JAR:?Set ECJ_JAR to Eclipse ECJ 3.33.0 or compatible}"
BT="${ANDROID_BUILD_TOOLS:-$ANDROID_SDK_ROOT/build-tools/35.0.0}"
PLATFORM="${ANDROID_PLATFORM_JAR:-$ANDROID_SDK_ROOT/platforms/android-35/android.jar}"
mkdir -p build/gen build/classes build/dex build/tests
"$BT/aapt" package -f -m -J build/gen -M AndroidManifest.xml -S res -I "$PLATFORM"
java -jar "$ECJ_JAR" -1.8 -nowarn -proc:none -bootclasspath "$PLATFORM:$BT/core-lambda-stubs.jar" -d build/classes src/com/katleho/pactv/*.java build/gen/com/katleho/pactv/R.java
find build/classes -name '*.class' > build/classes.list
java -cp "$BT/lib/d8.jar" com.android.tools.r8.D8 --release --min-api 23 --lib "$PLATFORM" --output build/dex @build/classes.list
"$BT/aapt" package -f -M AndroidManifest.xml -S res -I "$PLATFORM" -F build/unsigned.apk
python3 - <<'PY'
import zipfile
with zipfile.ZipFile('build/unsigned.apk','a',compression=zipfile.ZIP_DEFLATED) as z:z.write('build/dex/classes.dex','classes.dex')
PY
"$BT/zipalign" -f -p 4 build/unsigned.apk build/aligned.apk
# Personal sideload certificate. Keep signing/ private for compatible updates.
if [ ! -f signing/pactv.keystore ]; then
 mkdir -p signing
 keytool -genkeypair -keystore signing/pactv.keystore -storepass android -keypass android -alias pactv -keyalg RSA -keysize 2048 -validity 10000 -dname 'CN=PAC TV Personal Build' -noprompt
fi
java -jar "$BT/lib/apksigner.jar" sign --ks signing/pactv.keystore --ks-key-alias pactv --ks-pass pass:android --key-pass pass:android --out PAC-TV-Katleho.apk build/aligned.apk
java -jar "$BT/lib/apksigner.jar" verify --verbose PAC-TV-Katleho.apk
"$BT/zipalign" -c -p 4 PAC-TV-Katleho.apk
java -jar "$ECJ_JAR" -1.8 -nowarn -proc:none -d build/tests src/com/katleho/pactv/Engine.java src/com/katleho/pactv/Link.java tests/*.java
java -cp build/tests com.katleho.pactv.EngineTest
java -cp build/tests com.katleho.pactv.LinkTest
