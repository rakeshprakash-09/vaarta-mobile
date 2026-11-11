# Vaarta Android

Meeting recorder + transcriber for Android. Companion to the Windows Vaarta app, same engine.

- Records 16 kHz mono PCM with `AudioRecord` in a foreground service (survives screen-off).
- Streams it to Gemini live STT in 100 ms blocks (WebSocket, `gemini-3.5-transcribe-live`), so the
  transcript grows on screen while people talk.
- Every block also lands in `files/spool/<id>.pcm` first (`Spool.kt`). The socket is a consumer of that
  file, so a drop is a pause: on reconnect the sender replays from the last sent offset at ~4x real
  time and the gap gets transcribed late instead of lost.
- Reopens the socket every 9 min, and early when the server sends `goAway` (it hard-stops at 10).
  Each rotation sends `audioStreamEnd` and waits for the final before closing, so a sentence in flight
  is committed rather than lost. A sentence the server never finalises is taken from the interim text.
- The audio file is deleted once the transcript has a summary. A blank transcript keeps it (it is the
  only record of that meeting); a 48 h sweep clears leftovers.
- Saves one JSON file per meeting in app-private storage; no DB, no cloud history.
- Every recording has a title (auto date, renameable from its page) and can carry one group. A group is
  just a label on the meeting plus a name list, so it can exist while empty, be renamed across all its
  recordings, and be deleted without touching audio or transcripts.
- On stop, summarizes with `gemini-3.8-flash` (`POST /models/…:generateContent`).

## Design

Light "Indigo & Haldi" system, Material 3 structure, system fonts. Tokens, layout, logo and motion in [DESIGN.md](DESIGN.md); product context in [PRODUCT.md](PRODUCT.md).

## Build

Toolchain on homebot: `JAVA_HOME=~/opt/jdk17`, `ANDROID_HOME=~/opt/android-sdk` (platform 34).

```bash
cd ~/work/vaarta-android
JAVA_HOME=~/opt/jdk17 ANDROID_HOME=~/opt/android-sdk ./gradlew assembleDebug
# -> app/build/outputs/apk/debug/app-debug.apk
JAVA_HOME=~/opt/jdk17 ANDROID_HOME=~/opt/android-sdk ./gradlew testDebugUnitTest
JAVA_HOME=~/opt/jdk17 ANDROID_HOME=~/opt/android-sdk ./gradlew assembleRelease   # R8-shrunk, ~1 MB
```

## Emulator check (before touching the phone)

```bash
tools/emu-check.sh        # boots headless AVD in laptop WSL, drives every screen
# -> /tmp/emu-shots/emu-{1-empty,2-home,3-detail,4-settings,5-record,6-home-130pct}.png + crash log
```
Uses the debug APK (fixtures are seeded with `run-as`). Emulator mic is virtual, so real
transcription still needs one pass on the phone.

## Install (S25 Ultra over wireless adb)

```bash
adb connect <phone-ip>:<port>          # port from adb mdns services, rotates on reboot
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## First run

Settings (gear) → paste a Gemini API key from aistudio.google.com → Save. Pick language (default: auto-detect).
Key lives in SharedPreferences on the device only.

## Known limits

- STT is cloud (Gemini) by decision: on-device STT/LLM was researched (Moonshine v2 / Gemma 3 1B fit mid-range phones, ~850 MB) and rejected. Do not re-open without a cost or privacy reason.
- Gemini 3.5 Transcribe covers 13 Indian languages (Hindi and Indian English are GA, the rest
  experimental). Tamil, Urdu, Sanskrit, Konkani, Kashmiri, Maithili, Dogri, Bodo, Manipuri, Santali are
  not in its list — auto-detect may still catch them, but the picker does not offer them. Sarvam's
  Saaras had all 22.
- A socket drop shows a red strip until the replay reconnects; the transcript itself is written to
  disk after every final, so a process kill mid-meeting keeps everything spoken so far.
- Catch-up runs at ~4x real time: a 20 min outage replays in ~5 min. Live audio and catch-up take the
  same path (`Spool.drain`), so the replay offset only moves after a socket accepts a block — a block is
  re-sent, never skipped. The cost is that a drop at the seam can repeat one 100 ms block, and speech
  detection at the seam is still the model's call.
- Spool cost: 115 MB per hour of meeting, live for as long as the meeting. Disk-full is not fatal —
  recording continues live-only and the status line says so.
- No diarization: live streaming does not support it. The non-streaming
  `gemini-3.5-transcribe` endpoint does (up to 8 speakers) if we ever upload files instead.
- Process kill mid-recording loses that meeting (no crash-safe ring buffer).
- No diarization on the phone. The Sarvam Batch API does it (`/speech-to-text/job/v1`, up to 2 h, 20 speakers) but needs the whole file uploaded after the fact.
