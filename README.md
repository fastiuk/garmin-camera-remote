# Camera Remote

[![Build](https://github.com/fastiuk/garmin-camera-remote/actions/workflows/build.yml/badge.svg)](https://github.com/fastiuk/garmin-camera-remote/actions/workflows/build.yml)
[![Release](https://img.shields.io/github/v/release/fastiuk/garmin-camera-remote)](https://github.com/fastiuk/garmin-camera-remote/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/fastiuk/garmin-camera-remote/total)](https://github.com/fastiuk/garmin-camera-remote/releases)
[![Licence](https://img.shields.io/github/license/fastiuk/garmin-camera-remote)](LICENSE)
![Android 13+](https://img.shields.io/badge/Android-13%2B-3DDC84?logo=android&logoColor=white)
![Garmin watches](https://img.shields.io/badge/Connect%20IQ-146%20watches-0B6EFD)

![Camera Remote on a watch and on a phone](docs/banner.png)

Press START on a Garmin watch to open the camera on an Android phone, press it again to take a
photo. It works with the camera app you already have.

| Get it | |
|---|---|
| **Watch** | [Camera Remote in the Connect IQ Store](https://apps.garmin.com/apps/4541ccd4-6105-47d1-99d6-9a745646686e) |
| **Phone, from GitHub** | [camera-remote-for-garmin.apk in the latest release](https://github.com/fastiuk/garmin-camera-remote/releases/latest) |
| **Phone, from Google Play** (beta) | 1. [Join the testers group](https://groups.google.com/g/camera-remote-for-garmin-testers) 2. [Join the test and install the app](https://play.google.com/apps/testing/io.github.fastiuk.spusk) |

- **No strange companion app.** The phone part is a few hundred lines of code, all of it here.
- **No Android permissions**, not even internet access. No ads, no accounts, no tracking.
- **Works with your camera app**, so photos come out as they always do.
- **The watch says what happened**: it vibrates once when the photo was asked for, twice when it
  was not, and shows why.
- English and Ukrainian.

## Install

You need both parts, a phone with Android 13 or newer and Garmin Connect on it.

1. **Watch:** install [Camera Remote](https://apps.garmin.com/apps/4541ccd4-6105-47d1-99d6-9a745646686e)
   from the Connect IQ Store.
2. **Phone**, one of the two:
   - **GitHub:** download `camera-remote-for-garmin.apk` from the
     [latest release](https://github.com/fastiuk/garmin-camera-remote/releases/latest) and open it.
   - **Google Play:** sign in and [join the testers group](https://groups.google.com/g/camera-remote-for-garmin-testers),
     then [join the test](https://play.google.com/apps/testing/io.github.fastiuk.spusk) and
     install the app. Use the same Google account for both.
3. Open Camera Remote for Garmin on the phone, read what it does and agree, then turn it on in the
   accessibility settings.

If Android calls the setting restricted, open App info for the app, choose "Allow restricted
settings" in the menu at the top and try again. Android asks for this when an app does not come
from a store.

The app is new on Google Play. Under Google's rules it can open to everyone there only after a beta
test with at least 12 testers for 14 days in a row, so please stay in the test. Both builds have the
same signature, so you can go from one to the other without removing the app.

The icon can be hidden from the app menu. The app keeps working, and its screen then opens from its
page in the accessibility settings.

<details>
<summary>Check that the APK is genuine</summary>

Releases are signed with a certificate that has this SHA-256 digest:

```
658a7623e083a5920194c95163a4020fa1623c6716f80bd81e0e9d90f21485b3
```

```bash
apksigner verify --print-certs camera-remote-for-garmin.apk
```
</details>

## Why it needs accessibility access

A Bluetooth shutter button is a tiny keyboard. A Garmin watch cannot be one: Connect IQ lets apps
connect to Bluetooth devices but not act as one. So an app on the phone has to press the button,
and Android lets one app press a button in another only through an accessibility service.

That is a broad access: such a service could read any screen. This is what this one does with it:

- when a press arrives from the watch, it checks which app is on the screen;
- if that is a camera app, it finds the shutter button and presses it; if not, it opens the camera
  and looks no further;
- it asks Android for events of camera apps only, and does nothing with them;
- it stores nothing and sends nothing anywhere, except for the result of the press, which goes back
  to the watch. See the [privacy policy](PRIVACY.md).

Android does not hold a service to such promises, so check them in the code: everything happens in
[ShutterService.kt](android/app/src/main/kotlin/io/github/fastiuk/spusk/ShutterService.kt).

![The app asks for consent before it does anything](docs/phone.png)

## How it works

```
watch: START -> Garmin Connect -> phone app -> click on the shutter button, or open the camera
watch: result <- Garmin Connect <- phone app
```

- **Camera apps** are not listed anywhere: an app counts as a camera if it tells Android so
  (`STILL_IMAGE_CAMERA`). Messengers and social networks with a camera inside usually do not.
- **The button** is found by its internal name (`shutter`, `capture` and the like), or else by its
  place: the large round one on the middle line near the end of the screen. If neither gives one
  clear answer, nothing is pressed and the watch says that the button was not found.
- **Fake presses** from other apps are refused: messages are accepted only from the genuine Garmin
  Connect, whose sender permission is tied to Garmin's signature.
- **One press, one photo:** a press that could not be sent is sent once more, and the phone knows it
  by its number. A press that arrives more than 15 seconds late is dropped.

The only dependency is Garmin's own [Connect IQ library](https://central.sonatype.com/artifact/com.garmin.connectiq/ciq-companion-app-sdk).
It is not open source, but it is the official way to get messages from the watch.

## Tested on

| Watch | Phone | Camera apps |
|---|---|---|
| Instinct 3 Solar 45 mm | Pixel 8, Android 17 | Pixel Camera, RawCam |

The watch app is built for 146 watches and was tried in the simulator on 22 different screens.
If it works for you on another watch, phone or camera app, or does not,
[tell about it](https://github.com/fastiuk/garmin-camera-remote/issues).

## Limits

- Messages go through Garmin Connect, so the photo is taken with a short delay.
- The first press opens the default camera app. Any other one has to be opened by hand; after that
  the button works in it too.
- After pairing another watch, turn the service off and on once.
- If the watch says "Could not send", restart Garmin Connect on the phone. It sometimes keeps a
  watch connection that broke off, and neither app can make it let go.
- iPhone is not supported: iOS does not let an app press a button in the Camera app.

## Build

Phone, with the Android SDK:

```bash
android/gradlew -p android assembleDebug
```

Watch, with the [Connect IQ SDK](https://developer.garmin.com/connect-iq/sdk/) and a developer key:

```bash
GARMIN_KEY=~/developer_key watch/build.sh --beta fenix7
```

Copy `watch/bin/Spusk.prg` to `GARMIN/Apps` on the watch. The device id comes from
[manifest.xml](watch/manifest.xml).

The debug build of the phone app talks to the beta watch app (`--beta`), the release build to the
public one. Icons are drawn in [icon](icon) and rendered with `icon/make.py`. In the code the project
is called Spusk, which is Ukrainian for the shutter button.

## Security

Please report security problems [privately](https://github.com/fastiuk/garmin-camera-remote/security/advisories/new),
not in public issues.

## Licence

[MIT](LICENSE). This is not a Garmin product and it is not connected with Garmin. Garmin and
Connect IQ are trademarks of Garmin Ltd. or its subsidiaries.
