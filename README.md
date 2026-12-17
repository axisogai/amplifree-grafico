# Amplifree

An unofficial, open-source remote control for **Line 6 AMPLIFi** guitar amplifiers,
for modern Android phones.

> **Not affiliated with, endorsed by, or sponsored by Line 6 or Yamaha Guitar Group.**
> "AMPLIFi" and "Line 6" are trademarks of their respective owners and are used here
> only to identify the hardware this software works with.

> **About this fork.** This copy adds a graphic editor, equipment information and a link to Claude
> (see [Graphic editor and extras](#graphic-editor-and-extras)). Those additions are new and have **not**
> been tried on a real amp yet.

## Why this exists

Line 6 has [ended support](https://line6.com/support/page/kb/legacy-products/amps/firehawk-1500/amplifi-and-firehawk-android-compatibility-r1064)
for its AMPLIFi Remote app, and the original app contains only 32-bit native code, so it
does not run on current 64-bit-only Android devices. The amp itself still works perfectly
well. Amplifree aims to keep it usable.

## Status

**Early, experimental.** It has been developed and tested against a single AMPLIFi 150 and a
Pixel phone. Expect rough edges, and treat anything that sends commands to your amp as
use-at-your-own-risk.

**What works today**

- connects to your paired amp by itself, and recovers when the link drops (app restarted,
  Bluetooth switched off and on, the amp closing a stream)
- browse the tones stored on the amp, with search, and load one
- see and edit the tone that is live: the amp, cabinet, effect and wah models (with search), every
  knob, switch and choice, the signal-path switches and FX mix levels, and the master volume
- knob moves on the amp itself show up in the app
- the amp's own tuner (no microphone)
- save the live tone to a slot on the amp (the slot is backed up first, the write is read back and checked, and the
  last save can be undone), and rename a stored tone
- share tones: export the live tone to a small JSON file and import one someone else made
  (see [docs/TONE_FORMAT.md](docs/TONE_FORMAT.md)); importing changes only the live tone, never the
  amp's stored tones, and asks first if you have unsaved changes
- import Spider V tone files (`.svl6p`), whose models and settings largely match the AMPLIFi's

**Not there yet**

- tone files for the AMPLIFi itself from Line 6's CustomTone site (`.l6t`) and for POD HD, POD Go and Helix cannot
  be imported: they carry numeric ids or models this amp does not have
- other AMPLIFi models and other phones are untested

Not goals: no cloud features, and nothing that talks to Line 6's servers.

## Graphic editor and extras

These are additions of this fork. The original list editor is still there and can be switched back to at any time.

- **Graphic view** (the default when the app opens; a button switches to the list view and back): the
  signal chain is a strip of tiles (amp, cab, FX 1-4, wah and so on) with a light that shows whether each block is on.
  Tap a tile to see that block as a faceplate with its parameters as knobs. Drag a knob up or down to turn it;
  the value is sent when you lift your finger. Knobs work with TalkBack's adjust actions. Choice-type
  settings have no knob and stay in the list view ("More options"). The master volume is a knob too.
- **Silhouettes and colours:** each block is drawn as a head, combo, cabinet (1, 2 or 4 speakers), stompbox, wah,
  rack or rotary cabinet, in the colours of the equipment the model is based on where that look is well known,
  otherwise in the colour of its family. This is original artwork (colours and simple shapes only, no logos
  and no pictures of products).
- **Original equipment:** under each model name in the model picker, and under the title of the block
  panel, the equipment the model is based on is shown as "Brand - Model", taken from Line 6's public
  page [Amplifi full list of amps and effects](https://line6.com/support/page/kb/legacy-products/amplifi-products/ampl/amplififulllistofampsandeffects/).
  The model picker's search also finds models by the original's name. A link under the block title opens an image search
  for the original in your browser (the app itself stays offline).
- **Search tone with AI:** asks for a band and song, then opens Claude with a request typed in and your current
  tone attached as the template of parameter names; the request is also copied to the clipboard. Nothing is sent
  from the app: you send the message in Claude. It pairs with the `timbre-amplifi` skill, which researches the
  gear used on a recording, maps it to Amplifi models and writes a tone file.
- **Paste tone / share to Amplifree:** apply a tone copied from a chat (the JSON may have text or a code fence around
  it), or share or open a `.json` file with Amplifree from another app. In both cases the tone is checked as for any
  import and you are asked before anything is applied.
- **Tone library (local):** keep tones on the phone with "Save to library" (the tone being edited, or one you are about
  to import) and load them later from "Library". Stored in the app's private storage, up to 200 tones; nothing is
  uploaded. Loading from the library asks for confirmation like any import. This is not the Line 6 cloud library.
- **Circular knobs:** in the graphic view a knob turns by moving a finger around it (clockwise raises); moving the finger
  away from the centre gives finer control, and a bubble above shows the value while turning. The "Knobs" button
  switches back to the vertical drag; the choice is remembered. TalkBack can still adjust every knob.
- **Hardware look:** knobs with a metal rim, knurling, cap and gloss, tinted with the original equipment's colour;
  panels with a gradient and corner screws; a lamp that glows while a block is on; metal-style bottom buttons.
- **Tablets / wide windows:** the graphic view keeps a centred column up to 720 dp and shows 6 knobs per row from
  600 dp wide (4 on a phone). The same APK runs on phones and tablets in either orientation.
- **Offline view:** while the amp is connected, the last tone read from it is kept on the phone. When the amp cannot
  be reached, the editor shows that copy (view only, with a "Connect" bar on top) instead of an empty connect screen.
  Nothing is sent to the amp from the copy; the first ever launch, with no copy yet, still shows the connect screen.
- **Start screen:** a dark system start screen (Android 12+) followed by a ~1 s animation drawn in code; tap to skip.

The names of the original equipment and their brands belong to their owners and are used only to identify what
each model imitates.

## Building without Android Studio

The repository has a GitHub Actions workflow, `.github/workflows/build-apk.yml`, that runs the unit tests and builds a
debug APK on GitHub's servers:

1. Put the project in a repository of your own (private is fine).
2. Open the **Actions** tab, choose **Build APK** and press **Run workflow** (it also runs on every push to `main`).
3. When it is green, open the run and download `amplifree-graphic-debug-apk` under **Artifacts**.

If it fails, the log of the red step names the file and line.

## Download

Grab the latest APK from the [Releases page](https://github.com/zz9pa/Amplifree/releases)
(`Amplifree-<version>.apk`, with a `SHA256SUMS` file to check it against). Releases are marked
pre-release while the software is this young.

1. Pair your amp in Android's Bluetooth settings and make sure it shows **Connected**.
2. Open the downloaded APK and allow your browser or file manager to install apps when asked.
3. Open Amplifree, allow the "Nearby devices" permission, and it connects to your amp by itself.

It needs Android 7.0 or newer and asks for Bluetooth only: no internet permission, no microphone, no location.
(The links to Claude and to image searches are opened by your browser or the Claude app, not by Amplifree.)
Updates install over the top of earlier versions.

## How it works

Amplifree talks to your amp over Bluetooth (the standard Serial Port Profile). The wire
protocol was worked out by observing the amp's own Bluetooth traffic and by studying the
original app for the purpose of interoperability. Data that is specific to the amp
(its symbol table and its presets) is **read from your own amp at runtime**.

## What this repository does *not* contain

No Line 6 software, firmware, binaries, decompiled or disassembled code, artwork, manuals,
preset content, or recorded amp traffic. The upstream project's single exception is a list of model display
names (amp, cab and effect names) copied, names only, from Line 6's public knowledge-base page; see
`NOTICE.md` for the source. This fork adds, from the same public page, the names of the equipment each model
is based on (`Equivalences.kt`); the colours and drawings in `ui/graphic` are original. The repository is checked for this before every publish. If you spot anything that should not be here, please open an issue and it will be
removed straight away.

## Building

- JDK 17 or newer, Android SDK 36
- Gradle 9.3.1 (required by Android Gradle Plugin 9.1.1), or a recent Android Studio

```
cd android
gradle :app:assembleDebug
```

Before using it, pair the amp in Android's Bluetooth settings and make sure it shows as
**connected** (it is an audio device) - Android refuses to open the control channel to a
device that is paired but not connected.

## Layout

| Path | What |
|---|---|
| `android/` | The Android app (Kotlin, Jetpack Compose) |
| `tools/` | Small Python helpers for studying the protocol |
| `docs/` | The tone file format, and an independent review of the Bluetooth code |

## AI / Graphify knowledge map

This README is the primary documentation entry point for Graphify. The current Graphify Free plan indexes repository code but only `README.md` from the documentation set. Keep this section accurate as the app evolves; do not assume that every file in `docs/` or every historical decision is represented in the graph.

### Project identity and scope

This repository is the **Amplifree graphic Android fork** for Line 6 AMPLIFi. It is distinct from the AmpAll multiplatform project and from the BOSS GT-1 Pedalboard. Preserve upstream behavior and clearly identify fork-specific additions.

### Key areas and navigation

- `android/` — Android app source; Kotlin and Jetpack Compose.
- `android/app/src/main/java/` — application implementation; use Graphify to locate exact packages, screens, Bluetooth/protocol classes, tone models and codecs before editing.
- `android/app/src/test/` — unit and UI tests. Search for existing fixtures and regression coverage before adding new tests.
- `tools/` — protocol research helpers; inspect each script before execution.
- `docs/TONE_FORMAT.md` — JSON tone format and import/export contract.
- `NOTICE.md` — provenance and licensing notes for names and other permitted material.
- `.github/workflows/build-apk.yml` — authoritative CI test/build workflow.
- `ui/graphic` (where present in the source tree) — original graphic artwork and visual components; preserve the project's original-artwork policy.

### Functional boundaries and invariants

- Bluetooth Serial Port Profile is the control transport. Do not assume USB control support.
- Device-specific symbol tables and preset data are read from the connected amplifier at runtime; do not hardcode unverified device-specific data.
- Keep the graphic editor and original list editor compatible; the user can switch between them.
- Preserve tone import/export validation, unsaved-change confirmation and the distinction between applying a tone to the live editor versus saving a tone to an amplifier slot.
- The local tone library is private app storage and is not a cloud library.
- Offline cached tone display is view-only; do not send commands based on cached data.
- Do not add internet, microphone, location, cloud or Line 6 server dependencies without an explicit product decision.
- Preserve accessibility, including TalkBack knob adjustment and adequate navigation targets.
- Equipment names identify modeled gear; visual artwork must remain original and must not introduce copied product images, logos, manuals, firmware or proprietary assets.

### Hardware safety and evidence

- Distinguish source-level behavior, automated tests, tests against one amplifier model and validation against other hardware.
- Never send state-changing commands to a physical amplifier during development unless the user explicitly authorizes that exact test.
- For any authorized save/write test, preserve the backup/read-back/undo safeguards and verify the result.
- A successful build or unit test does not prove compatibility with every AMPLIFi model or Android device.

### Graphify workflow for future tasks

1. Confirm the indexed repository and commit with Graphify; the index may be older than the current Git branch.
2. Use natural-language graph queries to locate the UI flow, Bluetooth session, protocol framing, symbol/preset model, tone codec and relevant tests.
3. Use symbol lookup, dependency/impact queries and linked-test discovery to narrow the files that need inspection.
4. Read the current source files and documentation only for the relevant implementation details; the graph is a navigation and context-reduction tool, not the source of truth for unindexed or changed files.
5. Run focused unit/UI tests and the GitHub Actions workflow. Record the exact commit and validation scope.
6. Save durable, verified design decisions and caveats to Graphify memory when available. Keep this README as the stable project overview.

### Build and verification

Use the commands and toolchain stated in the Building section and the workflow in `.github/workflows/build-apk.yml`. Run the tests before building, and report whether validation was automated, emulator-based or performed on physical hardware. Never imply physical validation unless it actually happened.

### Keeping the graph useful

Update this README whenever project purpose, architecture, major source paths, build/test commands, protocol boundaries, safety constraints or feature status changes. Keep stable repository-relative paths and concise descriptions. Do not paste entire source files here; describe their roles and relationships so Graphify can direct future work to the smallest relevant context.

## Licence

Apache License 2.0 - see [LICENSE](LICENSE) and [NOTICE.md](NOTICE.md).
