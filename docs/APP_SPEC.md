# MintLoupe (`mint-loupe`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #43 of 150 (Wave 2 · Position #13/30)
- **Package ID:** `com.northfield.mintloupe`
- **Google Play Title (`<= 30` chars):** `MintLoupe: Coin Grade & Marks`
- **Cluster & Pillar:** `B2` — Collector, Vintage, Numismatic, Horology & Thrift Appraisal Studios (Pillar B — Multimodal AI Scanner, Vision, Audio & Document Studios)
- **Research Rubric Score:** **95/100**
- **Firebase Blaze Project:** `fleet-03-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `mint-loupe-vec36`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `mint-loupe`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#mint-loupe`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Macro mint-mark loupe & Sheldon grade studio.
- **Competitor Gap Verified:** Reddit r/coins and Play Store reviews heavily criticize CoinSnap-style apps for predatory $30-$50/yr paywalls, wildly inflated active-listing prices, and missing rare mint marks, doubled dies, and VAM varieties on macro inspection.
- **Primary ASO Keyword:** `coin mint mark loupe`
- **Secondary ASO Keywords:** `sheldon coin grader`, `coin variety guide`, `banknote grade organizer`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Loupe Macro Reticle & Sheldon Ladder Dock**
- **Design Archetype:** Darkroom Studio
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F6F4EE` · Dark Surface: `#101413`
  - Primary Accent: `#C48F2A` · Secondary Accent: `#3D6B5E`
- **Typography Pairing:** Cormorant Garamond + JetBrains Mono (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive Magnifying Loupe Reticle with raking-light edge-contrast ring slider and tactile Sheldon 1-70 stepped grade detent bar
- **Native Android Superpower:** Quick Settings Tile ("Macro Coin Loupe") for instant flea-market inspection in under 1 second
- **Permissions Policy:** `android.permission.CAMERA`

## 3. Core Pure-Kotlin Domain Engine
Offline CameraX macro digital loupe (up to 8x digital + torch raking-light contrast filter + edge-enhancement shader) with interactive Sheldon 1-70 grade diagnostic ladder, silver/gold melt-value bullion calculator, and die-variety/mint-mark overlay reference sheets.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- Zero-paywall CameraX 8x raking-light macro loupe with contrast/invert inspection filters offline
- Interactive Sheldon 1-70 & banknote IBNS grading rubric with high-point wear diagrams
- Live offline silver/gold melt-weight calculator and mint-mark location encyclopedia
- Local Coin Album & Banknote ledger with CSV export and zero mandatory account wall

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`mintloupe_pro_monthly`): `$3.99/mo`
  - Annual Subscription (`mintloupe_pro_yearly`): `$24.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`mintloupe_pro_lifetime`): `$49.99`
- **Pro Features:**
- Gemini 2.5 Flash macro mint-mark, doubled-die, and wear-point grading assistant
- Multi-device Cloud Firestore numismatic album backup via Google Sign-In
- Dealer & estate-insurance PDF catalog sheets showing macro crops, Sheldon breakdown, and bullion floor
- Portfolio metal-weight analytics & die-variety checklist tracker across series
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Gemini 2.5 Flash macro mint-mark & die-variety inspector: evaluates obverse/reverse macro captures to flag mint-mark placement anomalies, wear points (high-point luster breaks), and counterfeit diagnostics in structured JSON.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`coin_albums`, `banknote_folios`, `variety_watchlists`, `appraisal_reports`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `backend-resilience`
- `android-qa-testing`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-macro-loupe-filter-and-melt-calc.yaml`
- `.maestro/02-sheldon-grade-ladder-and-album-save.yaml`
- `.maestro/03-pro-ai-variety-check-and-dealer-pdf.yaml`
