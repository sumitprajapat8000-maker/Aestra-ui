#!/usr/bin/env python3
"""Renders AESTRA original wallpapers (1440x3120 WebP) + thumbnails + catalog.json + credits.json.
Pure Pillow + numpy, deterministic. Usage: python3 tools/render_wallpapers.py <c.json> <assets_dir>"""
import sys, json, math, os
import numpy as np
from PIL import Image, ImageDraw

W, H, S = 1440, 3120, 2
RENAME = {"Pixel Minimal": "Bitmap Minimal", "Pixel Dawn": "Bitmap Dawn", "Chrome Horizon": "Silver Horizon",
          "Nothing Mono": "Signal Mono"}
LAY = {"Dot Matrix": "dt", "Bitmap Minimal": "dt", "Dot Noir": "dt", "Signal Mono": "nt", "Dark Widgets": "nt",
       "Mono Circles": "mo", "Neo Monochrome": "mo", "Mono Noir": "mo"}

def hexrgb(h): h = h.lstrip('#'); return tuple(int(h[i:i+2], 16) for i in (0, 2, 4))
def rng(s):
    st = [s]
    def f():
        st[0] = (st[0] * 9301 + 49297) % 233280
        return st[0] / 233280
    return f
def lum(c): return (0.2126*c[0] + 0.7152*c[1] + 0.0722*c[2]) / 255

def linear_bg(w, h, c0, c1, diag):
    xs = np.arange(w, dtype=np.float32)[None, :]; ys = np.arange(h, dtype=np.float32)[:, None]
    if diag: t = (xs * w + ys * h) / float(w*w + h*h)
    else: t = ys / float(h) + xs * 0
    t = np.clip(t, 0, 1)
    out = np.empty((h, w, 3), np.uint8)
    for k in range(3): out[..., k] = (c0[k] + (c1[k] - c0[k]) * t + 0.5).astype(np.uint8)
    return Image.fromarray(out, 'RGB')

def radial(im, cx, cy, r, color, alpha):
    x0, y0 = max(0, int(cx-r)), max(0, int(cy-r)); x1, y1 = min(im.width, int(cx+r)), min(im.height, int(cy+r))
    if x1 <= x0 or y1 <= y0: return
    reg = np.asarray(im.crop((x0, y0, x1, y1)), np.float32)
    xs = np.arange(x0, x1, dtype=np.float32)[None, :]; ys = np.arange(y0, y1, dtype=np.float32)[:, None]
    t = np.sqrt((xs-cx)**2 + (ys-cy)**2) / r
    a = (alpha * np.clip(1 - t, 0, 1))[..., None]
    reg = reg * (1 - a) + np.array(color, np.float32) * a
    im.paste(Image.fromarray(np.clip(reg, 0, 255).astype(np.uint8), 'RGB'), (x0, y0))

def planet(im, cx, cy, r, rg, c_in, c_out, alpha):
    x0, y0 = int(cx-r-2), int(cy-r-2); x1, y1 = int(cx+r+2), int(cy+r+2)
    reg = np.asarray(im.crop((x0, y0, x1, y1)), np.float32)
    xs = np.arange(x0, x1, dtype=np.float32)[None, :]; ys = np.arange(y0, y1, dtype=np.float32)[:, None]
    d = np.sqrt((xs-cx)**2 + (ys-cy)**2); t = np.clip(d / rg, 0, 1)[..., None]
    col = np.array(c_in, np.float32) * (1 - t) + np.array(c_out, np.float32) * t
    a = (np.clip(r - d + 0.5, 0, 1) * alpha)[..., None]
    reg = reg * (1 - a) + col * a
    im.paste(Image.fromarray(np.clip(reg, 0, 255).astype(np.uint8), 'RGB'), (x0, y0))

def paint(t):
    w, h = W*S, H*S
    p = [hexrgb(c) for c in t['palette']]; s = t['style']; n = t['n']; r = rng(n*37+11)
    im = linear_bg(w, h, p[0], p[1], n % 2 == 1)
    d = ImageDraw.Draw(im, 'RGBA'); lw = max(1, int(w/150)); acc = p[2]
    def col(a): return (acc[0], acc[1], acc[2], int(round(a*255)))
    if s == 'px':
        u = w/12
        for _ in range(60):
            a = .1 + r()*.5; gx = math.floor(r()*12)*u; gy = math.floor(r()*26)*u
            d.rectangle([gx, gy, gx+u*.85, gy+u*.85], fill=col(a))
    elif s == 'gl':
        for ox, oy, rr_ in ((.3, .3, .45), (.75, .68, .4)): radial(im, ox*w, oy*h, rr_*w, acc, .6)
        d = ImageDraw.Draw(im, 'RGBA')
        box = [w*.1, h*.58, w*.9, h*.78]
        d.rounded_rectangle(box, w*.06, fill=(255, 255, 255, int(.14*255)))
        d.rounded_rectangle(box, w*.06, outline=(255, 255, 255, int(.35*255)), width=lw)
    elif s == 'ci':
        for i in range(3):
            rr_ = w*(.34-i*.1); cx, cy = w/2, h*.62
            d.ellipse([cx-rr_, cy-rr_, cx+rr_, cy+rr_], outline=col(.7-i*.18), width=lw)
        rr_ = w*.05; d.ellipse([w/2-rr_, h*.62-rr_, w/2+rr_, h*.62+rr_], fill=col(.9))
    elif s == 'ln':
        for i in range(14):
            a = .1 + r()*.4; y0 = h*(.35+i*.045); y1 = h*(.3+i*.05+r()*.05)
            d.line([(0, y0), (w, y1)], fill=col(a), width=lw)
    elif s == 'st':
        for _ in range(110):
            a = .2 + r()*.8; sx = r()*w; sy = r()*h; sr = (r()*w*.006+1)*S/2*2
            d.ellipse([sx-sr, sy-sr, sx+sr, sy+sr], fill=col(a))
        planet(im, w*.65, h*.68, w*.28, w*.3, p[2], p[1], .85)
    elif s == 'dm':
        u = w/22; cx, cy = w/2, h*.3
        for gy in range(int(math.ceil(h/u))):
            for gx in range(22):
                px, py = gx*u+u/2, gy*u+u/2; dist = math.hypot(px-cx, py-cy)
                a = .9 if (w*.2 < dist < w*.3) else .12; rr_ = u*.18
                d.ellipse([px-rr_, py-rr_, px+rr_, py+rr_], fill=col(a))
    elif s == 'ae':
        for _ in range(40):
            a = .15 + r()*.4; y0 = r()*h; y3 = y0 - h*.05 + r()*h*.1
            P = [(0, y0), (w*.3, y0-h*.1), (w*.6, y0+h*.12), (w, y3)]
            pts = []
            for k in range(81):
                u = k/80.0; m = 1-u
                pts.append((m**3*P[0][0]+3*m*m*u*P[1][0]+3*m*u*u*P[2][0]+u**3*P[3][0],
                            m**3*P[0][1]+3*m*m*u*P[1][1]+3*m*u*u*P[2][1]+u**3*P[3][1]))
            d.line(pts, fill=col(a), width=lw, joint='curve')
    else:
        for i in range(6):
            a = .25 + r()*.5; ax = r()*w; by = h*.35 + r()*h*.55; z = w*(.2+r()*.3)
            tri = [(ax, by), (ax+z, by+z*.4), (ax+z*.3, by+z)]
            if i % 2: d.polygon(tri, fill=col(a))
            else: d.line(tri + [tri[0]], fill=col(a), width=lw, joint='curve')
    im = im.resize((W, H), Image.LANCZOS)
    # premium finish: soft vignette + fine deterministic grain (also kills gradient banding)
    dark = (lum(p[0])+lum(p[1]))/2 < .55
    arr = np.asarray(im, np.float32)
    xs = (np.arange(W, dtype=np.float32)[None, :]-W/2)/(W*.75); ys = (np.arange(H, dtype=np.float32)[:, None]-H*.5)/(H*.7)
    v = np.clip(np.sqrt(xs*xs+ys*ys)-.35, 0, 1)[..., None]
    arr = arr*(1 - v*(.38 if dark else .10))
    g = np.random.default_rng(n+1).normal(0, 1.6, (H, W, 1)).astype(np.float32)
    return Image.fromarray(np.clip(arr+g, 0, 255).astype(np.uint8), 'RGB')

def main():
    C = json.load(open(sys.argv[1])); out = sys.argv[2]
    os.makedirs(out+'/wp', exist_ok=True); os.makedirs(out+'/th', exist_ok=True)
    themes = []; cols = []
    for c in C:
        cname = RENAME.get(c[0], c[0]); cols.append(cname)
        for j in range(2):
            n = len(themes); ty = 'complete' if (n >= 30 or n % 3 == 0) else ('wallpaper' if n % 3 == 1 else 'preview')
            name = RENAME.get(c[5+j], c[5+j]); pal = [c[2], c[1], c[3]] if j else [c[1], c[2], c[3]]
            themes.append(dict(n=n, id=f"t-{n}", name=name, collection=cname, style=c[4], palette=pal, type=ty,
                               layout=LAY.get(cname, ['nt', 'mo', 'dt'][n % 3]),
                               wallpaper=f"wp/t-{n}.webp", thumb=f"th/t-{n}.webp",
                               author="AESTRA", license="Original work, (c) AESTRA UI. Generated by tools/render_wallpapers.py"))
    for t in themes:
        im = paint(t)
        im.save(f"{out}/wp/{t['id']}.webp", 'WEBP', quality=86, method=4)
        im.resize((360, 780), Image.LANCZOS).save(f"{out}/th/{t['id']}.webp", 'WEBP', quality=82, method=4)
        print('rendered', t['id'], t['name'], flush=True)
    for t in themes: t.pop('n')
    json.dump(dict(version=1, collections=cols, themes=themes), open(out+'/catalog.json', 'w'), indent=1, ensure_ascii=False)
if __name__ == '__main__': main()
