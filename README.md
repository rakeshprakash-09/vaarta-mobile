# Vaarta

Meeting recorder and transcriber for Android. Tap once, put the phone on the table, and talk. Vaarta
writes the transcript down as you speak — in the language you speak — then summarises the meeting.

Built for Indian meetings: 2–8 people in a room, Hindi and English mixed freely in the same sentence,
phone calls and field visits. Languages are the default assumption here, not a feature: the picker
leads with native script (हिन्दी, বাংলা, ಕನ್ನಡ, తెలుగు …).

> **Status: pre-release, private.** The app runs and is installed on a test phone, but it has not
> been through a release pass. Read [Testing status](#testing-status) for what is verified and
> [Before this repo goes public](#before-this-repo-goes-public) for what still blocks a public repo.

## How it works

- Records 16 kHz mono PCM with `AudioRecord` in a foreground service, so it survives screen-off.
- **A recording stops by itself at 60 min** (`RecorderService.MAX_SEC`). It then follows the normal
  stop path: final flush, save, summary. The record screen says so, and for the last 10 min it shows a flashing banner with a mm:ss countdown. The phone also buzzes at 10, 5 and 1 min left (1, 2, 3 pulses); a Settings switch turns that off. This is a v1 cap, see
  [Known limits](#known-limits).
- Streams the audio to Gemini live STT in 100 ms blocks over a WebSocket
  (`gemini-3.5-transcribe-live`). The transcript grows on screen while people talk.
- Every block also lands in `files/spool/<id>.pcm` first (`Spool.kt`), and the socket is a consumer
  of that file. A dropped socket is therefore a pause, not a loss: on reconnect the sender replays
  from the last sent offset at ~4x real time, and the gap is transcribed late.
- Reopens the socket every 9 min, and early when the server sends `goAway` (it hard-stops at 10).
  Each rotation sends `audioStreamEnd` and waits for the final before closing, so a sentence in
  flight is committed rather than lost. A sentence the server never finalises is taken from the
  interim text.
- On stop, summarises with `gemini-3.8-flash` (`POST /models/…:generateContent`).
- Saves one JSON file per meeting in app-private storage. No DB, no cloud history.
- The audio file is deleted once the transcript has a summary. A blank transcript keeps it — it is
  the only record of that meeting — and a 48 h sweep clears leftovers.

### Recordings screen

- Every recording has a title (auto-dated, renameable from its page) and can carry one group.
- The list shows one section per group that has recordings, in group-list order. A recording with no
  group falls under **Uncategorized**, last. The header reads name · count · chevron, and tapping
  the header row collapses or expands that section.
- A chip row above the list (`All · group · group · Edit`) filters the list to one group. "Edit"
  opens add/rename/delete. A recording joins a group from its own page.
- A group is only a label on a meeting plus a name list, so it can exist while empty, be renamed
  across all its recordings, and be deleted without touching any audio or transcript. An empty group
  gets no section — the chip row is where you see it.

## Privacy

- **Audio leaves the device as you speak.** It streams to Google Gemini live STT. The copy in the app
  says so.
- The transcript is written to app-private storage after every final, so killing the process
  mid-meeting keeps everything spoken so far.
- Summaries send the transcript text to `gemini-3.8-flash`.
- No account, no sync, no analytics, no crash reporter.
- Your Gemini API key is stored in `SharedPreferences` on the device only. It is your key on your
  own Google billing.

## Requirements

- JDK 17, Android SDK platform 34 (`compileSdk` 34, `minSdk` 26, `targetSdk` 34).
- A Gemini API key from [aistudio.google.com](https://aistudio.google.com) — the user supplies it at
  first run. The app has no bundled key, by design.
- Gradle comes from the wrapper. No other build dependencies.

Runtime dependencies are all AndroidX/Material 3, OkHttp, and kotlinx-coroutines — see
[`app/build.gradle.kts`](app/build.gradle.kts).

## Build

Point the build at your JDK 17 and Android SDK. Either export the two variables, or write
`local.properties` with `sdk.dir=/path/to/android-sdk` (that file is gitignored).

```bash
export JAVA_HOME=/path/to/jdk-17
export ANDROID_HOME=/path/to/android-sdk

./gradlew assembleDebug          # -> app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest      # JVM unit tests, no device needed
./gradlew assembleRelease        # R8-shrunk, ~1 MB
```

## Test

```bash
./gradlew testDebugUnitTest
```

**Debug builds use a short cap.** `RecorderService.MAX_SEC` is 90 s and the banner/buzz fire at 60,
30 and 10 s left, so you can test the whole limit path in two minutes. Release builds use 60 min and
10 / 5 / 1 min (`BuildConfig.DEBUG` picks the values). Never hand a debug APK to a real user.

Four suites, 12 tests, all on the JVM: `SpoolTest` (spool write/read and the drain offset),
`DrainTest` (replay from offset, no block skipped), `LiveEventTest` (server event parsing, socket
rotation), `GroupSectionsTest` (group sections: order, unknown group values, Uncategorized last).

## Emulator check

Drives every screen in a headless emulator and captures evidence, before you touch a phone:

```bash
tools/emu-check.sh
# -> /tmp/emu-shots/emu-{1-empty,2-home,3-detail,4-settings,5-record,6-home-130pct}.png
# -> /tmp/emu-shots/emu-crash.txt, emu-errors.txt
```

It needs the debug APK — the fixtures are seeded with `run-as`, which a release build refuses. The
script expects a bootable AVD named `vaarta` reachable over SSH as `laptop-wsl`; read the header of
`tools/emu-check.sh` and adjust it to your own host. The emulator mic is virtual, so real
transcription still needs one pass on a phone.

## Install and first run

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

`-r` keeps existing recordings on an update. Then: Settings (gear) → paste your Gemini API key →
Save → pick a language (default: auto-detect). The key stays in `SharedPreferences` on that device.

## Project layout

| Path | What it is |
|---|---|
| `app/src/main/java/com/vaarta/mobile/MainActivity.kt` | All screens and the app shell (Compose) |
| `app/src/main/java/com/vaarta/mobile/RecorderService.kt` | Foreground recording service, mic level, live text state |
| `app/src/main/java/com/vaarta/mobile/Spool.kt` | PCM spool file: write, replay from offset |
| `app/src/main/java/com/vaarta/mobile/Gemini.kt` | Live WebSocket STT client and the summary call |
| `app/src/main/java/com/vaarta/mobile/Store.kt` | Meetings and groups on disk (`filesDir/meetings/*.json`) |
| `app/src/main/java/com/vaarta/mobile/Theme.kt` | Colour and type tokens |
| `tools/` | Emulator check and fixture-seeding scripts |
| `DESIGN.md`, `PRODUCT.md` | Design tokens and layout rules; product context and decisions |

## Screenshots

<table>
<tr>
<td><img src="docs/screenshots/home.png" width="250" alt="Home: recordings grouped by group, Uncategorized last, orange Record button"></td>
<td><img src="docs/screenshots/home-collapsed.png" width="250" alt="Finance collapsed to its header row"></td>
<td><img src="docs/screenshots/detail.png" width="250" alt="A meeting: summary and transcript"></td>
</tr>
<tr>
<td align="center"><sub>Home, grouped</sub></td>
<td align="center"><sub>Finance collapsed</sub></td>
<td align="center"><sub>A meeting</sub></td>
</tr>
<tr>
<td><img src="docs/screenshots/recording.png" width="250" alt="Recording: timer, mic level and the Stop button"></td>
<td><img src="docs/screenshots/settings.png" width="250" alt="Settings: API key, spoken language, time-limit buzz, privacy"></td>
<td><img src="docs/screenshots/home-dark.png" width="250" alt="Home in dark theme"></td>
</tr>
<tr>
<td align="center"><sub>Recording</sub></td>
<td align="center"><sub>Settings</sub></td>
<td align="center"><sub>Home, dark theme</sub></td>
</tr>
</table>

Top row: one section per group, with a recording that has no group under **Uncategorized**; the
same list with Finance collapsed to its header (the count stays, the rows go); a meeting page.
Bottom row: the recording screen, Settings, and Home in the dark theme. The app follows the phone's
light or dark setting. The look is "Graphite & Orange": grey Material 3 with orange only on what
you can press (see `DESIGN.md`). A dark meeting page is in `docs/screenshots/detail-dark.png`.

The recording shot is from the emulator, which has a virtual mic and a throwaway API key, so it
shows the "no connection" state and a 1-minute debug cap instead of live text.

Captured from the current build on an API 34 emulator, seeded with `tools/fixtures/`. These are
the real UI, not mockups. Regenerate with `tools/emu-check.sh` after any screen change.

## Known limits

- **60 min hard cap per recording (v1).** Why: the summary call sends only the first 60,000
  characters of transcript (`Gemini.summarize`), about an hour of speech. Longer meetings would be
  saved in full but summarised without their end. Also, if the network is down when you stop, the
  app replays all queued audio before it finishes, so a long outage plus a long meeting can leave
  "Finishing…" on screen for a long time. Planned for v2: chunked summaries and a faster stop when
  offline. Not built yet.
- No `WakeLock` is held. An aggressive OEM battery manager may kill a long recording; the transcript
  up to the last final is kept, the audio backup is not.
- **STT is cloud (Gemini) by decision.** On-device STT/LLM was researched and rejected: Moonshine v2
  / Gemma 3 1B would run on 6 GB phones at ~850 MB of models, but cloud gives more languages and
  better Hinglish for far less work. Do not re-open without a cost or privacy reason.
- Gemini 3.5 Transcribe covers 13 Indian languages. Hindi and Indian English are GA; the rest are
  experimental. Tamil, Urdu, Sanskrit, Konkani, Kashmiri, Maithili, Dogri, Bodo, Manipuri and Santali
  are not in its list — auto-detect may still catch them, but the picker does not offer them.
  Sarvam's Saaras covered all 22.
- A socket drop shows a red strip until the replay reconnects. The transcript is on disk after every
  final, so a process kill mid-meeting keeps everything spoken so far.
- Catch-up runs at ~4x real time: a 20 min outage replays in ~5 min. Live audio and catch-up share
  one path (`Spool.drain`), so the replay offset only moves after a socket accepts a block — a block
  is re-sent, never skipped. The cost: a drop at the seam can repeat one 100 ms block, and speech
  detection at the seam is still the model's call.
- Spool cost is 115 MB per hour of meeting, held for as long as the meeting runs. Disk-full is not
  fatal: recording continues live-only and the status line says so.
- No speaker diarization. Live streaming does not support it, and the non-streaming
  `gemini-3.5-transcribe` endpoint that does (up to 8 speakers) needs uploaded files instead.
- A process kill mid-recording loses that meeting — there is no crash-safe ring buffer.
- No offline transcription.

## Testing status

Verified:

- JVM unit tests: 12/12 green (`./gradlew testDebugUnitTest`).
- Emulator pass over every screen: 0 crash lines, 0 app errors at `*:E` in logcat.
- Home screen on a Galaxy S25 Ultra: group sections render with per-group counts; collapsing a
  section hides its rows and keeps the count; expanding restores them.
- 130% system font scale: group headers stay readable, nothing clips.

Not verified yet — this is the list that has to close before "testing is completed":

- A real end-to-end transcription run on a phone with a live API key. The emulator has a virtual mic
  and the fixtures carry a throwaway key, so the socket error path is the only one exercised so far.
- Socket-drop recovery against a real drop: the 100 ms block repeat at the seam, and the ~4x replay.
- Process kill mid-recording (expected to lose that meeting — see Known limits).
- Microphone quality and accuracy in a real room, on real Hinglish.
- Any device below the S25 Ultra. `minSdk` is 26; nothing older has been installed on.
- An Android 14 background-start restriction pass on the foreground service.

## Before this repo goes public

1. **Add a LICENSE.** There is none, so nobody may legally reuse this code. Apache-2.0 suits an
   AndroidX app; GPL-3.0 is the other common pick for this kind of app.
2. **Replace the release signing key.** `release` currently uses the *debug* keystore, so the APK is
   sideload-only (see the note in `app/build.gradle.kts`). Generate a real keystore, keep it out of
   the repo, and document it — otherwise every future build must stay debug-signed to update in
   place.
3. **Keep the screenshots current.** `docs/screenshots/` was captured on build 3.5 with the Graphite & Orange look; re-run
   `tools/emu-check.sh` and re-copy after any screen change (see [Screenshots](#screenshots)).
4. **Re-scan the history for secrets.** Nothing sensitive is in the tree today; the only key-shaped
   string is the throwaway `probe-key` in `tools/fixtures/prefs.xml`. Re-check before flipping.
5. **Add CI.** No workflow exists yet. One job: `assembleDebug` plus `testDebugUnitTest`.
6. **Re-check the Gemini model names and language coverage** against the public API. Coverage in
   particular is a moving target, and a new API key may not have the same access.
7. **Decide what to do with the companion desktop app.** `PRODUCT.md` describes this as the Android
   companion to a Windows Vaarta app. That app is not in this repo — either link it or reword.
8. **Decide on contributions.** No `CONTRIBUTING.md` and no issue templates. Add them only if you
   want outside patches.
