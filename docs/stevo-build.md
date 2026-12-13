# Stevo Notes: build and signing

The GitHub Actions workflow builds a debug preview by default (package com.manstevo.xnotes.debug). It is Android-signed by Gradle but the ephemeral runner's debug certificate can change between builds. Use this only for testing, not permanent notes. Back up notes before uninstalling any preview.

For durable personal releases (package com.manstevo.xnotes), create a private Android signing keystore on your own trusted computer, retain an encrypted backup, and configure GitHub repository Actions secrets: STEVO_KEYSTORE_B64, STEVO_STORE_PASSWORD, STEVO_KEY_ALIAS, STEVO_KEY_PASSWORD. Use Java properties-safe passwords (letters and digits, generated with sufficient randomness); never paste the secret values into chat, commit them, or publish the keystore. Store the same certificate for every personal release. The workflow verifies APK signatures and uploads the APK and SHA256SUMS.txt for seven days. GitHub may require enabling Actions for a fork. Review workflow changes before providing secrets. No upstream private signing key is used.

Example keystore generation (JDK keytool, prompts for password):
```sh
keytool -genkeypair -v -keystore stevo.jks -storetype PKCS12 -alias stevo -keyalg RSA -keysize 3072 -validity 10000
```
Keep the keystore outside the checkout. Encode its bytes using base64 locally, then add the value as the STEVO_KEYSTORE_B64 repository secret. Do not share or display the result publicly. For PKCS12, use the same key and store password.

To install a built artifact, open this repository's Actions tab, select a successful Build Stevo Notes APK run, download the Stevo-Notes-APK artifact, extract the ZIP and open the APK on Android. Preview and release are separate applications. A preview signed with a different key cannot update a previous preview without uninstalling it. No build is considered successful until the run and signature verification succeed.
