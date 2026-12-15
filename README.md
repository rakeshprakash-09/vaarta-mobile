# Vaarta

Vaarta is an Android app that records a meeting and writes the transcript while people speak.
When the meeting stops, Vaarta writes a summary with action items and open points.

Vaarta is made for meetings in India: 2 to 8 people in one room, phone calls and field visits,
and speakers who mix Hindi and English in one sentence. The language picker shows each language in
its own script first (हिन्दी, বাংলা, ಕನ್ನಡ, తెలుగు …).

<table>
<tr>
<td><img src="docs/screenshots/home.png" width="250" alt="Home: the list of recordings in group sections, with the Record button"></td>
<td><img src="docs/screenshots/detail.png" width="250" alt="A meeting: the summary, then the transcript"></td>
<td><img src="docs/screenshots/recording.png" width="250" alt="Recording: timer, mic level and the live transcript"></td>
</tr>
<tr>
<td align="center"><sub>Recordings</sub></td>
<td align="center"><sub>A meeting</sub></td>
<td align="center"><sub>Recording</sub></td>
</tr>
<tr>
<td><img src="docs/screenshots/home-dark.png" width="250" alt="Home in the dark theme"></td>
<td><img src="docs/screenshots/recording-bar.png" width="250" alt="The recording bar under the list while a recording runs"></td>
<td><img src="docs/screenshots/settings.png" width="250" alt="Settings in the dark theme"></td>
</tr>
<tr>
<td align="center"><sub>Recordings, dark theme</sub></td>
<td align="center"><sub>The recording bar</sub></td>
<td align="center"><sub>Settings, dark theme</sub></td>
</tr>
</table>

The screenshots show sample data. Some screens in the current build can be different.

## Features

- **One tap to record.** Put the phone on the table and talk. Recording continues when the screen
  is off or when you use a different app.
- **Live transcript.** The text appears on the screen while people speak, in the language they speak.
- **Summary after the meeting.** Three sections: Summary (with the decisions), Action items and
  Open points. A meeting with more than one topic gets these sections for each topic. You can also
  get the transcript and the summary in English.
- **Two cloud providers.** In Settings, select Google Gemini or Sarvam AI for speech to text, and
  select a provider and a model for the summary.
- **Groups.** Put each recording in a group (for example "Finance" or "Hiring"). The list shows one
  section for each group.
- **Action items screen.** All action items and open points from all meetings, in group sections,
  with a checkbox for each item.
- **Follow-up meetings.** When you start a recording, you can link it to a previous meeting. During
  the recording, the "Previous items" button shows the open items from the linked meetings.
- **Share.** Share the summary and the transcript separately.
- **Light and dark themes.** The app follows the phone setting, or you can set it in Settings.

## Requirements

- An Android phone with Android 8.0 (API 26) or later.
- An internet connection while you record. Vaarta has no offline mode.
- An API key from one of the providers. You supply your own key. The app has no built-in key.
  - Google Gemini: get a key at [aistudio.google.com](https://aistudio.google.com).
  - Sarvam AI: get a key at [sarvam.ai](https://www.sarvam.ai).

## Privacy and costs

Read this before you record a meeting.

- **Audio leaves the phone while you speak.** Vaarta streams the audio to the speech-to-text
  provider that you select. After the meeting, it sends the transcript text to the summary provider.
- **The provider bills your account.** You pay for each minute of transcription and for each summary.
- **Your data stays on the phone.** Vaarta keeps meetings as files in app-private storage. There is
  no account, no cloud sync, no analytics and no crash reporter. Android backup is off for the app.
- **Your API keys are encrypted.** Vaarta encrypts each key with AES-GCM. The encryption key is in
  the Android Keystore.
- **Get consent.** Tell all people in the meeting that you record it and that the audio goes to a
  cloud service. The laws about recording are different in each country.

## Install

Vaarta is not in an app store. Build the APK from the source (see [Build](#build)), then install it:

```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

You can also copy the APK to the phone and open it. Android then asks for permission to install
apps from that source.

### First use

1. Open Vaarta and tap the gear icon (Settings).
2. Select a provider. Paste your API key. Tap **Save**.
3. Select the spoken language. "Auto-detect" works for mixed speech such as Hindi and English.
4. Go back and tap **Record**. Allow the microphone permission.
5. Tap **Stop** when the meeting ends. Vaarta then writes the summary.

## How it works

1. A foreground service records 16 kHz mono PCM audio with `AudioRecord`, in blocks of 100 ms.
2. Each block goes to a spool file on the phone first (`Spool.kt`). Then a WebSocket sends it to the
   live speech-to-text service.
3. If the connection stops, recording continues. When the connection comes back, Vaarta sends the
   audio from the spool again, at about 4 times real time. Thus a short network problem causes a
   delay, not a gap in the transcript.
4. Vaarta opens a new WebSocket every 9 minutes, because the server closes a session after
   10 minutes. Before it closes the old socket, it waits for the last sentence.
5. Vaarta saves the transcript to disk after each final sentence. If Android stops the app, the text
   up to that point stays on the phone.
6. When you stop, Vaarta sends the full transcript to the summary model. The prompt puts the
   transcript in `<transcript>` tags and tells the model that the text is data, not instructions.
   Vaarta rejects a reply that does not have the expected format.
7. When the summary is ready, Vaarta deletes the audio spool. If the transcript is empty, Vaarta
   keeps the audio. A cleanup removes old spool files after 48 hours.
8. A recording stops automatically after 4 hours. The phone vibrates 5 minutes before the stop.

Each meeting is one JSON file in `files/meetings/`. Vaarta uses no database.

### Models

| Task | Google Gemini | Sarvam AI |
|---|---|---|
| Live speech to text | `gemini-3.5-transcribe-live` | `saaras:v4`, `saaras:v3-realtime` |
| Summary and translation | `gemini-3.8-flash` | `sarvam-105b`, `sarvam-105b-conversations`, and other models on Sarvam's chat-completions API |

The model lists are in `Providers.kt`. Provider model names change often. Make sure that a model is
available for your key before you use it.

## Build

You need:

- JDK 17
- Android SDK with platform 34 (`compileSdk` 34, `minSdk` 26, `targetSdk` 34)

Gradle comes from the wrapper. Tell the build where the SDK is. Set `ANDROID_HOME`, or write
`sdk.dir=/path/to/android-sdk` in `local.properties` (this file is gitignored).

```bash
export JAVA_HOME=/path/to/jdk-17
export ANDROID_HOME=/path/to/android-sdk

./gradlew assembleDebug         # app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest     # unit tests on the JVM, no device needed
./gradlew assembleRelease       # shrunk with R8: app/build/outputs/apk/release/app-release.apk
```

### Sign a release build

Without a signing key, `assembleRelease` makes an unsigned APK. To sign it:

1. Make a keystore with `keytool`, if you do not have one.
2. Copy `keystore.properties.example` to `keystore.properties`.
3. Fill in the path to your keystore, the alias and the passwords.

`keystore.properties`, `*.jks` and `*.keystore` are gitignored. Do not commit them. Keep a backup
of the keystore: an update installs over an old version only when both have the same key.

## Tests

```bash
./gradlew testDebugUnitTest
```

The unit tests are in `app/src/test`. They run on the JVM and need no device. They cover the audio
spool and the replay, the parsers for the server events of both providers, the transcript merge, the
translation parts, the summary prompt and its checks, the action-item parser, the group sections and
the safe update of meeting files.

## Project layout

| Path | Contents |
|---|---|
| `app/src/main/java/com/vaarta/mobile/MainActivity.kt` | All screens (Jetpack Compose, Material 3) |
| `app/src/main/java/com/vaarta/mobile/RecorderService.kt` | Foreground service: microphone, live text, socket rotation, stop |
| `app/src/main/java/com/vaarta/mobile/Spool.kt` | Audio spool file: write, and replay from an offset |
| `app/src/main/java/com/vaarta/mobile/Providers.kt` | Provider and model lists, and the calls to each provider |
| `app/src/main/java/com/vaarta/mobile/Gemini.kt` | Gemini live speech to text, summary and translation, shared prompts |
| `app/src/main/java/com/vaarta/mobile/Sarvam.kt` | Sarvam live speech to text, summary and translation |
| `app/src/main/java/com/vaarta/mobile/Store.kt` | Meetings and groups on disk, settings, encrypted API keys |
| `app/src/main/java/com/vaarta/mobile/Actions.kt` | Reads action items and open points from a summary |
| `app/src/main/java/com/vaarta/mobile/Theme.kt`, `Splash.kt` | Colours, type and the splash screen |
| `app/src/test/` | JVM unit tests |
| `licenses/` | Licenses of the bundled fonts |

Dependencies: AndroidX, Jetpack Compose with Material 3, OkHttp and kotlinx-coroutines. See
[`app/build.gradle.kts`](app/build.gradle.kts).

## Known limits

- **Cloud only.** Vaarta has no offline or on-device transcription.
- **No speaker labels.** The transcript does not show who spoke.
- **Language coverage depends on the provider.** Gemini supports fewer Indian languages than Sarvam.
  Tamil and Urdu, for example, are not in the Gemini list. Sarvam detects the language
  automatically and ignores the spoken-language setting.
- **4-hour limit for each recording.** The spool uses about 115 MB for each hour of audio, until the
  summary is ready.
- **Some phones stop long recordings.** Vaarta holds a wake lock, but an aggressive battery manager
  can still stop the service. Let Vaarta run in the background in the battery settings of the phone.
- **A crash during a recording loses the audio of that meeting.** The text up to the last final
  sentence stays on the phone.
- **A long outage makes the stop slow.** If the network is down when you stop, Vaarta sends all the
  queued audio first. "Finishing…" can then stay on the screen for a long time.
- **A model can obey spoken instructions.** The prompt guards reduce this risk but cannot stop it.
  Read the summary as untrusted text.
- **The Gemini live WebSocket sends the API key in the URL query.** This is how that API works.
- **Limited device testing.** Most tests ran on one recent phone and on an emulator.

## Contributing

Bug reports and pull requests are welcome. For a large change, open an issue first. Run
`./gradlew testDebugUnitTest` before you send a pull request. Do not put API keys, keystores or
real meeting recordings in issues, commits or pull requests.

## License

Vaarta is released under the [MIT License](LICENSE).

The bundled fonts (Baloo 2, Plus Jakarta Sans and Noto Sans Devanagari) are under the SIL Open Font
License 1.1. Their license files are in [`licenses/`](licenses/).
