from pathlib import Path
import math, sys
import numpy as np
import skia
from PIL import Image, ImageDraw, ImageFont
ROOT=Path(__file__).resolve().parent
SHADER=Path(sys.argv[1])
OUT=Path(sys.argv[2])
OUT.mkdir(parents=True,exist_ok=True)
W,H=432,288
# Original procedural backdrop. No screenshot or third-party artwork.
y,x=np.mgrid[0:H,0:W]; t=x/W; s=y/H
base=np.stack([17+30*t+13*s, 29+35*t+20*s, 68+50*t+25*s],-1).astype('uint8')
bg=Image.fromarray(base,'RGB'); d=ImageDraw.Draw(bg)
for i in range(-240, W+240, 58):
 d.line((i,H,i+150,0),fill=(43,80,128),width=2)
for i in range(8, W, 40):
 d.line((i,0,i,H),fill=(31,53,92),width=1)
d.polygon([(0,171),(0,216),(W,40),(W,0)],fill=(25,166,183))
d.polygon([(0,225),(0,248),(W,73),(W,50)],fill=(243,113,88))
d.polygon([(0,260),(0,271),(W,96),(W,85)],fill=(246,206,133))
d.line((0,159,W,0),fill=(233,247,255),width=2)
for i in range(4):
 cx=68+i*95; cy=74+(i%2)*133
 d.ellipse((cx-22,cy-22,cx+22,cy+22),outline=(226,235,247),width=3)
 d.line((cx-29,cy,cx+29,cy),fill=(226,235,247),width=1)
 d.line((cx,cy-29,cx,cy+29),fill=(226,235,247),width=1)
bg_rgba=np.array(bg.convert('RGBA'))
img=skia.Image.fromarray(bg_rgba,colorType=skia.ColorType.kRGBA_8888_ColorType)
backdrop=img.makeShader(skia.TileMode.kClamp,skia.TileMode.kClamp,skia.SamplingOptions(skia.FilterMode.kLinear))
effect=skia.RuntimeEffect.MakeForShader(SHADER.read_text())
b=skia.RuntimeEffectBuilder(effect);b.setChild('backdrop',backdrop)
# High-refraction preset, density 1.6; same uniforms and numeric mappings as GlassRenderer.kt.
dp=1.6
uniforms={'shape':[24*dp,.3,0.,0.], 'bevel':[17*dp,33*dp,1.05,.75*dp], 'optics':[1.4,54*dp,1.48,.55], 'lighting':[.55,.78,.4,.26], 'reflection':[.35,.34,12*dp,.34], 'tone':[1.12,.025,1.04,3*dp], 'tint':[191/255,223/255,254/255,.105], 'ambientLight':[math.cos(math.radians(-112)), math.sin(math.radians(-112))], 'sceneSize':[float(W),float(H)], 'merge':26*dp, 'comparison':5,'diagnostic':0,'taps':5,'touch':[0.,0.,0.]}
for k,v in uniforms.items():b.setUniform(k,v)
fontdir='/usr/share/fonts/truetype/dejavu/'
font=lambda n,bold=False:ImageFont.truetype(fontdir+('DejaVuSans-Bold.ttf' if bold else 'DejaVuSans.ttf'),n)
frames=[]
for k in range(48):
 a=2*math.pi*k/48; cx=216+102*math.sin(a);cy=144+42*math.sin(2*a); nx=216-65*math.sin(a); ny=144-35*math.sin(2*a)
 b.setUniform('body',[cx,cy,91.,49.]); b.setUniform('neighbor',[nx,ny,34.,34.]); b.setUniform('touch',[cx+40,cy-27,.45]); b.setUniform('shape',[24*dp,.3,.08*math.sin(a),0.]);
 surf=skia.Surface(W,H); c=surf.getCanvas();c.drawImage(img,0,0); c.drawRect(skia.Rect.MakeWH(W,H),skia.Paint(Shader=b.makeShader()));
 # PNG via Skia conversion avoids channel order ambiguity.
 import io
 optical=Image.open(io.BytesIO(bytes(surf.makeImageSnapshot().encodeToData()))).convert('RGB')
 frame=Image.new('RGB',(912,378),(15,20,34)); draw=ImageDraw.Draw(frame)
 draw.text((16,10),'ApertureGlass',font=font(21,True),fill=(237,245,255));draw.text((230,16),'REFRACTION / MERGING / EDGE LIGHT',font=font(11),fill=(137,175,218))
 draw.text((16,41),'ORIGINAL BITMAP',font=font(11,True),fill=(168,187,215));draw.text((464,41),'SAME BITMAP + PROJECT SHADER',font=font(11,True),fill=(168,187,215));
 frame.paste(bg,(16,59));frame.paste(optical,(464,59));draw.text((16,356),'Desktop Skia preview of the actual AGSL source  ·  Not an Android device capture',font=font(11),fill=(168,187,215));
 frames.append(frame)
frames[8].save(OUT/'shader-preview.png');frames[0].save(OUT/'shader-merge.png')
frames[0].save(OUT/'shader-preview.gif',save_all=True,append_images=frames[1:],duration=83,loop=0,optimize=True)
print('Rendered',len(frames),'frames from unmodified shader')
