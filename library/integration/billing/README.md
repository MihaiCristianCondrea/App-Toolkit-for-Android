# `:library:integration:billing` Logic Graph

## Purpose

Wraps Google Play Billing behind a reusable repository and Koin module.

## Owns

- Billing client lifecycle, product queries, purchase launches, and purchase-state exposure.
- The `BillingRepository` contract and its `DefaultBillingRepository` Play Billing implementation.
- `PurchaseResult`, and `Activity.isValidForBilling`, which a screen checks before launching a
  purchase.
- One-time offer selection: `ProductDetails.primaryOneTimePurchaseOffer()` picks the offer whose
  price a screen shows and whose token the repository launches.
- The Play Billing manifest permission merged into consuming applications.

## Does not own

- Donation product IDs or support-screen behavior, owned by `:library:feature:support`.
- Narrow teardown contract `BillingCore`, owned by `:library:core:common`.

## Depends on

- [`:library:core:common`](../../core/common/README.md) for `BillingCore`, `DispatcherProvider`,
  and `DiagnosticsReporter`.
  `BillingRepository` extends `BillingCore`, so the core manager can close billing without seeing
  the purchase surface.

## Used by

- `:sample` and `:library:apptoolkit` for application/integration assembly.
- `:library:feature:support` to query products and launch support purchases.

## Flow chart

```mermaid
flowchart TD
    Feature[Support feature] -->|query product IDs| Repo[BillingRepository singleton]
    Repo --> Connection{BillingClient ready?}
    Connection -->|no| Retry[Bounded connection retry]
    Retry --> Client[Play BillingClient]
    Connection -->|yes| Client
    Client -->|product query| Details[Replaying productDetails Flow]
    Details --> Feature
    Feature -->|launch selected offer| Repo
    Repo --> Client
    Client --> Callback[PurchasesUpdatedListener]
    Callback --> State{Purchase state}
    State -->|purchased one-time product| Consume[Consume one-time donation]
    State -->|product not launched here| Past
    State -->|purchased subscription| Acknowledge[Acknowledge subscription]
    State -->|pending| Result[PurchaseResult Flow]
    State -->|cancelled or error| Result
    Consume --> Result
    Acknowledge --> Result
    Repo -->|startup / reconnect| Past[Query past one-time and subscription purchases]
    Past --> Consume
    Past --> Acknowledge
    Result --> Feature
```

## Architectural decisions

- One process-scoped repository owns the single `BillingClient`, its callback listener, connection
  retries, and purchase recovery.
- One-time support purchases are consumable donations. Subscriptions are acknowledged instead,
  because a subscription token cannot be consumed and Play refunds one that is not acknowledged
  within three days. `Purchase` does not carry its product type, so the repository remembers the
  type of each product it launches, and past-purchase recovery queries one-time products and
  subscriptions separately. A purchase reported for a product it did not launch, such as a pending
  purchase completing after a restart or one bought in the Play Store, is settled through those
  typed queries rather than guessed. Completed unsettled purchases are recovered on setup/reconnect
  and settled before success is emitted.
- `PurchaseResult.Failed` carries a typed `reason` for the screen to choose localized text, and
  Play's `debugMessage` for diagnostics only; Google documents that message as not meant for users.
- `purchaseEvents` carries the product IDs of each outcome. A failure or cancel from Play's
  callback belongs to the product whose sheet is open. An empty list marks an outcome that belongs
  to no known product. A null list comes from the interface default, used by an implementation
  that does not identify products. `purchaseResult` exposes the same outcomes without product IDs.
- Product details replay the latest query result; purchase outcomes are buffered one-off events
  that do not replay or park coroutines when no UI is collecting.
- `launchInAppDonationFlow` and `launchSubscriptionFlow` validate `Activity.isValidForBilling()`
  before launching and again on `dispatchers.main` after a reconnect (holding the host `Activity`
  via `WeakReference`), and reject missing subscription offer tokens before calling the SDK.
- `primaryOneTimePurchaseOffer()` is the only one-time offer selection. It takes the first entry of
  `oneTimePurchaseOfferDetailsList`, which Play Billing 8 added, and falls back to the deprecated
  single `oneTimePurchaseOfferDetails`. The in-app launch and the support screen's price and
  `begin_checkout` value use it, so the price shown always belongs to the offer launched.
- `BillingRepository` extends the narrow `BillingCore` teardown contract so common lifecycle code
  can close billing without depending on Play Billing APIs. `billingModule` also registers
  `onClose { it?.close() }` so Koin teardown closes the client and scope cleanly.

## Public contracts

- `BillingRepository`, `PurchaseResult`, `Activity.isValidForBilling()`,
  `ProductDetails.primaryOneTimePurchaseOffer()`, and `billingModule`.
  Consumers inject `BillingRepository`: the implementation is a process-wide singleton behind an
  internal constructor and `DefaultBillingRepository.getInstance(...)`.

## Internal implementations

- `DefaultBillingRepository`: BillingClient callbacks, mutex-guarded connection retries via
  `awaitBillingCallback`, product-detail replay, retry policy, past-purchase queries, donation
  consumption, and subscription acknowledgement.

## Current risks

### Duplicate purchase-query callbacks

Cleaner issue `05c41df9eee5b548ee99decabc40eb68` reports `Already resumed` from
`BillingRepository.processPastPurchases` after a `SERVICE_UNAVAILABLE` timeout. This is a Toolkit
callback-to-coroutine defect, separate from the unresolved proxy-activity crash below. The
published `3.0.0-pre12` billing AAR still contains the unguarded continuation resume.

The local fix uses `awaitBillingCallback` for purchase queries, product queries, and consumption.
Each request attempt accepts its first callback atomically and ignores duplicates and callbacks
after cancellation. It preserves the first response and existing retry policy. Regression tests
cover duplicate timeout responses, concurrent responses, cancellation, and isolation between retries.
Consumers need a newly published Toolkit version containing this fix; an app version increase alone
does not establish that it has shipped. See [the incident report](../../../docs/crashes/fixed/billing-duplicate-callback/README.md).

Billing client and callback behavior is compatibility-sensitive to Play Billing Library upgrades.

The reported `ProxyBillingActivity.onCreate` null-`PendingIntent` crash remains unresolved.
Expanded `configChanges` overrides currently present in the working tree are an unverified
proposal, not a demonstrated fix. See [SDK activity crash investigation](../../../docs/crashes/open/billing-proxy-activity-null-intent/README.md)
for the bytecode evidence, limits of existing safeguards, and consumer validation requirements.
