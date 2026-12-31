# Build and verify

Use Linux with JDK 21 (java and keytool), Bash, Python 3, OpenSSL, standard GNU tools, Android SDK Platform 35 and Build Tools 35.0.0. Point ANDROID_HOME at the SDK. No Gradle download or signing secret is needed for the direct build.

```sh
bash build-local.sh
```

The script verifies the four vendored libraries and license copies, runs the four JVM test programs, compiles Java 17 and signs out/Veylfin-local.apk with a locally generated key. Keep out/test.p12 and out/secret private. Never distribute out/ or build a public release with the ephemeral CI key. A local APK has a different signature and cannot update the official release. Android Studio project files are also provided. The direct script is the tested build path.

## Dependencies

Shizuku API 13.1.5 is distributed under MIT. The JARs are unchanged classes.jar files from the api, shared, provider and aidl AARs. See [upstream source](https://github.com/RikkaApps/Shizuku-API) and [MIT text](app/libs/LICENSE). To compare the binaries to Maven Central, run from the project root in Bash with curl and unzip installed.

```bash
set -eu
tmp=$(mktemp -d)
for name in aidl api provider shared; do
  url="https://repo.maven.apache.org/maven2/dev/rikka/shizuku/$name/13.1.5/$name-13.1.5.aar"
  curl -fsSL "$url" -o "$tmp/$name.aar"
  unzip -p "$tmp/$name.aar" classes.jar | cmp - "app/libs/$name.jar"
done
sha256sum -c app/libs/SHA256SUMS
```

## Verify a distributed APK

Download `Veylfin-0.8.2-alpha.2.apk` from the [0.8.2-alpha.2 release](https://github.com/nking91/Veylfin/releases/tag/v0.8.2-alpha.2). The root `SHA256SUMS` records that APK's published SHA-256 digest. Put the matching APK and checksum file in the same directory and run:

```sh
sha256sum -c SHA256SUMS
"$ANDROID_HOME/build-tools/35.0.0/apksigner" verify --verbose --print-certs Veylfin-0.8.2-alpha.2.apk
```

For an older or newer release, use its own published checksum and replace the filename in the signature command. Compare the signer SHA-256 against a previously trusted copy. The Veylfin release certificate fingerprint is
`bcde04eb040e6c21d5a697ab9821fde0710983501e1e462dfd2ef2762fa506d5`.
The certificate subject is CN=PrivacyControlPreview. Renaming the app does not change its certificate. Local builds have a different signing identity.

The application ID remains `local.privacy.control.preview`. Release 0.8.2-alpha.2 uses version code 47. Match the Gradle and build-local.sh version fields when updating.

## Verify the Shizuku sources

The four original 13.1.5 source JARs in third-party/shizuku come from the same Maven Central path as the AARs above, using the suffix -13.1.5-sources.jar. These archives include generated Java for Binder interfaces. They are outside the app classpath. To compile them together and compare class names from the project root, use Bash on Linux. AndroidX annotations are used for compilation only. Byte identity is not expected across compilers.

```bash
set -euo pipefail
tmp=$(mktemp -d)
(cd third-party/shizuku && sha256sum -c SHA256SUMS)
curl -fsSL https://dl.google.com/dl/android/maven2/androidx/annotation/annotation/1.3.0/annotation-1.3.0.jar -o "$tmp/annotation.jar"
echo "97dc45afefe3a1e421da42b8b6e9f90491477c45fc6178203e3a5e8a05ee8553  $tmp/annotation.jar" | sha256sum -c -
for src in third-party/shizuku/*-sources.jar; do
  unzip -qo "$src" '*.java' -d "$tmp/src"
done
find "$tmp/src" -name '*.java' > "$tmp/list"
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -cp "$ANDROID_HOME/platforms/android-35/android.jar:$tmp/annotation.jar" -d "$tmp/classes" @"$tmp/list"
diff <(cd "$tmp/classes" && find . -name '*.class' | sed 's@^./@@' | sort) <(for f in app/libs/*.jar; do unzip -Z1 "$f" | grep '\.class$'; done | sort)
```
