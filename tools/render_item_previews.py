#!/usr/bin/env python3
"""Render Minecraft item-model JSON files into a browsable 3D preview gallery.

This is a geometry/texture inspection renderer, not Minecraft's OpenGL renderer.
It reads the post-processResources models so the preview matches the assets shipped in the JAR.
"""
from __future__ import annotations
import json, math, os, sys, html
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1]
MODELS = Path(sys.argv[1]) if len(sys.argv) > 1 else ROOT / "build/resources/main/assets/verden_world/models/item"
ASSETS = MODELS.parents[2]
OUT = Path(sys.argv[2]) if len(sys.argv) > 2 else ROOT / "build/item-model-previews"
SIZE = 176
BG = (28, 30, 36, 255)

def rot(v, angles):
    x,y,z=v
    ax,ay,az=[math.radians(a) for a in angles]
    y,z=y*math.cos(ax)-z*math.sin(ax), y*math.sin(ax)+z*math.cos(ax)
    x,z=x*math.cos(ay)+z*math.sin(ay), -x*math.sin(ay)+z*math.cos(ay)
    x,y=x*math.cos(az)-y*math.sin(az), x*math.sin(az)+y*math.cos(az)
    return (x,y,z)

def tex_path(ref):
    ref=ref.lstrip("#")
    if ":" in ref:
        ns,rel=ref.split(":",1)
    else: ns,rel="verden_world",ref
    p=ASSETS.parent / ns / "textures" / (rel+".png")
    if p.exists(): return p
    p=ASSETS / "textures" / (rel+".png")
    return p

def texture_color(model, face, textures):
    ref=face.get("texture","")
    if ref.startswith("#"): ref=textures.get(ref[1:], "")
    path=tex_path(ref) if ref else None
    if path and path.exists():
        try:
            im=Image.open(path).convert("RGBA")
            uv=face.get("uv",[0,0,16,16])
            x0,y0,x1,y1=uv
            box=(max(0,int(min(x0,x1))),max(0,int(min(y0,y1))),
                 min(im.width,max(1,int(max(x0,x1)))),min(im.height,max(1,int(max(y0,y1)))))
            if box[2]>box[0] and box[3]>box[1]:
                crop=im.crop(box)
                px=[p for p in crop.getdata() if p[3]>12]
                if px:
                    c=tuple(sum(p[i] for p in px)//len(px) for i in range(3))
                    return c
        except Exception: pass
    return (130,112,91)

FACES = {
 "north":(0,[(0,0,0),(1,0,0),(1,1,0),(0,1,0)]),
 "south":(1,[(1,0,1),(0,0,1),(0,1,1),(1,1,1)]),
 "west":(2,[(0,0,1),(0,0,0),(0,1,0),(0,1,1)]),
 "east":(3,[(1,0,0),(1,0,1),(1,1,1),(1,1,0)]),
 "down":(4,[(0,0,1),(1,0,1),(1,0,0),(0,0,0)]),
 "up":(5,[(0,1,0),(1,1,0),(1,1,1),(0,1,1)])
}
LIGHT={"north":0.78,"south":0.72,"west":0.68,"east":0.86,"down":0.55,"up":1.0}

def render(path):
    model=json.loads(path.read_text(encoding="utf-8"))
    elements=model.get("elements",[])
    display=model.get("display",{}).get("gui",{})
    angles=display.get("rotation",[30,225,0])
    scale=display.get("scale",[1,1,1])
    verts=[]; faces=[]
    for el in elements:
        lo,hi=el.get("from",[0,0,0]),el.get("to",[16,16,16])
        if any(not math.isfinite(float(n)) for n in lo+hi): continue
        origin=el.get("rotation",{}).get("origin",[8,8,8])
        er=el.get("rotation",{})
        corners={}
        for name,(idx,coords) in FACES.items():
            pts=[]
            for a,b,c in coords:
                p=[lo[0] if a==0 else hi[0],lo[1] if b==0 else hi[1],lo[2] if c==0 else hi[2]]
                if er:
                    q=[p[i]-origin[i] for i in range(3)]
                    q=rot(q,[er.get("angle",0) if er.get("axis")=="x" else 0,
                             er.get("angle",0) if er.get("axis")=="y" else 0,
                             er.get("angle",0) if er.get("axis")=="z" else 0])
                    p=[q[i]+origin[i] for i in range(3)]
                p=[p[i]*scale[i] for i in range(3)]
                pts.append(rot(p,angles))
            face=el.get("faces",{}).get(name)
            if face is None: continue
            # Backface culling in the isometric camera.
            a,b,c=pts[:3]
            u=[b[i]-a[i] for i in range(3)]; v=[c[i]-a[i] for i in range(3)]
            normal=(u[1]*v[2]-u[2]*v[1],u[2]*v[0]-u[0]*v[2],u[0]*v[1]-u[1]*v[0])
            if normal[2] < -0.001: continue
            faces.append((sum(p[1]+p[2] for p in pts)/4,name,pts,texture_color(model,face,model.get("textures",{}))))
    if not faces: return None
    projected=[]
    for _,name,pts,color in faces:
        pp=[((p[0]-p[2])*0.866,(p[0]+p[2])*0.5-p[1]) for p in pts]
        projected.extend(pp)
    minx=min(p[0] for p in projected); maxx=max(p[0] for p in projected)
    miny=min(p[1] for p in projected); maxy=max(p[1] for p in projected)
    span=max(maxx-minx,maxy-miny,1)
    factor=112/span
    im=Image.new("RGBA",(SIZE,SIZE),BG); d=ImageDraw.Draw(im)
    # Sort far-to-near to get stable cuboid occlusion.
    for depth,name,pts,color in sorted(faces,key=lambda f:f[0]):
        poly=[]
        for p in pts:
            x=(p[0]-(minx+maxx)/2)*factor+SIZE/2
            y=(p[1]-(miny+maxy)/2)*factor+SIZE/2-2
            poly.append((x,y))
        k=LIGHT[name]
        shaded=tuple(max(0,min(255,int(c*k))) for c in color)+(255,)
        d.polygon(poly,fill=shaded,outline=(20,20,24,255))
    return im

def main():
    OUT.mkdir(parents=True,exist_ok=True); thumbs=OUT/"items"; thumbs.mkdir(exist_ok=True)
    files=sorted(MODELS.glob("*.json"))
    entries=[]; errors=[]
    for f in files:
        try:
            im=render(f)
            if im is None: errors.append(f.stem+": sem faces renderizáveis"); continue
            dest=thumbs/(f.stem+".png"); im.save(dest)
            entries.append((f.stem,dest.name,len(json.loads(f.read_text()).get("elements",[]))))
        except Exception as e: errors.append(f.stem+": "+str(e))
    # Contact sheets for quick visual scanning.
    cols=6; cellw=190; cellh=218
    for page in range((len(entries)+47)//48):
        batch=entries[page*48:(page+1)*48]
        sheet=Image.new("RGB",(cols*cellw,8*cellh),(22,24,29)); d=ImageDraw.Draw(sheet)
        for i,(name,img,count) in enumerate(batch):
            x=(i%cols)*cellw; y=(i//cols)*cellh
            thumb=Image.open(thumbs/img).convert("RGBA")
            sheet.paste(thumb,(x+7,y+4),thumb)
            d.text((x+8,y+184),name[:25],fill=(240,240,240))
            d.text((x+8,y+202),f"{count} cuboides",fill=(155,165,180))
        sheet.save(OUT/f"contato-{page+1:02}.jpg",quality=92)
    cards=[]
    for name,img,count in entries:
        cards.append(f'<article data-name="{html.escape(name.lower())}"><img src="items/{html.escape(img)}"><b>{html.escape(name)}</b><small>{count} cuboides</small></article>')
    page='''<!doctype html><html lang="pt-br"><meta charset="utf-8"><meta name="viewport" content="width=device-width"><title>Verden-World · Galeria de modelos</title>
<style>body{margin:0;background:#17191f;color:#eee;font:15px system-ui}header{position:sticky;top:0;background:#20232b;padding:18px;z-index:2}h1{margin:0 0 8px;font-size:22px}input{padding:10px;width:min(420px,90%);background:#111;color:white;border:1px solid #555;border-radius:7px}main{padding:18px;display:grid;grid-template-columns:repeat(auto-fill,minmax(160px,1fr));gap:12px}article{background:#252933;border:1px solid #363c49;border-radius:9px;padding:8px;display:flex;flex-direction:column;align-items:center;gap:4px}img{width:100%;image-rendering:pixelated;border-radius:5px}small{color:#aab2c1}footer{padding:18px;color:#aab2c1}</style>
<header><h1>Verden-World — modelos 3D</h1><p>Prévia geométrica dos modelos e texturas processados que serão empacotados no JAR. Não substitui o rasterizador OpenGL do Minecraft.</p><input id="q" placeholder="Filtrar itens pelo nome…"></header><main id="gallery">'''+''.join(cards)+'''</main><footer>Modelos renderizados: '''+str(len(entries))+''' · Falhas: '''+str(len(errors))+'''</footer><script>document.getElementById('q').addEventListener('input',e=>{let q=e.target.value.toLowerCase();document.querySelectorAll('article').forEach(a=>a.hidden=!a.dataset.name.includes(q))})</script></html>'''
    (OUT/"index.html").write_text(page,encoding="utf-8")
    (OUT/"diagnostico.txt").write_text("Modelos: "+str(len(entries))+"\nFalhas:\n"+"\n".join(errors)+"\n",encoding="utf-8")
    print(f"Galeria gerada: {len(entries)} modelos; {len(errors)} falhas; {OUT}")
    if errors: print("\n".join(errors[:30]))

if __name__=="__main__": main()
