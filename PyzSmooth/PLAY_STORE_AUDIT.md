# PyzSmooth — Google Play release audit

Status: preparation in progress. This document is not a claim of Google Play approval.

## Verified in source
- Android application ID: `com.pyz.smooth`.
- Display name: `PyzSmooth`.
- App uses Shizuku to run a graphics-setting command for Free Fire VN.
- Manifest declares package visibility for `com.garena.ffvn`.
- Manifest does not declare the Android INTERNET permission.
- The inspected Gradle file has no account system, ads SDK, or analytics dependency.
- The feature is a user-triggered game downscale command; it is not an aim or input automation feature.

## Changes in this preparation commit
- Raise compile SDK and target SDK to API 36 for new Play submissions.
- Increment versionCode/versionName for the next candidate build.
- Upgrade Android Gradle Plugin for API 36.
- CI builds a debug APK and a release AAB draft.

## Important blockers before submission
1. The CI AAB is unsigned. It is a build-validation artifact, not an upload-ready Play bundle. Configure a protected upload keystore and signing values in GitHub Actions secrets before generating the signed release.
2. The Shizuku/shell-command behavior needs a policy review. Google Play may scrutinize apps that use privileged shell execution or alter another app's rendering settings. Do not describe this as an officially supported Garena feature or imply affiliation.
3. The current OFF button does not restore the prior graphics value. It intentionally reports that no safe universal reset is implemented. Do not advertise a reversible ON/OFF toggle until restoration is verified.
4. The exact downscale value is device/OS-dependent. Test on supported Android versions and do not claim universal performance or sensitivity improvements.
5. Publish a publicly accessible, app-specific privacy policy and add an in-app link. Complete the Data safety form to match actual behavior.
6. Prepare store icon, screenshots, short/full descriptions, content rating, support contact, and reviewer instructions.
7. Test the release build on real devices and complete the applicable Play testing track before production.

## Suggested neutral store description (draft)
PyzSmooth is an Android companion utility that provides a user-controlled display-scale setting for a supported game installation. Shizuku permission is required for the optional system command. Compatibility depends on the Android version and device configuration. PyzSmooth is an independent utility and is not affiliated with or endorsed by Garena.

## Do not claim
- Guaranteed higher FPS, lower latency, improved aim, or improved touch sensitivity.
- Support on every Android device.
- An official partnership with Garena.
- A successful reset when the app has not verified restoration.
