# Consumer integration

The sample demonstrates how a host assembles the Toolkit and implements its extension points. A consumer's resolved version is the compatibility target. Inspect the version catalog or dependency declaration, then the resolved dependency graph, including transitive modules or source substitution when relevant. The sample and source checkout can be ahead of that version.

Look for a public component, slot, binding, resource override, callback, theme, route or configuration hook before adding a local implementation. Put host bindings in the module that owns their product behavior and register them in the app's composition root. Follow the target's existing graph and DI setup. Check that destinations are registered and required bindings are present.

When Toolkit source is absent but the dependency is installed, use the architecture and screen references to design the feature. IDE declarations, resolved artifacts and versioned API documentation establish which signatures can be called. If the required API is missing, explain the limitation and use a supported extension point where one fits. Consider a dependency upgrade only within task scope.

For example, before building a help destination, check whether the installed library already registers one and exposes content or configuration hooks. Reuse the host-owned resources and bindings that the installed version accepts. Verify that the destination opens with the intended content and that any documented fallback works.

## Play in-app updates and reviews

Reusable Play update and automatic review orchestration belongs in App Toolkit, while application-specific review timing belongs to the consuming application. Wrap the root composition in `ProvideAppToolkit` (which resolves `LocalTelemetry`, `LocalInAppUpdateRepository`, and `LocalRequestInAppReview` from Koin with preview-safe defaults) and compose the effects at the UI boundary instead of passing `Activity` references or result launchers into a ViewModel.

Default automatic review timing (preserves session-based launch eligibility):

```kotlin
ProvideAppToolkit {
    AppTheme {
        InAppUpdateEffect()
        InAppReviewEffect()
        ShellHost(graph = graph)
    }
}
```

Contextual review timing (requests only after meaningful app usage at a non-disruptive moment):

```kotlin
ProvideAppToolkit {
    AppTheme {
        InAppUpdateEffect()
        InAppReviewEffect(shouldRequest = reviewReady)
        ShellHost(graph = graph)
    }
}
```

Drive `reviewReady` from the app's own meaningful interaction state rather than using analytics event delivery or Firebase consent as an event bus. In contextual mode, `RequestInAppReviewUseCase` counts meaningful-use sessions rather than ordinary app launches without changing its session threshold or persisted prompt history. Reuse existing composition (`LocalTelemetry`, `ProvideAppToolkit`) and lifecycle (`ActivityLifecycleEffect`, `LifecycleEventsEffect`) abstractions, and keep explicit user-requested review buttons on `ForceInAppReviewUseCase`.
