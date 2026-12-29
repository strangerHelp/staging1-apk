# StrangerHelp Android

Native Kotlin / Jetpack Compose client for the StrangerHelp hyperlocal task marketplace.
The app uses the production API at `https://strangerhelp.com/` and persists offline data with Room.

## Build

Use JDK 17 or newer, Android SDK 36, and the checked-in Gradle wrapper.

```powershell
./gradlew.bat :app:assembleDebug :app:testDebugUnitTest --max-workers=2
```

The debug build uses Android's standard local debug keystore. Do not commit keystores,
passwords, local SDK paths, generated Gradle/Kotlin caches, or build outputs.

For a signed release, set these process environment variables from your existing local
upload-key configuration:

- `STRANGERHELP_KEYSTORE`: absolute path to the upload keystore
- `STRANGERHELP_STORE_PASSWORD`
- `STRANGERHELP_KEY_ALIAS`
- `STRANGERHELP_KEY_PASSWORD`

```powershell
./gradlew.bat :app:assembleRelease :app:bundleRelease --max-workers=2
python scripts/check_native_alignment.py app/build/outputs/apk/release/app-release.apk
```

The release APK is in `app/build/outputs/apk/release/`; the Play bundle is in
`app/build/outputs/bundle/release/`. Play re-signs the bundle with its app signing key.
The upload key and the Play app signing certificate are different certificates.

## Startup regression check

Always test the optimized release APK: a debug APK does not exercise R8 removal.
With a booted Android emulator and a compatible existing test installation:

```powershell
./scripts/Test-ReleaseStartup.ps1 -Apk app/build/outputs/apk/release/app-release.apk
```

The existing 1.0.3 release was reproduced crashing before `Application.onCreate` with
`NoSuchMethodException: androidx.work.impl.WorkDatabase_Impl.<init>()`. The release
rules now explicitly retain Room's generated WorkManager database implementation.

## Version 1.0.5 (7)

- Preserve generated Room constructors required during WorkManager initialization.
- Update CameraX to 1.4.2 for 16 KB native library alignment; target Android 15.
- Initialize native maps when a map is needed; avoid blocking fresh launch on a session request.
- Apply system-bar insets and explicit dynamic receiver flags on modern Android.
- Refresh the welcome and home screens with Browse Tasks as a primary action.
- Default task browsing to all locations; reset clears the search, category, sort, priority and location.
- Remove bundled sample listings from the live feed; retain genuine cached results for offline use.
- Handle Kotlin wildcard string lists and mixed JSON array entries in the Gson adapter.
- Keep signing inputs outside Git and include portable build/test tooling.

Android App Links are associated through the website's `/.well-known/assetlinks.json`.
A verified domain does not itself test the app's runtime navigation on every device.
