# Permanent signing for this fork

This fork's release builds are signed with one permanent release key, so
every build from this repository installs as an update over the previous
build from this repository. The key is not in the repository. It lives in
this repository's GitHub Actions secrets and in the owner's offline backup.

`app/build.gradle.kts` already supports this: when a gitignored
`keystore.properties` exists at the repository root, the release build is
signed with the key it names. Without that file the release APK is
unsigned, which is how F-Droid's reproducible build works. The
`.github/workflows/signed-release.yml` workflow writes that file on the
runner from secrets, builds, verifies the signature, uploads the APK as a
workflow artifact, and deletes the key from the runner.

## One-time setup (owner only)

Generate the key once, on your own computer. Never commit the keystore or
its passwords, and never send them to anyone. The certificate is public in
every APK, so keep personal details out of it.

```bash
keytool -genkeypair -v \
  -keystore xnotes-release.jks \
  -alias xnotes \
  -keyalg RSA -keysize 4096 \
  -validity 10000 \
  -dname "CN=manstevo"
```

Use long passwords made of letters and digits only. The passwords are
written into a Java properties file on the runner, and characters such as
a backslash would need escaping there.

Back up `xnotes-release.jks` and both passwords in two separate places
you control, for example a password manager and an offline copy. If the
key is lost, no future build can update an installed copy of this fork:
the app would have to be uninstalled and reinstalled, which removes its
app data. There is no way to recover or replace a lost signing key.

Record the public fingerprints, which are safe to share:

```bash
keytool -list -v -keystore xnotes-release.jks -alias xnotes
```

The SHA-256 fingerprint identifies this fork's signer. The SHA-1
fingerprint is the one Google asks for when an Android OAuth client is
registered for Google sign-in or Drive sync, if you use your own Google
Cloud project for that.

Encode the keystore as one line of base64:

```bash
# Linux
base64 -w0 xnotes-release.jks > xnotes-release.jks.b64
# macOS
base64 -i xnotes-release.jks -o xnotes-release.jks.b64
```

```powershell
# Windows PowerShell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("xnotes-release.jks")) |
  Set-Content -NoNewline xnotes-release.jks.b64
```

Then add four repository secrets under
**Settings → Secrets and variables → Actions → New repository secret**:

| Secret | Value |
|---|---|
| `ANDROID_KEYSTORE_BASE64` | The contents of `xnotes-release.jks.b64` |
| `ANDROID_KEYSTORE_PASSWORD` | The keystore password |
| `ANDROID_KEY_ALIAS` | `xnotes` |
| `ANDROID_KEY_PASSWORD` | The key password |

Delete the `.b64` file afterwards. It is the key, just encoded.

## Building a signed APK

Run the **Signed release APK** workflow from the Actions tab, or push a
`v*` tag. The signed APK is attached to the finished run as the
`xnotes-signed-release-apk` artifact. The workflow fails before building
if any secret is missing, and verifies the APK signature with
`apksigner` before uploading it.

## What this signature does and does not do

- Builds from this fork update each other in place, keeping app data.
- This fork's signature is different from the upstream, F-Droid and
  Google Play signatures, and the application ID is the same
  (`com.xnotes`). Android will not install this fork's build over an
  upstream build, or the reverse. Switching means uninstalling first,
  which removes app data, so export or back up notes first. Notes kept
  in a folder you chose outside the app's own storage are files in that
  folder; check where yours are before uninstalling anything.
- Anyone with the keystore and passwords can sign builds that Android
  accepts as updates to this fork. Treat them like a password, because
  they are one.
