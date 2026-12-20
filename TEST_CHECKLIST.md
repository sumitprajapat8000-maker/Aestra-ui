# AESTRA v2.0 - real phone test checklist (native Compose build)
Mark PASS/FAIL + device + Android version. Send every FAIL with screenshot/logcat.

1. Build: Actions green. If red, send the first error block of "Debug APK + lint".
2. Launch: splash (dark + ring icon), no crash, status/nav bars transparent (edge-to-edge), bottom bar not covered by gesture bar.
3. Home/Explore/Saved: images appear, search works ("matrix", "glass"), collection chips filter, heart saves, Saved shows it after app restart.
4. Detail: phone frame shows wallpaper, palette dots, credit line. Preview-only themes have a disabled Apply button.
5. Apply wallpaper: Home, Lock, Both x Fill, Fit, Center. Check on real home and lock screens.
6. Undo: apply theme A, apply theme B, tap Undo in the snackbar => A returns. Undo again path: Apply tab > Undo last apply. First-ever apply then Undo => message says default wallpaper (or backup restored). Report which one you got.
7. Apply tab: launcher detection (Nova/Lawnchair installed or not), "Get Nova" opens Play, Samsung card only on Samsung.
8. Icon pack: Nova > Look & feel > Icon style > Icon theme > AESTRA UI. Lawnchair > Icon pack.
9. Widgets: Add button for all 4 (system dialog on Android 8+). Clock/Calendar/Analog tick without opening app. Battery % matches phone.
10. Language: phone set to Hindi => all text Hindi (headings use fallback font for Devanagari).
11. Offline: airplane mode, everything still works.
12. Android versions 8, 11, 13, 14, 15, 16 on Pixel, Samsung, Xiaomi (HyperOS: allow wallpaper change if prompted).

## Added in v2.1
13. Apply the SAME theme twice to Home, then Undo: no crash; message makes sense.
14. Apply theme A then B to Lock only, Undo: A returns on the lock screen, Home untouched.
15. Low-RAM phone (3 GB or less): apply a Fill wallpaper to Both, no crash or freeze.
16. Detail: toggle Home/Lock mockup on a light theme (t-10, t-22, t-44): clock text is dark and readable.
17. Profile > History: tap a row, the theme opens; Home/Lock/Both label is correct.
18. Battery widget: plug in the charger, open AESTRA, percentage and "Charging" update.
19. Apply tab with Apex or ADW installed: launcher name shows and "Open" works.
