# `:sample:baselineprofile`

Generates the sample application's baseline and startup profiles and measures cold startup, Quick Tools scrolling, and workspace navigation. This is a standalone Android test APK targeting `:sample:app`; it contributes no production code or runtime dependency to the application or library.

## Journeys

- Cold startup to the Quick Tools catalog, included in the startup profile.
- Catalog scrolling in both directions, included only in the baseline profile.
- The Bubble Level sheet, included only in the baseline profile.
- The Measure and Play & Decide tabs, opening and closing the Unit converter, Decision Wheel and Bell sheets, included only in the baseline profile.
- Universal tool search and the Paint Chips and App Icons widget links, included only in the baseline profile.
- Settings and its Display page from the navigation drawer, included only in the baseline profile.
- Cold-start benchmarks with compilation disabled and with the packaged profile required.
- Catalog scrolling, workspace navigation and Bubble Level frame timings with and without the packaged profile.

The generator and scrolling benchmark share `AppJourneys.kt`. The target package is the released `applicationId`, not the app's namespace. Select English, finish onboarding and any consent dialogs, and leave Quick Tools as the startup page with an empty search before running. Tests fail if that precondition is missing, rather than recording setup screens as the catalog journey. The tool journeys use workspace and card tags and close the sheet through its tagged button. Keep the same catalog, ad settings, animation settings and device configuration when comparing measurements.


## Coverage audit

The existing manual profiles have 96 rules in total. Release bytecode matched the broad navigation and shell package patterns, but those patterns also select code outside startup. Core UI's recursive screen and composition rules have the same issue. The design system has 22 unmatched class patterns out of 60, core UI has eight out of 21, and theme has four out of 11. Most are old Kotlin lambda or Compose singleton names, such as `AppThemeKt$**`, `ComposableSingletons$SupportMenuActionKt**`, and `ComposableSingletons$SeasonalThemeOverlayKt**`. Every exact class reference in the five fallbacks still resolves in its recorded package. Run `auditBaselineProfiles` for current counts and examples. The legacy sample profiles each have 61,011 rule targets and were committed with identical contents. That capture contains 26 design system classes, 84 core UI classes and seven theme classes outside their manual patterns. It also contains four obsolete core UI method signatures in `ScreenStateHandlerKt` and `StateSlot`. These counts describe the saved capture and will change with fresh collection.

The cold launch and shell journeys are coverage candidates for `:library:apptoolkit` (Koin and graph assembly), common, system, DataStore, design system, core UI, telemetry, navigation and shell. Core network can contribute when the sample initializes its client or executes a request.

Display and Settings are exercised directly. Theme can contribute through the seasonal overlay. Startup and onboarding may contribute shared graph or state checks, but the prepared target skips their first-run screens. About, Advanced, Changelog, Developer, Diagnostics, FAQ, Issue Reporter, Licenses, Permissions, Privacy and Support may contribute registrations or settings-list code. Their screens are outside these journeys.

Ads, Consent, Firebase, Play services metadata, Review and Update may contribute startup or app lifecycle code, depending on local configuration. Billing's purchase flow is outside these journeys. A module only receives a staged profile when the saved collection contains rules for its own compiled code.

## Generate and validate profiles on Windows

Run these commands from the repository root with the project's Android SDK and Java 21 available. Connect exactly one authorized Android device or emulator and confirm it with `adb devices -l`. Use API 33 or newer for collection without root. API 28 to 32 requires root. Use a portrait phone configuration and English app text.

Install the debug-signed collection target once to prepare its app data.

```powershell
adb devices -l
.\gradlew.bat :sample:app:installNonMinifiedRelease --console=plain
```

Open the app and complete onboarding and any consent prompts. Select Quick Tools as the startup page, return to its first section and clear any search. Keep the device unlocked. If a differently signed build of the same application ID is installed, use a dedicated test device or user profile with the debug-signed target installed.

Run the AndroidX generator explicitly.

```powershell
.\gradlew.bat :sample:app:generateReleaseBaselineProfile "-Pandroid.testInstrumentationRunnerArguments.androidx.benchmark.enabledRules=BaselineProfile" "-Pandroid.injected.androidTest.leaveApksInstalledAfterRun=true" --console=plain
```

The plugin writes `baseline-prof.txt` and `startup-prof.txt` under `sample/app/src/release/generated/baselineProfiles/`. Only the cold Quick Tools launch sets `includeInStartupProfile = true`. The two post-startup collectors explicitly opt out. The pre-existing committed pair has identical contents. If a fresh run still yields identical files, inspect the instrumentation results for all three collectors and the startup output before using either file.

### Stage and validate library profiles

These Gradle tasks work offline from the device after collection.

```powershell
.\gradlew.bat auditBaselineProfiles --console=plain
.\gradlew.bat distributeLibraryBaselineProfiles validateGeneratedBaselineProfiles --console=plain
```

AndroidX supports attaching the same producer to library consumers and filtering by package or class. App Toolkit uses one sample consumer and a separate distribution task so the libraries' Gradle graphs stay independent of the test APK and sample target. Package filters would also need exclusions for shared prefixes. Distribution resolves exact class descriptors and method signatures against each release AAR's own `classes.jar`. This includes Kotlin file classes and Compose-generated classes present in bytecode. App-build generated resource classes and D8 synthetic classes or lambda methods that are absent from the AAR stay in the sample profile. Sample and dependency classes have no library owner and stay in the sample profile.

The tasks inspect every production Android library AAR, including the root `:library:apptoolkit` artifact. `:library:core:testing` is excluded. They report the executed rule count for every module. The five existing fallback owners (design system, core UI, navigation, shell and theme) must have coverage before staging can succeed. Other modules produce a file only when their code was exercised. A failure identifies stale Toolkit targets, malformed or duplicate rules, missing files, or a startup profile that is not a proper subset of the baseline by rule target.

Use the staged files in `build/baseline-profiles/library/**/src/main/baseline-prof.txt` for the replacement review. Each path is relative to the repository root after removing `build/baseline-profiles/`. Review rule counts and the five existing fallbacks before copying the verified files to their matching module paths. Apply and commit those replacements in the local generation stage. Ordinary release builds read the saved `src/main/baseline-prof.txt` files through AGP.

When the staged profiles are ready to promote, copy them from PowerShell and review the resulting source changes.

```powershell
$stage = (Resolve-Path build/baseline-profiles).Path
Get-ChildItem -LiteralPath $stage -Filter baseline-prof.txt -File -Recurse | ForEach-Object {
    $relative = $_.FullName.Substring($stage.Length + 1)
    Copy-Item -LiteralPath $_.FullName -Destination (Join-Path (Get-Location) $relative)
}
git status --short -- library
```

### Verify release packaging

Run this before and after applying the staged replacements.

```powershell
.\gradlew.bat verifyReleaseProfileArtifacts checkModuleBoundaries --console=plain
```

Gradle builds the release AARs, APK and AAB through AGP's artifact providers. The verification checks the library AAR entries against their saved profile rules, requires an R8 mapping, and checks the compiled ART profile and metadata in the APK and AAB. It reports the uncompressed profile size against the 1.5 MB limit. R8 rewriting and DEX layout are performed by the normal optimized sample release pipeline. Use the benchmarks below to measure the effect on a device.

For a rule-level check against the optimized APK, put [Profgen CLI](https://developer.android.com/topic/performance/baselineprofiles/manually-create-measure) on `PATH` and run the strict DEX compatibility check.

```powershell
$apk = Get-ChildItem sample/app/build/outputs/apk/release -Filter *.apk | Select-Object -First 1
$mapping = 'sample/app/build/outputs/mapping/release/mapping.txt'
$inspection = New-Item -ItemType Directory -Force build/profile-inspection
$binary = Join-Path $inspection.FullName 'baseline.prof'
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [IO.Compression.ZipFile]::OpenRead($apk.FullName)
try {
    [IO.Compression.ZipFileExtensions]::ExtractToFile($zip.GetEntry('assets/dexopt/baseline.prof'), $binary, $true)
} finally {
    $zip.Dispose()
}
profgen dumpProfile --profile $binary --apk $apk.FullName --map $mapping --strict true --output (Join-Path $inspection.FullName 'baseline-prof.txt')
```

The release tasks use the saved profiles and need no attached device. The collection target disables unified optimization and uses debug signing. Release signing and optimization use the regular application configuration.

## Measure

Use a physical device for timing comparisons. After generating the profiles, run:

```powershell
.\gradlew.bat :sample:baselineprofile:connectedBenchmarkReleaseAndroidTest "-Pandroid.testInstrumentationRunnerArguments.androidx.benchmark.enabledRules=Macrobenchmark" "-Pandroid.injected.androidTest.leaveApksInstalledAfterRun=true"
```

Results and Perfetto traces are under this module's `build/outputs` directory. Emulator runs can validate generation and navigation, but do not establish performance gains. No benchmark error suppression is configured.
