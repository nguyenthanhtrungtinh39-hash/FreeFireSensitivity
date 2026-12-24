# PyzCache — PyzTech

Android cache trimming helper for Shizuku.

- Schedules Android's `pm trim-caches 999G` request every 6 hours with WorkManager.
- Offers a manual one-shot clean.
- Does not invoke `pm clear` and does not delete application data or user files.
- Android decides which eligible caches can be trimmed. Periodic work is inexact and may be delayed by Doze/battery policy.
- Shizuku must be running and authorized when the worker executes. In wireless debugging mode, Shizuku generally needs to be started again after reboot.

Build: `gradle assembleDebug` from this directory.
