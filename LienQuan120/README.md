# LQ 120Hz

Standalone Android helper for Garena Liên Quân Mobile VN.

- Target game package: `com.garena.game.kgvn`
- Uses Shizuku user service with a strict allowlist; no arbitrary shell command input.
- Checks the display modes reported by Android before applying a 120Hz preference.
- Backs up `peak_refresh_rate` and `min_refresh_rate` before changing them.
- Includes a restore button to return those two settings to their saved values.
- Can launch the installed Liên Quân app.

## Important limitation

This app changes Android's display refresh-rate preference only. A 120Hz display does not guarantee 120 FPS in a game. The game must expose/support a 120 FPS mode and the device must sustain it. The app does not patch game files, modify game memory, or bypass the game's own FPS limits.

## Build

GitHub Actions workflow: `.github/workflows/lienquan120-build.yml`

Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`

## Use

1. Start Shizuku using the method supported by your Android version.
2. Open LQ 120Hz and grant its Shizuku permission.
3. Tap **Bật chế độ 120Hz**.
4. Tap **Mở Liên Quân Mobile** and check the game's own FPS setting and in-game performance.
5. Use **Khôi phục cài đặt cũ** to restore the two display settings saved before activation.
