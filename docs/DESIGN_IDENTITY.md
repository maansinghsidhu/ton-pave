# TonPave (`com.northfield.tonpave`) — Design Identity

## 1. Visual Archetype: Hi-Vis Tarmac & Amber Telemetry
TonPave is engineered for asphalt paving foremen, driveway estimators, and aggregate haulers standing on sunlit blacktop or inspecting job sites at dusk. Every screen avoids generic soft-purple Material defaults in favor of a tactile field-telemetry console: crisp slate concrete surfaces in daylight, deep fresh-laid tarmac in dark mode, high-visibility amber telemetry highlights, and tabular monospace readouts (`IBM Plex Mono` with `tnum`).

## 2. Verified Light & Dark Color System (`>= 4.5:1` WCAG AA Contrast)
- **Light Mode (Sunlit Concrete & Tarmac):**
  - `background` / `surface`: `#F2F3F4`
  - `surfaceContainerLow`: `#EAECEF` · `surfaceContainer`: `#E2E5E9` · `surfaceContainerHigh`: `#D7DBE0`
  - `onSurface`: `#161719` (`15.6:1` contrast) · `onSurfaceVariant`: `#414852` (`8.1:1` contrast)
  - `primary`: `#8F5700` (WCAG-safe deep safety amber on light, `5.6:1` contrast with `#FFFFFF` `onPrimary`)
  - `primaryContainer`: `#F6B643` (Signature Hi-Vis Amber `#E59819` luminance-tuned) with `#241400` `onPrimaryContainer` (`9.2:1`)
  - `secondary`: `#3B4252` (Steel Slate) with `#FFFFFF` `onSecondary` (`9.9:1`)
  - `tertiary`: `#0F6B5E` (Tack-Coat Emulsion Teal) with `#FFFFFF` `onTertiary` (`6.3:1`)
  - `error`: `#B3261E` with `#FFFFFF` `onError` (`5.9:1`)
- **Dark Mode (Fresh-Laid Asphalt & Night Telemetry):**
  - `background` / `surface`: `#161719`
  - `surfaceContainerLow`: `#1D1F22` · `surfaceContainer`: `#24272B` · `surfaceContainerHigh`: `#2E3238`
  - `onSurface`: `#F2F3F4` (`15.6:1`) · `onSurfaceVariant`: `#B8C0CC` (`9.1:1`)
  - `primary`: `#F5AC2F` (Luminous Hi-Vis Telemetry Amber, `9.4:1` on `#161719`) with `#241400` `onPrimary` (`9.4:1`)
  - `primaryContainer`: `#5E3900` with `#FFE0B2` `onPrimaryContainer` (`7.8:1`)
  - `secondary`: `#9AA5B8` with `#161719` `onSecondary` (`6.9:1`)
  - `secondaryContainer`: `#3B4252` with `#ECEFF4` `onSecondaryContainer` (`8.4:1`)
  - `tertiary`: `#56C9B6` with `#002620` `onTertiary` (`9.3:1`)
  - `error`: `#FFB4AB` with `#690005` `onError` (`8.7:1`)
- **Material You Dynamic Color:** Optional toggle in Settings (defaults to `false` so the Hi-Vis Tarmac & Amber Telemetry identity stays unmistakable on first launch).

## 3. Typography & Tabular Numerals
- **Display & UI Sans:** `Rubik` (`res/font/rubik_variable.ttf` mapped across Regular 400, Medium 500, SemiBold 600, Bold 700 via `FontVariation.Settings`).
- **Telemetry & Metric Numerals:** `IBM Plex Mono` (`res/font/ibm_plex_mono_regular.ttf`, `medium`, `semibold`) with `fontFeatureSettings = "tnum"` on every tonnage, sq-ft/sq-yd, lift thickness, truckload, and currency readout so digits never jitter while dragging thickness sliders.
- **150% Font Scale Resilience:** All button labels, chips, step pills, and metric cards use `heightIn(min = 48.dp)` and adaptive wrapping (`FlowRow` / `maxLines` with ellipsis or multi-line wrap) so nothing clips at `fontScale = 1.5f`.

## 4. Bespoke UX Paradigm: Step-Guided Estimator & Live PDF Preview
Instead of a generic bottom-tab scaffold, TonPave guides estimators through 4 crisp, jumpable steps via a top telemetry rail (`1. Geometry` -> `2. Layers & Mix` -> `3. Haul & Cost` -> `4. Live PDF`), backed by quick-access action sheets for Saved Bids, Quarry Mix Library, AI Scale-Ticket Scanner, and Settings/Pro.

## 5. Signature Interactive Compose `Canvas`
`DrivewayGeometryAndLayerCanvas` combines:
1. **Plan-View Composite Driveway Polygon Canvas**: Renders straight runs, trapezoidal street aprons (flared bellmouth), and radial hammerhead turnarounds to scale with live dimension callouts and dashed saw-cut tie-in joint indicators.
2. **Pavement Layer-Stack Telemetry Canvas**: Interactive geological cross-section illustrating compacted Crushed Gravel/ABC Sub-base, HMA Binder lift, Tack-Coat Emulsion bond line, and HMA Wearing course reacting instantaneously to lift thickness sliders with tactile `HapticFeedbackType.TextHandleMove` feedback.

## 6. Native Android Superpowers
- **Static App Shortcuts (`res/xml/shortcuts.xml`)**: *Quick Tonnage* (launches directly into Step 2 HMA Lift Estimator), *Gravel Base Calc* (launches into Sub-base Compaction view), and *New Driveway Bid* (starts a fresh quote on Step 1).
- **Offline Vector PDF Proposal Engine (`android.graphics.pdf.PdfDocument`)**: Generates a branded multi-section client driveway proposal with itemized tonnage, truck schedule, sealcoat add-on, and custom paving warranty & drainage slope disclaimers, shareable via `FileProvider`.
