package io.github.lukvi.verdenworld.world;
import io.github.lukvi.verdenworld.core.*;
/** Capital do Norte: muralhas claras, ruas largas, edifícios altos, colunas, fontes e Partenon. Planta de gameplay provisória baseada nos livros. */
public final class VerooghStructures {
 private VerooghStructures(){}
 private static final int RX=365,RZ=320;
 public static void render(VerdenTerrain t,int ax,int az,int bx,int bz,Trees.Sink o){
  Location l=t.byId.get("veroogh");if(l==null||bx<l.x-RX||ax>l.x+RX||bz<l.z-RZ||az>l.z+RZ)return;int x=l.x,z=l.z;
  walls(t,x,z,ax,az,bx,bz,o);
  road(t,x-RX+5,z+40,x+RX-5,z+40,13,ax,az,bx,bz,o);road(t,x,z+RZ-5,x,z-RZ+5,13,ax,az,bx,bz,o);
  road(t,x-230,z-125,x+220,z-125,9,ax,az,bx,bz,o);road(t,x-235,z+185,x+225,z+185,9,ax,az,bx,bz,o);
  plaza(t,x,z+40,52,ax,az,bx,bz,o);plaza(t,x-210,z-125,28,ax,az,bx,bz,o);plaza(t,x+210,z+185,28,ax,az,bx,bz,o);
  palace(t,x,z-205,ax,az,bx,bz,o);
  district(t,x-225,z-15,ax,az,bx,bz,o);district(t,x+225,z-15,ax,az,bx,bz,o);district(t,x-210,z+230,ax,az,bx,bz,o);district(t,x+215,z+230,ax,az,bx,bz,o);
  // Ruas locais ligam os quarteirões sem prolongar a cruz principal por toda a capital.
  road(t,x-300,z-15,x-145,z-15,7,ax,az,bx,bz,o);road(t,x+145,z-15,x+300,z-15,7,ax,az,bx,bz,o);
  road(t,x-300,z+230,x-135,z+230,7,ax,az,bx,bz,o);road(t,x+135,z+230,x+300,z+230,7,ax,az,bx,bz,o);
  road(t,x-225,z-90,x-225,z+95,7,ax,az,bx,bz,o);road(t,x+225,z-90,x+225,z+95,7,ax,az,bx,bz,o);
  fountain(t,x,z+40,ax,az,bx,bz,o);fountain(t,x-210,z-125,ax,az,bx,bz,o);fountain(t,x+210,z+185,ax,az,bx,bz,o);
 }
 private static void walls(VerdenTerrain t,int x,int z,int ax,int az,int bx,int bz,Trees.Sink o){int w=x-RX,e=x+RX,n=z-RZ,s=z+RZ;for(int xx=Math.max(ax,w);xx<=Math.min(bx,e);xx++){if(n>=az&&n<=bz&&Math.abs(xx-x)>15)wall(t,xx,n,ax,az,bx,bz,o);if(s>=az&&s<=bz&&Math.abs(xx-x)>15)wall(t,xx,s,ax,az,bx,bz,o);}for(int zz=Math.max(az,n);zz<=Math.min(bz,s);zz++){if(w>=ax&&w<=bx&&Math.abs(zz-z)>15)wall(t,w,zz,ax,az,bx,bz,o);if(e>=ax&&e<=bx&&Math.abs(zz-z)>15)wall(t,e,zz,ax,az,bx,bz,o);}for(int dx:new int[]{-15,15}){tower(t,x+dx,n+2,ax,az,bx,bz,o);tower(t,x+dx,s-2,ax,az,bx,bz,o);}for(int dz:new int[]{-15,15}){tower(t,w+2,z+dz,ax,az,bx,bz,o);tower(t,e-2,z+dz,ax,az,bx,bz,o);}}
 private static void wall(VerdenTerrain t,int x,int z,int ax,int az,int bx,int bz,Trees.Sink o){Column c=t.sample(x,z);if(c.sea||c.hasWater())return;int b=c.surface+1;for(int y=0;y<11;y++)put(o,x,b+y,z,y%4==0?"minecraft:chiseled_quartz_block":"minecraft:quartz_bricks",ax,az,bx,bz);put(o,x,b+11,z,"minecraft:quartz_slab",ax,az,bx,bz);}
 private static void tower(VerdenTerrain t,int x,int z,int ax,int az,int bx,int bz,Trees.Sink o){Column c=t.sample(x,z);if(c.sea||c.hasWater())return;int b=c.surface+1;for(int dx=-5;dx<=5;dx++)for(int dz=-5;dz<=5;dz++)if(Math.abs(dx)==5||Math.abs(dz)==5)for(int y=0;y<=18;y++)put(o,x+dx,b+y,z+dz,y==18?"minecraft:quartz_slab":"minecraft:quartz_bricks",ax,az,bx,bz);for(int y=0;y<=20;y++)put(o,x,b+y,z,"minecraft:quartz_pillar",ax,az,bx,bz);}
 private static void road(VerdenTerrain t,int x0,int z0,int x1,int z1,int w,int ax,int az,int bx,int bz,Trees.Sink o){int n=Math.max(Math.abs(x1-x0),Math.abs(z1-z0));for(int i=0;i<=n;i++){double u=i/(double)Math.max(1,n);int x=(int)Math.round(x0+(x1-x0)*u),z=(int)Math.round(z0+(z1-z0)*u+Math.sin(Math.PI*u)*7);for(int j=-w/2;j<=w/2;j++){int xx=x+(x0==x1?j:0),zz=z+(x0==x1?0:j);Column c=t.sample(xx,zz);if(!c.sea&&!c.hasWater())put(o,xx,c.surface+1,zz,"minecraft:polished_diorite",ax,az,bx,bz);}}}
 private static void plaza(VerdenTerrain t,int x,int z,int r,int ax,int az,int bx,int bz,Trees.Sink o){for(int dx=-r;dx<=r;dx++)for(int dz=-r;dz<=r;dz++)if(dx*dx+dz*dz<=r*r){Column c=t.sample(x+dx,z+dz);if(!c.sea&&!c.hasWater())put(o,x+dx,c.surface+1,z+dz,"minecraft:smooth_quartz",ax,az,bx,bz);}}
 private static void palace(VerdenTerrain t,int x,int z,int ax,int az,int bx,int bz,Trees.Sink o){Column c=t.sample(x,z);if(c.sea||c.hasWater())return;int b=c.surface+1;for(int dx=-62;dx<=62;dx++)for(int dz=-48;dz<=48;dz++)if(dx*dx/2+dz*dz<3900)put(o,x+dx,b,z+dz,"minecraft:quartz_block",ax,az,bx,bz);
  building(t,x,z,35,25,22,ax,az,bx,bz,o);building(t,x-48,z+4,15,20,15,ax,az,bx,bz,o);building(t,x+48,z+4,15,20,15,ax,az,bx,bz,o);
  for(int dx:new int[]{-25,25})for(int dz:new int[]{-15,15}){tower(t,x+dx,z+dz,ax,az,bx,bz,o);put(o,x+dx,t.surfaceY(x+dx,z+dz)+40,z+dz,"minecraft:purple_banner",ax,az,bx,bz);}
  for(int dx=-26;dx<=26;dx+=13)for(int zz:new int[]{-26,26})for(int y=1;y<=12;y++)put(o,x+dx,b+y,z+zz,"minecraft:quartz_pillar",ax,az,bx,bz);
 }
 private static void district(VerdenTerrain t,int cx,int cz,int ax,int az,int bx,int bz,Trees.Sink o){int[][] p={{-58,-48},{5,-55},{59,-34},{-66,25},{-5,38},{55,43},{-28,88},{34,100},{-88,-5},{88,8}};for(int i=0;i<p.length;i++){int x=cx+p[i][0],z=cz+p[i][1],rx=11+i%3*2,rz=10+i%2*3,h=10+i%3*3;building(t,x,z,rx,rz,h,ax,az,bx,bz,o);for(int dx:new int[]{-rx+2,rx-2})for(int dz:new int[]{-rz-1,rz+1})for(int y=1;y<h;y++)put(o,x+dx,t.surfaceY(x+dx,z+dz)+y,z+dz,"minecraft:quartz_pillar",ax,az,bx,bz);}}
 private static void building(VerdenTerrain t,int x,int z,int rx,int rz,int h,int ax,int az,int bx,int bz,Trees.Sink o){Column c=t.sample(x,z);if(c.sea||c.hasWater())return;int b=c.surface+1;for(int xx=x-rx;xx<=x+rx;xx++)for(int zz=z-rz;zz<=z+rz;zz++){put(o,xx,b,zz,"minecraft:smooth_quartz",ax,az,bx,bz);boolean e=xx==x-rx||xx==x+rx||zz==z-rz||zz==z+rz;if(e)for(int y=1;y<=h;y++)if(!(zz==z+rz&&Math.abs(xx-x)<=2&&y<=4))put(o,xx,b+y,zz,y>=3&&y<=h-2&&((xx%5==0)||(zz%5==0))?"minecraft:glass_pane":"minecraft:quartz_bricks",ax,az,bx,bz);put(o,xx,b+h+1,zz,"minecraft:calcite",ax,az,bx,bz);}}
 private static void fountain(VerdenTerrain t,int x,int z,int ax,int az,int bx,int bz,Trees.Sink o){Column c=t.sample(x,z);if(c.sea||c.hasWater())return;int b=c.surface+1;for(int dx=-7;dx<=7;dx++)for(int dz=-7;dz<=7;dz++)if(dx*dx+dz*dz<=49)put(o,x+dx,b,z+dz,"minecraft:chiseled_quartz_block",ax,az,bx,bz);for(int dx=-4;dx<=4;dx++)for(int dz=-4;dz<=4;dz++)if(Math.abs(dx)==4||Math.abs(dz)==4)put(o,x+dx,b+1,z+dz,"minecraft:quartz_bricks",ax,az,bx,bz);for(int y=1;y<=4;y++)put(o,x,b+y,z,"minecraft:quartz_pillar",ax,az,bx,bz);}
 private static void put(Trees.Sink o,int x,int y,int z,String id,int ax,int az,int bx,int bz){if(x>=ax&&x<=bx&&z>=az&&z<=bz&&y>VerdenTerrain.MIN_Y&&y<VerdenTerrain.MAX_Y)o.set(x,y,z,id);}
}