# `:library:core:system`

## Purpose

Shares Android device and OS details, installed-package queries, version metadata, clipboard writes, the text files a person exports and imports, and installed app launching across Toolkit features and hosts.

## Ownership

- `DeviceInfoRepository` reads Android build and hardware details through `DeviceInfoLocalDataSource`. It keeps the existing Android fallback values for build fields and the ABI lists.
- `InstalledAppsRepository` reads visible packages and launcher information through `InstalledAppsLocalDataSource`. Package lookups run on the injected IO dispatcher. Package visibility rules apply. A missing or unreadable version produces null, and cancellation propagates through launcher lookups.
- `PackageManagerExtensions` selects the package-info overload for the device's Android version. `PackageInfoMappers` keeps the nullable version name and the long version code.
- `ClipboardRepository` writes through the Android clipboard service. It marks sensitive clips, exposes whether Android provides its own confirmation from Android 13 onward, and reports write errors to the caller.
- `DocumentRepository` reads and writes the text of a document a person picked, on the injected IO dispatcher. A write replaces the whole document. Any failure is an `IOException`, whatever the app that provides the document throws, and so is a document that is over the size limit or not UTF-8.
- `Context.openInstalledApp` asks the repository for the API 33+ intent sender and falls back to the launcher intent. It validates the package name, starts the app on the main dispatcher, and returns `AppLaunchResult` so the caller can handle failure.
- `AppSettingsExtensions` provides `Context.openAppInfoSettings(packageName)` with OEM settings fallbacks (`ACTION_APPLICATION_DETAILS_SETTINGS`, `ACTION_APPLICATION_SETTINGS`, `ACTION_MANAGE_APPLICATIONS_SETTINGS`, `ACTION_SETTINGS`) and `Context.openAppNotificationSettings(packageName)` with legacy OEM package extras and fallback to `openAppInfoSettings`. Both reuse `Context.startActivitySafely`, `AppActionConstants`, and `String.isValidPackageName()`.
- `data/validators/PackageNameValidator` holds `String.isValidPackageName()`, the package-name format check that the system actions and host features run before they use a package name.

## Dependencies and host integration

System depends on [core common](../common/README.md) for dispatchers and shared intent helpers. The Toolkit assembly includes `clipboardModule`, `deviceInfoModule`, `documentModule`, and `installedAppsModule`. Hosts can replace any repository by binding its interface after the Toolkit modules. Features map returned values before exposing them through UI state or composable parameters. Host build configuration belongs to common, and the localized About report and GitHub issue fields belong to their features.

## Verification

Run the system unit tests and module boundary checks. The unit tests cover package metadata, package-name validation, app info and notification settings intents and OEM fallbacks, launcher fallback and cancellation, clipboard failures, and reading and replacing documents. Robolectric checks the clipboard sensitivity flag, confirmation behavior, settings intent extras and fallback chains on the relevant Android versions, and exercises device capture. `PackageManagerExtensionsInstrumentationTest` verifies version metadata for an installed package and the result for a missing package on a connected device.
