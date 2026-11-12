# Vaarta — design system (v4, "Graphite & Orange")

Material 3, played straight. Cool graphite neutrals and one colour: Airport orange, and only on
what you can press. Light and dark follow the phone's system setting. The app should read like a
well-made Android tool; the orange tells you where to tap.

## Color roles (Material 3, light / dark)

| Token | Light | Dark | Use |
|---|---|---|---|
| `Ground` (background/surface) | `#F7F8F9` | `#121314` | app canvas, top bars, status and nav bars |
| `Container` (surfaceContainer) | `#ECEEF0` | `#1E2022` | summary panel, language row, dialogs |
| `ContainerHigh` (secondaryContainer) | `#E2E2E6` | `#3A3C3F` | language avatar, selected chip, banners |
| `Ink` (onSurface) | `#1B1C1E` | `#E3E3E5` | body text, titles, group headers, summary headings |
| `Muted` (onSurfaceVariant) | `#45474A` | `#C5C6C9` | metadata, helper copy, durations |
| `Outline` | `#75777A` | `#8F9194` | chip and field borders |
| `Rule` (outlineVariant) | `#E0E2E5` | `#2E3033` | dividers |
| `Orange` (primary) | `#A6470A` | `#FFB68A` | Record, Stop, Save, switches, checks, "Summary ready", summary bullets, level meter |
| `OnOrange` (onPrimary) | `#FFFFFF` | `#552100` | icon and label on orange |
| `orangeSoft` (primaryContainer) | `#FFDBC9` | `#7A3000` | tonal "Summarise" button, logo reply bubble |
| `Live` / `Danger` (error) | `#BA1A1A` | `#FFB4AB` | recording dot and label; delete, errors, stall strip |

Contrast, light / dark: Ink on Ground 16.9 / 15.4 · Muted 8.8 / 10.9 · Orange on Ground 5.6 / 10.9 ·
OnOrange on Orange 6.0 / 7.7. The recording dot is red, not orange: orange means "press me", red
means "the mic is on". Tokens live in `Theme.kt` as a `Palette` per theme behind `VaartaTheme`.

## Type

Wix Madefor Text, one variable TTF in `res/font/` (155 KB, OFL, licence in `licenses/`), weights
400–700 through `FontVariation`. Indic scripts fall back to the platform Noto faces, which shape every
listed language.

| Role | Size / weight | Used for |
|---|---|---|
| `displayMedium` | 56 Regular, −1 tracking, `tnum` | recording timer |
| `headlineMedium` | 24 SemiBold | wordmark |
| `titleLarge` | 20 SemiBold | dialog and screen titles |
| `titleMedium` | 16 Medium | meeting title, language glyph |
| `bodyLarge` | 16 / 25 | transcript, summary |
| `bodyMedium` / `bodySmall` | 14 / 12 | intros, helper copy |
| `labelLarge` | 15 SemiBold (16 on the Record pill) | button labels |
| `labelMedium` | 13 SemiBold | group headers, section labels, chips (Medium) |
| `labelSmall` | 12 Medium, `tnum` | row time, duration column |

## Layout

- **One primary action:** a 60 dp orange pill, "Record" with a mic icon, bottom-centre on Home.
  Recording swaps it for a 72 dp orange round Stop button in the same place.
- **List, not cards:** meetings are flat rows under a group section header. Each row leads with a
  40 dp grey circle showing the first grapheme of the language's native name (हि, த, తె), then the
  title (titleMedium), one muted line of what was said, and the time plus an orange "Summary ready".
  The duration sits in its own right-hand column.
- **The list is grouped by group:** one section per group that has recordings, in group-list order,
  with "Uncategorized" last. The header (Ink, labelMedium) shows name · count · a chevron; the whole
  row toggles the section. An empty group gets no section.
- **Groups are also chips:** Material filter chips with a 10 dp corner and an outline border read
  All · group · group · Edit. The selected chip is grey with a check, never orange.
- Meeting page: the group is an outlined assist chip; the summary sits on one `Container` panel with
  a 20 dp corner, Ink headings and 5 dp orange bullets.
- Settings: outlined key field (12 dp), language row on a `Container` panel (20 dp), native switch,
  Save as a full-width orange pill at the bottom.
- Delete asks once (Delete / Keep). 48 dp minimum touch targets; 16–20 dp screen gutters.

## Logo

Two speech bubbles in conversation: orange voice behind, peach reply in front with three talking dots
and a keyline in the ground colour between them. `ic_logo.xml` has a dark twin in `drawable-night/`
(light orange voice, deep orange reply). The launcher icon uses the light colours on a `#F7F8F9`
background, with a monochrome layer for themed icons.

## Motion

Material "emphasized" easing everywhere: decelerate `cubic-bezier(0.05, 0.7, 0.1, 1)` for entrances.
When Home first shows, rows slide in 14 dp from the left with a 40 ms stagger (first 8 rows, 400 ms),
and the Record pill rises 24 dp from below (450 ms). Rows that scroll in later just appear.
The Record pill grows into the recording screen (scale from 0.6 at the button, 380 ms); stopping
collapses back into it in 240 ms. While live, a soft orange halo behind Stop and 24 orange bars
follow the real mic level on soft springs; the red dot breathes 100%↔45%. Detail and Settings push
in from the right (1/6 width) while Home drifts left (1/12). Android "Remove animations" cuts all
transitions and the pulse; the level meters keep moving because they are data.

## Weight

Release build: R8 + resource shrinking plus one bundled variable font (155 KB) → **1.28 MB APK**
(v3 with the system font was 1.2 MB; v2 debug was 8.1 MB).
