# Vaarta — design system (v6, "The Specimen Sheet")

A printer's specimen page. Vaarta shows what was said the way a type foundry shows its cuts: pale stock,
ink text, a script strip across the head, every field set in mono like an edition line, one press red for
what matters. Two voices, both from India and both OFL — **Mukta** sets the text in Latin and Devanagari,
**Fragment Mono** prints every field the edition carries. Material 3 supplies navigation, controls and
touch targets; the world supplies type, palette, density and one signature move — the log prints. Light
and dark follow the phone's setting, and the app icon follows neither.

## Color roles (Material 3, light / dark)

| Token | Light | Dark | Use |
|---|---|---|---|
| `Ground` (background/surface) | `#EDEEF0` | `#0F151B` | the stock; top bars, status and nav bars |
| `Container` (surfaceContainer) | `#F6F7F8` | `#151C23` | summary panel, plate field, recording bar, dialogs |
| `ContainerHigh` (secondaryContainer) | `#DFE2E5` | `#232C35` | banners, filled marks |
| `Ink` (onSurface) | `#16202A` | `#E7EAEC` | body text, titles, entry text, the script strip |
| `Muted` (onSurfaceVariant) | `#5B666F` | `#8B959C` | helper copy, snippets, the one line under a label |
| `Rule` (outlineVariant) | `#C6C9CC` | `#2B343C` | the strip rules, the hairline under every entry |
| `Outline` | `#6C7883` | `#7C8A94` | the bar's top rule, field borders, section rules |
| `Accent` (primary) | `#16202A` | `#E7EAEC` | what you can press: RECORD, STOP, Save, switches, bullets, the printed total |
| `OnAccent` (onPrimary) | `#EDEEF0` | `#0F151B` | label and icon on the key |
| `AccentSoft` (primaryContainer) | `#DFE2E5` | `#232C35` | the selected chip |
| `OnAccentSoft` | `#16202A` | `#E7EAEC` | label and check on the selected chip |
| `Second` (secondary) | `#1F5FA8` | `#7FA9DE` | the second ink: entry numbers, `SUMMARY READY`, the language field |
| `Danger` (`Live`, error) | `#C3331F` | `#E4593F` | section labels, the recording dot and bar, delete |

Contrast, light / dark: Ink 14.2 / 15.2 · Muted 5.1 / 6.0 · second ink 5.6 / 7.6 · press red 4.7 / 5.1 ·
OnAccent on Accent 14.2 / 15.2. Ink is the key, not a colour: everything you can press is printed in ink.
The second ink is never on something you can press. Press red prints only the section labels and anything
live or destructive. No decorative labels: every line on a screen carries a field. Tokens live in
`Theme.kt` as a `Palette` per theme behind `VaartaTheme`.

## Type — two voices, no third

| Voice | Face | Where |
|---|---|---|
| The text | **Mukta** Regular + Bold (Ek Type, OFL, 422 KB) | titles, summary, transcript text, helper copy, button labels |
| The machine | **Fragment Mono** (OFL, 122 KB) | edition lines, entry numbers, dates, durations, field labels, chips, section heads, the timer |

Mukta covers Latin and Devanagari. Bengali, Odia and every other listed script fall back to the platform
Noto faces, which shape all of them; the machine voice is Latin and figures only. Licences in `licenses/`.

| Role | Size / weight | Used for |
|---|---|---|
| `displayMedium` (`MachineTotal`) | 54 Mono, `tnum`, fitted to the page | the recording timer — the printed total |
| `headlineMedium` | 26 Mukta Bold | the wordmark |
| `titleLarge` | 20 Bold | dialog and screen titles |
| `titleMedium` | 16 Regular | meeting title, language mark, section topic |
| `bodyLarge` | 16 / 25 | transcript and summary text |
| `bodyMedium` / `bodySmall` | 14 / 12.5 | snippets, helper copy |
| `labelLarge` | 15 Regular | secondary button labels |
| `labelMedium` (`Machine`) | 12 Mono, +0.5 tracking, `tnum` | section heads, group heads, chips |
| `labelSmall` | 11.5 Mono, +0.3 tracking, `tnum` | entry numbers, row time, duration column, count line |
| `MachineKey` | 15 Mono, +0.8 tracking | RECORD, STOP, Save |

One rule, applied everywhere: **the machine prints numbers, dates and field names; Mukta carries prose.**

## Layout

- **Home is the specimen sheet.** Under the wordmark: the **script strip** — "ka" in each of India's 12
  scripts in Ink, between two `Rule` lines — then one machine line (`3 RECORDINGS` left, `47:17` right),
  then the group chips and the entries. No label above the strip: the strip says it.
- **Entry rows:** the entry number in the left margin (32 dp) in the second ink, a 40 dp outlined field
  holding the first grapheme of the language's native name (हि, த, తె — a mic where the language is
  unknown), the title (titleMedium), one muted line of what was said, the time and a second-ink
  `SUMMARY READY`, and the duration in its own right-hand column. One `Rule` hairline closes every row.
- **Sections:** one per group that has recordings, in group-list order, "Uncategorized" last. The head is
  the group name in the machine voice with the count and a chevron; the whole row toggles.
- **Groups are also chips:** Material filter chips, 6 dp corner, `Outline` border. Selected is
  `AccentSoft` with a check — never the key itself, which is reserved for what you can press.
- **Meeting page:** the group as an outlined docket chip, then the summary on one `Container` panel (8 dp,
  1 dp `Rule` border) closed by a double rule. The model's section heads (`**Action items**`,
  `**Open points**`) print in the machine voice in press red; bullets are 5 dp ink dots.
- **The transcript is collapsed on open.** Its header carries its own share button — the record is shared
  from here and nowhere else — and a chevron that expands it. Its entries carry a margin number: a saved
  transcript is a fixed record, so the numbers do not move. The live log carries none, because it is still
  being written and a number there would only count the display order.
- **Two share sheets, never one.** The top bar shares Summary, Action items and Open points; the transcript
  header shares the record. The transcript is never attached to the summary.
- **Recording:** the live log, with the fitted mono total, the head rule, the level bars, and entries
  printing one after another. STOP is a 72 dp ink circle in the Record key's place.
- **The recording bar.** While a recording runs, every screen but the live log carries a bar at its foot:
  the press-red dot, `RECORDING`, the elapsed time, the live status, and STOP. Tap the bar to go back to
  the log. It is the one control that must never be out of reach, and it is why the app is no longer a
  mode: you can read, rename or delete an old meeting while the mic is on, and Back works everywhere.
- **Settings:** outlined key field (8 dp), language row on a `Container` panel with a `Rule` border,
  segmented language and theme rows (6 dp segments), Save as a full-width ink key. Section labels in
  press red.
- Delete asks once (Delete / Keep). 48 dp minimum touch targets; 16–20 dp gutters.

## Motion — the print head, and containers

Two motions, never mixed:

- **Ink prints.** Anything the machine produces arrives in two steps, no curve (`Steps`). New log entries
  and transcript entries fade in over 4 dp, list rows over 5 dp with a 40 ms stagger for the first eight.
  The transcript expands by height (220 ms) rather than easing in.
- **Containers move.** Material "emphasized" (`Emphasized`) for the Record key growing into the live log
  (scale 0.6 at the button, 380 ms) and collapsing back (240 ms), for Detail and Settings pushing in from
  the right (1/6 width) while Home drifts left (1/12), and for the recording bar as it appears.

While live, a soft ink halo behind STOP and 24 ink bars follow the real mic level on soft springs; the
press-red dot breathes 100%↔45%. Android "Remove animations" cuts every entrance, the expand and the pulse;
the level bars keep moving because they are data.

## Logo and icon

A standard flat microphone, solid black, on a white tile. The launcher foreground is the same shape in
black on the white `ic_launcher_background`, inside the 66 dp safe zone so no launcher mask clips it, and
it doubles as the monochrome layer. **The icon follows no theme**: it is black on white in light and in
dark, in the tile, in the launcher and in the empty state. `ic_logo.xml` and `ic_mic.xml` carry it into the
app with literal colours on purpose.

## Splash

The Android 12+ system splash is the plain `vaarta_bg` page (`#EDEEF0` / `#0F151B`). `Splash.kt` then
shows once per cold start: "Vaarta" in the centre, under it the double head rule, on a loose 5-column
field of "ka" in each of India's 12 scripts, one per script so none outweighs another: क ক ਕ ક କ க క ಕ ക ک
ᱠ ꯀ (Devanagari, Bengali-Assamese, Gurmukhi, Gujarati, Odia, Tamil, Telugu, Kannada, Malayalam,
Perso-Arabic, Ol Chiki, Meetei Mayek). The letters are Ink at 10–16% opacity, one in twelve in press red.
Letters fade in on a stagger and the name rises 12 dp (650 ms, emphasized), it holds 450 ms, then
crossfades (300 ms) into Home. "Remove animations" shows it static.

## Weight

Two bundled fonts (Mukta 422 KB + Fragment Mono 122 KB, replacing v5's Public Sans + Roboto Mono). Release
build, measured: R8 + resource shrinking, **1.69 MB APK** (v5: 1.35 MB — the two faces are bigger).
