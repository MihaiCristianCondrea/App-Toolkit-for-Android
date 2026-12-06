# `:library:feature` Logic Graph

## Purpose

Acts as the implicit Gradle parent for user-facing AppToolkit feature modules. It is an
organizational container, not a runtime artifact.

## Owns

Grouping for the 16 feature modules, each described in its own README:

- [`about`](about/README.md): the About screen with host, App Toolkit and Google Play services
  metadata, tap-to-copy and the version-tap easter egg.
- [`advanced`](advanced/README.md): the advanced settings page with the bug report entry, app
  storage settings and the unlocked developer options entry.
- [`changelog`](changelog/README.md): changelog retrieval and the sheet that renders it.
- [`developer`](developer/README.md): the developer options page, the shell's runtime overrides
  and state readout.
- [`diagnostics`](diagnostics/README.md): the usage and diagnostics switch and the analytics and
  advertising consents, on a settings page and an onboarding page.
- [`display`](display/README.md): the display settings page with the person's own display
  preferences.
- [`faq`](faq/README.md): the host's FAQ with contact, feedback and review actions. It replaced
  `help` in 3.0.0.
- [`issuereporter`](issuereporter/README.md): device and report capture, submitted as a GitHub
  issue.
- [`licenses`](licenses/README.md): the open-source licenses page and its AboutLibraries metadata.
- [`onboarding`](onboarding/README.md): the first-launch onboarding flow, with theme choice and
  completion persistence.
- [`permissions`](permissions/README.md): a localized explanation of the permissions a host uses.
- [`privacy`](privacy/README.md): the privacy and legal page with policy links and the
  destinations reached from it.
- [`settings`](settings/README.md): the settings list and search, built from the host's
  `SettingsLocalDataSource` and every page's `SettingsSearchDataSource`. The one shared feature
  capability other features may depend on.
- [`startup`](startup/README.md): the first start screen, asking for runtime permissions and the
  consent form before onboarding.
- [`support`](support/README.md): the donation page and its purchases through the billing
  integration.
- [`theme`](theme/README.md): the theme settings page and the seasonal themes.

## Does not own

- Feature contracts or implementations; each child feature owns its complete current UI/domain/data
  slice.
- Cross-feature composition, owned by `:library:apptoolkit` and the host application.

## Depends on

No internal Gradle modules.

## Used by

No internal module declares a dependency on `:library:feature`; consumers select child feature
modules.

## Flow chart

No feature depends on another. A feature opens a sibling's page through a `:library:navigation`
key, and shares data or behavior through a contract a core module owns. `:library:apptoolkit`
registers every page and binds the Koin modules.

```mermaid
flowchart TD
    Parent[":library:feature implicit parent"] -.->|groups| Children["16 feature modules"]
    Host[":library:apptoolkit and the host"] -->|"toolkitScreens() and Koin modules"| Children
    Host -->|"drawer Updates entry"| Changelog["changelog: ChangelogDialog"]

    subgraph Keys[":library:navigation keys"]
        HelpKey[HelpScreen]
        LicensesKey[LicensesScreen]
        DeveloperKey[DeveloperOptionsScreen]
        ThemeKey[ThemeSettingsScreen]
        PrivacyTargets["DiagnosticsSettingsScreen, PermissionsScreen, AdsSettingsScreen"]
        OnboardingKey[OnboardingScreen]
    end

    Settings[settings] --> HelpKey
    About[about] --> LicensesKey
    Faq[faq] --> LicensesKey
    Advanced[advanced] --> DeveloperKey
    Display[display] --> ThemeKey
    Privacy[privacy] --> PrivacyTargets
    Startup[startup] --> OnboardingKey

    HelpKey -->|"page registered by"| Faq
    LicensesKey -->|"page registered by"| Licenses[licenses]
    DeveloperKey -->|"page registered by"| Developer[developer]
    ThemeKey -->|"page registered by"| Theme[theme]
    PrivacyTargets -->|"pages registered by"| Registrants["diagnostics, permissions, :library:integration:ads"]
    OnboardingKey -->|"start screen registered by"| Onboarding[onboarding]

    Advanced -->|"IssueReporterSheet from Koin"| Sheet[":library:core:ui IssueReporterSheet"]
    Reporter[issuereporter] -->|binds| Sheet
    About -->|"records the unlock"| Seasonal[":library:core:datastore SeasonalThemeRepository"]
    Theme -->|reads the unlock| Seasonal
    Searchable["about, advanced, display, privacy, theme"] -->|"bind a SettingsSearchDataSource"| Settings
    Permissions[permissions] -->|"draws SettingsConfig"| Settings
```

## Architectural decisions

- Each child owns its current UI/data/domain slice; the parent contributes no runtime code.
- Features do not depend on each other: `ModuleBoundariesPlugin` rejects a `:library:feature:*`
  dependency on a sibling. A feature reaches a sibling's page through a `:library:navigation` key
  and shares behavior through a contract owned by a core module, so each feature builds and ships
  on its own. New shared contracts should stay with their true owner.
- The exception is a shared feature capability, listed in the plugin's
  `SHARED_FEATURE_CAPABILITIES`: today only `:library:feature:settings`, whose data source contracts
  the settings pages implement. A feature may depend on it explicitly. The capability depends on no
  feature, so no cycle can form, and the plugin flags a dependency on it that no main source uses.
- Destination aggregation remains in `:library:apptoolkit` so this parent never becomes a service
  locator or umbrella dependency.

## Public contracts

No runtime contracts are exposed.

## Internal implementations

There is no implementation; this is an implicit Gradle hierarchy node.

## Current risks

Features are coupled through shared navigation keys and core contracts instead of Gradle edges.
Renaming or removing a key in `:library:navigation`, or changing a shared contract such as
`IssueReporterSheet` or `SeasonalThemeRepository`, ripples into every feature that opens or
implements it, and no feature build file shows that link. A change to `SettingsSearchDataSource`
does show: each contributing feature declares its dependency on `:library:feature:settings`.
