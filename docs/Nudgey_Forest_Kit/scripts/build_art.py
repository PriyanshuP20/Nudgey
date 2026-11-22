"""Rebuild transparent sprites/texture assets from original generated atlas. Pillow + numpy."""
from pathlib import Path
from PIL import Image, ImageDraw, ImageFilter, ImageFont
import numpy as np, json, random, math, shutil
from scipy import ndimage
ROOT=Path(__file__).resolve().parents[1]; ART=ROOT/'art'; RUNTIME=ROOT/'androidApp/src/main/assets/forest'; PRE=ROOT/'previews'
for p in (RUNTIME,ART/'png',PRE):p.mkdir(parents=True,exist_ok=True)
SPECIES=['oak','pine','maple','cherry','willow']; STAGES=['seed','sprout','sapling','young','mature','complete']; heights=[66,122,183,239,293,332]
source=Image.open(ART/'source/tree_growth_atlas.png').convert('RGBA'); manifest=[]
# Boundaries manually aligned to the art, not equal-width crops.
xs=[0,220,415,595,800,1075,1374]; ys=[0,218,445,666,880,1145]
def clean(im):
    a=np.array(im); al=a[:,:,3].astype(float)
    # The generated atlas contains faint ghost pixels and a few adjacent-cell fragments.
    mask=al>85; labels,n=ndimage.label(mask); sizes=np.bincount(labels.ravel()); sizes[0]=0
    if n:
        core=labels==sizes.argmax(); near=ndimage.distance_transform_edt(~core)<=7
        # Keep detail close to the main silhouette, not adjacent-stage fragments.
        al=np.where(near,al,0)
    a[:,:,3]=np.clip((al-24)*255/(255-24),0,255).astype('uint8'); im=Image.fromarray(a,'RGBA'); return im.crop(im.getbbox())
def save(im,key,anchor=(.5,.92),source_size=None,origin='procedural'):
    p=RUNTIME/(key+'.webp'); p.parent.mkdir(parents=True,exist_ok=True); im.save(p,lossless=True,method=4)
    p2=ART/'png'/(key+'.png');p2.parent.mkdir(parents=True,exist_ok=True);im.save(p2)
    manifest.append(dict(id=key,path=key+'.webp',size=list(im.size),anchor=list(anchor),original_crop_size=source_size,origin=origin))
for r,sp in enumerate(SPECIES):
    for c,stage in enumerate(STAGES):
        crop=clean(source.crop((xs[c],ys[r],xs[c+1],ys[r+1])))
        if not crop.getbbox(): raise RuntimeError((sp,stage))
        h=heights[c]; w=round(crop.width*h/crop.height)
        if w>366: h=round(h*366/w);w=366
        out=Image.new('RGBA',(384,384));out.alpha_composite(crop.resize((w,h),Image.Resampling.LANCZOS),((384-w)//2,353-h)); save(out,f'trees/{sp}/{c}',source_size=list(crop.size),origin='generated atlas crop, resampled')
        if c==5:
            lod=out.resize((192,192),Image.Resampling.LANCZOS);save(lod,f'trees/{sp}/lod',origin='downsampled from mature stage')
# Terrain: seamless tileable textured micro-grass with deterministic noise and broad tonal variation.
rng=np.random.default_rng(771); n=512; xx,yy=np.meshgrid(np.arange(n)/n,np.arange(n)/n); z=np.zeros((n,n))
for k,amp in [(1,11),(2,9),(4,6),(8,4),(16,2.5),(32,1.6)]:
    for _ in range(4):
        ax,ay=rng.integers(0,k+1,2);z+=amp/2*np.sin(2*np.pi*(ax*xx+ay*yy)+rng.uniform(0,6.28))
z+=rng.normal(0,3,(n,n)); terrain=np.zeros((n,n,4),dtype=np.uint8)
for i,(base,mul) in enumerate([(36,.64),(67,1),(37,.55)]): terrain[:,:,i]=np.clip(base+z*mul,0,255)
terrain[:,:,3]=255; tile=Image.fromarray(terrain);d=ImageDraw.Draw(tile); rr=random.Random(72)
for _ in range(4300):
    x,y=rr.randrange(n),rr.randrange(n); cc=rr.choice([(43,76,34,255),(64,88,41,255),(31,57,32,255),(84,96,45,255)]); d.line((x,y,x+rr.randint(-2,2),y-rr.randint(1,4)),fill=cc,width=1)
save(tile,'environment/ground',(.0,.0))
# An elliptical soft alpha shadow only. No baked shadow in tree sprites.
W=192;X,Y=np.meshgrid(np.arange(W),np.arange(96));alpha=(np.exp(-((X-96)/57)**2-((Y-48)/19)**2)*125).astype('uint8'); ar=np.zeros((96,W,4),np.uint8);ar[:,:,:3]=(5,14,8);ar[:,:,3]=alpha;save(Image.fromarray(ar),'environment/shadow',(.5,.5))
# Ground mound and shaded rocks, from generated art board where practical. The board crops are intentionally small.
board=Image.open(ART/'source/alternate_concept.png').convert('RGBA')
# Source board 1536x1024; these rectangles exclude most card borders and text.
props={'rock_cluster':(1000,415,1053,475),'flower_bush':(1457,415,1517,474),'fallen_log':(1381,415,1442,474),'butterfly':(945,551,1012,594),'bird':(1254,551,1307,594),'deer':(1320,551,1373,594),'squirrel':(1387,551,1447,594),'lantern':(1322,415,1370,474)}
def board_cut(rect):
    im=board.crop(rect);a=np.array(im);rgb=a[:,:,:3].astype(float); # remove dark green panel backdrop, retain light/detail
    brightness=rgb.max(axis=2);sat=rgb.max(axis=2)-rgb.min(axis=2)
    # preserve brighter foreground, saturate alpha above ~75; avoid fake sharp background edges
    a[:,:,3]=(np.clip((brightness-45)/55,0,1)*255).astype('uint8');a[:2,:,3]=0;a[-2:,:,3]=0;a[:,:2,3]=0;a[:,-2:,3]=0
    out=Image.fromarray(a);return out.crop(out.getbbox())
for key,rect in props.items():
    im=board_cut(rect); w,h=im.size; size=192;sc=min(170/w,164/h);out=Image.new('RGBA',(size,size));p=im.resize((round(w*sc),round(h*sc)),Image.Resampling.LANCZOS);out.alpha_composite(p,((size-p.width)//2,177-p.height));save(out,'environment/'+key,source_size=[w,h],origin='generated concept-board crop; low-resolution prototype prop')
# Procedural fern, mushrooms, grass and fallen leaves. Supersampling provides clean edges.
def prop(key,draw):
    im=Image.new('RGBA',(384,384));draw(ImageDraw.Draw(im));save(im.resize((192,192),Image.Resampling.LANCZOS),'environment/'+key)
def fern(d):
    r=random.Random(33)
    for j in range(9):
        angle=-math.pi/2+(j-4)*.25;length=r.randint(100,170);base=(192,350)
        end=(base[0]+math.cos(angle)*length,base[1]+math.sin(angle)*length);d.line([base,end],fill=(107,138,48,255),width=5)
        for i in range(1,10):
            t=i/10;x=base[0]+(end[0]-base[0])*t;y=base[1]+(end[1]-base[1])*t;s=(1-t)*35
            for side in (-1,1):
                a=angle+side*.95;dx=math.cos(a)*s;dy=math.sin(a)*s;d.polygon([(x,y),(x+dx*.55-4,y+dy*.5),(x+dx,y+dy),(x+dx*.5+4,y+dy*.55)],fill=(56+int(t*43),116+int(t*45),43,255))
def mushroom(d):
    for x,y,s in [(125,347,1),(214,350,.73),(267,350,.55)]:
        w=int(15*s);h=int(64*s);d.rounded_rectangle((x-w,y-h,x+w,y),radius=w,fill='#ddc49b');d.ellipse((x-int(48*s),y-h-int(30*s),x+int(48*s),y-h+int(15*s)),fill='#a6412c',outline='#ed8450',width=3);d.ellipse((x-int(40*s),y-h+int(4*s),x+int(40*s),y-h+int(15*s)),fill='#d9b58a')
        for q in [-.6,0,.6]:
            qx=x+q*40*s;d.ellipse((qx-4,y-h-12*s,qx+4,y-h-4*s),fill='#fff1cf')
def grass(d):
    r=random.Random(4)
    for _ in range(40):
        x=r.randint(130,258);h=r.randint(25,95);end=x+r.randint(-65,65);d.polygon([(x-3,350),(end,350-h),(x+5,350)],fill=r.choice(['#748b35','#427d37','#a2b65d','#315c31']))
def leaf(d):
    d.ellipse((80,165,304,250),fill='#a5b84b');d.polygon([(85,207),(305,207),(334,182)],fill='#819d38');d.line((81,207,312,207),fill='#e3e6a1',width=3)
prop('fern',fern);prop('mushrooms',mushroom);prop('grass',grass);prop('leaf',leaf)
def daisies(d):
    r=random.Random(11)
    for i in range(9):
        x=r.randint(90,294);y=r.randint(215,305);d.line((192,350,x,y),fill='#638c3a',width=4)
        for j in range(6):
            a=j*math.pi/3;px=x+math.cos(a)*11;py=y+math.sin(a)*11;d.ellipse((px-8,py-8,px+8,py+8),fill='#fff5d3')
        d.ellipse((x-5,y-5,x+5,y+5),fill='#e1b849')
prop('daisies',daisies)
# Soft lighting overlays: atmospheric vignette and golden rays, transparent.
W=H=512;X,Y=np.meshgrid(np.arange(W)/W,np.arange(H)/H);a=np.zeros((H,W,4),np.uint8);a[:,:,:3]=(255,226,145);val=np.zeros((H,W))
for k in [-.43,-.16,.10,.32]:
    val+=np.exp(-((X-(.77+k*Y))/(.026+.09*Y))**2)*np.exp(-Y*3.2)*.25
aval=np.clip(val*110,0,75);a[:,:,3]=aval.astype('uint8');save(Image.fromarray(a),'environment/sunlight',(0,0))
a=np.zeros((H,W,4),np.uint8);a[:,:,:3]=(5,19,11);a[:,:,3]=np.clip(((X-.5)**2+(Y-.5)**2-.14)*220,0,110).astype('uint8');save(Image.fromarray(a),'environment/vignette',(0,0))
(RUNTIME/'manifest.json').write_text(json.dumps(manifest,indent=2));
# Preview tree catalog (actual runtime sprites, not illustrative mocks).
font=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',17);bold=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',29)
canvas=Image.new('RGB',(1510,1220),'#09251b');d=ImageDraw.Draw(canvas);d.text((30,20),'NUDGEY  /  Forest growth asset library',font=bold,fill='#ecffe5');d.text((30,59),'All 30 runtime sprites • five species • six aligned growth stages',font=font,fill='#b0c6b0')
for c,s in enumerate(STAGES):d.text((175+c*220,103),s.upper(),font=font,fill='#a7e465')
for r,sp in enumerate(SPECIES):
    d.text((24,245+r*207),sp.title(),font=font,fill='#d2e9cb')
    for c in range(6):
        im=Image.open(RUNTIME/f'trees/{sp}/{c}.webp').resize((194,194));x=150+c*220;y=126+r*207;d.rounded_rectangle((x,y,x+206,y+199),radius=11,fill='#14372a',outline='#28503b');canvas.paste(im,(x+6,y),im)
canvas.save(PRE/'tree_catalog.jpg',quality=94)
print(f'Wrote {len(manifest)} runtime images')
