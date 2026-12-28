# Privacy Policy — TonPave

**Effective Date:** December 28, 2026  
**Developer:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contact:** maanindersinghsidhu@gmail.com

## 1. Local-First Data Storage
TonPave stores driveway estimates, quarry mix presets, and contractor profile settings locally on your device using Android Room and DataStore. Core asphalt, gravel, and haul calculations run 100% offline without an account.

## 2. Optional Cloud Sync & Google Sign-In
If you choose to sign in with Google in Settings, TonPave uses Firebase Authentication (Identity Platform tenant `ton-pave-kgnan`) and Cloud Firestore (`ton-pave`) solely to sync your saved paving quotes across your devices. Your data is scoped strictly to your authenticated user ID.

## 3. Optional AI Scale-Ticket Scanner
When you explicitly choose a photo via the Android Photo Picker to parse a plant scale ticket or driveway sketch, the selected image is sent to Firebase AI Logic (`gemini-2.5-flash`) solely to extract mix density, plant rates, and dimensions. TonPave never requests background storage or camera permissions.

## 4. Subscriptions & Billing
In-app purchases and subscriptions (`tonpave_pro_monthly`, `tonpave_pro_yearly`, `tonpave_pro_lifetime`) are processed securely by Google Play Billing. We do not collect or store payment card details.

## 5. Data Deletion
You may delete saved bids inside the app at any time or email `maanindersinghsidhu@gmail.com` to request deletion of cloud-synced records.
