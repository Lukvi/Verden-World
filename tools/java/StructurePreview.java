import io.github.lukvi.verdenworld.core.*;
import io.github.lukvi.verdenworld.world.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;

/**
 * Gera vistas superiores dos volumes arquitetônicos realmente emitidos pelas classes de worldgen.
 * Não substitui screenshots do Minecraft: serve para auditar implantação, densidade, escala e continuidade.
 */
public final class StructurePreview {
    private record Cell(int y, String block) {}
    private static final Map<String,Integer> COLORS = new HashMap<>();
    static {
        put("stone",0x77736e); put("stone_bricks",0x77736e); put("cobblestone",0x77736e);
        put("mossy_cobblestone",0x63765a); put("deepslate_tiles",0x45464b); put("polished_deepslate",0x55545b);
        put("oak_planks",0xb58a52); put("spruce_planks",0x805b3a); put("dark_oak_planks",0x59402d);
        put("birch_planks",0xd0bd82); put("sandstone",0xd8c18b); put("cut_sandstone",0xe2cb94);
        put("bricks",0xa65e4b); put("terracotta",0xb86d50); put("cobweb",0xd8d8d8);
        put("gravel",0x918b80); put("coarse_dirt",0x806044); put("dirt_path",0xa68a5e);
        put("moss_block",0x587d43); put("moss_carpet",0x6d8a4b); put("gray_carpet",0x66615e);
        put("deepslate_bricks",0x48484c); put("polished_andesite",0x999a98);
        put("oak_leaves",0x4e873f); put("birch_leaves",0x79a94d); put("dark_oak_leaves",0x355f32);
        put("spruce_leaves",0x426d43); put("jungle_leaves",0x347b3d); put("mangrove_leaves",0x477d45);
        put("moss_block",0x587d43); put("moss_carpet",0x6d8a4b); put("podzol",0x70533b);
        put("coarse_dirt",0x806044); put("mud",0x554b40); put("cactus",0x4f8b43);
        put("dead_bush",0x92734a); put("sugar_cane",0x8dbb62); put("seagrass",0x3f987b);
        put("kelp",0x397c5d); put("lily_pad",0x397c52); put("packed_ice",0xa8d5e8);
        put("blue_ice",0x76b9df); put("andesite",0x85898b); put("diorite",0xb8b7b1);
        put("red_sandstone",0xc16e48); put("red_terracotta",0xa64f3b);
        put("dark_prismarine",0x315e59); put("oak_log",0x8a6339); put("spruce_log",0x705033);
    }
    private static void put(String id,int rgb){COLORS.put("minecraft:"+id,rgb);}
    private static int blockColor(String id) {
        Integer c=COLORS.get(id); if(c!=null)return c;
        if(id.contains("leaves")||id.contains("flower")||id.contains("sapling"))return 0x477b3c;
        if(id.contains("water"))return 0x397fae;
        if(id.contains("fence")||id.contains("wall")||id.contains("slab"))return 0x8b8173;
        if(id.contains("glass"))return 0x9bc9d0;
        if(id.contains("lantern")||id.contains("torch"))return 0xe5b85b;
        return 0x9a8c79;
    }
    private static void structures(VerdenTerrain t,int minX,int minZ,int maxX,int maxZ,
                                   Trees.Sink roads,Trees.Sink rural,Trees.Sink architecture,Trees.Sink architectureWithTrees,
                                   Trees.Sink conservative) {
        // Ordem idêntica ao VerdenChunkGenerator: vias e áreas rurais primeiro.
        RoadNetworkStructures.render(t,minX,minZ,maxX,maxZ,roads);
        RuralRoadsideStructures.render(t,minX,minZ,maxX,maxZ,rural);
        SettlementRoadStructures.render(t,minX,minZ,maxX,maxZ,roads);
        RegionalRoadStructures.render(t,minX,minZ,maxX,maxZ,roads);

        // A arquitetura comum substitui vias registradas, mas preserva árvores naturais.
        // Rodi é a única localidade autorizada a abrir espaço em árvores pela própria planta.
        NorthernLandmarksStructures.render(t,minX,minZ,maxX,maxZ,architecture);
        IntersectionStructures.render(t,minX,minZ,maxX,maxZ,architecture);
        FlerinStructures.render(t,minX,minZ,maxX,maxZ,architecture);
        OkseStructures.render(t,minX,minZ,maxX,maxZ,architecture);
        PortoJordStructures.render(t,minX,minZ,maxX,maxZ,architecture);
        JordStructures.render(t,minX,minZ,maxX,maxZ,architecture);
        VerfaegStructures.render(t,minX,minZ,maxX,maxZ,architecture);
        NagdaarStructures.render(t,minX,minZ,maxX,maxZ,architecture);
        MontainezzStructures.render(t,minX,minZ,maxX,maxZ,architecture);
        GeerdStructures.render(t,minX,minZ,maxX,maxZ,architecture);
        VerooghStructures.render(t,minX,minZ,maxX,maxZ,architecture);
        HyjnottirStructures.render(t,minX,minZ,maxX,maxZ,architecture);
        HjamStructures.render(t,minX,minZ,maxX,maxZ,architecture);
        HejuryStructures.render(t,minX,minZ,maxX,maxZ,architecture);
        RodiStructures.render(t,minX,minZ,maxX,maxZ,architectureWithTrees);
        VillaesStructures.render(t,minX,minZ,maxX,maxZ,architecture);
        NoticeBoardStructures.render(t,minX,minZ,maxX,maxZ,architecture);

        // Paisagismo é conservador: não remove árvores nem edifícios já implantados.
        SettlementDressing.render(t,minX,minZ,maxX,maxZ,conservative);
        SettlementPocketParks.render(t,minX,minZ,maxX,maxZ,conservative);\n        SettlementLifeStructures.render(t,minX,minZ,maxX,maxZ,conservative);
        RegionalLandmarkStructures.render(t,minX,minZ,maxX,maxZ,architecture);
    }

    private static long voxelKey(int x,int y,int z) {
        return (((long)x & 0x3ffffffL) << 38) | (((long)y & 0xfffL) << 26) | ((long)z & 0x3ffffffL);
    }
    private static void addVoxel(Map<Long,Cell> tops,Set<Long> occupied,int x,int y,int z,String block) {
        if ("minecraft:air".equals(block)) return;
        long key=voxelKey(x,y,z);
        if(!occupied.add(key)) return;
        long column=(((long)x)<<32)^(z&0xffffffffL);
        Cell old=tops.get(column);
        if(old==null||y>=old.y) tops.put(column,new Cell(y,block));
    }
    private static void addPreArchitectureVoxel(VerdenTerrain terrain,Map<Long,Cell> tops,
                                                Set<Long> occupied,Set<Long> preArchitectureCells,
                                                Set<Long> naturalTreeCells,Map<Long,Cell> naturalTops,
                                                int x,int y,int z,String block) {
        long key=voxelKey(x,y,z);
        long column=(((long)x)<<32)^(z&0xffffffffL);
        if ("minecraft:air".equals(block)) {
            if (y > terrain.surfaceY(x,z) && naturalTreeCells.remove(key)) {
                occupied.remove(key);
                removeTop(naturalTops,column,y);
            }
            return;
        }
        if (naturalTreeCells.remove(key)) {
            occupied.remove(key);
            removeTop(naturalTops,column,y);
        }
        if (preArchitectureCells.contains(key)) occupied.remove(key);
        if (!occupied.add(key)) return;
        preArchitectureCells.add(key);
        putTop(tops,column,y,block);
    }

    private static void addRuralVoxel(Map<Long,Cell> tops,Set<Long> occupied,
                                        Set<Long> preArchitectureCells,Set<Long> naturalTreeCells,
                                        Map<Long,Cell> naturalTops,int x,int y,int z,String block) {
        if ("minecraft:air".equals(block)) return;
        long key=voxelKey(x,y,z);
        if (preArchitectureCells.contains(key)) return;
        long column=(((long)x)<<32)^(z&0xffffffffL);
        boolean farmland=block.startsWith("minecraft:farmland");
        if (!farmland && occupied.contains(key)) return;
        if (farmland) {
            occupied.remove(key);
            naturalTreeCells.remove(key);
            removeTop(naturalTops,column,y);
        }
        if (!occupied.add(key)) return;
        preArchitectureCells.add(key);
        putTop(tops,column,y,block);
    }

    private static void addArchitectureVoxel(VerdenTerrain terrain,Map<Long,Cell> tops,Set<Long> occupied,
                                             Map<Long,Cell> naturalTops,Set<Long> naturalTreeCells,
                                             Set<Long> preArchitectureCells,boolean allowTreeReplacement,
                                             int x,int y,int z,String block) {
        long key=voxelKey(x,y,z);
        long column=(((long)x)<<32)^(z&0xffffffffL);
        if ("minecraft:air".equals(block)) {
            occupied.remove(key);
            naturalTreeCells.remove(key);
            preArchitectureCells.remove(key);
            removeTop(naturalTops,column,y);
            removeTop(tops,column,y);
            return;
        }
        boolean treeCell=allowTreeReplacement && naturalTreeCells.remove(key);
        boolean roadCell=preArchitectureCells.remove(key);
        if (treeCell || roadCell) {
            occupied.remove(key);
            if (treeCell) removeTop(naturalTops,column,y);
        }
        if (!occupied.add(key)) {
            if (isSurfaceReplacement(block) && y==terrain.surfaceY(x,z))
                putTop(tops,column,y,block);
            return;
        }
        putTop(tops,column,y,block);
    }

    private static void putTop(Map<Long,Cell> tops,long column,int y,String block) {
        Cell old=tops.get(column);
        if(old==null||y>=old.y) tops.put(column,new Cell(y,block));
    }

    private static void removeTop(Map<Long,Cell> tops,long column,int y) {
        Cell old=tops.get(column);
        if(old!=null&&old.y==y) tops.remove(column);
    }

    private static boolean isSurfaceReplacement(String block) {
        return switch(block) {
            case "minecraft:dirt_path","minecraft:coarse_dirt","minecraft:gravel","minecraft:oak_planks",
                 "minecraft:cobblestone","minecraft:mossy_cobblestone","minecraft:mossy_stone_bricks",
                 "minecraft:stone_bricks","minecraft:polished_andesite","minecraft:polished_diorite",
                 "minecraft:smooth_quartz","minecraft:quartz_bricks","minecraft:sandstone",
                 "minecraft:cut_sandstone","minecraft:polished_blackstone","minecraft:deepslate_bricks",
                 "minecraft:sand" -> true;
            default -> false;
        };
    }

    private static void render(VerdenTerrain t,String id,int radius,Path out)throws Exception {
        Location l=t.byId.get(id); if(l==null)return;
        int size=radius*2+1, minX=l.x-radius,minZ=l.z-radius,maxX=l.x+radius,maxZ=l.z+radius;
        Map<Long,Cell> naturalTops=new HashMap<>();
        Map<Long,Cell> architectureTops=new HashMap<>();
        Set<Long> occupied=new HashSet<>();
        Set<Long> naturalTreeCells=new HashSet<>();
        Set<Long> preArchitectureCells=new HashSet<>();
        Trees.Sink natural=(x,y,z,b)->addVoxel(naturalTops,occupied,x,y,z,b);
        Trees.Sink trees=(x,y,z,b)->{
            natural.set(x,y,z,b);
            if(!"minecraft:air".equals(b)) naturalTreeCells.add(voxelKey(x,y,z));
        };
        Trees.render(t,minX,minZ,maxX,maxZ,trees);
        GroundCover.render(t,minX,minZ,maxX,maxZ,natural);
        SurfaceDetails.render(t,minX,minZ,maxX,maxZ,natural);
        WaterCover.render(t,minX,minZ,maxX,maxZ,null,natural);

        Trees.Sink roads=(x,y,z,b)->addPreArchitectureVoxel(
                t,architectureTops,occupied,preArchitectureCells,naturalTreeCells,naturalTops,x,y,z,b);
        Trees.Sink rural=(x,y,z,b)->addRuralVoxel(
                architectureTops,occupied,preArchitectureCells,naturalTreeCells,naturalTops,x,y,z,b);
        Trees.Sink architecture=(x,y,z,b)->addArchitectureVoxel(
                t,architectureTops,occupied,naturalTops,naturalTreeCells,preArchitectureCells,false,x,y,z,b);
        Trees.Sink architectureWithTrees=(x,y,z,b)->addArchitectureVoxel(
                t,architectureTops,occupied,naturalTops,naturalTreeCells,preArchitectureCells,true,x,y,z,b);
        Trees.Sink conservative=(x,y,z,b)->addArchitectureVoxel(
                t,architectureTops,occupied,naturalTops,naturalTreeCells,preArchitectureCells,false,x,y,z,b);
        structures(t,minX,minZ,maxX,maxZ,roads,rural,architecture,architectureWithTrees,conservative);
        BufferedImage img=new BufferedImage(size,size,BufferedImage.TYPE_INT_RGB);
        BufferedImage architectureImg=new BufferedImage(size,size,BufferedImage.TYPE_INT_RGB);
        Column c=new Column();
        for(int pz=0;pz<size;pz++)for(int px=0;px<size;px++){
            int x=minX+px,z=minZ+pz;t.sample(x,z,c);
            int rgb=c.hasWater()?0x397fae:(c.sea?0x28577c:terrainColor(c.mcBiome));
            if(!c.sea && !c.hasWater()) {
                Column west=t.sample(x-1,z), east=t.sample(x+1,z), north=t.sample(x,z-1), south=t.sample(x,z+1);
                double dx=(east.surface-west.surface)*0.5;
                double dz=(south.surface-north.surface)*0.5;
                double light=hillshade(dx,dz,0.58,0.64,0.50);
                double altitude=Math.max(-0.10,Math.min(0.10,(c.surface-70)*0.0012));
                rgb=shade(rgb,Math.max(0.62,Math.min(1.30,light+altitude)));
            }
            long column=(((long)x)<<32)^(z&0xffffffffL);
            Cell naturalCell=naturalTops.get(column);
            if(naturalCell!=null)rgb=blockColor(naturalCell.block);
            Cell architectureCell=architectureTops.get(column);
            if(architectureCell!=null)rgb=blockColor(architectureCell.block);
            img.setRGB(px,pz,rgb);
            // Camada limpa de implantação: remove textura de terreno e vegetação para
            // avaliar somente a forma, o espaçamento e a conexão dos volumes construídos.
            int plan=0xe8e1d2;
            if(architectureCell!=null) plan=blockColor(architectureCell.block);
            architectureImg.setRGB(px,pz,plan);
        }
        Graphics2D g=img.createGraphics();
        g.setColor(new Color(0,0,0,180));g.fillRect(8,8,Math.min(size-16,220),30);
        g.setColor(Color.WHITE);g.setFont(new Font("SansSerif",Font.BOLD,16));
        g.drawString(l.name+" | "+architectureTops.size()+" colunas de arquitetura",16,29);g.dispose();
        ImageIO.write(img,"png",out.resolve(id+".png").toFile());
        ImageIO.write(architectureImg,"png",out.resolve(id+"-architecture.png").toFile());
        System.out.println(id+": "+architectureTops.size()+" colunas de arquitetura; "+naturalTops.size()+" colunas naturais; "+size+"x"+size);
    }
    private static void renderReliefOverview(VerdenTerrain t,Path out)throws Exception {
        // Visão continental em 800 m/pixel. Cada pixel agrega 5x5 amostras
        // distribuídas por toda a célula para filtrar ruído local e aliasing.
        int w=(t.width+1)/2,h=(t.height+1)/2;
        int[][] heights=new int[h][w];
        boolean[][] water=new boolean[h][w];
        Column c=new Column(), q=new Column();
        int[] offsets={-320,-160,0,160,320};
        for(int py=0;py<h;py++) for(int px=0;px<w;px++) {
            int x=(int)Math.round((px*2+0.5-t.ox)*t.bpp);
            int z=(int)Math.round((py*2+0.5-t.oy)*t.bpp);
            int sum=0,wet=0,count=0;
            for(int dx:offsets) for(int dz:offsets) {
                t.sample(x+dx,z+dz,q);
                sum+=q.surface;
                if(q.sea||q.hasWater()) wet++;
                count++;
            }
            heights[py][px]=Math.round((float)sum/count);
            water[py][px]=wet>=13;
        }
        BufferedImage img=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
        for(int py=0;py<h;py++) for(int px=0;px<w;px++) {
            int elevation=heights[py][px], rgb;
            if(water[py][px]) {
                int depth=Math.max(0,63-elevation);
                rgb=depth>35?0x173e61:depth>15?0x245b80:0x397fae;
            } else {
                rgb=hypsometricColor(elevation);
                int west=heights[py][Math.max(0,px-1)], east=heights[py][Math.min(w-1,px+1)];
                int north=heights[Math.max(0,py-1)][px], south=heights[Math.min(h-1,py+1)][px];
                double dx=(east-west)/1600.0, dz=(south-north)/1600.0;
                rgb=shade(rgb,hillshade(dx,dz,0.58,0.64,0.50));
            }
            img.setRGB(px,py,rgb);
        }
        ImageIO.write(img,"png",out.resolve("verden-relief-overview.png").toFile());
        System.out.println("verden-relief-overview: "+w+"x"+h+" a 800 m/pixel (amostragem 5x5 filtrada)");
    }
    private static int hypsometricColor(int y) {
        if(y<68)return 0xd8c58f;
        if(y<85)return blend(0x9fba78,0x78a968,(y-68)/17.0);
        if(y<115)return blend(0x78a968,0x638e58,(y-85)/30.0);
        if(y<150)return blend(0x638e58,0x82936a,(y-115)/35.0);
        if(y<185)return blend(0x82936a,0x92958c,(y-150)/35.0);
        if(y<220)return blend(0x92958c,0xb7bbb7,(y-185)/35.0);
        return blend(0xb7bbb7,0xe7ecee,Math.min(1.0,(y-220)/65.0));
    }
    private static int blend(int a,int b,double t) {
        t=Math.max(0,Math.min(1,t));
        int r=(int)(((a>>16)&255)*(1-t)+((b>>16)&255)*t);
        int g=(int)(((a>>8)&255)*(1-t)+((b>>8)&255)*t);
        int bl=(int)((a&255)*(1-t)+(b&255)*t);
        return (r<<16)|(g<<8)|bl;
    }
    /**
     * Hillshade com luz direcional fixa do noroeste. A normal do terreno é
     * calculada a partir dos gradientes X/Z, evitando a iluminação unilateral
     * antiga que confundia encostas norte-sul e leste-oeste.
     */
    private static double hillshade(double dx,double dz,double sunX,double sunY,double sunZ) {
        double nx=-dx, ny=-dz, nz=1.0;
        double nl=Math.sqrt(nx*nx+ny*ny+nz*nz);
        double sl=Math.sqrt(sunX*sunX+sunY*sunY+sunZ*sunZ);
        double dot=(nx*sunX+ny*sunY+nz*sunZ)/(nl*sl);
        return Math.max(0.70,Math.min(1.28,0.88+0.52*dot));
    }
    private static int shade(int rgb,double factor) {
        int r=(int)Math.max(0,Math.min(255,((rgb>>16)&255)*factor));
        int g=(int)Math.max(0,Math.min(255,((rgb>>8)&255)*factor));
        int b=(int)Math.max(0,Math.min(255,(rgb&255)*factor));
        return (r<<16)|(g<<8)|b;
    }
    private static int terrainColor(String biome){
        if(biome.contains("desert"))return 0xd9bd70;
        if(biome.contains("snow")||biome.contains("frozen"))return 0xdce5e8;
        if(biome.contains("ocean")||biome.contains("river"))return 0x397fae;
        if(biome.contains("forest")||biome.contains("jungle"))return 0x477b43;
        if(biome.contains("mountain")||biome.contains("peaks"))return 0x8d8c87;
        if(biome.contains("swamp"))return 0x536b4b;
        return 0x8bad62;
    }
    public static void main(String[] args)throws Exception{
        VerdenTerrain t=VerdenTerrain.loadFromDir(Path.of(args[0]));
        Path out=Path.of(args[1]);Files.createDirectories(out);
        String[][] targets={{"nagdaar","340"},{"porto_jord","320"},{"flerin","420"},{"veroogh","420"},
            {"montainezz","300"},{"geerd","220"},{"hyjnottir","220"},{"hejury","220"},{"okse","250"},
            {"verfaeg","220"},{"hjam","220"},{"jord","300"},{"rodi","240"},{"villaes","240"},{"intersecao_rios","260"},{"muzaloth","180"},{"templo_casthiel","180"},
            {"juttok","220"},{"oerr","220"},{"suttbahr","220"},{"grandeza","240"},{"cambehy","220"},{"torre_merlim","200"},
            {"minas_yettus","220"},{"maariz","260"},{"karamarraw","220"},{"xasof","220"},{"motry","220"},{"chronyth","240"},
            {"ost_sirener","240"},{"muros_terror","240"},{"floresta_brottus","220"},{"pantano_kapenge","220"},
            {"deserto_yettus","220"},{"koold","240"},{"lago_ged","220"},{"campos_verderinos","220"},
            {"caverna_orme","220"},{"andens_spids","240"},{"ilha_frajorn","220"}};
        for(String[] target:targets)render(t,target[0],Integer.parseInt(target[1]),out);
        renderReliefOverview(t,out);
    }
}
