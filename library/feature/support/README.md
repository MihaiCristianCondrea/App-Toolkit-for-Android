# `:library:feature:support` Logic Graph

## Purpose

Presents donation/support products and coordinates purchases through the billing integration.

## Owns

- Feature event builders and their bounded keys in `ui/analytics`; screens only report events.
- `SupportScreen` and the stateless `SupportScreenContent`, `SupportViewModel`, and their state
  (`SupportUiState`, `DonationOption`) and event (`SupportEvent`) contracts.
- `supportScreen()`, the registration of `SupportScreen`, which the overflow menu's `supportUs()`
  entry opens.
- Donation product IDs, and the mapping of Play's products to `DonationOption` in `ui/mappers`.

## Does not own

- Google Play BillingClient lifecycle and one-time offer selection
  (`ProductDetails.primaryOneTimePurchaseOffer()`), owned by `:library:integration:billing`.
- Generic shared UI, owned by `:library:core:ui`, and the native ad primitives, owned by
  `:library:integration:ads`.

## Depends on

- `:library:core:common` and `:library:core:ui` for shared billing/Firebase contracts, errors, and
  Compose foundations.
- [`:library:integration:ads`](../../integration/ads/README.md) for `NativeAdSlot`, `AdsConfig` and
  `AdsQualifiers`, which `SupportNativeAdCard` and `SupportScreen` use.
- [`:library:integration:billing`](../../integration/billing/README.md) for Play Billing access.
- [`:library:navigation`](../../navigation/README.md) for the key and the graph builder.

## Used by

- [`:library:apptoolkit`](../../apptoolkit/README.md), which calls `supportScreen()` from
  `toolkitScreens()`.

## Flow chart

```mermaid
flowchart TD
    Page[supportScreen: SupportScreen] --> Screen[SupportScreen]
    Screen --> VM[SupportViewModel]
    Screen --> Content[SupportScreenContent]
    VM -->|query donation IDs| Billing[BillingRepository]
    Billing --> Play[Play BillingClient]
    Play -->|product details| ProductFlow[Replaying productDetails Flow]
    ProductFlow --> VM
    VM -->|toDonationOptions| Options[Loadable of DonationOption map]
    Options --> Content
    Content -->|onDonate| Screen
    Screen -->|SupportEvent.Donate with the activity| VM
    VM -->|launch one-time purchase| Billing
    Play -->|purchase callback| Billing
    Billing -->|consume completed donation| Play
    Billing --> Result[PurchaseResult Flow]
    Result --> VM
    VM --> Messages[UiMessage queue]
    Messages --> Host[MessageHost]
```

## Architectural decisions

- Donation product IDs live in `data/models`, Play product-to-UI mapping lives in
  `ui/mappers`, presentation constants and rendering live in `ui`, and feature
  bindings live in `di`.
- The support feature depends on the billing contract, not `BillingClient`. `BillingRepository`
  exposes Play's `ProductDetails`, so `SupportViewModel` keeps them privately for the launch and
  maps them to `DonationOption`, which is all the screen sees.
- Product IDs belong to the feature because they define the donation catalog. Connection lifecycle,
  retries, purchase recovery, and consumption belong to the billing integration.
- The screen is on `core.ui.screen`. `donationOptions` is a `Loadable` that stays loading until the
  first query publishes, then is `Empty` when Play returned no products and `Ready` otherwise.
  `SupportEvent.QueryProductDetails` is sent on start and by the failure state's Retry.
- `BillingRepository` reports a failed product query through `purchaseResult`, not by throwing. A
  failure that arrives while the options are still loading therefore becomes `Loadable.Failed` with
  Retry. Once the options show, a failed purchase is an error message and the options stay. The
  message comes from the failure's `reason`: a network failure says to try again, and anything else
  shows the generic error text. Play's developer message is never shown.
- A thrown query failure goes through `toFailed`, so an offline device sees the offline text.
  Billing errors are reported under the support screen's `Support` and `SupportViewModel` names.
- Purchase results are messages shown by `MessageHost` in the page's snackbar host, above the
  shell's bottom chrome.
- The purchase needs the activity, which the screen reads from `LocalActivity.current` and sends
  in `SupportEvent.Donate`. The ViewModel drops its reference once Play has it.
- A purchase launch is guarded against invalid activities and duplicate taps. The buttons stay
  disabled until a result for the selected product arrives, or for 20 seconds so an absent SDK
  callback cannot leave the page busy. A result that arrives after those 20 seconds is still
  shown and reported.
- `SupportScreenContent` opens nothing. The donation and web ad taps reach `SupportScreen` as
  callbacks. A donation reports `begin_checkout` (with the tier as its item) when Play's flow
  launches and `donation_result` when it ends; Firebase's own `in_app_purchase` carries the revenue.
  The web ad button reports `external_link_open` with `link` = `web_ad`.

## Public contracts

- `SupportScreen`, `supportScreen()`, `SupportViewModel`, `SupportUiState`,
  `DonationOption`, `SupportEvent`, `SupportNativeAdCard`, `supportModule` and the donation product
  IDs. `SupportScreenContent` is internal.

## Internal implementations

- Product grouping/formatting and donation UI behavior.

## Current risks

Billing contracts/results exist in common, integration, and support namespaces, creating overlapping
concepts that can be confused during changes.

