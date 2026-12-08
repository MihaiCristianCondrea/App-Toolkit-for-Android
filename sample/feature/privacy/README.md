# `:sample:feature:privacy` Logic Graph

## Purpose

Provides the sample application's privacy feature boundary mirroring
[`:library:feature:privacy`](../../../library/feature/privacy/README.md). Any sample-specific
privacy overrides, legal-link bindings, localized resources, or tests belong here.

## Owns

- Sample-specific privacy configuration, resource overrides, and tests when the sample diverges
  from the library's defaults. Today the sample uses the Toolkit's defaults directly, so this
  module carries no duplicate code or placeholder resources.

## Does not own

- `PrivacyScreen`, `PrivacyViewModel`, `PrivacySettingsSearchDataSource`,
  `privacySettingsScreen()`, `privacyModule`, and the shared privacy strings, owned by
  [`:library:feature:privacy`](../../../library/feature/privacy/README.md).
- `PermissionsActivity`, the page Android's permission manager opens, owned by
  [`:library:feature:permissions`](../../../library/feature/permissions/README.md).
- Consent collection and host consent requests, owned by `:library:integration:consent` and wired
  by `:sample:app`.
- The root Settings row that opens `PrivacySettingsScreen`, owned by
  [`:sample:feature:settings`](../settings/README.md).

## Depends on

- [`:library:feature:privacy`](../../../library/feature/privacy/README.md), exported as `api`.

## Used by

- [`:sample:app`](../../app/README.md).

## Architectural decisions

- The module stays minimal without placeholder Kotlin files or an empty `AndroidManifest.xml`.
  `SampleManifestContractTest` rejects placeholder manifests that contribute no entries.
- Library privacy code is never copied here; host overrides extend or replace library contracts
  only when the sample needs behavior distinct from the Toolkit default.

## Public contracts

- Re-exports the public API of `:library:feature:privacy`.

## Internal implementations

None.

## Current risks

Adding an empty manifest or duplicating `:library:feature:privacy` resources without intent will
either fail `SampleManifestContractTest` or shadow library updates silently.
