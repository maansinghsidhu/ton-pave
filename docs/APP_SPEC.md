# TonPave (`ton-pave`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #64 of 150 (Wave 3 · Position #4/30)
- **Package ID:** `com.northfield.tonpave`
- **Google Play Title (`<= 30` chars):** `TonPave: Asphalt & Gravel Bid`
- **Cluster & Pillar:** `A2` — Civil, Exterior, Concrete, Framing, Roofing & Landscape Contractors (Pillar A — Field Trade & Solo-Business Estimators/Inspectors)
- **Research Rubric Score:** **90/100**
- **Firebase Blaze Project:** `fleet-04-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `ton-pave-kgnan`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `ton-pave`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ton-pave`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Asphalt tonnage, crushed gravel base & compaction driveway quoter.
- **Competitor Gap Verified:** Play Store asphalt and paving calculators draw complaints for hard-coded regional HMA densities that cause costly tonnage shortages or over-orders, omission of crushed-gravel sub-base compaction factors, and clunky multi-trade forms that fail on driveways with flared aprons or circular turnarounds. TonPave solves custom plant densities, base compaction, and multi-shape driveway quoting offline.
- **Primary ASO Keyword:** `asphalt calculator`
- **Secondary ASO Keywords:** `paving tonnage estimator`, `gravel compaction calculator`, `driveway paving quote`, `hot mix asphalt calc`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Step-Guided Estimator & Live PDF Preview**
- **Design Archetype:** Hi-Vis Tarmac & Amber Telemetry
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F2F3F4` · Dark Surface: `#161719`
  - Primary Accent: `#E59819` · Secondary Accent: `#3B4252`
- **Typography Pairing:** Rubik + IBM Plex Mono (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive Driveway Polygon & Pavement Layer-Stack Canvas combining trapezoidal street aprons, curves, and compacted sub-base/binder/top-coat lift thickness sliders
- **Native Android Superpower:** App Shortcuts (Quick Tonnage, Gravel Base Calc, New Driveway Bid) plus Offline Vector PDF Proposal Engine with custom paving warranty & drainage disclaimers
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
Computes compacted-to-loose tonnage for Hot Mix Asphalt (HMA, default 145 lb/cu ft customizable per local quarry mix), crushed gravel/ABC sub-base (105-135 lb/cu ft with 15-25% compaction swell factor), tack coat emulsion (gal/sq yd), saw-cut/butt-joint linear footage, dump-truck payload splits (10-ton single vs 20-ton tri-axle), and composite driveway geometry combining straight runs, trapezoidal street aprons, and radial hammerhead turnarounds.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline asphalt HMA tonnage, crushed gravel sub-base, compaction factor, and truck-load calculator with zero login or ads
- Interactive Driveway Geometry & Pavement Layer-Stack Canvas with flared apron and turnaround builder
- Customizable local plant asphalt density (lb/cu ft) and multi-lift binder/wearing course thickness controls
- Instant plain-text & CSV quarry dispatch and haul-count share

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`tonpave_pro_monthly`): `$5.99/mo`
  - Annual Subscription (`tonpave_pro_yearly`): `$39.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`tonpave_pro_lifetime`): `$69.99`
- **Pro Features:**
- Firebase AI Logic (gemini-2.5-flash) plant scale-ticket & hand-drawn driveway sketch parser via Photo Picker
- Multi-device cloud sync & quote backup via Firebase Auth (Google Sign-In + Identity Platform) and Named Cloud Firestore DB
- Branded client-ready PDF driveway paving quote with sub-base, binder, wearing lift, and sealcoat options
- Multi-job profit/tonnage analytics, custom local quarry mix/density library, and 10-ton vs 20-ton haul cost matrix
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Multimodal Quarry Scale-Ticket & Driveway Sketch Parser via Firebase AI Logic (gemini-2.5-flash): pick a photo of an asphalt plant weigh ticket or hand-drawn driveway sketch via Photo Picker to extract mix density, per-ton plant rates, and driveway segment dimensions into structured JSON quotes.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`users/{uid}/paving_quotes`, `users/{uid}/paving_quotes/{quoteId}/segments`, `users/{uid}/quarry_mix_presets`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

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
- `.maestro/01-driveway-hma-tonnage.yaml`
- `.maestro/02-gravel-subbase-compaction.yaml`
- `.maestro/03-pro-pdf-paving-proposal.yaml`
