# WorkManager crashes at launch on a phone without `JobScheduler.forNamespace`

* **Status:** Open. It needs a fix in WorkManager.
* **Issue ID:** `7c080f7cbf38dfe61fdbdd0f0710a58a`
* **Application:** `com.d4rk.android.apps.apptoolkit` version `26.10.31` (`137261031`)
* **Date:** October 12, 2026 at 19:51:06 EEST

## Behavior and impact

The app closes at launch, every time, on a device that says it runs Android 14 but lacks a method that Android 14 has. One device has reported it.

## Failure details

```text
java.lang.NoSuchMethodError: No virtual method forNamespace(Ljava/lang/String;)Landroid/app/job/JobScheduler; in class Landroid/app/job/JobScheduler;
    at androidx.work.impl.background.systemjob.JobScheduler34.forNamespace(JobScheduler34.java:47)
    at androidx.work.impl.background.systemjob.JobSchedulerExtKt.getWmJobScheduler(JobSchedulerExt.kt:40)
    at androidx.work.WorkManagerInitializer.create(WorkManagerInitializer.java:39)
```

## Root cause

WorkManager calls [`JobScheduler.forNamespace`](https://developer.android.com/reference/android/app/job/JobScheduler#forNamespace(java.lang.String)) on every device that reports Android 14 (API 34) or later. Every real Android 14 has that method. The report says "Pixel 8 Pro, Android 14", so the device most likely runs a modified system that reports a newer Android than it is. [Other apps](https://github.com/ryacub/rayniyomi/issues/1242) see the same crash and suspect the same. That part is not confirmed here.

## Affected area

* **Dependency:** `androidx.work:work-runtime`. App Toolkit's own code schedules no work, but Glance and the Google Mobile Ads SDK both need the library.

## What was checked

| Option                                  | Result                                                                                                                                              |
|-----------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------|
| Update WorkManager                      | 2.12.0 is the newest version on December 30, 2026. Its source still calls the method without a fallback.                                            |
| Go back to WorkManager 2.9.1            | Other apps report that it avoids the crash. Glance and the ads SDK would accept it. Every normal phone would lose the fixes of 2.10, 2.11 and 2.12. |
| Start WorkManager later than app launch | Only moves the crash to the first widget update or ad request.                                                                                      |

Nothing here is worth its cost for one device. Watch [issue 556304570](https://issuetracker.google.com/issues/556304570), and check `JobSchedulerExt.kt` when a WorkManager after 2.12.0 is released.

## Artifacts

* [stacktrace.txt](stacktrace.txt)
* [device-info.md](device-info.md)
