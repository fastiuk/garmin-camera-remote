# Google Play listing

Category: Tools. Free, no ads, no in-app purchases, not aimed at children.
Website: https://github.com/fastiuk/garmin-camera-remote
Privacy policy: https://github.com/fastiuk/garmin-camera-remote/blob/main/PRIVACY.md
Pictures: `icon-512x512.png`, `feature-graphic-1024x500.png`, `phone-1.jpg`, `phone-2.jpg`.

## English (default)

**App name:** Camera Remote for Garmin

**Short description:** Take photos with your phone's camera app from a Garmin watch

**Full description:**

Press START on your Garmin watch to open the camera on the phone, press it again to take a photo. It works with the camera app you already have.

This app is the phone part. You also need the free watch app Camera Remote from the Connect IQ Store, and Garmin Connect on the phone.

WHAT IT DOES
• Opens the default camera when no camera app is on the screen
• Presses the shutter button of the camera app on the screen
• Tells the watch what happened: the watch vibrates once when it worked, twice when it did not, and shows why

HOW IT USES THE ACCESSIBILITY SERVICE
The app uses Android's AccessibilityService API to press the shutter button when you press START on the watch. Android lets one app press a button in another only this way. At that moment, and only then, it checks which app is on the screen and, if it is a camera app, finds the shutter button by the names and places of the buttons. Nothing is stored, collected or shared. The app asks for your consent before it does anything, and you can turn the service off at any time.

NOTHING ELSE
• No internet access and no Android permissions
• No ads, no accounts, no tracking
• Open source: https://github.com/fastiuk/garmin-camera-remote

GOOD TO KNOW
• The photo is taken with a short delay, because messages go through Garmin Connect
• The icon can be hidden from the app menu, the app keeps working

This is not a Garmin product and it is not connected with Garmin. Garmin and Connect IQ are trademarks of Garmin Ltd. or its subsidiaries.

## Ukrainian

**App name:** Camera Remote for Garmin

**Short description:** Знімай камерою телефона з годинника Garmin

**Full description:**

Натисни START на годиннику Garmin, щоб відкрити камеру на телефоні, натисни ще раз, щоб зробити фото. Працює з камерою, яка вже є на телефоні.

Це частина для телефона. Ще потрібна безкоштовна апка для годинника Camera Remote з Connect IQ Store і Garmin Connect на телефоні.

ЩО ВОНА РОБИТЬ
• Відкриває основну камеру, якщо на екрані немає камери
• Натискає кнопку спуску в камері, яка на екрані
• Каже годиннику, що сталося: він вібрує раз, якщо вийшло, двічі, якщо ні, і показує причину

НАВІЩО СПЕЦІАЛЬНІ МОЖЛИВОСТІ
Апка використовує AccessibilityService API, щоб натиснути кнопку спуску, коли ти тиснеш START на годиннику. Натиснути кнопку в іншій апці Android дозволяє лише так. У цю мить, і лише тоді, вона перевіряє, яка апка на екрані, і, якщо це камера, шукає кнопку спуску за назвами й розташуванням кнопок. Нічого не зберігається, не збирається й нікому не передається. Спершу апка питає твою згоду, а вимкнути службу можна будь-коли.

БІЛЬШЕ НІЧОГО
• Без доступу до інтернету й без дозволів Android
• Без реклами, реєстрації й стеження
• Відкритий код: https://github.com/fastiuk/garmin-camera-remote

ВАРТО ЗНАТИ
• Фото робиться з невеликою затримкою, бо повідомлення йдуть через Garmin Connect
• Значок можна сховати з меню, апка працюватиме далі

Це не продукт Garmin, і з Garmin він не пов'язаний. Garmin і Connect IQ — торговельні марки Garmin Ltd. або її дочірніх компаній.

## Answers for the Play Console forms

**Data safety:** no user data is collected or shared. The app has no internet access.

**Accessibility declaration**

- Is it an accessibility tool: no.
- Use: app functionality.
- Collects or shares personal or sensitive data through it: no.
- Description: The user presses START on a Garmin watch, and the app presses the shutter button of the camera app on the phone's screen. If no camera app is on the screen, it opens the default one. Each action follows one press of the user on the watch, by a fixed rule. The app reads the names, places and sizes of the buttons of camera apps only, at the moment of the press, to find the shutter button, and keeps nothing. No other API lets an app press the shutter button of the user's own camera app.

**App access for review:** all screens are open without an account. Taking a photo needs a Garmin watch with the Camera Remote app; the video shows it.

## Video for the accessibility declaration

One take, the phone and the watch both in the frame, the app freshly installed:

1. Open the app from the menu. Scroll slowly through the whole text about the accessibility service.
2. Tap "Not now": the app closes. Open it again: the same text is there.
3. Tap "I agree", then "Accessibility settings", and turn the service on.
4. Go to the home screen. Press START on the watch: the camera opens. Press it again: a photo is taken.
