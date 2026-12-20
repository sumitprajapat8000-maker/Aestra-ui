#!/usr/bin/env python3
"""Builds a bigger appfilter.xml from the launcher apps ACTUALLY installed on your phone.
1) Connect phone with USB debugging, then run:
   adb shell cmd package query-activities --brief -a android.intent.action.MAIN -c android.intent.category.LAUNCHER > apps.txt
2) python3 tools/gen_appfilter.py apps.txt
It merges new entries into app/src/main/res/xml/appfilter.xml and app/src/main/assets/appfilter.xml.
Packages that match no keyword still get the glass plate (iconback/iconupon/iconmask) automatically."""
import re, sys
KEY = [  # (substring of package name, drawable that already exists in drawable-nodpi)
 ("dialer", "ic_phone"), ("phone", "ic_phone"), ("contacts", "ic_phone"), ("messag", "ic_msg"), ("mms", "ic_msg"),
 ("whatsapp", "ic_msg"), ("telegram", "ic_msg"), ("signal", "ic_msg"), ("chrome", "ic_chrome"), ("browser", "ic_chrome"),
 ("firefox", "ic_chrome"), ("camera", "ic_camera"), ("instagram", "ic_camera"), ("settings", "ic_settings"),
 ("photos", "ic_photos"), ("gallery", "ic_photos"), ("vending", "ic_play"), ("youtube", "ic_youtube"),
 ("maps", "ic_maps"), ("gm", "ic_mail"), ("mail", "ic_mail"), ("outlook", "ic_mail"), ("music", "ic_music"),
 ("spotify", "ic_music"), ("clock", "ic_clock"), ("deskclock", "ic_clock"), ("calculator", "ic_calc"),
 ("snapchat", "ic_ghost"),
]
comp = re.compile(r'^\s*([A-Za-z0-9_.]+)/([A-Za-z0-9_.$]+)\s*$')
found = {}
for line in open(sys.argv[1], encoding="utf-8", errors="ignore"):
    m = comp.match(line)
    if not m: continue
    pkg, act = m.groups()
    if act.startswith("."): act = pkg + act
    for k, d in KEY:
        if k in pkg.lower():
            found[f"{pkg}/{act}"] = d; break
for path in ("app/src/main/res/xml/appfilter.xml", "app/src/main/assets/appfilter.xml"):
    x = open(path, encoding="utf-8").read()
    add = ""
    for c, d in sorted(found.items()):
        if f"ComponentInfo{{{c}}}" not in x:
            add += f'<item component="ComponentInfo{{{c}}}" drawable="{d}" />\n'
    x = x.replace("</resources>", add + "</resources>")
    open(path, "w", encoding="utf-8").write(x)
print(len(found), "launcher components matched")
