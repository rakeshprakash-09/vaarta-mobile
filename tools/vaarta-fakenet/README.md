# Vaarta fake Gemini (emulator only)

A throwaway HTTPS server that answers for `generativelanguage.googleapis.com`, so a real recording can run
on the emulator without a real API key. The app must trust a test CA: `build-apk.sh` injects
`cert.pem` into a copy of the APK and rebuilds it as a debug APK with a network-security-config.

## Files

| File | What it does |
|---|---|
| `build-apk.sh` | makes a new CA, copies the repo, injects the CA, builds `app-debug.apk` here |
| `fake_gemini.py` | the server: the live WebSocket, the REST summarize call, and the canned finals |
| `cert.pem` / `key.pem` | the CA the throwaway APK trusts (regenerated on every build) |
| `ui-test.sh` | the full flow: record, leave the live log, stop from the bar, open the meeting, dark theme |
| `ui-test2.sh` | a fixture meeting, both share sheets, dark theme |
| `ui-test3.sh` | the recording bar only, light then dark |
| `run-on-laptop.sh` | the older flow, written for the pre-v6 UI |

## Run it

The server runs on the laptop, the emulator reaches it at `10.0.2.2:8443` through an iptables DNAT rule
(needs `adb root`, which the dev-keys emulator image allows).

1. `bash build-apk.sh` on this host — it prints the APK path and writes a fresh cert.
2. `scp app-debug.apk cert.pem key.pem ui-test*.sh <fixtures> laptop-wsl:/tmp/fakenet/`
3. On the laptop: `cd /tmp/fakenet; setsid nohup python3 fake_gemini.py >/tmp/fakenet/server.out 2>&1 </dev/null &`
4. On the laptop: `bash /tmp/fakenet/ui-test.sh <label>` → shots and dumps in `/tmp/fakenet/out-<label>/`.

## Traps (each one cost a run)

- **The cert changes on every build.** `build-apk.sh` makes a new CA, so restart the server after every
  build or the app's TLS handshake fails and the recording shows "No connection — retrying".
- **A restart inside one ssh command can die.** `pkill ...; sleep; setsid nohup ... &` in a single
  `ssh '<...>'` sometimes leaves nothing running. Kill in one ssh call, start in another, then check
  `pgrep -f fake_gemini`.
- **Seed fixtures as `<id>.json`.** `Store.get(ctx, id)` reads `"$id.json"`, so `meeting-1.json` (id
  `shot-1`) opens as "This meeting no longer exists." Copy the repo fixture to `<id>.json` instead.
- **Clear, then seed.** `pm clear` wipes `shared_prefs` and `files`, so seed `prefs.xml` and the fixtures
  after it, and `pm grant android.permission.RECORD_AUDIO` or the permission dialog blocks the flow.
- **Restart the emulator after a long session.** `adb exec-out screencap` starts writing blank PNGs
  (`Failed to bind to texture: invalid color buffer`); `adb emu kill` and `~/opt/emu-up.sh` fixes it.
- **`uiautomator dump` flakes.** "UiAutomationService already registered" makes the next tap miss silently,
  and the capture then shows the previous screen under the new name. Retry the dump, and dump at every
  step so a failure is visible in the log.
- **Do not press Back on Home.** It exits the app (the launcher then fills every later shot). Navigate with
  taps, or relaunch with `am start`.
