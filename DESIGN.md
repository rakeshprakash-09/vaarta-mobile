# Vaarta — design system (v7, "Inland Letter")

Every meeting is an inland letter. The paper is pale blue, the ink is printed blue, a white perforated stamp
carries the language, and a round postmark carries the date and the length. A perforation separates the
summary from the transcript, because the two are shared apart. One red, the postmark red, prints only what is
live or destructive. Material 3 supplies navigation, controls and touch targets; the world supplies the
palette, the letter type, the stamp and the postmark. Light and dark follow the phone (or Settings › Theme).
The app icon follows neither.

Chosen 2026-11-19 from five directions (Ajrakh, Inland Letter, Metro Tiles, Valve Radio, Dabba Code). It
replaces v6 "The Specimen Sheet" (grey stock, mono labels), which the user found too grey and cold.

## Color roles (Material 3, light / dark)

| Token | Light | Dark | Use |
|---|---|---|---|
| `Ground` (background/surface) | `#D3E3EC` | `#0E1824` | the letter paper; top bars, status and nav bars, stamp holes |
| `Container` (surfaceContainer) | `#E6EFF4` | `#15222F` | summary letter panel, recording bar, dialogs |
| `ContainerHigh` | `#C3D6E1` | `#1F3042` | banners |
| `Ink` (onSurface) | `#132036` | `#E3ECF2` | body text, titles, letter text |
| `Muted` (onSurfaceVariant) | `#465A70` | `#93A3B4` | snippets, helper copy, count line, a pending postmark |
| `Rule` (outlineVariant) | `#A9C0CF` | `#253546` | row rules, the perforation |
| `Outline` | `#6F869A` | `#5F7488` | field borders |
| `Accent` (primary) | `#23407A` | `#9DB8E8` | what you press: Record, Stop, Save, chips, the wordmark, settings icon |
| `OnAccent` | `#FFFFFF` | `#0E1824` | label and icon on the key |
| `AccentSoft` / `OnAccentSoft` | = Accent / OnAccent | = Accent / OnAccent | the selected chip is filled ink |
| `Second` (secondary) | `#23407A` | `#9DB8E8` | marks you do not press: stamp letter, inked postmark, section heads |
| `Danger` / `Live` (error) | `#B8301F` | `#F06A5C` | the recording dot and label, Delete, errors, the splash postmark |
| `Stamp` | `#F7FAFC` | `#B9CBDD` | the stamp paper: pale in both themes, so it still reads as a stamp |
| `OnStamp` | `#23407A` | `#1B3263` | the stamp's printed letter |

Contrast on the ground, light / dark: Ink 12.4 / 14.9 · Muted 5.4 / 6.9 · blue ink 7.7 / 8.9 · red 4.6 / 5.9
· OnAccent on Accent 10.1 / 8.9 · OnStamp on the stamp 9.6 / 7.5. Rules: blue ink is the key and the mark;
red never decorates. Tokens live in `Theme.kt` as a `Palette` per theme behind `VaartaTheme`.

## Type — three faces (changed 2026-11-20)

| Voice | Face | Where |
|---|---|---|
| The wordmark | **Baloo 2** SemiBold (OFL), Latin only: the name is `Vaarta`, no Devanagari | wordmark (`headlineMedium`, 42 on the splash) |
| The letter | **Noto Sans Devanagari** (OFL); other scripts fall to the system face | summary, transcript, live log, stamp letters |
| The label | **Plus Jakarta Sans** (OFL), variable weight 400/500/600 | titles, labels, chips, figures, the timer |

Fonts are variable files in `res/font` (Compose `FontVariation`). Licences in `licenses/`. Tiro was dropped.

| Role | Size / weight | Used for |
|---|---|---|
| `displayMedium` (`Total`) | 56 sans SemiBold, `tnum`, fitted to the page | the recording timer, set like the postmark figures |
| `headlineMedium` | 30 Tiro | the wordmark (42 on the splash) |
| `titleLarge` | 20 sans SemiBold | dialog and screen titles |
| `titleMedium` | 16 sans Medium | meeting title, language row |
| `bodyLarge` | 17 / 27 Tiro | summary, transcript and log text |
| `bodyMedium` / `bodySmall` | 14 / 13 sans | snippets, helper copy |
| `labelLarge` | 15 sans Medium | chips, segmented buttons, the group chip |
| `labelMedium` | 12 sans SemiBold, +1 tracking, caps | section heads (`FINANCE`, `SUMMARY`, `TRANSCRIPT`) |
| `labelSmall` | 11.5 sans Medium, `tnum` | postmark figures, transcript paragraph numbers |
| `Label` | 12.5 sans Medium, +0.6 tracking, `tnum` | count line, total length, `RECORDING`, status |
| `LabelKey` | 16 sans SemiBold | Record, Stop, Save |

## Layout

- **Home is a stack of letters.** Tiro wordmark in blue top-left, settings top-right, then one line:
  `5 recordings` left, total length right, in `Muted`. Then pill filter chips, an "Edit groups" pencil button set apart
  from them, and the sections. No logo in
  the header and no script strip: the 12 scripts live on the splash.
- **Rows:** a 38 × 44 dp white stamp with perforated edges holds the first grapheme of the language's native
  name in Tiro, `OnStamp` ink (हि, த, En; a mic where the language is unknown). Then the title (titleMedium, 2 lines)
  and one muted snippet. On the right, the postmark: a ring tilted −8° with the length over the date
  (`30:04` / `10 NOV`). The ring is solid blue when the summary is ready and dashed `Muted` until then; its
  content description says which. One `Rule` line closes every row.
- **Sections:** one per group that has recordings, in group-list order, "Uncategorized" last. The head is
  the group name in blue caps with the count and a chevron; the whole 48 dp row toggles.
- **Chips:** Material filter chips, pill shape, blue border and label. Selected = filled blue with a check.
- **Meeting page:** title and `Tue 10 Nov, 10:50 AM · 30:04` in the top bar; the group as an outlined pill;
  the summary on one `Container` letter panel (6 dp, no border) with blue caps section heads and blue dots on
  the first line's x-height; then the **perforation**, a row of `Rule` holes edge to edge with a centred
  `Shared separately` cue; then the `TRANSCRIPT` head with
  its own share button and a chevron. The transcript is collapsed on open; its paragraphs keep margin numbers.
- **Two share sheets, never one.** The top bar shares the summary; the transcript header shares the record.
- **Recording:** a back arrow top-left (recording continues; a one-time tip says so), then red dot + `RECORDING`, the fitted timer, a rule, 24 blue level bars, the live log in Tiro,
  and a 72 dp round blue STOP with a level halo, bottom centre where the Record pill was.
- **The recording bar:** on every screen but the live log while recording: `Container` bar, red dot,
  `RECORDING`, elapsed time, status, and a blue pill **Stop**. Tap the bar for the log.
- **Settings:** blue caps section labels, outlined key field, language row on a `Container` panel, Material segmented buttons (pill ends, the chosen segment filled blue), full-width blue Save. Delete asks once (Delete / Keep).
- 48 dp minimum touch targets; 20 dp side gutters.

## Motion

- **Stamps are pressed.** Anything that arrives as a mark arrives in two steps, no curve (`Steps`): list rows
  (5 dp, 40 ms stagger for the first eight), new log entries, splash stamps.
- **Containers move** on Material emphasized easing (`Emphasized`): the Record pill grows into the live log
  (scale 0.6, 380 ms) and back (240 ms); Meeting and Settings push in from the right; the recording bar appears.
- **The postmark lands**: scale 1.5 → 1 over 300 ms, emphasized. On the splash, and on a Home row when its
  summary arrives (Home refreshes when summarizing starts, so the new row shows a dashed postmark first).
- While live, the red dot breathes 100% ↔ 45%; the halo and 24 bars follow the real mic level on soft springs.
  Android "Remove animations" cuts entrances, the pulse and the splash motion; the level keeps moving (data).

## Logo and icon

The launcher icon is a white perforated stamp with a blue speech bubble holding three dots, on a solid blue field
(`ic_launcher_background` `#23407A`), inside the 66 dp safe zone. The themed icon
(`ic_launcher_monochrome.xml`) is the stamp as a frame around the bubble. `ic_logo.xml` (empty state) is the same
stamp on a rounded blue tile. Literal colours on purpose: the icon follows no theme. The sketch's red postmark
ring was dropped from the icon: beside the Paisa icon (passbook + red ring) the two read as one family.

## Splash

The Android 12+ system splash is the plain `vaarta_bg` page (`#D3E3EC` / `#0E1824`). `Splash.kt` then shows
once per cold start: a 4 × 3 sheet of stamps (58 × 66 dp), one "ka" per script so none outweighs another —
क ক ਕ ક କ க క ಕ ക ک ᱠ ꯀ (Devanagari, Bengali-Assamese, Gurmukhi, Gujarati, Odia, Tamil, Telugu, Kannada,
Malayalam, Perso-Arabic, Ol Chiki, Meetei Mayek). Stamps press down 50 ms apart; the wordmark fades in under
the sheet; at 700 ms a red postmark (`VAARTA` / today's date, tilted −12°) lands on the top-right corner. Hold
450 ms, then crossfade (300 ms) into Home. "Remove animations" shows it static.

## Weight

Two bundled faces (Tiro Devanagari Hindi 423 KB + Tiro Tamil 197 KB, replacing Mukta 2 × 420 KB and Fragment
Mono 122 KB). Release build, measured: R8 + resource shrinking, **1.52 MB APK** (v6: 1.69 MB).
