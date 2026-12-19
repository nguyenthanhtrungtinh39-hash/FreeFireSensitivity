# PyzSmooth 2.0 — Mangekyo Red Edition

PyzSmooth is a small Android companion app for Free Fire VN. It is a graphics/performance utility, not a gameplay automation tool.

## Product scope
- One primary feature: **Nhẹ Tâm** (a user-controlled graphics optimization toggle).
- Secondary actions: **Mở Free Fire VN** (`com.garena.ffvn`) and a decorative, non-interactive Mangekyo center overlay.
- Visual direction: near-black space, restrained crimson glow, animated star field, liquid-glass surfaces, and premium sci-fi typography.
- Target device context: Android 16 / Realme; no root.

## Permission and execution model
- Use Shizuku's user-service/remote-process mechanism only after the user explicitly grants Shizuku permission.
- Never request root.
- Check that `com.garena.ffvn` is installed before offering the launch action.
- Show separate states: Shizuku unavailable, permission required, command running, applied, unsupported/failed.
- Do not show success merely because the button was tapped. Read and display command exit status and output.
- The Mangekyo overlay is visual-only (`FLAG_NOT_TOUCHABLE`); it does not read screen content, inject input, access game memory, or automate gameplay.

## Requested command and safety check
The requested command is:

```sh
cmd game set --downscale 2.90281773390 com.garena.ffvn
```

This exact value is unverified and may be outside the supported range on a given Android build. Before applying it, query supported game-mode configuration or command help where available and validate the value. If unsupported, report the error and do not claim optimization succeeded. Do not silently substitute another value.

Android game-mode downscaling is a rendering-resolution setting. It may make the image softer; it does not change touch sensitivity, aim behavior, or game controls.

## Toggle behavior
- ON: validate Shizuku permission, package presence, and command support; execute the requested setting; verify the result where Android exposes a query.
- OFF: restore the device/game default only if a reliable previous value or supported reset operation is available. Otherwise explain that Android does not expose a safe universal inverse; do not invent a reset command.
- Persist only the user's toggle preference, not privileged credentials or shell output.

## Build requirements
- Native Android project (Kotlin).
- Android 16 compatible target SDK, min SDK appropriate for Shizuku support.
- Shizuku API dependency and documented permission flow.
- GitHub Actions build producing a debug APK artifact.
- No API keys, no network requirement for core functionality.

## Acceptance checklist
- [ ] App opens and renders the red-black star background smoothly.
- [ ] Optional Mangekyo overlay is centered, animated, and visual-only.
- [ ] Only one main setting is shown: Nhẹ Tâm.
- [ ] Shizuku permission denial is handled gracefully.
- [ ] Exact command is validated before execution.
- [ ] Command failures are shown honestly.
- [ ] Free Fire VN launch button opens only `com.garena.ffvn`.
- [ ] OFF does not claim to restore defaults unless restoration was verified.
- [ ] CI builds and uploads an installable APK.