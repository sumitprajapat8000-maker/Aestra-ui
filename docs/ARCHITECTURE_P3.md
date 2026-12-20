# Priority 3 architecture (design only; nothing here is wired into the app)

All three features need the INTERNET permission. The Play Data safety form and the in-app privacy text currently say "no data collected, works offline". Both must change in the same release.

## 1. Firebase + admin-managed catalogue
- Auth: anonymous sign-in for normal users (needed for download counters and entitlements). Admins get a custom claim `admin: true`, set once from the Admin SDK, never from the app.
- Firestore `themes/{id}`: existing catalog fields plus `status` (`draft`|`published`), `premium` (bool), `productId`, `packId`, `wallpaperUrl`, `thumbUrl`, `wallpaperSha256`, `thumbSha256`, `sizeBytes`, `minAppVersion`.
- Rules (see backend/firestore.rules): public can read only `published` themes; only admins write; `entitlements/{uid}` is readable by its owner and writable by nobody from a client.
- Storage: files are public-read, admin-write. The app verifies SHA-256 after download and rejects any mismatch or non-HTTPS URL.
- Client: a `CatalogSource` that returns the same `CatalogData` the app already uses (`Catalog.parse`). Bundled themes stay as the offline fallback; remote JSON is cached in `filesDir`. Enable Firebase App Check (Play Integrity) before launch.
- Downloaded packs: store under `filesDir/packs/<packId>/`, write to a temp name then rename, keep an `installed.json`. `Assets` already resolves absolute paths.

## 2. Google Play Billing (premium packs)
- Products are one-time in-app products, one per premium pack, created in Play Console first.
- The app never decides ownership by itself. Flow: BillingClient launches purchase -> app sends the purchase token to a Cloud Function -> the function verifies it with the Google Play Developer API, acknowledges it, and writes `entitlements/{uid}` -> the app reads that document.
- Handle pending purchases, refunds (Real-time developer notifications via Pub/Sub) and restore (`queryPurchasesAsync` on start).
- No purchase button until a product exists and the verification function is deployed. No fake or local "unlock".

## 3. AdMob
- Add only after Firebase is in. Use Google test ad unit IDs during development; real IDs only in release builds.
- Show the UMP consent form before loading ads (required in the EEA and UK). Declare the advertising ID (`com.google.android.gms.permission.AD_ID`) and update Data safety.
- Placement: a banner on Explore only. Never during wallpaper apply, never on the detail apply flow.
- Premium owners should see no ads.

## Order of work
1. Verify v2.1 on real phones. 2. Firebase read-only catalogue + pack download. 3. Billing with server verification. 4. AdMob last.
