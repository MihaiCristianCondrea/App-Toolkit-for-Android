# IllegalArgumentException with only a helper in its stack

* **Status:** Open. The full stack trace is needed.
* **Application:** `com.d4rk.android.apps.apptoolkit` version `26.10.31` (`137261031`)
* **Date:** October 8, 2026 at 14:41:04

## Behavior and impact

The app closed on a Samsung SM-A055F with Android 15. Nothing shows which screen was open.

## Failure details

```text
Fatal Exception: java.lang.IllegalArgumentException
       at kotlin.jvm.internal.InlineClassHelperKt.throwIllegalArgumentException(InlineClassHelper.kt)
```

## What is known

* The report holds one frame, no message and no session log. The frame is a helper that throws for whoever called it, so it does not say what failed.
* Kotlin has no class with that name. Compose UI has one, `androidx.compose.ui.internal.InlineClassHelperKt`, and it throws the crash in [compose-measure-deactivated-node-exception](../../fixed/compose-measure-deactivated-node-exception/README.md). That crash is from the same app version and five days later.
* So this may be the same crash, which `3.0.0-rc6` fixes. It is not proven: Compose uses that helper in many places.

## What would settle it

The complete stack trace of this issue from Firebase Crashlytics, with the exception's message. If it passes through `LookaheadPassDelegate`, it is the same crash, and this record can join that one. Changing code before that would be a guess.

## Artifacts

* [stacktrace.txt](stacktrace.txt)
* [device-info.md](device-info.md)
