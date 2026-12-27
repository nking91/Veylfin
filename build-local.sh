#!/usr/bin/env bash
set -euo pipefail
umask 077
cd "$(dirname "$0")"
python3 tools/check-release.py
sha256sum -c app/libs/SHA256SUMS
(cd third-party/shizuku && sha256sum --quiet -c SHA256SUMS)
sha256sum --quiet -c ARTWORK.sha256
cmp LICENSE app/src/main/assets/legal/GPL-3.0.txt
cmp NOTICE app/src/main/assets/legal/NOTICE.txt
cmp app/libs/LICENSE app/src/main/assets/legal/Shizuku-MIT.txt
mkdir -p out
cd out
B="${ANDROID_HOME:?}/build-tools/35.0.0"
A="$ANDROID_HOME/platforms/android-35/android.jar"
S=../app/src/main
J=local/privacy/control
mkdir -p gen classes tests
find classes gen tests -name "*.class" -delete
rm -f res.zip classes.dex raw.apk aligned.apk
java -m jdk.compiler/com.sun.tools.javac.Main -source 17 -target 17 -d tests \
  "$S/java/$J"/{UiLanguage,SetupFlow,Policy,ProfilePolicy,DnsProfile,DnsState,NetworkPolicy,LogText,Place,PauseRule,FixPolicy}.java \
  "$S/../test/java/$J"/*.java
for suite in PolicyTest NetworkTest SetupTest LanguageTest; do
    java -cp tests "local.privacy.control.$suite"
done
sed 's/<manifest /<manifest package="local.privacy.control.preview" android:versionCode="47" android:versionName="0.8.2-alpha.2" /' $S/AndroidManifest.xml >AndroidManifest.xml
"$B"/aapt2 compile --dir $S/res -o res.zip
"$B"/aapt2 link -A $S/assets -I "$A" --manifest AndroidManifest.xml --min-sdk-version 29 --target-sdk-version 35 --custom-package local.privacy.control --java gen -o raw.apk res.zip
java -m jdk.compiler/com.sun.tools.javac.Main -source 17 -target 17 -classpath "$A:$S/../../libs/api.jar:$S/../../libs/aidl.jar:$S/../../libs/shared.jar:$S/../../libs/provider.jar" -d classes gen/$J/R.java $S/java/$J/*.java
"$B"/d8 --lib "$A" --min-api 29 --output . classes/$J/*.class $S/../../libs/*.jar
python3 -c "import zipfile;zipfile.ZipFile('raw.apk','a').write('classes.dex')"
"$B"/zipalign -f 4 raw.apk aligned.apk
if ! test -f test.p12; then
[ ! -e secret ] || { echo "Existing password file without signing key"; exit 1; }
umask 077
openssl rand -hex 24 >secret
keytool -genkeypair -keystore test.p12 -alias veylfin-local -keyalg RSA -keysize 3072 -validity 3650 -storepass:file secret -dname "CN=Veylfin Local"
fi
OUT=Veylfin-local.apk
"$B"/apksigner sign --ks test.p12 --ks-pass file:secret --out "$OUT" aligned.apk
"$B"/apksigner verify --verbose --print-certs "$OUT"
"$B"/aapt dump badging "$OUT"|sed -n '1,16p'
sha256sum "$OUT"
