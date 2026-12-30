# Google's purchase screen crashes when it opens without a purchase

* **Status:** Fixed by Play Billing 9.2.1, in App Toolkit since `3.0.0-rc3`
* **Issue ID:** `ab47e167269f091f3ffe0938df7bf5e9`
* **Application:** `com.d4rk.netprobe` version `26.09.05` (`137260905`)
* **Date:** September 5, 2026 at 14:59:25 EEST

## Behavior and impact

The app closes when Android opens `ProxyBillingActivity`, the screen the Play Billing Library uses to start a purchase, without the purchase it should show.

## Failure details

```text
java.lang.NullPointerException: Attempt to invoke virtual method 'android.content.IntentSender android.app.PendingIntent.getIntentSender()' on a null object reference
    at com.android.billingclient.api.ProxyBillingActivity.onCreate(ProxyBillingActivity.java:416)
```

## Root cause

In Play Billing 9.1.0, `ProxyBillingActivity.onCreate` reads the purchase from the intent that opened it and uses it without checking that it is there. The report does not say what opened the screen without one.

## Affected area

* **Module:** `:library:integration:billing`
* **Component:** `com.android.billingclient.api.ProxyBillingActivity`, inside Google's library. App Toolkit cannot catch an exception thrown there.

## Fix

Play Billing 9.2.1 checks for the missing purchase and closes the screen. App Toolkit moved to it on December 18, 2026. An app gets the fix by updating App Toolkit to `3.0.0-rc3` or later.

## Verification

`ProxyBillingActivityTest` opens the screen without a purchase on Android 11 and Android 16. With Play Billing 9.1.0 it fails with the reported exception. With 9.2.1 the screen closes and the test passes.

## Still in the manifest

The billing module's manifest makes Google's two purchase screens handle more configuration changes than Google does. That was an attempt to avoid this crash. It did not, because the screen fails on its first start and not when it is recreated. Removing it is safe for this crash, but test a real purchase while the phone rotates and changes theme before you do.

## Artifacts

* [stacktrace.txt](stacktrace.txt)
* [device-info.md](device-info.md)
