# Vaarta — design system (v3, "Indigo & Haldi")

Light, airy, Material 3. White paper, Indian indigo for everything you act on, haldi (turmeric)
only when the mic is live and in the logo. The app should feel like a calm notebook that happens
to be listening.

## Color roles (Material 3, light)

| Token | Value | Use |
|---|---|---|
| `Paper` (background/surface) | `#FFFFFF` | app canvas |
| `Tint` (surfaceContainer) | `#F4F5FB` | summary panel, language row, list picker |
| `IndigoSoft` (primaryContainer) | `#E8EAF6` | language badges, banners |
| `Ink` (onSurface) | `#151833` | body text, titles |
| `Muted` (onSurfaceVariant) | `#5A5F78` | metadata, helper copy |
| `Indigo` (primary) | `#2B3990` | record/stop button, headings in summary, selected state |
| `Haldi` (secondary) | `#E8A317` | logo reply bubble, live-level halo — **fill only, never text** |
| `HaldiDeep` | `#8A5A00` | LIVE label and LIVE dot |
| `Line` (outline) | `#E3E5EF` | dividers, field borders |
| `Danger` (error) | `#C2410C` | delete confirm, error text |

Contrast on white: Ink 17.4 · Indigo 10.0 · Muted 6.3 · HaldiDeep 5.9 · Danger 5.2 ·
white-on-Indigo 10.0. Haldi is 2.2:1, so it never carries text or a lone status signal.

## Type

System sans (`FontFamily.Default`, Roboto/One UI Sans) — zero bundled bytes, and the platform's Noto
fallbacks already shape all 22 scripts (verified: Devanagari, Tamil on device and emulator).

| Role | Size / weight | Used for |
|---|---|---|
| `displayMedium` | 56 Light, −1.5 tracking, `tnum` | recording timer |
| `headlineMedium` | 28 SemiBold, −0.6 | wordmark |
| `titleLarge` | 20 SemiBold | empty-state headline, screen titles |
| `titleMedium` | 16 Medium | meeting headline, field values, language glyph |
| `bodyLarge` | 16 / 25 | transcript, summary |
| `bodyMedium` / `bodySmall` | 14 / 12 | intros, helper copy |
| `labelMedium` | 13 Medium | day headers, section labels |
| `labelSmall` | 12 Medium, `tnum` | row metadata |

## Layout

- **One primary action, one shape:** a 76 dp round indigo button, bottom-centre, labelled
  underneath ("Record" / "Stop & transcribe"). Same position on home and record screen.
- **List, not cards:** meetings are flat rows under a group section header. Each row leads
  with a 40 dp circle showing the first grapheme of the language's native name (हि, த, తె), then the
  title (titleMedium), one muted line of what was said (bodySmall), and meta: group · time · length.
- **The list is grouped by group:** one section per group that has recordings, in group-list order,
  with a recording that has no group under "Uncategorized" last. The header shows name · count · a
  chevron; the whole row toggles the section. An empty group gets no section.
- **Groups are also chips:** one scrollable chip row above the list reads All · group · group · Edit.
  A chip filters the list to that group. "Edit" opens add/rename/delete; a recording joins a group
  from its page.
- Summary sits on a single tinted panel; headings in indigo, 5 dp indigo dot bullets.
- Settings: Save pinned as a full-width pill at the bottom; API key masked with Show/Hide.
- Delete asks once (Delete / Keep).
- 48 dp minimum touch targets; 16–20 dp screen gutters.

## Logo

Two speech bubbles in conversation: indigo voice behind, haldi reply in front with three talking
dots and a white keyline between them. Overlap kept to the lower-right quarter so the indigo voice
reads at 24 dp. Same geometry in `ic_logo.xml` (in-app) and `ic_launcher_foreground.xml`
(adaptive icon, white background, monochrome layer for themed icons).

## Motion

One authored moment: **the record button becomes the recording screen.** Recording scales up from
0.6 out of the button's position (transform origin 50%/90%) in 380 ms; stopping collapses back into
it in 240 ms. While live, a haldi halo behind the stop button and 24 indigo bars follow the real mic
level on soft springs (damping 0.6, low stiffness); the LIVE dot breathes 100%↔45%.

Navigation is shared-axis: detail and settings push in from the right (1/6 width), the home list
drifts left (1/12); back reverses it. 240–320 ms, `cubic-bezier(0.16, 1, 0.3, 1)`, exits shorter
than entrances. Android "Remove animations" cuts all transitions and stops the pulse; the level
meters keep moving because they are data.

## Weight

Release build: R8 + resource shrinking, no bundled fonts → **1.2 MB APK** (v2 debug was 8.1 MB).
