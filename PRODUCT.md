# Vaarta — product context

Android companion to the Windows Vaarta desktop app. Records a meeting, transcribes it in the
language spoken, and hands back a summary.

## Who

Indian knowledge workers recording real meetings: 2–8 people in a room, mixed Hindi-English,
frequent phone calls and field visits. Languages are not a feature here — they are the default
assumption. Many users will read the Devanagari/Punjabi/Tamil label before the English one.

## Surface mode

**Operate.** Every screen exists to complete a task: start, stop, find, read, share. Brand shows
through precise detail (bilingual wordmark, native-script language labels, blue ink on pale blue letter paper, a stamp for the language and a postmark for the date),
never through invented navigation.

## Job to be done

1. Tap once, put the phone on the table, talk.
2. Read the summary; keep the transcript for the record.
3. Share or delete; nothing lingers in a cloud account.

## Constraints

- Transcription is cloud (Gemini 3.5 Transcribe, live) — audio leaves the device as it is spoken. Copy says so.
- Gemini covers 13 Indian languages; Tamil and Urdu are outside its list. This is a known regression from Sarvam's 22.
- **On-device inference is out of scope by decision.** Researched and dropped: Moonshine v2 / Gemma 3 1B would run on 6 GB phones at ~850 MB of models, but cloud gives 22 languages and better Hinglish for less work.
- The transcript must grow on screen while people talk, not 25 s later. Live streaming, not chunk upload.
- Recording continues when the app is backgrounded (foreground service + notification).
- Targets: Galaxy S25 Ultra today, minSdk 26, phone portrait first.
- No offline transcription yet.
