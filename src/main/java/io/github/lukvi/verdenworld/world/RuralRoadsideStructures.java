package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Pequenos usos rurais cenográficos junto às rotas principais.
 * São adaptações de gameplay, não propriedades ou assentamentos do cânone.
 */
public final class RuralRoadsideStructures {
    private RuralRoadsideStructures() { }
    private static final String[][] ROUTES = {
            {"veroogh", "intersecao_rios", "0.055"},
            {"nagdaar", "intersecao_rios", "-0.045"},
            {"jord", "intersecao_rios", "0.035"},
            {"flerin", "intersecao_rios", "-0.040"}
    };

    public static int routeCount() { return ROUTES.length; }
    public static int plotCount() { return ROUTES.length * 2; }

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        for (String[] route : ROUTES) {
            var from = t.byId.get(route[0]);
            var to = t.byId.get(route[1]);
            if (from == null || to == null) continue;
            double dx = to.x - from.x, dz = to.z - from.z;
            double length = Math.hypot(dx, dz);
            if (length < 1200) continue;
            double curve = length * Double.parseDouble(route[2]);
            double cx = (from.x + to.x) * .5 - dz / length * curve;
            double cz = (from.z + to.z) * .5 + dx / length * curve;
            // Duas pequenas parcelas por estrada, afastadas das cidades e da interseção.
            for (double q : new double[]{0.22, 0.78}) {
                double u = 1 - q;
                int px = (int)Math.round(u*u*from.x + 2*u*q*cx + q*q*to.x);
                int pz = (int)Math.round(u*u*from.z + 2*u*q*cz + q*q*to.z);
                double tx = 2 * (u*(cx-from.x) + q*(to.x-cx));
                double tz = 2 * (u*(cz-from.z) + q*(to.z-cz));
                double tangent = Math.max(.001, Math.hypot(tx,tz));
                int side = q < .5 ? 1 : -1;
                int x = (int)Math.round(px - tz/tangent * side * 34);
                int z = (int)Math.round(pz + tx/tangent * side * 34);
                if (x + 12 < minX || x - 12 > maxX || z + 12 < minZ || z - 12 > maxZ) continue;
                if (nearSettlement(t,x,z,560)) continue;
                Column center = t.sample(x,z);
                if (center.sea || center.hasWater() || center.flat > .28
                        || (center.biomeClass != VerdenTerrain.PLAINS && center.biomeClass != VerdenTerrain.MEADOW)) continue;
                int base = center.surface;
                boolean stable = true;
                for (int ox=-9; ox<=9; ox++) for (int oz=-8; oz<=8; oz++) {
                    Column c=t.sample(x+ox,z+oz);
                    if(c.sea||c.hasWater()||Math.abs(c.surface-base)>2) stable=false;
                }
                if(!stable) continue;
                // Clareira retangular baixa, com caminho de acesso e cerca irregular.
                for(int ox=-8;ox<=8;ox++) for(int oz=-7;oz<=7;oz++) {
                    Column c=t.sample(x+ox,z+oz);
                    if(Math.abs(ox)==8||Math.abs(oz)==7) {
                        if ((ox+oz)%3!=0) put(out,x+ox,c.surface+1,z+oz,"minecraft:oak_fence",minX,minZ,maxX,maxZ);
                    } else if (oz>=-1 && oz<=1) {
                        put(out,x+ox,c.surface+1,z+oz,"minecraft:dirt_path",minX,minZ,maxX,maxZ);
                    } else if (Math.abs(ox)<=5 && Math.abs(oz)<=5) {
                        put(out,x+ox,c.surface,z+oz,"minecraft:farmland[moisture=7]",minX,minZ,maxX,maxZ);
                        String crop = Math.floorMod((x+ox)*31+(z+oz)*17,5)==0
                                ? "minecraft:carrots[age=7]" : "minecraft:wheat[age=7]";
                        put(out,x+ox,c.surface+1,z+oz,crop,minX,minZ,maxX,maxZ);
                    }
                }
                for(int ox : new int[]{-6,6}) for(int oz : new int[]{-5,5}) {
                    Column c=t.sample(x+ox,z+oz);
                    put(out,x+ox,c.surface+1,z+oz,"minecraft:oak_log",minX,minZ,maxX,maxZ);
                    put(out,x+ox,c.surface+2,z+oz,"minecraft:lantern",minX,minZ,maxX,maxZ);
                }
                Column gate=t.sample(x,z+7);
                put(out,x,gate.surface+1,z+7,"minecraft:composter",minX,minZ,maxX,maxZ);
                put(out,x+3,gate.surface+1,z+7,"minecraft:barrel",minX,minZ,maxX,maxZ);
            }
        }
    }

    private static boolean nearSettlement(VerdenTerrain t,int x,int z,int radius) {
        for(var l:t.locations) if(Math.hypot(l.x-x,l.z-z)<radius) return true;
        return false;
    }
    private static void put(Trees.Sink out,int x,int y,int z,String id,int minX,int minZ,int maxX,int maxZ) {
        if(x>=minX&&x<=maxX&&z>=minZ&&z<=maxZ&&y>VerdenTerrain.MIN_Y&&y<VerdenTerrain.MAX_Y)
            out.set(x,y,z,id);
    }
}
