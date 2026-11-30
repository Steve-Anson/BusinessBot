# Business Bot v0.3 — on-device screen reader prototype

## Implemented
- Android Accessibility Service screen capture (Android 11+).
- Event-driven capture with an 1.8 second throttle.
- On-device ML Kit Latin OCR; no LLM or OCR API key.
- App screen to enable accessibility, manually capture, and inspect recognised text.
- Suggestion/Autonomous mode preference selector.
- GitHub Actions workflow to build a debug APK.

## Not implemented yet
- Full board/tile recognition, player/cash parsing, ownership inference.
- Strategy recommendations from live OCR.
- Automatic game taps. The Autonomous selector is only a saved preference in this prototype; it does not control the game.

## Build on GitHub (phone-only workflow)
1. Create a GitHub repository and upload this project folder's contents.
2. Open the repository's Actions tab.
3. Run **Build Business Bot APK** (or push to `main`).
4. Download the `business-bot-debug-apk` artifact from the completed workflow.
5. Extract `app-debug.apk` and install it on Android.

## Phone setup
1. Open Business Bot.
2. Tap **Enable Screen Inspection**.
3. In Android Accessibility settings, enable **Business Bot Screen Reader**.
4. Open Business Game, return to Business Bot and tap **Capture and Read Current Screen**.
5. Tap **Refresh Recognised Text** to inspect OCR output.

Screen capture may be blocked by Android for protected/secure screens. Accessibility permission is powerful; enable it only for this app and disable it when not using the bot.
