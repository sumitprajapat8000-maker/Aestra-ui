# AESTRA UI v2.1.0 - change list

**Verification status:** nothing here has been compiled or run. The build sandbox had no Android SDK, Gradle or network.
What WAS checked: balanced braces, every R.string / R.drawable reference exists (EN + HI), all XML parses, call signatures match.
Run the GitHub Action first; send the first red error block if it fails. Then go through TEST_CHECKLIST.md on a real phone.

## Priority 1 - fixes (implemented)
| Area | Bug / risk found | Fix |
|---|---|---|
| Memory | Applying decoded the full 1440x3120 image (~18 MB) and then built a second screen-size bitmap; neither was recycled. OOM risk on 3-4 GB phones. | `Assets.decode` now samples down to the screen size; both bitmaps are recycled in `finally`; OutOfMemoryError returns null instead of crashing. |
| Memory | Image cache measured `byteCount`. | Uses `allocationByteCount`. |
| Apply | No check whether the device allows wallpaper changes. | `isWallpaperSupported` / `isSetWallpaperAllowed` checked first. New result `NOT_ALLOWED` with its own message (EN + HI). |
| Undo | Re-applying the same theme overwrote "previous" with itself, so Undo "restored" nothing. | Previous theme is only updated when the theme actually changes. |
| Undo | Same decode/recycle problems as apply. | Shared sized loader, recycled bitmaps. |
| Snackbar | Two identical messages in a row never re-triggered the snackbar (data-class equality). | `UiMsg` carries a unique id. |
| History | A corrupted entry in preferences crashed the app at startup. | Parsing is tolerant; bad entries are skipped. |
| History | Rows were plain text. | Rows show target (Home/Lock/Both) + date and time, and open the theme. |
| Catalog | One malformed theme crashed startup; themes with missing image files showed blank cards. | Bad entries skipped; themes with missing assets are dropped at load. |
| Widgets | Battery widget only refreshed every 30 min. | Refreshes when the app opens and (best effort) on power connect/disconnect and battery low/ok. |
| Icon packs | Only Nova/Lawnchair detected; no way to jump to the launcher. | Detects Nova, Lawnchair, ADW, Apex; "Open <launcher>" button; Apex added to manifest queries. `appfilter.xml` gained 7 more system app components (AOSP/Samsung camera, clock, calculator, dialer). |
| Performance | Home sections rebuilt on every recomposition. | `remember`. |

## Priority 2 - partial
- DONE: detail screen has a Home / Lock mockup toggle (clock overlay and dock icons; ink flips dark on light wallpapers). `AestraTheme.isLight` added.
- DONE: asset validation at load; `Assets` can already read absolute file paths (needed by downloaded packs).
- Visual review of all 54 thumbnails: style is consistent (generative minimal, same palette logic). Many themes are near-identical pairs (complete + wallpaper variants, e.g. t-2/t-3, t-36/t-37). No art was regenerated.
- NOT DONE: downloadable wallpaper packs. They need the INTERNET permission, hosting, and a Play Data safety change (the current form says no network). See docs/ARCHITECTURE_P3.md for the design; build it after v2.1 is verified on devices.
- NOT DONE: new art for the 54 themes.

## Priority 3 - architecture only, no code
Firebase, admin catalogue, Play Billing and AdMob are documented in docs/ARCHITECTURE_P3.md and `backend/`. There is no payment UI and no ad UI in the app, on purpose.

## Known limits (unchanged, by design)
- Undo is one level deep and per last apply.
- Reading the current system wallpaper for backup needs storage permission that AESTRA does not request, so the first-ever Undo normally resets to the default wallpaper.
- Samsung One UI does not accept third-party icon packs.
