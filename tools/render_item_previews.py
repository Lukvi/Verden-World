#!/usr/bin/env python3
"""Render post-processResources Minecraft item models into an inspection gallery.
Approximation only: this is not Minecraft's OpenGL/item renderer.
"""
from __future__ import annotations
import json, math, sys, html
from pathlib import Path
from PIL import Image, ImageDraw

ROOT=Path(__file__).resolve().parents[1]
MODELS=Path(sys.argv[1]) if len(sys.argv)>1 else ROOT/"build/resources/main/assets/verden_world/models/item"
ASSETS=MODELS.parents[2]
OUT=Path(sys.argv[2]) if len(sys.argv)>2 else ROOT/"build/item-model-previews"
SIZE=176
BG=(28,30,36,255)

def rotate(v,a):
    x,y,z=v; ax,ay,az=[math.radians(t) for t in a]
    y,z=y*math.cos(ax)-z*math.sin(ax),y*math.sin(ax)+z*math.cos(ax)
    x,z=x*math.cos(ay)+z*math.sin(ay),-x*math.sin(ay)+z*math.cos(ay)
    x,y=x*math.cos(az)-y*math.sin(az),x*math.sin(az)+y*math.cos(az)
    return x,y,z

def texture_path(ref):
    if not ref:return None
    ns,rel=(ref.split(":",1) if ":" in ref else ("verden_world",ref))
    return ASSETS/ns/"textures"/(rel+".png")

def avg_texture(face,textures):
    ref=face.get("texture","")
    if ref.startswith("#"):ref=textures.get(ref[1:],"")
    p=texture_path(ref)
    if p and p.exists():
        try:
            im=Image.open(p).convert("RGBA"); uv=face.get("uv",[0,0,16,16])
            # Minecraft UVs use logical 0..16 units, independent of PNG resolution.
            sx,sy=im.width/16.0,im.height/16.0
            x0,y0,x1,y1=[uv[0]*sx,uv[1]*sy,uv[2]*sx,uv[3]*sy]
            crop=im.crop((max(0,int(min(x0,x1))),max(0,int(min(y0,y1))),min(im.width,max(1,int(max(x0,x1)))),min(im.height,max(1,int(max(y0,y1))))))
            px=[v for v in crop.getdata() if v[3]>12]
            if px:return tuple(sum(v[i] for v in px)//len(px) for i in range(3))
        except Exception:pass
    return (130,112,91)

FACES={
"north":[(0,0,0),(1,0,0),(1,1,0),(0,1,0)],
"south":[(1,0,1),(0,0,1),(0,1,1),(1,1,1)],
"west":[(0,0,1),(0,0,0),(0,1,0),(0,1,1)],
"east":[(1,0,0),(1,0,1),(1,1,1),(1,1,0)],
"down":[(0,0,1),(1,0,1),(1,0,0),(0,0,0)],
"up":[(0,1,0),(1,1,0),(1,1,1),(0,1,1)]}
LIGHT={"north":.78,"south":.72,"west":.68,"east":.86,"down":.55,"up":1.0}

def egg_faces():
    # Preview fallback for vanilla template_spawn_egg parent (not the actual vanilla renderer).
    out=[]; rings=10; sides=16
    for j in range(rings):
        y0=-8+16*j/rings; y1=-8+16*(j+1)/rings
        for i in range(sides):
            a0=2*math.pi*i/sides; a1=2*math.pi*(i+1)/sides
            def point(a,y):
                t=(y+8)/16
                radius=4.8*(.55+.45*math.sin(math.pi*t))*(1-.18*t)
                return (8+radius*math.cos(a),y+8,8+radius*math.sin(a))
            pts=[point(a0,y0),point(a1,y0),point(a1,y1),point(a0,y1)]
            out.append((sum(p[1]+p[2] for p in pts)/4,"egg",pts,(188,174,145)))
    return out

def render(path):
    model=json.loads(path.read_text(encoding="utf-8"))
    elements=model.get("elements",[])
    gui=model.get("display",{}).get("gui",{})
    angles=gui.get("rotation",[30,225,0]); scale=gui.get("scale",[1,1,1])
    faces=[]
    for el in elements:
        lo,hi=el.get("from",[0,0,0]),el.get("to",[16,16,16])
        origin=el.get("rotation",{}).get("origin",[8,8,8]); er=el.get("rotation",{})
        for name,coords in FACES.items():
            face=el.get("faces",{}).get(name)
            if face is None:continue
            pts=[]
            for a,b,c in coords:
                p=[lo[0] if a==0 else hi[0],lo[1] if b==0 else hi[1],lo[2] if c==0 else hi[2]]
                if er:
                    q=[p[i]-origin[i] for i in range(3)]
                    q=rotate(q,[er.get("angle",0) if er.get("axis")=="x" else 0,er.get("angle",0) if er.get("axis")=="y" else 0,er.get("angle",0) if er.get("axis")=="z" else 0])
                    p=[q[i]+origin[i] for i in range(3)]
                p=[p[i]*scale[i] for i in range(3)]
                pts.append(rotate(p,angles))
            faces.append((sum(p[1]+p[2] for p in pts)/4,name,pts,avg_texture(face,model.get("textures",{}))))
    if not faces and model.get("parent","").endswith("template_spawn_egg"):
        faces=egg_faces()
    if not faces:return None
    # Store projected points per face. Previously bounds were calculated in isometric
    # space but drawing mistakenly used unprojected 3D coordinates, clipping most items.
    projected=[]
    for depth,name,pts,color in faces:
        pp=[((p[0]-p[2])*.866,(p[0]+p[2])*.5-p[1]) for p in pts]
        projected.append((depth,name,pp,color))
    allpts=[p for _,_,poly,_ in projected for p in poly]
    minx=min(p[0] for p in allpts); maxx=max(p[0] for p in allpts)
    miny=min(p[1] for p in allpts); maxy=max(p[1] for p in allpts)
    span=max(maxx-minx,maxy-miny,1); factor=112/span
    im=Image.new("RGBA",(SIZE,SIZE),BG); d=ImageDraw.Draw(im)
    for depth,name,poly,color in sorted(projected,key=lambda f:f[0]):
        xy=[((p[0]-(minx+maxx)/2)*factor+SIZE/2,(p[1]-(miny+maxy)/2)*factor+SIZE/2-2) for p in poly]
        k=LIGHT.get(name,.82)
        shaded=tuple(max(0,min(255,int(c*k))) for c in color)+(255,)
        d.polygon(xy,fill=shaded,outline=(20,20,24,255))
    return im

def main():
    OUT.mkdir(parents=True,exist_ok=True); thumbs=OUT/"items"; thumbs.mkdir(exist_ok=True)
    entries=[]; errors=[]
    for f in sorted(MODELS.glob("*.json")):
        try:
            im=render(f)
            if im is None:errors.append(f.stem+": sem faces renderizáveis");continue
            im.save(thumbs/(f.stem+".png"))
            entries.append((f.stem,f.stem+".png",len(json.loads(f.read_text()).get("elements",[]))))
        except Exception as e:errors.append(f.stem+": "+str(e))
    cols=6; cw=190; ch=218
    for page in range((len(entries)+47)//48):
        batch=entries[page*48:(page+1)*48]
        sheet=Image.new("RGB",(cols*cw,8*ch),(22,24,29));d=ImageDraw.Draw(sheet)
        for i,(name,img,count) in enumerate(batch):
            x=(i%cols)*cw;y=(i//cols)*ch
            thumb=Image.open(thumbs/img).convert("RGBA");sheet.paste(thumb,(x+7,y+4),thumb)
            d.text((x+8,y+184),name[:25],fill=(240,240,240));d.text((x+8,y+202),f"{count} cuboides",fill=(155,165,180))
        sheet.save(OUT/f"contato-{page+1:02}.jpg",quality=92)
    cards=[f'<article data-name="{html.escape(n.lower())}"><img src="items/{html.escape(img)}"><b>{html.escape(n)}</b><small>{count} cuboides</small></article>' for n,img,count in entries]
    page='''<!doctype html><html lang="pt-br"><meta charset="utf-8"><meta name="viewport" content="width=device-width"><title>Verden-World · Galeria de modelos</title>
<style>body{margin:0;background:#17191f;color:#eee;font:15px system-ui}header{position:sticky;top:0;background:#20232b;padding:18px;z-index:2}h1{margin:0 0 8px;font-size:22px}input{padding:10px;width:min(420px,90%);background:#111;color:white;border:1px solid #555;border-radius:7px}main{padding:18px;display:grid;grid-template-columns:repeat(auto-fill,minmax(160px,1fr));gap:12px}article{background:#252933;border:1px solid #363c49;border-radius:9px;padding:8px;display:flex;flex-direction:column;align-items:center;gap:4px}img{width:100%;image-rendering:pixelated;border-radius:5px}small{color:#aab2c1}</style>
<header><h1>Verden-World — modelos 3D</h1><p>Prévia geométrica dos modelos e texturas processados. Não substitui o rasterizador OpenGL do Minecraft.</p><input id="q" placeholder="Filtrar itens pelo nome…"></header><main>'''+''.join(cards)+'''</main><script>document.getElementById('q').addEventListener('input',e=>{let q=e.target.value.toLowerCase();document.querySelectorAll('article').forEach(a=>a.hidden=!a.dataset.name.includes(q))})</script></html>'''
    (OUT/"index.html").write_text(page,encoding="utf-8")
    (OUT/"diagnostico.txt").write_text("Modelos: "+str(len(entries))+"\nFalhas:\n"+"\n".join(errors)+"\n",encoding="utf-8")
    print(f"Galeria gerada: {len(entries)} modelos; {len(errors)} falhas; {OUT}")
    if errors:print("\n".join(errors[:30]))
if __name__=="__main__":main()
