# `:library:integration:billing` Logic Graph

## Purpose

Wraps Google Play Billing behind a reusable repository, internal remote data source, and Koin
module.

## Owns

- Play Billing client construction, synchronized connection and reconnection, SDK operations, and
  idempotent client teardown in `DefaultBillingRemoteDataSource`.
- Purchase coordination, settlement decisions, purchase token deduplication, active launch
  attribution, and billing event publication in `DefaultBillingRepository`.
- Public contracts: `BillingRepository`, `PurchaseResult`, `PurchaseEvent`,
  `ProductDetails.primaryOneTimePurchaseOffer()`, and `billingModule`.
- The Play Billing manifest permission merged into consuming applications.

## Does not own

- Donation product IDs or support-screen behavior, owned by `:library:feature:support`.
- Billing client teardown policy beyond the Koin graph's `onClose`.

## Depends on

- [`:library:core:common`](../../core/common/README.md) for `DispatcherProvider` and
  `Activity.isAvailableAt`.
- [`:library:core:telemetry`](../../core/telemetry/README.md) for `DiagnosticsReporter`.

## Used by

- `:sample` and `:library:apptoolkit` for application and integration assembly.
- `:library:feature:support` to query products and launch support purchases.

## Flow chart

```mermaid
flowchart TD
    Feature[Support feature] -->|query product IDs| Repo[DefaultBillingRepository]
    Repo -->|INAPP then unresolved SUBS| Remote[DefaultBillingRemoteDataSource]
    Remote --> Connection{BillingClient ready?}
    Connection -->|no| Retry[Synchronized single-flight connection retry]
    Retry --> Client[Play BillingClient]
    Connection -->|yes| Client
    Client -->|product query| Details[Replaying productDetails Flow]
    Details --> Feature
    Feature -->|launch selected offer| Repo
    Repo -->|single active launch on main| Remote
    Remote --> Client
    Client --> Callback[PurchasesUpdatedListener]
    Callback --> Remote
    Remote -->|purchaseUpdates Flow| Repo
    Repo --> State{Purchase state}
    State -->|purchased one-time product| Consume[Consume one-time donation]
    State -->|product not launched here| Past
    State -->|purchased subscription| Acknowledge[Acknowledge subscription]
    State -->|pending| Result[PurchaseEvent / PurchaseResult Flow]
    State -->|cancelled or error| Result
    Consume --> Result
    Acknowledge --> Result
    Remote -->|connectionEvents Flow| Repo
    Repo -->|startup or reconnect| Past[Query past one-time and subscription purchases]
    Past --> Consume
    Past --> Acknowledge
    Result --> Feature
```

## Architectural decisions

- `DefaultBillingRemoteDataSource` (behind `BillingRemoteDataSource`) owns the `BillingClient`,
  `PurchasesUpdatedListener`, synchronized connection management, SDK calls, retry execution,
  single-resume callback handling, and client teardown. `DefaultBillingRepository` coordinates
  product queries, purchase launches, settlement, token deduplication, active attribution, and
  event publication.
- One `BillingRemoteDataSource` and one `DefaultBillingRepository` are bound per Koin graph. Both
  register `onClose { it?.close() }` and guard `close()` with an `AtomicBoolean`, so teardown
  cancels background scopes and calls `BillingClient.endConnection()` at most once. When a host
  binds its own `BillingRepository` after `billingModule`, neither the default repository nor a
  `BillingClient` is created.
- All connection paths (initial startup, disconnect reconnection, and on-demand reconnection
  before launching a purchase) share one `Mutex` and in-flight `Deferred<BillingResult>` inside
  `DefaultBillingRemoteDataSource`, preventing duplicate `BillingClient.startConnection` calls
  under concurrent requests.
- Every successful connection is reported once as `ConnectionEvent.Connected`, whichever path made
  it: the first connection, a reconnection after a disconnect, an on-demand `ensureConnected()`
  (for example after the startup connection failed), or the client reconnecting on its own. A
  disconnect makes the next connection reportable again. The repository answers each `Connected`
  with past-purchase recovery, so a purchase completed while billing was disconnected is settled
  once billing is back, and token deduplication keeps a repeated recovery from settling it twice.
- `queryProductDetails(productIds)` normalizes non-blank distinct IDs, queries
  `BillingClient.ProductType.INAPP` first, and queries `BillingClient.ProductType.SUBS` only for
  IDs not returned by the one-time query. `FEATURE_NOT_SUPPORTED` from the subscription fallback is
  ignored so devices without subscription support still receive one-time products.
- One-time support purchases are consumable donations. Subscriptions are acknowledged instead,
  because a subscription token cannot be consumed and Play refunds one that is not acknowledged
  within three days. `Purchase` does not carry its product type, so the repository remembers the
  type of each product it launches, and past-purchase recovery queries one-time products and
  subscriptions separately. A purchase reported for a product it did not launch, such as a pending
  purchase completing after a restart or one bought in the Play Store, is settled through those
  typed queries rather than guessed. Completed unsettled purchases are recovered on setup or
  reconnect and settled before success is emitted.
- `PurchaseResult.Failed` carries a typed `reason` for the screen to choose localized text, and
  Play's `debugMessage` for diagnostics only; Google documents that message as not meant for users.
- `purchaseEvents` carries the product IDs of each outcome. A failure or cancel from Play's
  callback names no product, so it belongs to the launch in progress and ends it. A successful
  callback names its products: it ends the launch when one of its purchases is for the launched
  product, or when it carries no purchase at all, so the launch cannot stay in progress for good. Purchases of other products in it, such as one completed on another device or
  a pending purchase that finished, are settled and reported under their own IDs while the launch
  stays attributed. Each launch is its own attempt, compared by identity rather than product ID,
  so the late cleanup of a launch that failed never ends a newer launch, even of the same product.
  Concurrent purchase launches are rejected while a launch is already active so a second request
  cannot overwrite active attribution. An
  empty list marks an outcome that belongs to no known product. A null list comes from the
  interface default, used by an implementation that does not identify products. `purchaseResult`
  exposes the same outcomes without product IDs.
- Product details replay the latest query result; purchase outcomes are buffered one-off events
  that do not replay or park coroutines when no UI is collecting.
- `launchInAppDonationFlow` and `launchSubscriptionFlow` validate
  `activity.isAvailableAt(Lifecycle.State.RESUMED)` before launching, dispatch on
  `dispatchers.main`, re-validate the `WeakReference`-held `Activity` after any reconnect, reject
  missing subscription offer tokens before calling the SDK, and execute
  `BillingClient.launchBillingFlow` on `dispatchers.main`.
- `primaryOneTimePurchaseOffer()` is the only one-time offer selection. It takes the first entry of
  `oneTimePurchaseOfferDetailsList`, which Play Billing 8 added, and falls back to the deprecated
  single `oneTimePurchaseOfferDetails`. The in-app launch and the support screen's price and
  `begin_checkout` value use it, so the price shown always belongs to the offer launched.
- `BillingRepository` has no `close()`. Teardown is owned by `billingModule` via Koin `onClose`.

## Public contracts

- `BillingRepository`, `PurchaseResult`, `PurchaseEvent`,
  `ProductDetails.primaryOneTimePurchaseOffer()`, and `billingModule`.
  Consumers inject `BillingRepository`. Koin constructs the default repository and remote data
  source and closes both when the graph closes.

## Internal implementations

- `BillingRemoteDataSource` and `DefaultBillingRemoteDataSource` (`data/remote`): own
  `BillingClient` creation, synchronized connection and reconnection, `PurchasesUpdatedListener`,
  SDK operations with retry execution (`Simple` and `Exponential`), private `awaitBillingCallback`
  single-resume protection, main-thread `launchBillingFlow`, and idempotent `close()`.
- `DefaultBillingRepository` (`data/repositories`): coordinates `INAPP` and `SUBS` product queries,
  single-active-launch protection, activity availability checks, past-purchase recovery, donation
  consumption, subscription acknowledgement, purchase token deduplication, attribution, and event
  publication.
- `BillingResultMappers.kt` (`data/mappers`): `BillingResult.isRetryable()` and
  `BillingResult.toFailureResult()`.
- `BillingCallResult` and `BillingRetryStrategy` (`data/models`): internal call-result and retry
  configuration models.
- `BillingRetryConstants` (`data/constants`): retry attempt limits, delays, backoff factor, and
  buffer capacity.

## Current risks

### Duplicate purchase-query callbacks

Cleaner issue `05c41df9eee5b548ee99decabc40eb68` reports `Already resumed` from
`BillingRepository.processPastPurchases` after a `SERVICE_UNAVAILABLE` timeout. This is a Toolkit
callback-to-coroutine defect, separate from the unresolved proxy-activity crash below. The
published `3.0.0-pre12` billing AAR still contains the unguarded continuation resume.

The local fix guards every SDK callback inside `DefaultBillingRemoteDataSource` with its private
`awaitBillingCallback` helper for connection setup, purchase queries, product queries, consumption,
and acknowledgement. Each request attempt accepts its first callback atomically and ignores
duplicates and callbacks after cancellation. It preserves the first response and existing retry
policy. Regression tests in `DefaultBillingRemoteDataSourceTest` cover duplicate timeout responses,
concurrent responses, cancellation, and isolation between retries. Consumers need a newly published
Toolkit version containing this fix; an app version increase alone does not establish that it has
shipped. See [the incident report](../../../docs/crashes/fixed/billing-duplicate-callback/README.md).

Billing client and callback behavior is compatibility-sensitive to Play Billing Library upgrades.

The reported `ProxyBillingActivity.onCreate` null-`PendingIntent` crash remains unresolved.
Expanded `configChanges` overrides currently present in the working tree are an unverified
proposal, not a demonstrated fix. This module refactoring does not resolve that SDK crash. See
[SDK activity crash investigation](../../../docs/crashes/open/billing-proxy-activity-null-intent/README.md)
for the bytecode evidence, limits of existing safeguards, and consumer validation requirements.
