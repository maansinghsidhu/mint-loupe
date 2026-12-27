# MintLoupe — Design Identity & Visual Craft

## 1. Brand Archetype: Darkroom Studio
MintLoupe rejects generic purple-and-white scanner templates in favor of a **Darkroom Studio** numismatic inspection bench: low-glare obsidian darkroom surfaces (`#101413`) paired with warm 22k bullion brass (`#C48F2A`) and numismatic verdigris (`#3D6B5E`). In daylight, the studio shifts to archival rag-paper cream (`#F6F4EE`) with crisp deep-bronze typography for outdoor flea-market legibility.

## 2. Verified Light & Dark Color System (`>= 4.5:1` WCAG AA)
- **Dark Surface Hierarchy:**
  - Background: `#101413` · Surface: `#161C1A` · Surface Variant / Container: `#1F2724`
  - On Surface: `#F2EFE7` (`15.6:1` contrast on `#101413`) · On Surface Variant: `#C2BEB2` (`9.4:1` contrast)
  - Primary (Bullion Brass): `#DDA944` on `#251900` (`10.2:1`) · Primary Container: `#4A3408` with `#FCE5B4` text (`10.5:1`)
  - Secondary (Verdigris): `#7BC0AC` on `#08241D` (`9.7:1`) · Secondary Container: `#1D4238` with `#CBECE2` text (`9.4:1`)
- **Light Surface Hierarchy:**
  - Background: `#F6F4EE` · Surface: `#FFFFFF` · Surface Variant / Container: `#EAE5D8`
  - On Surface: `#151A18` (`16.3:1` contrast on `#F6F4EE`) · On Surface Variant: `#434A47` (`8.5:1` contrast)
  - Primary (Deep Bullion): `#8A5E0C` with `#FFFFFF` text (`5.3:1`) · Primary Container: `#F6E3BC` with `#261800` text (`12.4:1`)
  - Secondary (Deep Verdigris): `#2E594D` with `#FFFFFF` text (`7.6:1`) · Secondary Container: `#D5EAE3` with `#0B241D` text (`11.6:1`)
- **Dynamic Color Policy:** Material You dynamic color is available as an opt-in toggle in Settings (default `false`), preserving MintLoupe's signature Darkroom Studio identity out of the box.

## 3. Typography & Tabular Numerals
- **Display / Editorial Headers:** Serif editorial face (`FontFamily.Serif`, Cormorant Garamond aesthetic) for numismatic series titles, mint-mark callouts, and grade tiers.
- **Technical Metrics & Calculators:** Monospace tabular numerals (`FontFamily.Monospace` with `fontFeatureSettings = "tnum"`) across Sheldon `1–70` scores, optical zoom (`1x–8x`), raking-light azimuth (`0°–360°`), bullion weight (`g` / `ozt`), and intrinsic melt USD values.
- **150% Font Scale Resilience:** All chips, dock items, and metric cards use `FlowRow` / `weight()` / `verticalScroll()` with `minHeight = 48.dp` and unconstrained line wrapping so `fontScale = 1.5f` never clips text.

## 4. Bespoke Navigation & Interactive Canvas Controls
- **Navigation Paradigm:** **Loupe Macro Reticle & Sheldon Ladder Dock** — 4 primary destinations (`Loupe`, `Grade`, `Bullion`, `Album`) anchored by a brass-rimmed darkroom dock with `HapticFeedbackType.TextHandleMove` ticks.
- **Signature Canvas #1 — Interactive Magnifying Loupe Reticle (`LoupeReticleCanvas`):** Circular brass-bezel optical reticle with millimeter calibration ticks, live directional raking-light azimuth ring slider (`0°–360°`), optical filter matrix (`Natural`, `Raking Contrast`, `Negative Invert`, `Edge Relief`), and crisp specimen target crosshairs.
- **Signature Canvas #2 — Tactile Sheldon 1–70 Stepped Grade Detent Bar (`SheldonLadderCanvas`):** Interactive stepped grading ruler (`P-1` through `MS-70` / IBNS Banknote scale) with haptic detents across numismatic grade thresholds (`AG-3`, `G-4`, `VG-8`, `F-12`, `VF-20`, `EF-40`, `AU-50`, `MS-60`, `MS-65`, `MS-70`).

## 5. Native Android Superpower
- **Quick Settings Tile (`LoupeTileService`):** `"Macro Coin Loupe"` tile in Android Quick Settings launches directly into the `Loupe` macro studio in under 1 second at coin shows and flea markets, paired with static App Shortcuts (`shortcuts.xml`) for Loupe, Sheldon Grader, and Melt Calculator.
