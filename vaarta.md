# Vaarta — App Summary (vaarta.md)

## Purpose

Vaarta is an Android app that records a meeting and transcribes it as people speak.
It supports Hindi, English, and mixed Hindi-English speech.
After the meeting, it writes a summary with action items and open points.
The goal is one tap to record, then read the summary and share or delete it.

## Users

- Indian knowledge workers.
- Meetings of 2 to 8 people in one room.
- Phone calls and field visits.
- Speakers who mix Hindi and English in one sentence.
- The language picker shows native script first.

## Tech stack

- Language: Kotlin.
- UI: Jetpack Compose with Material 3.
- Network: OkHttp (WebSocket and HTTP). Async work: kotlinx-coroutines.
- Audio: `AudioRecord`, 16 kHz mono PCM, in a foreground service.
- Providers: the user picks one per task in Settings. Gemini or Sarvam AI.
- Speech to text: live streaming over a WebSocket. Gemini `gemini-3.5-transcribe-live`, or Sarvam `saaras:v4` / `saaras:v3-realtime` (realtime endpoint, `codemix` mode, language always auto-detected: the spoken-language setting is ignored).
- Summary and translation: Gemini `gemini-3.8-flash` (`generateContent`), or Sarvam Token Factory serverless models (`/v2/chat/completions`, `reasoning_effort` low): `sarvam-105b`, `sarvam-105b-conversations`, `deepseekv4.1-flash-1017` (and `-interactive`), `glm5.3-flash`, `glm5.3`, `gemma4`.
- API keys: one per provider, AES-GCM encrypted with an Android Keystore key, in app-private prefs.
- Storage: app-private files. One JSON file per meeting. No database.
- Build: Gradle with the wrapper. JDK 17. `compileSdk` 34, `minSdk` 26, `targetSdk` 34.
- Version: 4.0 (`versionCode` 14).
- Tests: JUnit on the JVM. 12 test files in `app/src/test`.
- Tools: emulator scripts and a fake Gemini server in `tools/`.
- WSL build: run `. tools/wsl-env.sh` first. It sets `JAVA_HOME` and `ANDROID_HOME`. The gitignored `keystore.properties` and `local.properties` point to the release key and the SDK. Build with `./gradlew testDebugUnitTest assembleRelease`. The release key is in `~/.hermes/keys` and is also on homebot.

## Main modules

All code is in `app/src/main/java/com/vaarta/mobile/`.

| File | Role |
|---|---|
| `MainActivity.kt` | All screens and the app shell (about 1,500 lines). Includes `ActionsScreen`. |
| `Actions.kt` | Reads the `## Action items` and `## Open points` bullets from a summary. |
| `RecorderService.kt` | Foreground service. Mic capture, mic level, live text state, socket rotation, stop path. |
| `Providers.kt` | Provider and model lists, `Cfg`, the `SttSession` interface, and the `Stt` / `Llm` dispatch. |
| `Gemini.kt` | Gemini live WebSocket STT client. Summary call. Translation in parts. Shared prompts and `chunks`. Prompt-injection guards for both providers: `wrap` (transcript in `<transcript>` tags), `checkSummary`, `checkTranslation`. |
| `Sarvam.kt` | Sarvam realtime WebSocket STT client. Chat-completions summary and translation. |
| `Spool.kt` | PCM spool file. Write, and replay from an offset. |
| `Store.kt` | Meetings and groups on disk (`filesDir/meetings/*.json`). `Store.update` changes one meeting on the newest file under one lock. Settings, provider choice, and Keystore-encrypted keys. |
| `Theme.kt` | Colour and type tokens ("Inland Letter" look). |
| `Splash.kt` | Splash screen with one stamp per Indian script. |

Other files:

- `README.md` holds the full detail.
- `DESIGN.md` holds the design tokens.
- `PRODUCT.md` holds the product context.
- `docs/INSTALL.md` is the install note for testers.

## Data flow

1. The user taps Record. `RecorderService` starts as a foreground service.
2. `AudioRecord` produces 100 ms PCM blocks.
3. Each block is written to `files/spool/<id>.pcm` first.
4. The socket sender reads from the spool and streams to the chosen live STT.
5. The server returns interim and final text. The transcript grows on screen.
6. Each final is saved to disk, so a process kill keeps the text spoken so far. A final that extends the last paragraph replaces it, because the server can resend the running sentence.
7. If the socket drops, the sender replays from the last sent offset at about 4x real time.
8. The socket reopens every 9 minutes, or early on `goAway`. Each rotation commits the sentence in flight.
9. On stop, the service flushes the final text and saves the meeting JSON.
10. The full transcript goes to the chosen summary model, inside `<transcript>` tags. The prompt says the text is data. A summary without a `## ` heading fails. A translated part with a length far off the source (under 1/4 or over 4x, for parts of 200 chars or more) fails. The old transcript stays on a failure.
11. The English translation goes in parts: 30,000 characters for Gemini and most Sarvam models, 12,000 for `sarvam-105b-conversations`.
    Every write after the first save uses `Store.update`: it changes one field on the newest file. The user can rename a meeting or set its group while the slow steps run, and the service does not undo that edit. The detail screen reloads the meeting on each service status change.
    Action items screen: the Home top bar has a check icon. The screen lists action items and open points from every summary, in group sections. Action items and open points are in separate sections, and each line has a checkbox. A tick is saved in the meeting JSON (`done`, the item text). A new summary changes the text, so old ticks do not apply.
    Start picker: Record opens a dialog with a group and a previous meeting (default: last used group, its newest summarised meeting). Skip starts with neither. The pick goes to `RecorderService.start` as extras. The new meeting gets that group and a `prev` id in its JSON. The recording screen has a "Previous items" icon button when a previous meeting is set. It is a list icon in the top right corner. It opens a bottom sheet with the action items and open points (separate sections, checkboxes, saved on the old meeting) of every meeting linked back through `prev` (`prevChain`, nearest first). The pick is in `RecorderService.prevId`, so it survives an activity restart. Both pickers have a search box that filters the list.
    Delete: the action items, open points and ticks live in the meeting file, so they go with it. A meeting that followed the deleted one is linked to the one before it (`Store.deleteIn`), so the chain stays whole.
12. After a summary exists, the audio spool is deleted. A blank transcript keeps its audio. A 48 h sweep clears leftovers.
13. A recording stops by itself after 4 hours.

## Current status

- Release 4.0 is signed with the Vaarta release key. It is ready for first testers.
- Recent work: a start picker (group and previous meeting, with search) and a Previous items sheet on the recording screen (JVM tests pass; not tested on a phone). Before that: an Action items screen by group, with a done checkbox for each item (JVM tests pass; not tested on a phone). Before that: prompt-injection guards for the summary and translation calls (JVM tests pass; not tested against a live model). Before that: Sarvam AI as a second provider, with provider and model dropdowns and encrypted keys. Before that: fix for a lost rename, group and summary when the user edits a meeting during summarising (see Data flow, step 11). A detailed summary prompt, a tag dropdown on the recordings list, and the Baloo 2 / Plus Jakarta Sans / Noto Sans Devanagari type.
- Branch `main` is clean. The last merged pull request is #6.
- Verified:
  - JVM unit tests pass (including the new Sarvam parser tests) and the debug build compiles, 2026-11-23.
  - The signed release APK installs and launches on an API 34 emulator.
  - A WSL build gives a signed release APK with the Vaarta key (SHA-256 `e1eb1d4f…`), the same key as on homebot.
  - An end-to-end recording passes against a fake Gemini endpoint.
  - The home screen works on a Galaxy S25 Ultra with group sections.

## Open problems

- The growing-sentence fix in `Transcript.add()` passes a plain-JVM check, but it is not built into an APK. It is not tested on a phone. The raw server frames are not logged, so the cause is not confirmed.
- A new sentence that starts with the whole previous sentence is merged into it by that fix.
- The lost-update fix has a JVM test (`StoreUpdateTest`). It is not built or tested on a phone yet.
- No test on a real phone with a live API key and real Hinglish speech.
- No test of socket-drop recovery against a real drop.
- No test below the S25 Ultra. No test on Android 14 background-start rules for the service.
- A process kill during a recording loses that meeting. The text spoken so far stays on disk, but the audio does not.
- No `WakeLock`. An aggressive battery manager can kill a long recording.
- No speaker diarization. No offline transcription.
- Gemini covers 13 Indian languages. Tamil and Urdu are not in its list. Sarvam auto-detects and covers more, including Tamil and Urdu.
- Sarvam works on a Galaxy S25 Ultra (user test, 2026-11-23): live STT and summary. A summary with DeepSeek (`deepseekv4.1-flash-1017` family) also worked. Not checked: the GLM and Gemma models and `sarvam-105b-conversations`, the `max_tokens` caps (32768, or 16384 for the 32K-context conversations model), the `reasoning_effort` value on each model, long meetings, and Hindi quality of the non-Sarvam models.
- The injection guards cannot stop a model that obeys a spoken instruction and still keeps the format. The summary stays untrusted text. The Gemini live WebSocket key is in the URL query.
- The fake server in `tools/` speaks only the Gemini protocol.
- A key saved before this change moves to encrypted storage on first read. A restored backup cannot decrypt it, and the user enters it again.
- A long network outage plus a long meeting can leave "Finishing…" on screen for a long time.
- No warning before the 4 h stop.
- The README is stale in places. It still describes the group filter as a chip row. The code now uses a dropdown.
- The README says 8 suites and 24 tests. The test folder now holds 9 files, including `ShareTextTest` and `SummaryPromptTest`. Check the count.
- The model names `gemini-3.5-transcribe-live` and `gemini-3.8-flash` are not checked against the public API.
- The app is not ready for a public repo:
  - There is no LICENSE.
  - There is no CI.
  - The history is not re-scanned for secrets.
  - The companion Windows app that `PRODUCT.md` mentions is not in this repo.

## Next steps

0. Test the Action items screen, the start picker and the Previous items sheet on a phone.

1. Run a real test on a phone with a live API key for Gemini, and a long meeting on Sarvam.
2. Test socket-drop recovery and Android 14 service rules.
3. Test on a device below the S25 Ultra.
4. Update the README for the tag dropdown and the real test count.
5. Add a pre-stop warning before the 4 h cap.
6. Check the Gemini model names and language coverage against the public API.
7. Before a public repo: add a LICENSE, add CI (`assembleDebug` and `testDebugUnitTest`), and re-scan the history for secrets.
9. Decide how to treat the Windows companion app in the docs.
10. Consider a `WakeLock` or a crash-safe audio buffer.
