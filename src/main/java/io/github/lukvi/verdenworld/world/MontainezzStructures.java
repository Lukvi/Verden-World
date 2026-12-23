package io.github.lukvi.verdenworld.world;
import io.github.lukvi.verdenworld.core.*;
/** Montainezz: caminhos de pedra, pequenos templos e tendas, ipês rosados, Casa da Paz, Academia, Salão da Alvorada e Templo Yak. Planta interna provisória de gameplay. */
public final class MontainezzStructures {
 private MontainezzStructures(){}
 private static final int R=650;
 public static void render(VerdenTerrain t,int ax,int az,int bx,int bz,Trees.Sink o){
  Location l=t.byId.get("montainezz");if(l==null||bx<l.x-R||ax>l.x+R||bz<l.z-R||az>l.z+R)return;
  int x=l.x,z=l.z;
  path(t,x-175,z+105,x-80,z+45,4,ax,az,bx,bz,o);path(t,x-80,z+45,x+18,z+12,4,ax,az,bx,bz,o);
  path(t,x+18,z+12,x+105,z-48,4,ax,az,bx,bz,o);path(t,x+105,z-48,x+150,z-145,3,ax,az,bx,bz,o);
  path(t,x-80,z+45,x-120,z-65,3,ax,az,bx,bz,o);path(t,x-120,z-65,x-32,z-150,3,ax,az,bx,bz,o);
  path(t,x+18,z+12,x+88,z+115,3,ax,az,bx,bz,o);
  path(t,x+88,z+115,x+125,z+150,3,ax,az,bx,bz,o);path(t,x-80,z+45,x-170,z+145,3,ax,az,bx,bz,o);
  temple(t,x-80,z+45,9,8,ax,az,bx,bz,o);temple(t,x+18,z+12,7,7,ax,az,bx,bz,o);
  tents(t,x-125,z+95,ax,az,bx,bz,o);tents(t,x+82,z+74,ax,az,bx,bz,o);
  garden(t,x-120,z-65,ax,az,bx,bz,o);
  building(t,x-32,z-150,20,15,12,"minecraft:polished_andesite","minecraft:stone_bricks",ax,az,bx,bz,o);
  building(t,x+52,z-130,12,9,7,"minecraft:quartz_block","minecraft:stone_bricks",ax,az,bx,bz,o);beds(t,x+52,z-130,ax,az,bx,bz,o);
  building(t,x+150,z-145,17,13,10,"minecraft:quartz_block","minecraft:calcite",ax,az,bx,bz,o);
  for(int dx:new int[]{-12,12})for(int dz:new int[]{-8,8})put(o,x+150+dx,t.surfaceY(x+150+dx,z-145+dz)+12,z-145+dz,"minecraft:quartz_pillar",ax,az,bx,bz);
  path(t,x-175,z-175,x-130,z-125,3,ax,az,bx,bz,o);building(t,x-175,z-175,10,8,7,"minecraft:stone_bricks","minecraft:polished_andesite",ax,az,bx,bz,o);
  house(t,x-170,z+145,ax,az,bx,bz,o);house(t,x-8,z+115,ax,az,bx,bz,o);house(t,x+125,z+150,ax,az,bx,bz,o);
  // Pequenos núcleos residenciais de apoio aos caminhos, sem transformar a cidade montanhosa numa malha urbana.
  house(t,x-205,z+75,ax,az,bx,bz,o);house(t,x+112,z+42,ax,az,bx,bz,o);house(t,x-48,z-205,ax,az,bx,bz,o);
  temple(t,x+88,z+115,6,6,ax,az,bx,bz,o);
  academyDetails(t,x-32,z-150,ax,az,bx,bz,o);
  infirmaryDetails(t,x+52,z-130,ax,az,bx,bz,o);
  mountainLandmarks(t,x,z,ax,az,bx,bz,o);
  trees(t,x,z,ax,az,bx,bz,o);
 }
 private static void academyDetails(VerdenTerrain t,int x,int z,int ax,int az,int bx,int bz,Trees.Sink o){
  Column c=t.sample(x,z);if(c.sea||c.hasWater())return;int b=c.surface+1;
  // Academia de Discípulos do Norte: volume de pedra e mármore, pátio de ensino e símbolos arcanos.
  for(int dx=-23;dx<=23;dx++)for(int dz=-17;dz<=17;dz++){
   if(Math.abs(dx)==23||Math.abs(dz)==17){put(o,x+dx,b+6,z+dz,"minecraft:chiseled_stone_bricks",ax,az,bx,bz);put(o,x+dx,b+7,z+dz,"minecraft:stone_brick_slab",ax,az,bx,bz);}
  }
  for(int dx:new int[]{-17,-6,6,17})for(int dz:new int[]{-17,17})for(int y=1;y<=7;y++)
   put(o,x+dx,b+y,z+dz,y==7?"minecraft:quartz_slab":"minecraft:quartz_pillar",ax,az,bx,bz);
  for(int dx=-7;dx<=7;dx++)for(int dz=-5;dz<=5;dz++)
   if(Math.abs(dx)==7||Math.abs(dz)==5)put(o,x+dx,b+1,z+dz,"minecraft:polished_andesite",ax,az,bx,bz);
  put(o,x,b+1,z-16,"minecraft:amethyst_block",ax,az,bx,bz);
  put(o,x-1,b+1,z-16,"minecraft:chiseled_quartz_block",ax,az,bx,bz);
  put(o,x+1,b+1,z-16,"minecraft:chiseled_quartz_block",ax,az,bx,bz);
 }
 private static void infirmaryDetails(VerdenTerrain t,int x,int z,int ax,int az,int bx,int bz,Trees.Sink o){
  Column c=t.sample(x,z);if(c.sea||c.hasWater())return;int b=c.surface+1;
  // Salão da Alvorada: enfermaria discreta, camas próximas às janelas e iluminação cristalina suave.
  for(int dx:new int[]{-8,8})for(int dz:new int[]{-6,6}){
   for(int y=1;y<=5;y++)put(o,x+dx,b+y,z+dz,"minecraft:calcite",ax,az,bx,bz);
   put(o,x+dx,b+6,z+dz,"minecraft:quartz_slab",ax,az,bx,bz);
  }
  for(int dx:new int[]{-4,0,4})put(o,x+dx,b+5,z-9,"minecraft:sea_lantern",ax,az,bx,bz);
  for(int dx:new int[]{-5,0,5})put(o,x+dx,b+1,z+2,"minecraft:white_bed",ax,az,bx,bz);
  for(int dx:new int[]{-7,7})put(o,x+dx,b+1,z-9,"minecraft:flower_pot",ax,az,bx,bz);
 }
 private static void mountainLandmarks(VerdenTerrain t,int x,int z,int ax,int az,int bx,int bz,Trees.Sink o){
  int[] peace=findMountain(t,x,z,new int[][]{{360,-340},{420,-280},{320,-440},{500,-380},{280,-360},{460,-480}});
  if(peace!=null){
   int px=x+peace[0],pz=z+peace[1];path(t,x+150,z-145,px,pz,3,ax,az,bx,bz,o);
   mountainSanctuary(t,px,pz,false,ax,az,bx,bz,o);
  }
  int[] yak=findMountain(t,x,z,new int[][]{{-380,340},{-440,280},{-320,460},{-520,360},{-300,340},{-460,480}});
  if(yak!=null){
   int yx=x+yak[0],yz=z+yak[1];path(t,x-80,z+45,yx,yz,3,ax,az,bx,bz,o);
   mountainSanctuary(t,yx,yz,true,ax,az,bx,bz,o);
  }
 }
 private static int[] findMountain(VerdenTerrain t,int x,int z,int[][] candidates){
  int[] best=null;int height=Integer.MIN_VALUE;
  for(int[] p:candidates){Column c=t.sample(x+p[0],z+p[1]);if(!c.sea&&!c.hasWater()&&c.biomeClass==VerdenTerrain.MOUNTAIN&&c.surface>height){best=p;height=c.surface;}}
  return best;
 }
 private static void mountainSanctuary(VerdenTerrain t,int x,int z,boolean yak,int ax,int az,int bx,int bz,Trees.Sink o){
  Column c=t.sample(x,z);if(c.sea||c.hasWater()||c.biomeClass!=VerdenTerrain.MOUNTAIN)return;int b=c.surface+1;
  int rx=yak?19:16,rz=yak?15:13;
  for(int dx=-rx;dx<=rx;dx++)for(int dz=-rz;dz<=rz;dz++){
   if(dx*dx/(double)(rx*rx)+dz*dz/(double)(rz*rz)<=1.0)put(o,x+dx,b,z+dz,yak?"minecraft:polished_blackstone_bricks":"minecraft:calcite",ax,az,bx,bz);
  }
  if(!yak){
   // Casa da Paz: santuário elevado, aberto para a paisagem e abraçado pela montanha.
   for(int dx=-11;dx<=11;dx++)for(int dz=-8;dz<=8;dz++){
    boolean edge=Math.abs(dx)==11||Math.abs(dz)==8;
    if(edge)for(int y=1;y<=7;y++)put(o,x+dx,b+y,z+dz,y==7?"minecraft:quartz_slab":"minecraft:calcite",ax,az,bx,bz);
   }
   for(int dx:new int[]{-8,0,8})for(int dz:new int[]{-5,5})for(int y=1;y<=9;y++)put(o,x+dx,b+y,z+dz,"minecraft:quartz_pillar",ax,az,bx,bz);
   put(o,x,b+1,z,"minecraft:chiseled_quartz_block",ax,az,bx,bz);
   put(o,x,b+2,z,"minecraft:sea_lantern",ax,az,bx,bz);
  }else{
   // Templo Yak: pedra escura, torres espiraladas, portões de cobre e estandartes azul/dourado.
   for(int dx=-14;dx<=14;dx++)for(int dz=-11;dz<=11;dz++){
    boolean edge=Math.abs(dx)==14||Math.abs(dz)==11;
    if(edge)for(int y=1;y<=10;y++)put(o,x+dx,b+y,z+dz,y==10?"minecraft:polished_blackstone_brick_slab":"minecraft:deepslate_bricks",ax,az,bx,bz);
   }
   for(int side:new int[]{-1,1}){
    int tx=x+side*12,tz=z-7;
    for(int y=1;y<=19;y++){
     int turn=Math.floorMod(y/4,4);int ox=turn==0?0:turn==1?1:turn==2?0:-1;
     int oz=turn==0?0:turn==1?0:turn==2?1:0;
     for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++)if(Math.abs(dx)==2||Math.abs(dz)==2)
      put(o,tx+ox+dx,b+y,tz+oz+dz,"minecraft:deepslate_bricks",ax,az,bx,bz);
    }
    put(o,tx,b+20,tz,"minecraft:chiseled_deepslate",ax,az,bx,bz);
   }
   for(int dx=-4;dx<=4;dx++)put(o,x+dx,b+1,z+11,"minecraft:cut_copper",ax,az,bx,bz);
   put(o,x,b+2,z+11,"minecraft:oxidized_copper",ax,az,bx,bz);
   put(o,x-6,b+12,z-12,"minecraft:blue_banner",ax,az,bx,bz);
   put(o,x+6,b+12,z-12,"minecraft:yellow_banner",ax,az,bx,bz);
   for(int dx:new int[]{-8,8})for(int dz:new int[]{-5,5})put(o,x+dx,b+2,z+dz,"minecraft:chiseled_deepslate",ax,az,bx,bz);
  }
 }
 private static void path(VerdenTerrain t,int x0,int z0,int x1,int z1,int w,int ax,int az,int bx,int bz,Trees.Sink o){
  int n=Math.max(Math.abs(x1-x0),Math.abs(z1-z0));double dx=x1-x0,dz=z1-z0,len=Math.hypot(dx,dz),px=-dz/Math.max(1,len),pz=dx/Math.max(1,len);
  for(int i=0;i<=n;i++){double u=i/(double)Math.max(1,n),v=Math.sin(Math.PI*u)*Math.min(12,len*.08);int x=(int)Math.round(x0+dx*u+px*v),z=(int)Math.round(z0+dz*u+pz*v);
   for(int j=-w/2;j<=w/2;j++){int xx=x+(int)Math.round(px*j),zz=z+(int)Math.round(pz*j);Column c=t.sample(xx,zz);if(!c.sea&&!c.hasWater())put(o,xx,c.surface+1,zz,"minecraft:stone_bricks",ax,az,bx,bz);}
  }
 }
 private static void temple(VerdenTerrain t,int x,int z,int rx,int rz,int ax,int az,int bx,int bz,Trees.Sink o){
  Column c=t.sample(x,z);if(c.sea||c.hasWater())return;int b=c.surface+1;
  for(int xx=x-rx;xx<=x+rx;xx++)for(int zz=z-rz;zz<=z+rz;zz++){put(o,xx,b,zz,"minecraft:stone_bricks",ax,az,bx,bz);if(Math.abs(xx-x)==rx||Math.abs(zz-z)==rz)for(int y=1;y<=5;y++)if(!(zz==z+rz&&Math.abs(xx-x)<=1&&y<=3))put(o,xx,b+y,zz,"minecraft:polished_andesite",ax,az,bx,bz);}
  for(int xx=x-rx+2;xx<=x+rx-2;xx+=4)put(o,xx,b+5,z-rz,"minecraft:quartz_pillar",ax,az,bx,bz);
  put(o,x,b+1,z,"minecraft:sea_lantern",ax,az,bx,bz);
 }
 private static void tents(VerdenTerrain t,int x,int z,int ax,int az,int bx,int bz,Trees.Sink o){
  int[][] q={{-18,-8},{12,-13},{-4,17},{25,12}};for(int i=0;i<q.length;i++){int xx=x+q[i][0],zz=z+q[i][1];Column c=t.sample(xx,zz);if(c.sea||c.hasWater())continue;int b=c.surface+1;
   for(int dx=-4;dx<=4;dx++)for(int dz=-3;dz<=3;dz++){put(o,xx+dx,b,zz+dz,"minecraft:stone",ax,az,bx,bz);int edge=Math.max(Math.abs(dx)-1,Math.abs(dz));for(int y=1;y<=4-edge;y++)put(o,xx+dx,b+y,zz+dz,i%2==0?"minecraft:white_wool":"minecraft:light_gray_wool",ax,az,bx,bz);}
  }
 }
 private static void garden(VerdenTerrain t,int x,int z,int ax,int az,int bx,int bz,Trees.Sink o){Column c=t.sample(x,z);if(c.sea||c.hasWater())return;int b=c.surface+1;for(int dx=-13;dx<=13;dx++)for(int dz=-11;dz<=11;dz++)if(dx*dx+dz*dz<165)put(o,x+dx,b,z+dz,"minecraft:moss_block",ax,az,bx,bz);for(int dx:new int[]{-8,0,8})for(int dz:new int[]{-5,5})put(o,x+dx,b+1,z+dz,"minecraft:stone_brick_wall",ax,az,bx,bz);}
 private static void beds(VerdenTerrain t,int x,int z,int ax,int az,int bx,int bz,Trees.Sink o){Column c=t.sample(x,z);if(c.sea||c.hasWater())return;for(int dx:new int[]{-5,0,5})put(o,x+dx,c.surface+2,z,"minecraft:white_bed",ax,az,bx,bz);}
 private static void house(VerdenTerrain t,int x,int z,int ax,int az,int bx,int bz,Trees.Sink o){building(t,x,z,7,6,4,"minecraft:spruce_planks","minecraft:dark_oak_planks",ax,az,bx,bz,o);}
 private static void trees(VerdenTerrain t,int x,int z,int ax,int az,int bx,int bz,Trees.Sink o){int[][] q={{-145,20},{-105,145},{-42,88},{62,48},{110,112},{-18,-35},{-85,-112},{165,-85},{40,-190}};for(int[] p:q){int xx=x+p[0],zz=z+p[1];Column c=t.sample(xx,zz);if(c.sea||c.hasWater())continue;int b=c.surface+1;for(int y=0;y<5;y++)put(o,xx,b+y,zz,"minecraft:cherry_log",ax,az,bx,bz);for(int dx=-3;dx<=3;dx++)for(int dz=-3;dz<=3;dz++)for(int y=3;y<=6;y++)if(dx*dx+dz*dz+(y-4)*(y-4)<=16)put(o,xx+dx,b+y,zz+dz,"minecraft:cherry_leaves",ax,az,bx,bz);}}
 private static void building(VerdenTerrain t,int x,int z,int rx,int rz,int h,String wall,String roof,int ax,int az,int bx,int bz,Trees.Sink o){Column c=t.sample(x,z);if(c.sea||c.hasWater())return;int b=c.surface+1;for(int xx=x-rx;xx<=x+rx;xx++)for(int zz=z-rz;zz<=z+rz;zz++){put(o,xx,b,zz,"minecraft:stone_bricks",ax,az,bx,bz);boolean e=xx==x-rx||xx==x+rx||zz==z-rz||zz==z+rz;if(e)for(int y=1;y<=h;y++)if(!(zz==z+rz&&Math.abs(xx-x)<=1&&y<=3))put(o,xx,b+y,zz,y>=3&&y<=5&&((xx%4==0)||(zz%4==0))?"minecraft:glass_pane":wall,ax,az,bx,bz);put(o,xx,b+h+1,zz,roof,ax,az,bx,bz);}put(o,x,b+h+2,z,"minecraft:lantern",ax,az,bx,bz);}
 private static void put(Trees.Sink o,int x,int y,int z,String id,int ax,int az,int bx,int bz){if(x>=ax&&x<=bx&&z>=az&&z<=bz&&y>VerdenTerrain.MIN_Y&&y<VerdenTerrain.MAX_Y)o.set(x,y,z,id);}
}