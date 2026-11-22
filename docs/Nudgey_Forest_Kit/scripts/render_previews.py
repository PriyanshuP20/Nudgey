from pathlib import Path
from PIL import Image,ImageDraw,ImageFont,ImageFilter
import math,random
R=Path(__file__).resolve().parents[1]; a=R/'androidApp/src/main/assets/forest';p=R/'previews';p.mkdir(exist_ok=True)
def im(key):return Image.open(a/(key+'.webp')).convert('RGBA')
W,H=850,900
bg=Image.new('RGBA',(W,H)); tile=im('environment/ground')
for y in range(0,H,512):
    for x in range(0,W,512):bg.alpha_composite(tile,(x,y))
def paste(c,key,x,y,w,h,anchor=.92):
    z=im(key).resize((int(w),int(h)),Image.Resampling.LANCZOS);c.alpha_composite(z,(round(x-w/2),round(y-h*anchor)))
# Demonstration positioning, not a capture from Android.
d=ImageDraw.Draw(bg);d.ellipse((285,400,565,575),fill='#656c42');d.ellipse((294,410,556,566),fill='#1b5c58',outline='#7d9470',width=4)
for k in [35,60,90]:d.ellipse((425-k,488-k*.5,425+k,488+k*.5),outline='#719d89',width=2)
entries=[('pine',5,250,280),('oak',5,500,270),('maple',5,670,460),('cherry',5,175,515),('willow',5,325,730),('oak',2,620,730)]
for s,stage,x,y in entries:paste(bg,'environment/shadow',x,y+19,200,72,.5)
props=['fern','rock_cluster','flower_bush','daisies','fallen_log','mushrooms','grass','lantern']
rr=random.Random(13)
items=[(y,s,stage,x) for s,stage,x,y in entries]+[(rr.randint(160,820),key,-1,rr.randint(55,795)) for key in props*4]
for y,key,stage,x in sorted(items):
    if stage>=0:paste(bg,f'trees/{key}/{stage}',x,y,280,280)
    else:paste(bg,'environment/'+key,x,y,95,95)
paste(bg,'environment/deer',530,615,98,98);paste(bg,'environment/squirrel',110,688,72,72);paste(bg,'environment/butterfly',360,370,54,54,.5)
bg.alpha_composite(im('environment/sunlight').resize((W,H)));bg.alpha_composite(im('environment/vignette').resize((W,H)))
d=ImageDraw.Draw(bg)
for _ in range(24): x,y=rr.randrange(W),rr.randrange(H); d.ellipse((x-2,y-2,x+2,y+2),fill='#ffe7a4')
font='/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf';bold='/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
canvas=Image.new('RGB',(W,1080),'#071d15');canvas.paste(bg.convert('RGB'),(0,115));d=ImageDraw.Draw(canvas);d.text((28,20),'My Forest',font=ImageFont.truetype(bold,46),fill='#f4fff0');d.text((30,78),'5 completed trees · 1 growing',font=ImageFont.truetype(font,26),fill='#b0d7b7');d.text((30,1030),'Asset-composed renderer preview · not an Android screenshot',font=ImageFont.truetype(font,20),fill='#aac3ae');canvas.save(p/'forest_scene.jpg',quality=94)
# A small GIF sample to communicate the independent wind/particle motion using real art.
frames=[];base=im('trees/oak/5');base=base.resize((340,340));
for j in range(32):
    c=Image.new('RGBA',(400,400),'#102b20');t=2*math.pi*j/32
    # horizontal row translation approximates anchored mesh wind. This is a preview, not the Android mesh.
    warp=Image.new('RGBA',base.size)
    for y in range(base.height):
        dx=round(5*math.sin(t)*(max(0,1-y/(base.height*.92)))**2);warp.paste(base.crop((0,y,base.width,y+1)),(dx,y))
    c.alpha_composite(warp,(30,15));d=ImageDraw.Draw(c)
    for i in range(14):
        x=200+math.sin(t+i*2.3)*145;y=205+math.cos(t+i*1.37)*130;d.ellipse((x-1,y-1,x+2,y+2),fill='#ffe2a1')
    frames.append(c.convert('RGB'))
frames[0].save(p/'oak_wind_preview.gif',save_all=True,append_images=frames[1:],duration=90,loop=0,optimize=True)
print('Preview scene and wind GIF ready')
