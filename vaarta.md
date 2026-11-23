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
- Speech to text: Gemini live STT (`gemini-3.5-transcribe-live`).
- Summary: Gemini `gemini-3.8-flash` through `generateContent`.
- Storage: app-private files. One JSON file per meeting. No database.
- Build: Gradle with the wrapper. JDK 17. `compileSdk` 34, `minSdk` 26, `targetSdk` 34.
- Version: 4.0 (`versionCode` 14).
- Tests: JUnit on the JVM. 10 test files in `app/src/test`.
- Tools: emulator scripts and a fake Gemini server in `tools/`.
- WSL build: run `. tools/wsl-env.sh` first. It sets `JAVA_HOME` and `ANDROID_HOME`. The gitignored `keystore.properties` and `local.properties` point to the release key and the SDK. Build with `./gradlew testDebugUnitTest assembleRelease`. The release key is in `~/.hermes/keys` and is also on homebot.

## Main modules

All code is in `app/src/main/java/com/vaarta/mobile/`.

| File | Role |
|---|---|
| `MainActivity.kt` | All screens and the app shell (about 1,400 lines). |
| `RecorderService.kt` | Foreground service. Mic capture, mic level, live text state, socket rotation, stop path. |
| `Gemini.kt` | Live WebSocket STT client. Summary call. Translation in parts. |
| `Spool.kt` | PCM spool file. Write, and replay from an offset. |
| `Store.kt` | Meetings and groups on disk (`filesDir/meetings/*.json`). `Store.update` changes one meeting on the newest file under one lock. |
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
4. The socket sender reads from the spool and streams to Gemini live STT.
5. The server returns interim and final text. The transcript grows on screen.
6. Each final is saved to disk, so a process kill keeps the text spoken so far. A final that extends the last paragraph replaces it, because the server can resend the running sentence.
7. If the socket drops, the sender replays from the last sent offset at about 4x real time.
8. The socket reopens every 9 minutes, or early on `goAway`. Each rotation commits the sentence in flight.
9. On stop, the service flushes the final text and saves the meeting JSON.
10. The full transcript goes to `gemini-3.8-flash` for the summary.
11. The English translation goes in parts of 30,000 characters.
    Every write after the first save uses `Store.update`: it changes one field on the newest file. The user can rename a meeting or set its group while the slow steps run, and the service does not undo that edit. The detail screen reloads the meeting on each service status change.
12. After a summary exists, the audio spool is deleted. A blank transcript keeps its audio. A 48 h sweep clears leftovers.
13. A recording stops by itself after 4 hours.

## Current status

- Release 4.0 is signed with the Vaarta release key. It is ready for first testers.
- Recent work: fix for a lost rename, group and summary when the user edits a meeting during summarising (see Data flow, step 11). A detailed summary prompt, a tag dropdown on the recordings list, and the Baloo 2 / Plus Jakarta Sans / Noto Sans Devanagari type.
- Branch `main` is clean. The last merged pull request is #6.
- Verified:
  - JVM unit tests pass (27 tests, last run 2026-11-22).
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
- Gemini covers 13 Indian languages. Tamil and Urdu are not in its list.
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

1. Run a real test on a phone with a live API key.
2. Test socket-drop recovery and Android 14 service rules.
3. Test on a device below the S25 Ultra.
4. Update the README for the tag dropdown and the real test count.
5. Add a pre-stop warning before the 4 h cap.
6. Check the Gemini model names and language coverage against the public API.
7. Before a public repo: add a LICENSE, add CI (`assembleDebug` and `testDebugUnitTest`), and re-scan the history for secrets.
9. Decide how to treat the Windows companion app in the docs.
10. Consider a `WakeLock` or a crash-safe audio buffer.
