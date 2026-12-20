# Renders the AESTRA liquid-glass icon pack. Run from the project root: python3 tools/make_icons.py
from PIL import Image, ImageDraw, ImageFilter
import math
S=256;SS=2;OUT="app/src/main/res/drawable-nodpi/";TINT=(181,154,255)
W=(255,255,255,245);DK=(20,20,30,255)
def mk():
    m=Image.new("L",(S*SS,S*SS),0);ImageDraw.Draw(m).rounded_rectangle((10*SS,10*SS,(S-10)*SS,(S-10)*SS),62*SS,fill=255)
    return m.resize((S,S),Image.LANCZOS)
M=mk()
def plate():
    g=Image.new("RGBA",(S,S));p=g.load()
    for y in range(S):
        for x in range(S):
            t=(x+y)/(2*S);p[x,y]=(int(24+TINT[0]*.22*t),int(24+TINT[1]*.2*t),int(34+TINT[2]*.28*t),238)
    o=Image.new("RGBA",(S,S),(0,0,0,0));sh=Image.new("RGBA",(S,S),(0,0,0,0))
    sh.paste((0,0,0,150),(0,8),M);sh=sh.filter(ImageFilter.GaussianBlur(7));o.alpha_composite(sh);o.paste(g,(0,0),M);return o
def upon():
    o=Image.new("RGBA",(S,S),(0,0,0,0));p=o.load();mp=M.load()
    for y in range(S):
        for x in range(S):
            a=max(0,1-math.hypot(x-S*.3,y-S*.12)/(S*.8))**1.6*120
            if y>S*.82:a+=(y-S*.82)/(S*.18)*18
            p[x,y]=(255,255,255,int(min(255,a)*mp[x,y]/255))
    b=Image.new("RGBA",(S*SS,S*SS),(0,0,0,0));d=ImageDraw.Draw(b);i=10*SS
    d.rounded_rectangle((i,i,(S-10)*SS,(S-10)*SS),62*SS,outline=(255,255,255,120),width=3*SS)
    d.rounded_rectangle((i+5*SS,i+5*SS,(S-15)*SS,(S-15)*SS),57*SS,outline=(255,255,255,34),width=2*SS)
    o.alpha_composite(b.resize((S,S),Image.LANCZOS));return o
def o_(d,x,y,r,f=W,ol=None,w=0):d.ellipse((x-r,y-r,x+r,y+r),fill=f,outline=ol,width=w)
def rr_(d,b,r,f=None,ol=None,w=0):d.rounded_rectangle(b,r,fill=f,outline=ol,width=w)
def g_phone(d,c,u):
    d.line((c-.9*u,c-.9*u,c+.9*u,c+.9*u),W,int(.6*u));o_(d,c-.9*u,c-.9*u,.3*u);o_(d,c+.9*u,c+.9*u,.3*u)
def g_msg(d,c,u):
    rr_(d,(c-1.4*u,c-1.1*u,c+1.4*u,c+.8*u),int(.6*u),W);d.polygon([(c-.8*u,c+.7*u),(c-.8*u,c+1.5*u),(c,c+.7*u)],fill=W)
def g_chrome(d,c,u):o_(d,c,c,1.5*u,None,W,int(.32*u));o_(d,c,c,.6*u)
def g_camera(d,c,u):
    rr_(d,(c-1.5*u,c-1*u,c+1.5*u,c+1.1*u),int(.4*u),None,W,int(.28*u));o_(d,c,c+.05*u,.55*u,None,W,int(.26*u))
def g_settings(d,c,u):
    for i in range(8):a=i*math.pi/4;o_(d,c+math.cos(a)*1.25*u,c+math.sin(a)*1.25*u,.28*u)
    o_(d,c,c,1*u,None,W,int(.3*u))
def g_photos(d,c,u):
    rr_(d,(c-1.5*u,c-1.2*u,c+1.5*u,c+1.2*u),int(.4*u),None,W,int(.28*u))
    d.polygon([(c-1.1*u,c+.8*u),(c-.2*u,c-.2*u),(c+.4*u,c+.5*u),(c+.8*u,c+.1*u),(c+1.2*u,c+.8*u)],fill=W);o_(d,c+.7*u,c-.6*u,.22*u)
def g_play(d,c,u):d.polygon([(c-.7*u,c-1.1*u),(c-.7*u,c+1.1*u),(c+1.1*u,c)],fill=W)
def g_youtube(d,c,u):
    rr_(d,(c-1.5*u,c-1*u,c+1.5*u,c+1*u),int(.5*u),W);d.polygon([(c-.4*u,c-.55*u),(c-.4*u,c+.55*u),(c+.6*u,c)],fill=DK)
def g_maps(d,c,u):
    o_(d,c,c-.3*u,1*u);d.polygon([(c-.8*u,c+.1*u),(c+.8*u,c+.1*u),(c,c+1.5*u)],fill=W);o_(d,c,c-.3*u,.38*u,DK)
def g_mail(d,c,u):
    rr_(d,(c-1.5*u,c-1*u,c+1.5*u,c+1*u),int(.3*u),None,W,int(.26*u));d.line((c-1.5*u,c-.9*u,c,c+.2*u,c+1.5*u,c-.9*u),W,int(.26*u))
def g_clock(d,c,u):
    o_(d,c,c,1.4*u,None,W,int(.28*u));d.line((c,c,c,c-.8*u),W,int(.26*u));d.line((c,c,c+.6*u,c+.3*u),W,int(.26*u))
def g_calc(d,c,u):
    rr_(d,(c-1.1*u,c-1.5*u,c+1.1*u,c+1.5*u),int(.35*u),None,W,int(.28*u))
    d.line((c-.6*u,c-.7*u,c+.6*u,c-.7*u),W,int(.26*u));d.line((c-.6*u,c+.3*u,c+.6*u,c+.3*u),W,int(.26*u));d.line((c,c-.2*u,c,c+.8*u),W,int(.26*u))
def g_music(d,c,u):
    o_(d,c-.5*u,c+.9*u,.55*u);d.line((c+.05*u,c+.9*u,c+.05*u,c-1.1*u),W,int(.28*u));d.polygon([(c+.05*u,c-1.1*u),(c+1.1*u,c-.6*u),(c+.05*u,c-.3*u)],fill=W)
def g_ghost(d,c,u):o_(d,c,c-.3*u,1*u);d.rectangle((c-1*u,c-.3*u,c+1*u,c+1.2*u),W)
def icon(fn):
    b=Image.new("RGBA",(S*SS,S*SS),(0,0,0,0));fn(ImageDraw.Draw(b),S*SS//2,S*SS/8)
    a=b.split()[3].filter(ImageFilter.GaussianBlur(10));sh=Image.new("RGBA",b.size,(0,0,0,0));sh.paste((0,0,0,110),(0,10),a);sh.alpha_composite(b)
    o=plate();o.alpha_composite(sh.resize((S,S),Image.LANCZOS));o.alpha_composite(UP);return o
UP=upon();plate().save(OUT+"iconback.png");UP.save(OUT+"iconupon.png")
mm=Image.new("RGBA",(S,S),(255,255,255,0));mm.putalpha(M);mm.save(OUT+"iconmask.png")
G={"phone":g_phone,"msg":g_msg,"chrome":g_chrome,"camera":g_camera,"settings":g_settings,"photos":g_photos,"play":g_play,"youtube":g_youtube,"maps":g_maps,"mail":g_mail,"clock":g_clock,"calc":g_calc,"music":g_music,"ghost":g_ghost}
for k,f in G.items():icon(f).save(OUT+"ic_"+k+".png")
A=[("com.google.android.dialer/com.google.android.dialer.extensions.GoogleDialtactsActivity","phone"),("com.samsung.android.dialer/com.samsung.android.dialer.DialtactsActivity","phone"),("com.google.android.apps.messaging/com.google.android.apps.messaging.ui.ConversationListActivity","msg"),("com.whatsapp/com.whatsapp.Main","msg"),("com.android.chrome/com.google.android.apps.chrome.Main","chrome"),("com.google.android.GoogleCamera/com.android.camera.CameraLauncher","camera"),("com.instagram.android/com.instagram.mainactivity.MainActivity","camera"),("com.android.settings/com.android.settings.Settings","settings"),("com.google.android.apps.photos/com.google.android.apps.photos.home.HomeActivity","photos"),("com.android.vending/com.android.vending.AssetBrowserActivity","play"),("com.google.android.youtube/com.google.android.youtube.HomeActivity","youtube"),("com.google.android.apps.maps/com.google.android.maps.MapsActivity","maps"),("com.google.android.gm/com.google.android.gm.ConversationListActivityGmail","mail"),("com.google.android.deskclock/com.android.deskclock.DeskClock","clock"),("com.google.android.calculator/com.android.calculator2.Calculator","calc"),("com.spotify.music/com.spotify.music.MainActivity","music"),("com.snapchat.android/com.snap.mushroom.MainActivity","ghost")]
x='<?xml version="1.0" encoding="utf-8"?>\n<resources>\n<iconback img1="iconback" />\n<iconupon img1="iconupon" />\n<iconmask img1="iconmask" />\n<scale factor="0.6" />\n'
for c,n in A:x+='<item component="ComponentInfo{%s}" drawable="ic_%s" />\n'%(c,n)
open("app/src/main/res/xml/appfilter.xml","w").write(x+"</resources>\n")
print("icons done")
