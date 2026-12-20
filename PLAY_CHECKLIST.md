# Play Store checklist (AESTRA UI)

## Build
- [ ] GitHub Actions: Build APK and AAB is green (see TEST_CHECKLIST.md first)
- [ ] Create an upload keystore once: `keytool -genkeypair -v -keystore aestra.jks -alias aestra -keyalg RSA -keysize 2048 -validity 10000`
- [ ] Repo Settings > Secrets: AESTRA_KEYSTORE_B64 (`base64 -w0 aestra.jks`), AESTRA_KS_PASS, AESTRA_KEY_ALIAS, AESTRA_KEY_PASS
- [ ] Keep aestra.jks and the passwords backed up outside GitHub. Enroll in Play App Signing.
- [ ] Download app-release.aab from the workflow artifact and upload to Play Console (internal testing first)
- [ ] targetSdk is 36 (Play requirement since 31 Aug 2026). Re-check the Play target API page before each release.

## Console forms
- [ ] Data safety: no data collected, no data shared (true for this version: no INTERNET permission, no accounts, no analytics)
- [ ] Privacy policy URL (host a one-page text: "AESTRA UI collects no personal data, works offline")
- [ ] Content rating questionnaire (no violence/ads/UGC) and target audience 13+
- [ ] Ads: none. App access: no login needed.
- [ ] Store listing: EN + Hindi text, 2+ phone screenshots (take real ones from your phone), 512x512 icon, 1024x500 feature graphic
- [ ] Mention in description that icons need Nova/Lawnchair and Samsung One UI does not accept icon packs

## Policy self-check
- Wallpaper/theme apps are fine as long as functionality is native (it now is: Compose UI, native apply, widgets).
- Names: no Nothing/iPhone/Apple/Pixel/Chrome brand names remain in themes (renamed); app glyphs are original shapes.
- Keep ASSET_LICENSES.md up to date for every new asset.
