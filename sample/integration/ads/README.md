# `:sample:integration:ads` Logic Graph

## Purpose

Centralizes the Ad configuration for the sample app, bridging specific Ad Unit IDs to the App
Toolkit's Ad infrastructure. This module serves as an integration layer between the sample app's
logic and the toolkit's advertising components.

## Owns

- `adsIntegrationModule`, which defines the `AdsConfig` instances for library surfaces (Bottom Nav,
  Help, Support and no-data states).
- `AdsConstants`, the sample's release ad unit IDs, and `nativeAdUnitIdForBuild` and
  `appOpenAdUnitIdForBuild` in `data/transformers`, which pick the Toolkit's test units in debug
  builds.
- The sample app's AdMob application ID and the manifest meta-data that publishes it to the merged
  application manifest.

## Depends on

- [`:library:apptoolkit`](../../../library/apptoolkit/README.md) for the `AdsConfig` model and
  `AdsQualifiers`.

## Used by

- `:sample:app` to compose the DI graph and to resolve `AdsConstants.APP_OPEN_UNIT_ID` for the build.
- `:sample:feature:tiles`, for its three overview placements. More apps and its details are ad-free.
- Various features in the sample app via the library's Ad components (which inject the `AdsConfig`
  provided here).

## Flow chart

```mermaid
flowchart TD
    App[":sample:app"] -->|initializes Koin| Module[adsIntegrationModule]
    Module --> Configs[AdsConfig instances]
    Config2[Bottom Nav AdsConfig] -.->|reserved for| Banner["the graph's banner slot"]
    Configs --> ToolkitAds[":library:integration:ads"]
```

## Architectural decisions

- **Advertising ownership**: Ad unit IDs and placement qualifiers are maintained in this integration module and mapped to library contracts here.
- **Qualifier-based Injection**: Uses Koin's `named` qualifiers to provide different ad
  configurations for different UI contexts.

## Manifest contribution

This sample-specific integration module contributes the
`com.google.android.gms.ads.APPLICATION_ID` meta-data and its `ad_mob_app_id` resource to the final
sample APK. The toolkit's `AdMobAppIdDataSource` reads that value from the merged manifest. Keeping
the
pair here places all of the sample's advertising configuration in one module; the reusable
`:library:integration:ads` module still provides no publisher identity or fallback value.

## Public contracts

The module binds seven placements: general native, no-data, bottom navigation, Help, Support, Apps
List, and App Details. `AdsIntegrationModuleTest` resolves every qualifier and rejects blank unit
IDs, while the app graph test verifies this module is part of runtime composition. The sample keeps
the bottom navigation ad configuration and the shell's banner registration, with `enabled = false`
at the call site. The Toolkit's bottom-bar native ad requires explicit host opt-in; see the
[placement warning and Google links](../../../library/integration/ads/README.md#placement-warning-and-explicit-opt-in).
