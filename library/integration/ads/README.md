# `:library:integration:ads` Logic Graph

## Purpose

Owns ad enablement settings and Google Mobile Ads integration UI used by AppToolkit hosts.

## Owns

- Ads settings event builders and keys in `ui/analytics/AdsSettingsAnalytics.kt`.
- `di.adsIntegrationModule()` binds `AdsPreferencesDataSource`, `AdsSdkInitializer` (`DefaultAdsSdkInitializer`), `AppOpenAdController`, `AppOpenAdLauncher`, `AdsSettingsRepository`, `AdsSettingsViewModel`, `AdLoadReporter`, and the `NoDataAdContent` that `NoDataScreen` shows. The main toolkit module composes it; hosts supply their placement configuration and foundation providers.
- The ad rendering primitives, in `ui/views` by kind:
  - `banners`: `AdBanner`.
  - `nativeads`: `NativeAdSlot`, `TitledNativeAd`, `BottomAppBarNativeAdBanner`, `NoDataNativeAdCard`, `NativeAdCache` and the renderer.
  - `nativeads/templates`: the Android View templates a host can reuse in its own factory: `NativeAdViewFactory`, `DefaultNativeAdViewFactory`, `NativeAdViewHolder`, the view and drawable builders, and `AspectRatioFrameLayout`.
  - `settings`: the ads settings list. `debug`: `AdSlotDebugPlaceholder`.

  Their models (`AdsConfig`, `NativeAdPresentation`, `NativeAdStyle`, `NativeAdPalette`, `NativeAdSlotState`) in `ui/models`; `AdSlotLoadException` and `AdSlotNotRequestedException` in `ui/exceptions`; and `AdLoadReporter` in `ui/analytics`.
- `LocalAdsEnabled`, `LocalNativeAdLoaderClient` and `LocalNativeAdViewFactory` in `ui/compositions`.
- The composables that observe state, in `ui/effects`: `rememberNativeAd` and `rememberNativeAdState`, which load an ad for as long as they are composed, and `rememberAdsEnabled`, which follows `AdsSettingsRepository.adsEnabled` unless `LocalAdsEnabled` provides a value, and stays off without a bound repository.
- Remote SDK boundaries in `data/remote`: `AdsSdkInitializer`, `DefaultAdsSdkInitializer`, `AdsSdkState` (the SDK readiness the ad slots wait for), and `NativeAdLoaderClient`.
- `DebugAdsConstants` in `data/constants`, the ad unit selectors (`bannerAdUnitId`, `nativeAdUnitId`, `appOpenAdUnitId`) in `data/transformers`, and the `AdsQualifiers` Koin names in `di/constants`.
- The `sponsored_ad_label_plain` disclosure string and its translations.
- Ads settings repository, ViewModel and screen, and `adsSettingsScreen()`, the registration of `AdsSettingsScreen` (opened from the privacy page).
- `AppOpenAdController` in `ui/controllers` coordinates App Open ad loading, expiration, display, and lifecycle state, delegating SDK initialization to `AdsSdkInitializer`.
- `AppOpenAdLauncher` in `ui/launchers` decides when the app has been returned to and asks the controller for the ad.
- `OnShowAdCompleteListener`, called once an app-open ad closes, fails to show, is skipped, is concurrently requested, or is unavailable.
- App-open ad lifecycle; the `INTERNET`, `ACCESS_NETWORK_STATE`, and `AD_ID` permissions required by the SDK; and default Mobile Ads initialization/loading metadata.

## Does not own

- Consent acquisition, owned by `:library:integration:consent`.
- One-screen ad cards, owned by the features that draw them. See [Where an ad placement lives](#where-an-ad-placement-lives).
- Host ad-unit IDs and host-specific ad policies, owned by the host/common configuration.

## Depends on

- [`:library:core:common`](../../core/common/README.md) for `AdMobAppIdDataSource` and the diagnostics and build info contracts.
- [`:library:core:datastore`](../../core/datastore/README.md) for persisted ads enablement.
- [`:library:core:ui`](../../core/ui/README.md) for screen contracts, reusable Compose UI, and the `NoDataAdContent` contract this module binds.
- [`:library:integration:consent`](../consent/README.md) for the privacy options form the ads settings screen opens. The ad slots do not read consent.
- The Google Mobile Ads SDK, declared with `api` because the public ad views and models expose its types (`NativeAd`, `NativeAdView`, `AdSize`).

## Used by

- `:sample` and `:library:apptoolkit`.
- [`:library:feature:faq`](../../feature/faq/README.md) and [`:library:feature:support`](../../feature/support/README.md) for their native ad cards.

## Flow chart

```mermaid
flowchart TD
    Settings[AdsSettingsScreen] --> VM[AdsSettingsViewModel]
    VM --> Repo[AdsSettingsRepository]
    VM -->|privacy options form, row shown only when UMP requires it| Consent[ConsentRepository]
    Repo -->|persist display and reduce settings| Store[AdsPreferencesDataSource]
    Store --> Manager[AppOpenAdController]
    Manifest[Host manifest AdMob application ID] --> Id[AdMobAppIdDataSource]
    Id --> Initializer[DefaultAdsSdkInitializer]
    UMP[ConsentRepository.canRequestAds] --> Manager
    Manager -->|when ads enabled and UMP allows| Initializer
    Initializer --> Gate{Valid ID?}
    Gate -->|no| Disabled[SDK remains not ready]
    Gate -->|yes, once per process| SDK[Google Mobile Ads]
    SDK --> Ready[AdsSdkState.isReady]
    Store --> Slot[Compose ad slot]
    Ready --> Slot
    Slot -->|enabled and ready| Request[Banner / native / app-open request]
    Request --> SDK
    Request -->|failure| Empty[Empty non-fatal slot]
    Store --> Reduce{Reduce ads?}
    Reduce -->|yes| Suppress[Suppress App Open only]
```

## Architectural decisions

- Persisted ads enablement is the single source of truth for settings, initialization, and UI requests. No consumer chooses a local default.
- That shared source stays disabled until storage answers, including when the host default is enabled. SDK initialization and requests must not infer a saved choice from a placeholder value.
- Release builds expose the reduce-ads setting, while debug builds expose display-ads for testing. Display ads continues to gate all ad surfaces; reduce ads gates only App Open display.
- Display ads defaults to on and reduce ads to off. Hosts can pass `defaultAdsEnabled = false` through `adsIntegrationModule`, `appToolkitFoundationModules` or `appToolkitModules` for builds that should start without ads. Stored choices always win.
- **No ad is requested before UMP allows it.** Google asks apps to check `canRequestAds()` before requesting ads. `AppOpenAdController.initializeAds` initializes the Mobile Ads SDK only once ads are enabled and `ConsentRepository.canRequestAds` is true, and every ad surface (banner, native, App Open) waits for that initialization, so the one shared boundary gates them all. UMP answers `canRequestAds()` right after the session's consent update is asked for, from consent obtained in an earlier session, so returning users get ads almost at once; on a first launch where consent is required, ads start once the person answers the form. `canRequestAds()` does not require personalization consent: Google decides whether to serve personalized or non-personalized ads. The library asks UMP for the update itself (`ConsentSessionStartup`), so hosts orchestrate nothing. Once initialized, the SDK stays initialized for the process.
- The personalized ads row opens UMP's privacy options form and shows only while `ConsentRepository.isPrivacyOptionsRequired` is true, as Google asks.
- `DefaultAdsSdkInitializer` (`data/remote`) owns Mobile Ads SDK startup, AdMob application ID validation, mutex-protected one-time execution on IO, and `AdsSdkState` readiness publication. `AppOpenAdController` (`ui/controllers`) delegates `initializeAds` and `ensureAdsSdkInitialized` to `AdsSdkInitializer` while keeping App Open ad loading, expiration, display, and lifecycle state on the injected main dispatcher. The graph closes the controller to stop preference observation and discard callbacks.
- App-open ad expiration is measured monotonically with `TimeSource.Monotonic` against `AppOpenAdConstants.APP_OPEN_AD_LIFETIME` (four hours) in `ui/constants`. `AppOpenAdController` validates `Activity.isAvailableAt(Lifecycle.State.RESUMED)` before starting display and again after suspending preference reads, prevents concurrent display requests, and invokes `OnShowAdCompleteListener` once across dismissed, failed, skipped, concurrent, and unavailable paths. Synchronous `AppOpenAd.load`, `AppOpenAd.show`, and `observeReduceAds()` failures fail closed, record non-fatal diagnostics, and reset in-flight flags.
- SDK initialization is idempotent, mutex-protected, and conditional on a valid host-manifest app ID; the toolkit never supplies a fallback publisher ID.
- Readiness is explicit state because enablement and asynchronous SDK initialization are different facts. Ad slots wait and retry when readiness changes.
- `AdBanner` routes load and startup failures through `AdLoadReporter` and invalidates superseded or disposed requests by generation so obsolete callbacks cannot mutate current UI state.
- Ads settings logs `settings_change` (`display_ads`, `reduce_ads`) only after persistence succeeds and refreshes already-loaded preferences in place without flashing `Loadable.Loading`.
- Ad rendering fails closed: SDK exceptions or unavailable consent produce an empty slot, never a process-fatal composition error.

## Ad unit IDs a host must provide

The toolkit ships no ad unit IDs. A host supplies its own, and the two halves are supplied differently.

### 1. The AdMob application id, manifest meta-data

```xml

<meta-data android:name="com.google.android.gms.ads.APPLICATION_ID"
    android:value="@string/ad_mob_app_id" />
```

`ManifestAdMobAppIdDataSource` reads it from there and nowhere else, and `DefaultAdsSdkInitializer` refuses to initialize the SDK without a valid one rather than falling back to a sample id. Declare the string in the **host**, never in a library module: a library-owned `ad_mob_app_id` is inherited by every consumer app that does not declare the same name, silently pointing that app's consent request and SDK initialization at the wrong publisher account.

### 2. Ad unit IDs, Koin `AdsConfig` bindings

Each placement resolves an `AdsConfig` by qualifier:

```kotlin
single<AdsConfig>(named(name = AdsQualifiers.SUPPORT_NATIVE_AD)) {
    AdsConfig(bannerAdUnitId = "ca-app-pub-.../...")
}
```

**Required if the host ships the screen.** These are injected with `koinInject`, which throws `NoDefinitionFoundException` when the binding is missing, the screen crashes rather than rendering without an ad, so bind every qualifier whose screen you include:

| Qualifier           | Injected by                                    | Format          |
|---------------------|------------------------------------------------|-----------------|
| `NO_DATA_NATIVE_AD` | `NoDataAdContent`, shown by `NoDataScreen`     | Native advanced |
| `HELP_NATIVE_AD`    | `FaqScreen`, in `:library:feature:faq`         | Native advanced |
| `SUPPORT_NATIVE_AD` | `SupportScreen`, in `:library:feature:support` | Native advanced |

`NoDataScreen` is the one to watch: it is a shared empty/error state rather than a screen a host opts into, so almost every host reaches it eventually.

**Optional.** Offered for host placements; nothing in the toolkit injects them, so leaving them unbound costs nothing: `NATIVE_AD`, `BOTTOM_NAV_BAR_NATIVE_AD`, and the size-named `BANNER_AD`, `LARGE_BANNER_AD`, `MEDIUM_RECTANGLE_AD`, `FULL_BANNER_AD`, `LEADERBOARD_AD`, `FLUID_AD`.

Hosts add their own qualifiers for their own screens rather than extending `AdsQualifiers`; the sample keeps `AppAdsQualifiers` for its app details placement.

### Choosing the format

`AdsConfig.adSize` applies to `AdBanner` only. Native slots, `NativeAdSlot` and the `*NativeAdCard` wrappers, ignore it, so a native placement should leave it at its default and bind a **Native advanced** unit id. Binding a banner unit id to a native slot, or the reverse, produces no fill rather than an error.

### App Open

`AppOpenAdController.initializeAds(appOpenUnitId = ...)` takes the unit id directly; there is no qualifier. Passing a blank `appOpenUnitId` still initializes the Mobile Ads SDK for banner and native slots while skipping App Open registration. Callers that wait for an App Open ad to finish or be skipped can use `showAdIfAvailable(activity, scope, onShowAdCompleteListener)`.

To show the ad each time the person returns to the app, install the launcher once in `Application.onCreate`, after Koin starts:

```kotlin
getKoin().get<AppOpenAdLauncher>().install()
```

It replaces a host's own lifecycle callbacks around `showAdIfAvailable`; keep only one of the two. Returning from a photo picker, a permission page, a share sheet or another screen the app opened shows no ad. The launcher recognizes such a screen by the app's own task: when the app goes to the background, another app's activity is on top of it. A screen started with `FLAG_ACTIVITY_NEW_TASK` has a task of its own, so returning from it counts as a return to the app.

## Rendering an ad

Start with `NativeAdSlot` for an explicit placement inside content. It is the recommended way, and for most placements it is the only thing you need. It is not the only way, and it is not meant to be: an ad should look like it belongs in your app, and a shared component cannot know what your app looks like. There are three levels, and moving to a lower one is expected rather than a workaround.

### Placement warning and explicit opt-in

> **Warning:** native ads next to bottom navigation, retry buttons, or other frequently tapped controls can cause accidental clicks. Do not use a persistent native ad directly above the navigation bar as a default placement. Review the host's actual layout and Google's guidance before enabling any ad near app controls.

The shell's `banner { }` slot is optional host content and is absent unless the graph registers it. `PageScaffold` adds no ads. `BottomAppBarNativeAdBanner` is retained as an optional component, but its `enabled` parameter defaults to `false`: it renders nothing, requests no ad, and reports `onAdLoaded(false)`. A host that chooses to use it must pass `enabled = true` explicitly. The sample keeps its shell banner registration and `BOTTOM_NAV_BAR_NATIVE_AD` configuration, but passes `enabled = false`, so the bottom-bar ad stays hidden and makes no request.

This opt-in default applies to the bottom-bar component only. `NoDataScreen` keeps `showAd = true` by default and shows the `NoDataAdContent` this module binds, which requires a `NO_DATA_NATIVE_AD` binding. A screen can pass its own `adContent` instead; the binding (`NoDataAdSlot`) shows it only while ads are enabled, and a native ad inside it should be a `NativeAdSlot` so it loads under the same rules. An app without this module's Koin module shows no ad there, its own included. The ad placement must remain distinct from the empty/error message and retry action.

Native ads explicitly placed in a scrolling list or grid remain available. Keep each ad distinct from app content, preserve visible ad attribution and AdChoices, and avoid overlapping app controls with ad assets. A Toolkit component, an opt-in flag, or a successful validator check does not establish compliance for a host's placement.

Google's source guidance:

- [About Confirmed Click: preventing accidental clicks](https://support.google.com/admob/answer/10094971?hl=en), including ads near navigation and buttons.
- [Invalid activity: deceptive placements and accidental clicks](https://support.google.com/admob/answer/6213019?hl=en), including ads too close to clickable app elements.
- [Native ads using native advanced](https://support.google.com/admob/answer/6329638?hl=en), covering attribution, AdChoices, asset layout, and differentiation from content.
- [Overview of native ads](https://support.google.com/admob/answer/6239795?hl=en), explaining how native ads fit within surrounding content.
- [Validate your native ads on Android](https://developers.google.com/admob/android/native/validator), for the SDK's checks on test ads.

### Level 1: `NativeAdSlot`, recommended

Pick a `NativeAdPresentation` and place it. The slot does the loading, the retrying, the lifecycle, the disclosure label, the failure reporting, and the debug placeholder.

```kotlin
NativeAdSlot(
    adUnitId = adUnitId,
    presentation = NativeAdPresentation.Compact,
    shape = PreferenceItemDefaults.segmentedShapes(index = 1, count = 3).shape,
    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    onAdLoaded = { visible -> },
)
```

On a page made of titled groups, `TitledNativeAd` places an ad as one more of them. The disclosure label is the group's title, with AdChoices at its end, over a tile in `surfaceContainerHigh`. The tile is the ad's own surface, so there is no container color to pass. `NothingFoundPage` in [`:library:core:ui`](../../core/ui/README.md) has a slot for it.

The slot supplies the ad assets and disclosure. The host still reviews the placement and can match its appearance to the surrounding content with Level 1b.

### Level 1b: `NativeAdStyle`, the finish

An ad on a screen whose icons are all `primaryContainer` should not have a grey badge. An ad between rows whose titles are `titleMedium` should not have a bold headline. An ad on a screen whose actions are text buttons should not have a filled pill. `NativeAdStyle` sets those, per placement, without a view tree of your own:

```kotlin
val contentColor = CardDefaults.cardColors().contentColor
NativeAdSlot(
    adUnitId = adUnitId,
    presentation = NativeAdPresentation.Compact,
    style = NativeAdStyle(
        badgeShape = rememberNativeAdBadgeShape(
            shape = MaterialShapes.Cookie12Sided.toShape(),
            size = 48.dp,
        ),
        badgeColor = MaterialTheme.colorScheme.primaryContainer,
        iconInsetDp = 10,
        headlineTextSizeSp = MaterialTheme.typography.bodyLarge.fontSize.value,
        headlineColor = contentColor,
        bodyTextSizeSp = MaterialTheme.typography.bodyLarge.fontSize.value,
        bodyColor = contentColor,
        callToAction = NativeAdCallToActionStyle.Text,
    ),
)
```

| Property                             | Use it when                                                                  |
|--------------------------------------|------------------------------------------------------------------------------|
| `badgeShape`, `badgeCornerRadiusDp`  | the screen's own icons are cut from a shape                                  |
| `badgeColor`                         | the screen's own icons are not on a neutral surface                          |
| `iconInsetDp`                        | the advertiser icon should sit inside a visible badge shape without cropping |
| `headlineTextSizeSp`, `headlineBold` | the headline is heavier or larger than the titles near it                    |
| `bodyTextSizeSp`, `bodyMaxLines`     | the body is a different size, or grows the row too tall                      |
| `headlineColor`, `bodyColor`         | the screen's text colours are not the default pair                           |
| `callToAction`                       | the screen's own actions are text buttons                                    |

Two things worth knowing. **A style overrides only what it names**, so setting one property changes one property and everything else stays as the presentation built it. And **a style is applied to views that already exist**, in the same pass as the palette, so changing one repaints the ad instead of rebuilding it and losing the loaded ad.

`iconInsetDp` fits the full advertiser icon inside the badge with proportionally rounded corners so opaque square bitmaps do not show sharp corners over a custom silhouette. Help uses a 10dp inset inside its 48dp badge, matching the contact card's centred badge. When the override is removed, the renderer restores the presentation's original inset, outline clipping, and image scaling without replacing the registered icon view.

A style keeps the presentation's view hierarchy, order, and outer badge size. A 44dp badge instead of a 48dp one, or a disclosure chip somewhere else, requires Level 2.

### Level 2: your own view tree, the toolkit's loading

Implement `NativeAdViewFactory` and provide it through `LocalNativeAdViewFactory`. Your factory decides the layout for the presentations it cares about and hands the rest back to `DefaultNativeAdViewFactory`. Everything else, loading included, stays where it is.

```kotlin
class MyAdViewFactory : NativeAdViewFactory {
    private val default = DefaultNativeAdViewFactory()

    override fun createViewHolder(
        context: Context,
        presentation: NativeAdPresentation,
    ): NativeAdViewHolder = if (presentation is NativeAdPresentation.Compact) {
        buildMyCompactRow(context)
    } else {
        default.createViewHolder(context, presentation)
    }
}

CompositionLocalProvider(LocalNativeAdViewFactory provides remember { MyAdViewFactory() }) {
    MyScreenContent()
}
```

The view builders are public for exactly this: `nativeAdRoot`, `iconFrameView`, `headlineView`, `bodyView`, `advertiserView`, `callToActionView`, `sponsoredLabelView`, and the `dp` helper. These builders keep the common binding and disclosure behavior. Reuse public presentation metrics such as `CARD_PADDING_DP`, `MEDIA_ASPECT_RATIO`, and `CTA_CORNER_RADIUS_DP` to match the built-in layouts.

When your layout has views the holder does not know about (a card behind part of the ad, an icon beside the label), pass `decorate` to `NativeAdViewHolder`: it runs after the palette is applied, on every repaint, so those views follow theme changes too. `useAppFont(weight)` gives any `TextView` you add the app's typeface.

The sample's tool overviews are the worked example. `ToolNativeAdViewFactory` in `sample/feature/tiles` draws the disclosure label as a "Sponsored content" section title (passed as `NativeAdSlot(label = ...)`), keeps it inside the `NativeAdView` as AdMob requires, and puts the rest in a card painted by `decorate` in the sample's own sponsored colours: the advertiser's icon in a nine-sided cookie, the headline and line, and one full-width filled action.

This is the level most host apps want. It is the one to reach for when "the built-in ad does not look like my app".

### Level 3: your own everything

`rememberNativeAd(adUnitId)` returns a `NativeAd?` and imposes nothing at all. You get the request lifecycle and nothing else, and you build the `NativeAdView` yourself.

```kotlin
val nativeAd: NativeAd = rememberNativeAd(adUnitId = adUnitId) ?: return

MyOwnCard {
    AndroidView(factory = ::buildMyAdView, update = { bind(it, nativeAd) })
}
```

Use `rememberNativeAdState` instead when you want to say something about an empty slot; it returns the reason alongside the ad.

### Ads inside a lazy list or grid

A lazy layout disposes an item as soon as it scrolls out of view, and an ad slot on its own destroys its ad with it. Every scroll back would then send a new request and show an empty cell until it came back. Give such slots a `NativeAdCache`, remembered once outside the lazy layout, and a key:

```kotlin
val adCache = rememberNativeAdCache()
LazyVerticalGrid(columns = GridCells.Fixed(2)) {
    items(rows, key = { it.key }) { row ->
        if (row is Row.Ad) {
            NativeAdSlot(
                adUnitId = adUnitId,
                presentation = NativeAdPresentation.Grid,
                cache = adCache,
                cacheKey = row.key,
            )
        }
    }
}
```

The slot then leaves its ad in the cache when it scrolls away and takes the same ad back when it returns; a request still in flight finishes into the cache. The cache destroys every ad when it leaves composition, and replaces an ad older than an hour the next time its slot is shown, since native ads should be shown within an hour of loading. A key must belong to one slot at a time: the item's lazy key is the natural choice. `rememberNativeAd` and `rememberNativeAdState` take the same two parameters. The Apps screen in `sample/feature/apps` is the reference placement.

### The one rule at every level

Whatever you draw, the assets have to sit inside a `NativeAdView`, each one assigned to its slot (`root.headlineView = view`), with a single `registerNativeAd(nativeAd, mediaView)` call. That is what reports impressions and clicks. Drawing an ad's headline with a Compose `Text` outside a registered `NativeAdView` reports nothing and breaks AdMob's native ad policy. Levels 1 and 2 handle this for you. At Level 3 it is yours to get right.

For banners, `AdBanner` is the equivalent of Level 1 and there is rarely a reason to go lower.

### Where an ad placement lives

The toolkit owns *primitives*; a feature owns its *placements*. The rule:

| Kind                                               | Lives in                            | Example                            |
|----------------------------------------------------|-------------------------------------|------------------------------------|
| Loading, lifecycle, view tree, palette, disclosure | this module, `ui/views/nativeads`   | `NativeAdSlot`, `NativeAdRenderer` |
| A shape an ad can take                             | `NativeAdPresentation`              | `Featured`, `Compact`, `GridRow`   |
| A card only one screen draws                       | that feature's own `ui/views/ads`   | `FaqNativeAdCard`                  |
| A card only the sample draws                       | the sample feature's `ui/views/ads` | `ToolNativeAdCard`                 |

A one-screen wrapper in shared UI looks harmless and is not: it makes the toolkit carry a layout decision that belongs to a screen, and it teaches hosts to look for their placement in the library rather than to compose one. If a new placement is only a `NativeAdSlot` call with a presentation and a container colour, write it next to the screen. Add a `NativeAdPresentation` instead when the *shape* is new, so every surface keeps rendering through the same view tree.

The sample is where a host reads how these APIs are meant to be used, so its placements live in the sample, not in the library.

### `NativeAdRenderer`, the view tree every ad is drawn in

One renderer builds every native ad in the toolkit, programmatically, in Kotlin. There are no ad layout XML files and no `findViewById`, and adding a surface must not reintroduce either.

**Why it exists.** Each surface used to inflate its own `R.layout.native_ad_*` and bind it by id, which meant six copies of the same "render nothing until loaded" logic, six chances to forget to register an asset with the `NativeAdView`, and a disclosure label that was an English literal in some of them. `NativeAdRenderer` is that logic, once.

**How it is put together:**

- `DefaultNativeAdViewFactory` maps a `NativeAdPresentation` to a `NativeAdViewHolder`, built by one `create*` function per presentation out of the shared `headlineView`/`bodyView`/`iconFrameView`/ `callToActionView` builders. A new shape is a new entry there, not a new component.
- `NativeAdViewHolder` holds strong references to every bound view, so `bind` never searches for one. It also assigns the SDK's asset slots (`root.headlineView = …`) and makes the single `registerNativeAd(nativeAd, mediaView)` call that attributes impressions and clicks.
- The tree is created once per presentation in the `AndroidView` **factory**, keyed on the presentation. `applyPalette` and `bind` run in **update**, so a theme change or a new ad repaints the existing views instead of rebuilding them. Rebuilding would discard the loaded ad.
- `LocalNativeAdViewFactory` lets a host swap the whole factory for its own view trees while keeping the toolkit's loading, lifecycle, and reporting.

**What it deliberately does not do.** It does not decide whether an ad may be requested, own the ad object's lifetime, or report failures. Those are `NativeAdSlot`, `rememberNativeAd`, and `AdLoadReporter` respectively. The renderer is handed a loaded `NativeAd` and draws it.

**If you are adding a presentation:** add the entry to `NativeAdPresentation`, a `create*` function to the renderer, and, if the shape needs a container of its own, a branch in `NativeAdSurface`. Reuse the view builders rather than constructing `TextView`s by hand, so text sizes, the disclosure chip, and the CTA stay consistent. `GridRow` is the one presentation that takes metrics from its caller, because it has to match the grid it is interleaved with.

### What the toolkit is doing for you

Worth knowing, because these are the failures a hand-rolled loader ships with:

- **It waits for the SDK.** `MobileAds.initialize` runs asynchronously from the host's startup coroutine, so a screen composed early reaches its ad slot before the SDK exists. The loaders throw `IllegalStateException("MobileAds.initialize must be called before using the Google Mobile Ads SDK.")` when asked too early, and the SDK offers no way to ask whether it is ready. That is what `AdsSdkState` exists for.
- **It asks again when the SDK comes up.** Readiness is part of the effect key, not just the ad unit. A request keyed on the ad unit alone makes one attempt at the earliest possible moment and never retries, so the slot stays blank for the life of the composition even though the SDK came up a moment later. The signature of this bug is a running native ad validator over empty slots: the validator flag can only be applied by an `initialize` call that ran, so seeing it rules out the SDK and points at the slot.
- **It catches the loader's throw.** The load happens during composition, where an unhandled `IllegalStateException` takes the process down. An ad slot that cannot load renders nothing; it is never a crash.
- **It owns the ad's lifetime.** Re-keying destroys the previous `NativeAd` before requesting another, and an ad that arrives after disposal is destroyed rather than retained.

If you are ever tempted to call `NativeAdLoader.load` or `MobileAds.initialize` directly from a host, that list is what you are signing up to reimplement, and the second item is the one nobody remembers until an app ships with silent, empty ad slots.

### When a slot is empty

An empty ad slot is silent by design: the SDK hands the failure to a callback and the UI renders nothing. That is right for users and useless for debugging, because no fill, a wrong ad unit id and an SDK that was never initialized all look identical from the outside. The toolkit routes every ad failure through `AdLoadReporter`, in `ui/analytics`, so they can be told apart:

- **Logcat**, tag `AdSlot`, carries the slot name, the ad unit and the SDK's error code on every failure.
- **A Crashlytics breadcrumb** is logged for every failure, so a crash report shows what the ad slots were doing beforehand.
- **A non-fatal** is recorded only for failures a developer can act on. No fill is expected on small apps and on devices Google has no inventory for, so it is logged but never reported. Two markers exist: `AdSlotLoadException` for an SDK error other than no fill, and `AdSlotNotRequestedException` for a request that was never made. Network errors are breadcrumbs only, like no fill. Both are recognised by the error code names in `ui/constants/AdLoadErrorConstants`.

`rememberNativeAdState` is the variant that returns the reason as well as the ad, for a caller that wants to say something about an empty slot. `rememberNativeAd` returns just the ad and is what most callers want.

### Debug placeholders

On a debug build, `NativeAdSlot` draws `AdSlotDebugPlaceholder` where an empty slot would be: the slot name, whether the request came back without an ad or was never made, and the SDK's own words. Release renders nothing, exactly as before. The switch is `AdLoadReporter.showsDebugPlaceholder`, which reads `BuildInfo.isDebugBuild`, so the placeholder cannot reach a release build.

A host drawing its own ad view can use the same placeholder:

```kotlin
val slot = rememberNativeAdState(adUnitId = adUnitId, slotName = "dashboard_large")
val ad = slot.ad
if (ad == null) {
    slot.failure?.takeIf { reporter.showsDebugPlaceholder }?.let { reason ->
        AdSlotDebugPlaceholder(slotName = "dashboard_large", reason = reason, detail = slot.detail)
    }
    return
}
```

### The native ad validator

The validator is the SDK's own debug overlay, configured programmatically at initialization in the GMA Next-Gen SDK via `InitializationConfig.Builder.setNativeValidatorDisabled()` (the legacy `com.google.android.gms.ads.flag.NATIVE_AD_DEBUGGER_ENABLED` manifest meta-data flag does not apply to the Next-Gen SDK). It is disabled by default; pass `initializeAds(appOpenUnitId, disableNativeValidator = false)` to enable it when testing native ad placements.

[Google's Android validator guide](https://developers.google.com/admob/android/native/validator) explains the overlay and the issues it checks. Use test ads when running the validator during development; it checks certain implementation issues, not every placement or policy requirement.

## FAQ: are the ads written in Compose?

Short answer: **no, and they cannot be.** They are Compose-*hosted* Android views. This trips everyone up once, so it is worth writing down.

### Why an ad cannot be pure Compose

`ads-mobile-sdk` ships no Compose API at all. Not one of its ~4,900 classes references `androidx.compose`. The types an ad is rendered through are views:

- `NativeAdView` extends `BaseAdAssetViewContainer`, which extends `android.widget.FrameLayout`.
- Every asset slot on it is typed `android.view.View`: `headlineView`, `bodyView`, `iconView`, `callToActionView`, `advertiserView`, `priceView`, `starRatingView`.
- `MediaView` is a view too, and `registerNativeAd(nativeAd, mediaView)` takes those views.

That registration is what attributes impressions and clicks, so it is not optional decoration: an "ad" drawn with Compose `Text` and `Image` and no registered `NativeAdView` reports nothing and breaks AdMob's native ad policy. Whatever the UI toolkit, the assets end up inside a view tree the SDK owns.

### So how do Google's own Compose samples do it?

Compose on the outside, views underneath. In [gma-next-gen-sdk-android-examples](https://github.com/googleads/gma-next-gen-sdk-android-examples), `NativeComposeUtility.kt` nests them:

```
AndroidView                       ← Compose hosts a view
└── NativeAdView (FrameLayout)    ← the SDK's container, registered
    └── ComposeView               ← a view hosting Compose again
        ├── NativeAdHeadlineView  ← AndroidView { ComposeView } → nativeAdView.headlineView = it
        ├── NativeAdIconView      ← AndroidView { ComposeView } → nativeAdView.iconView = it
        └── NativeAdMediaView     ← the SDK's real MediaView, never Compose
```

Each asset wrapper creates a `ComposeView`, assigns **that view** to the SDK slot, and calls `setContent { }` on it. So Compose draws the pixels while an Android view remains the registered asset. Your instinct was right: written in Compose, still based on Android views.

### What this library does instead, and why

The toolkit builds the view tree in Kotlin once per `NativeAdPresentation` and skips the per-asset `ComposeView` layer entirely. See `NativeAdRenderer` in `ui/views/nativeads`.

|                  | Google's sample                | This toolkit                          |
|------------------|--------------------------------|---------------------------------------|
| Asset containers | one `ComposeView` per asset    | one `TextView`/`ImageView` per asset  |
| Compositions     | one per asset, nested          | none below the slot                   |
| Asset content    | Compose, with Material styling | view properties: sp sizes, `Typeface` |
| Theme            | see the trap below             | pushed in as a palette, see below     |

The trade is deliberate. One view tree per presentation costs less than a nested composition per asset, and it keeps ad policy, lifecycle and disclosure in one place. The price is that Compose niceties do not reach inside an ad: no `MaterialTheme.typography`, no `Shape`, no `basicMarquee`. That is why `NativeAdPresentation.GridRow` takes explicit sp and dp metrics, and why a badge silhouette has to be flattened by `rememberNativeAdBadgeShape` before a view can be drawn with it.

### Then how does an ad follow a custom color scheme?

**It never reads the theme. The theme is pushed into it.**

`nativeAdPalette()` is a `@Composable` function, so it runs in the composition where `MaterialTheme` *is* in scope. It snapshots the handful of roles an ad needs into ARGB ints with `toArgb()`, `remember`ed against the `colorScheme`, and hands them to the renderer as a plain `NativeAdPalette` data class. The views are then coloured with `setTextColor` and drawables built from those ints.

The important half is *where* it is applied: in the `AndroidView` **update** block, never the factory. So a theme change repaints the existing ad view instead of rebuilding it, whether that is dynamic colour, light/dark, or an in-app switch that does not recreate the activity. Rebuilding would throw away the loaded ad and restart the request.

Compose owns the colour decision; the view only ever receives integers.

### The trap, if you do reach for a `ComposeView`

A `ComposeView` created inside an `AndroidView` factory starts its **own** composition, rooted at the window recomposer. It does not inherit `CompositionLocal`s from the composition around it, and `MaterialTheme` is a `CompositionLocal`, so `MaterialTheme.colorScheme` inside it resolves to Material's *default* scheme, not your app's. The ad quietly comes out purple.

Three ways out, in order of preference:

1. `composeView.setParentCompositionContext(rememberCompositionContext())`, which links the compositions so locals flow through.
2. Re-apply the app theme inside `setContent { AppTheme { … } }`.
3. Resolve the colours in the outer composition and pass them in, which is exactly what `NativeAdPalette` is.

Google's sample does none of the three because its host applies no custom theme, so copying it into a themed app is where the purple comes from.

### What *is* pure Compose

The parts that are not ads: `NativeAdSurface`, the card around a slot; `NativeAdPlaceholder`, what a slot draws under `LocalInspectionMode`; and `AdSlotDebugPlaceholder`. None of them render ad assets, so none of them need a `NativeAdView`.

## Public contracts

- `AdsSettingsScreen`, `adsSettingsScreen()`, the repository contract, and the UI event and state contracts.
- `AppOpenAdController` (`ui/controllers`), `AppOpenAdLauncher` (`ui/launchers`), `OnShowAdCompleteListener` (`ui/contracts`), `AdsSdkInitializer` and `DefaultAdsSdkInitializer` (`data/remote`), and `NativeAdLoaderClient` (`data/remote`).
- The rendering primitives and their models, `AdsConfig`, `AdsQualifiers` (`di/constants`), `AdsSdkState`, `AdLoadReporter`, `LocalAdsEnabled` and `rememberAdsEnabled`.

## Internal implementations

- `DefaultAdsSettingsRepository`, `DefaultAdsPreferencesDataSource`, and `DefaultAdsSdkInitializer` coordination.

## Current risks

None recorded for the rendering split. The primitives live here, `:library:core:ui` reaches the no-data ad only through `NoDataAdContent`, and no `:library:core:*` module declares the Mobile Ads SDK. `GroupedGrid` no longer carries an ad row.

Placements are already where they belong: the Help and Support cards live in their features, and the sample's cards live in the sample.

## Migration notes

### Rendering primitives moved here

The ad views, models, exceptions and helpers moved from `:library:core:ui` (`core.ui.views.ads`, `core.ui.models.ads` and the ad files in `exceptions`, `constants`, `extensions`, `adapters` and `compositions`) to this module's `ui` packages. `AdsSdkState`, `DebugAdsConstants`, the ad unit selectors and `AdsQualifiers` moved from `:library:core:common`, and `LocalAdsEnabled` from `:library:core:designsystem`. Change the imports; the names, Koin qualifier values and the string resource name are unchanged. A module that uses them declares `api(project(":library:integration:ads"))`.

`AppTheme` no longer provides `LocalAdsEnabled`. Its type is now `Boolean?` with a `null` default: leave it unset to follow the stored preference, or provide `false` in tests. `NoDataScreen` shows the `NoDataAdContent` bound in Koin instead of calling the ad card itself. `GroupedGrid` lost its unused `adUnitId` parameter and ad row, and `GroupedGridDefaults.MinItemsForAd` is gone.

### Ad surfaces must fail closed and remain host-styleable

Native and banner ad requests previously assumed the Mobile Ads SDK had already initialized. When the preference/UI path disagreed with initialization, SDK calls could throw synchronously from a Compose effect and kill the host process, reported as `IllegalStateException: MobileAds.initialize must be called before using the Google Mobile Ads SDK` with `NativeAdLoader.load` under `DisposableEffectImpl.onRemembered`. Preserve the current behavior:

- `rememberAdsEnabled` observes the same `AdsSettingsRepository.adsEnabled` used by `AppOpenAdController`, unless `LocalAdsEnabled` provides a value; it must not choose its own default.
- Ad slots take their unit id from a host-bound `AdsConfig` resolved by Koin qualifier, and the bound `NoDataAdContent` injects `NO_DATA_NATIVE_AD` without a fallback: a host that has not bound it crashes on the empty state rather than rendering without an ad. The host checklist is [Ad unit IDs a host must provide](#ad-unit-ids-a-host-must-provide).
- `BottomAppBarNativeAdBanner` defaults to `enabled = false`, with no rendering or ad request, and reports `onAdLoaded(false)`. A host must explicitly opt in. Native ads next to navigation can cause accidental clicks; review the [placement warning and Google links](#placement-warning-and-explicit-opt-in) before enabling this placement. The sample keeps the bottom-bar placement configured but disabled.
- `rememberNativeAd` and `AdBanner` wait for `AdsSdkState`, retry when readiness changes, and treat a synchronous SDK exception as a failed/empty ad slot rather than a fatal UI error.
- Loaded native ads are destroyed when their unit ID changes, when ads are disabled, or when the composable leaves composition.
- `NativeAdSlot.containerColor` is a call-site override. Its default remains an unstyled Material card, while exceptional toolkit screens and consumer apps may match their own surfaces without changing every native ad.
- The shared native-ad CTA view wraps its label and padding; do not restore a toolkit-wide custom minimum height merely to align one screen.
- Featured/no-data presentations retain the sponsored-label container, a clipped 16:9 media frame, and an end-aligned CTA. Grid presentations keep their content centered.
- `NativeAdPresentation.GridRow` is the one presentation whose metrics the caller supplies, because it has to match the grid it is interleaved with. It keeps the disclosure chip inline with the body so the row stays as short as a cell; do not restore a stacked label there. Its badge silhouette comes from `rememberNativeAdBadgeShape`, and is deliberately excluded from the presentation's equality: the renderer keys its view tree on the presentation, so comparing the badge by identity would tear down and restart the ad request whenever a caller rebuilt the shape. The badge is repainted in the palette pass instead. The ad icon is inset rather than clipped, which is what lets the badge carry a silhouette no view outline could express.

These are compatibility safeguards for host applications, not incidental styling details.

### Fixed:

`IllegalStateException: MobileAds.initialize must be called before using the Google Mobile Ads SDK`

Reported from `NativeAdLoader.load` inside a Compose `DisposableEffect`, which made it fatal: the throw happened during composition, so it took the process down instead of failing one ad slot.

Two independent causes, both fixed:

- The ads-enabled preference had two sources with different defaults. `AppOpenAdController` gated SDK initialization on one and the ad views read the other, so in a debug build the views could believe ads were on while the SDK had never been initialized. Both now read `AdsSettingsRepository.adsEnabled`, and only the default is shared.
- Even with one source, initialization is asynchronous. An ad slot composed during startup could request before the SDK was up. Requests now wait on `AdsSdkState.isReady` and re-key when readiness changes, so a slot composed early starts by itself rather than throwing and never retrying.

`rememberNativeAd` additionally wraps the load in `runCatching`, so any remaining synchronous SDK throw renders an empty slot instead of killing the host. An ad is never worth a crash.

Ads, consent, and Mobile Ads initialization previously diverged in ways that could terminate every consumer app. The durable safeguards are documented at the modules that own them:

- [`:library:core:common`](../../core/common/README.md) owns host-manifest AdMob ID validation and the narrowly scoped UMP crash guard.
- [`:library:core:datastore`](../../core/datastore/README.md) owns the shared settings store and storage exception translation.
- [`:library:integration:consent`](../consent/README.md) owns consent single-flight and host-lifecycle validation.
- This module owns the shared ads-enabled preference source, idempotent SDK initialization and readiness publication (`DefaultAdsSdkInitializer` and `AdsSdkState`), fail-closed ad loading, and host-overridable native-ad surfaces.

Changes to ads enablement must preserve all four boundaries; fixing only the settings repository is not sufficient.

The separately reported `HsdpShimActivity` failure (`targetPackageName is null`) is unresolved and is not covered by those initialization fixes. Do not describe it as fixed in consuming apps.

## Preference storage ownership

The ads integration owns `AdsPreferencesDataSource` and `DefaultAdsPreferencesDataSource` in `data/local`. `adsIntegrationModule` creates one source over the shared settings file and closes its collector when Koin closes. `AdsSettingsRepository` (`data.repositories`) is declared and implemented here. UI and `AppOpenAdController` read its shared `adsEnabled` state; settings use cold reads so storage failures can reach the screen. A pending or failed read keeps shared ads disabled. IO failures log a breadcrumb and retry with delays capped at 30 seconds; unexpected failures record a non-fatal diagnostic and remain disabled until the source is recreated. `defaultAdsEnabled` applies only after a successful read finds no saved key.
