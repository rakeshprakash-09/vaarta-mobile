# Vaarta 4.0 — install note

Vaarta records a meeting and writes the transcript while people speak. It then writes a summary.
Version 4.0 is the first build for other users. Distribute the file `vaarta-4.0.apk`.

## What you need

- An Android phone with Android 8.0 or later. The build is tested on a Galaxy S25 Ultra.
- A Gemini API key. Get it from [aistudio.google.com](https://aistudio.google.com) → API keys.
- An internet connection while you record. Vaarta has no offline mode.

## Install

1. Copy `vaarta-4.0.apk` to the phone.
2. Open the file. Android asks for permission to install an unknown app. Allow it for that app only
   (Files or Chrome). The exact wording changes with the Android version.
3. Tap **Install**, then **Open**.
4. Tap the gear icon. Paste your API key. Tap **Save**.

## Use

1. Tap **RECORD**. Put the phone on the table.
2. Talk. The transcript appears on the screen as people speak.
3. Tap **STOP**. Vaarta writes the summary.
4. Open the meeting to read the transcript. Share it or delete it from the same page.

## Costs — read this

- The API key is yours. Google bills your account for every minute of transcription.
- Audio streams to Google while you speak. A long meeting is not free.
- Vaarta stops a recording by itself after 4 hours.

## Privacy

- Audio leaves the phone as you speak. It goes to Google Gemini live transcription.
- The summary sends the transcript text to Google.
- Your key stays in the app's private storage on the phone.
- No account, no cloud history, no analytics.

## Known limits

- No speaker labels. The transcript does not say who spoke.
- Tamil, Urdu and 9 other languages are not in the picker. Gemini does not support them yet.
  Auto-detect can still find some of them.
- A lost connection shows a red strip. Vaarta replays the missing audio when the network returns.
- Vaarta keeps the transcript on the phone if the summary fails. It keeps the audio too.
- Android may stop a long recording on phones with an aggressive battery manager. Allow Vaarta to
  run in the background in the battery settings.

## Remove it

Uninstall Vaarta in Settings › Apps. This deletes every recording, transcript and your API key.

## Send feedback

Send the phone model, the Android version and what you did when the problem happened.
