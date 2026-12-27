# واتساب مباشر (WhatsApp Direct)

Android app (Arabic, RTL) that opens a WhatsApp chat with any phone number
without saving it in contacts, via `https://wa.me/<digits>?text=<message>`.

- Package: `com.mohamed.whatsappdirect`, version 1.1 (code 2)
- minSdk 26 (Android 8.0+), targetSdk 35
- «فتح باستخدام» selector: واتساب العادي (com.whatsapp) / واتساب الأعمال
  (com.whatsapp.w4b) / اسألني كل مرة (system chooser, the default). The
  choice is remembered in SharedPreferences; if the chosen app is not
  installed, an Arabic toast explains and the generic wa.me link opens.
- No permissions, no ads, no tracking. Plain Java Activity, no AndroidX/Gradle.
- Final APK: `~/workspace/your_files/WhatsAppDirect.apk`

## Rebuild
`./build.sh` — uses the bundled Temurin JDK 17 + Android build-tools 34 /
platform 35 under `tools/` (aapt2 + javac + d8 + zipalign + apksigner).

## Signing — important
Signed with the self-signed keystore `release.keystore` in this folder.
Future updates must be signed with the **same key**, otherwise Android will
refuse to install them over this version. Keep the keystore safe.

## Tests
Number normalization unit tests: compile `PhoneNormalizer.java` +
`test/TestMain.java` with javac and run `TestMain` (18 cases, all passing).
