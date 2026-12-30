package io.github.lukvi.verdenworld.core;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Terreno determinístico do continente de Verden. Sem dependências do Minecraft.
 * Mesma entrada (rasters em data/verden/maps) => mesmo mundo, sempre.
 * Unidades: 1 bloco = 1 m; X leste, Z sul; origem = Interseção dos Rios.
 */
public final class VerdenTerrain {
    public static final int SEA = 63, MIN_Y = -64, MAX_Y = 319;
    /** Compressão global do mapa: 25% menos distância entre regiões, mantendo estruturas em escala Minecraft. */
    /**
     * A enseada de Karamarraw: "uma pequena praia de areia fina e clara" na costa norte, de frente para
     * o continente. Devolve quantos blocos a encosta espera para começar a subir ali.
     */
    private double cove(int x, int z) {
        Location island = byId.get("karamarraw");
        if (island == null || z > island.z - 6000) return 0;
        return 38 * (1 - smooth((Math.abs(x - island.x) - 45) / 45.0));
    }

    /** Quanto o terreno pode subir por pixel do mapa terra adentro (cerca de 1 bloco a cada 2). */
    private static final double COAST_CLIMB = 150;
    public static final double WORLD_SCALE = 0.75;
    // ids de bioma (data/biomes.csv)
    public static final int OCEAN = 0, PLAINS = 1, MEADOW = 2, FOREST_BROTTUS = 3, FOREST_MORKE = 4, FOREST_GRON = 5,
            FOREST_KARTOFFEL = 6, FOREST_VERLAAF = 7, SWAMP = 8, MANGROVE = 9, DESERT = 10, BADLANDS = 11,
            SNOW_PLAINS = 12, SNOW_TAIGA = 13, MOUNTAIN = 14, JUNGLE = 15, SPARSE_JUNGLE = 16, TAIGA = 17, ICE_SPIKES = 18;

    public static final String MONTAINEZZ_BIOME = "verden_world:vale_montainezz";
    private static final int MONTAINEZZ_FLOOR = 165;

    private static final String BEDROCK = "minecraft:bedrock", DEEPSLATE = "minecraft:deepslate", STONE = "minecraft:stone";

    public final double bpp, ox, oy;
    public final int width, height;
    private final Raster1 sdf, hgt, rgh, bio, cld;
    private final Noise nz = new Noise(0x5645524445L);
    private final String[] mcBiome, topBlock, fillerBlock;
    public final List<Location> locations = new ArrayList<>();
    public final Map<String, Location> byId = new HashMap<>();
    private final List<River> rivers = new ArrayList<>();
    private final List<Lake> lakes = new ArrayList<>();
    private final boolean includePending;

    /** Nível da água onde os rios se encontram; igual ao da lagoa central. */
    private static final int CONFLUENCE_LEVEL = 74;

    // ------------------------------------------------------------------ carregamento
    public static VerdenTerrain loadFromClasspath() throws IOException {
        return load(n -> VerdenTerrain.class.getResourceAsStream("/verden_world/maps/" + n));
    }
    public static VerdenTerrain loadFromDir(Path dir) throws IOException {
        return load(n -> { try { return Files.newInputStream(dir.resolve(n)); } catch (IOException e) { return null; } });
    }
    public static VerdenTerrain load(Function<String, InputStream> open) throws IOException {
        return new VerdenTerrain(open, !"false".equals(System.getProperty("verden.pendingRivers", "true")));
    }

    private static List<String> lines(Function<String, InputStream> open, String name) throws IOException {
        try (InputStream in = open.apply(name)) {
            if (in == null) throw new IOException("recurso ausente: " + name);
            BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            List<String> out = new ArrayList<>(); String l;
            while ((l = r.readLine()) != null) { l = l.trim(); if (!l.isEmpty() && !l.startsWith("#")) out.add(l); }
            return out;
        }
    }
    private static Raster1 raster(Function<String, InputStream> open, String name) throws IOException {
        try (InputStream in = open.apply(name)) {
            if (in == null) throw new IOException("recurso ausente: " + name);
            return Raster1.load(in);
        }
    }

    private VerdenTerrain(Function<String, InputStream> open, boolean includePending) throws IOException {
        this.includePending = includePending;
        Map<String, String> meta = new HashMap<>();
        for (String l : lines(open, "meta.txt")) { String[] kv = l.split("=", 2); meta.put(kv[0], kv[1]); }
        bpp = Double.parseDouble(meta.get("blocks_per_px")) * WORLD_SCALE;
        ox = Double.parseDouble(meta.get("origin_px_x")); oy = Double.parseDouble(meta.get("origin_px_y"));
        sdf = raster(open, "sdf.png"); hgt = raster(open, "height.png"); rgh = raster(open, "rough.png");
        bio = raster(open, "biome.png"); cld = raster(open, "cold.png");
        width = sdf.w; height = sdf.h;
        int n = 32; mcBiome = new String[n]; topBlock = new String[n]; fillerBlock = new String[n];
        for (String l : lines(open, "biomes.csv")) {
            String[] p = l.split(",");
            if (p[0].equals("id")) continue;
            int id = Integer.parseInt(p[0]); mcBiome[id] = p[2]; topBlock[id] = p[3]; fillerBlock[id] = p[4];
        }
        for (String l : lines(open, "locations.txt")) {
            String[] p = l.split("\\|");
            Location loc = new Location(p[0], p[1], p[2], p[3], scaled(Integer.parseInt(p[4])), scaled(Integer.parseInt(p[5])),
                    scaled(Integer.parseInt(p[6])), scaled(Integer.parseInt(p[7])), p[8], p[9].equals("1"));
            locations.add(loc); byId.put(loc.id, loc);
        }
        for (String l : lines(open, "rivers.txt")) rivers.add(new River(l.split("\\|"), WORLD_SCALE));
        for (String l : lines(open, "lakes.txt")) { String[] p = l.split("\\|"); lakes.add(new Lake(p, WORLD_SCALE)); }
        for (River r : rivers) r.init(this);
        for (Location loc : locations) {   // platôs só onde o ponto está em terra firme
            if (loc.flatRadius <= 0) continue;
            double px = ox + loc.x / bpp, py = oy + loc.z / bpp;
            double t = (sdf.bilinear(px, py) - 32768) / 512.0;
            // Montainezz ocupa uma encosta alta: seu marcador cartográfico pode
            // cair sobre uma pequena faixa costeira. Nesse caso, procura-se o
            // primeiro terreno seco próximo para obter a cota, sem deslocar a cidade.
            if (t <= 0.0 && "cidade-montanha".equals(loc.kind)) {
                double bestDistance = Double.POSITIVE_INFINITY, bestX = px, bestY = py;
                for (int radius = 4; radius <= 96; radius += 4) {
                    for (int dx = -radius; dx <= radius; dx += 4)
                        for (int dz = -radius; dz <= radius; dz += 4) {
                            double distance = dx * dx + dz * dz;
                            if (distance >= bestDistance) continue;
                            double candidateX = px + dx, candidateY = py + dz;
                            double land = (sdf.bilinear(candidateX, candidateY) - 32768) / 512.0;
                            if (land > 0.05) {
                                bestDistance = distance;
                                bestX = candidateX;
                                bestY = candidateY;
                            }
                        }
                    if (bestDistance < Double.POSITIVE_INFINITY) break;
                }
                if (bestDistance < Double.POSITIVE_INFINITY) {
                    px = bestX;
                    py = bestY;
                    t = (sdf.bilinear(px, py) - 32768) / 512.0;
                }
            }
            double minimumLand = "cidade-montanha".equals(loc.kind) || "porto_jord".equals(loc.id) ? 0.0 : 1.0;
            if (t < minimumLand) continue;
            loc.targetY = (int) Math.max(66, Math.round(baseHeight(px, py)));
            // O vale de Montainezz fica abaixo do altiplano: sobra céu para as cordilheiras.
            if ("montainezz".equals(loc.id)) loc.targetY = Math.min(loc.targetY, MONTAINEZZ_FLOOR);
        }
    }

    private static int scaled(int value) { return (int) Math.round(value * WORLD_SCALE); }

    // ------------------------------------------------------------------ amostragem
    double baseHeight(double px, double py) { return hgt.bilinear(px, py) / 128.0 - 64.0; }
    private double mountainWeight(double px, double py) {
        double fx = px - 0.5, fy = py - 0.5;
        int x0 = (int) Math.floor(fx), y0 = (int) Math.floor(fy);
        double tx = fx - x0, ty = fy - y0;
        double a = (bio.raw(x0, y0) == MOUNTAIN ? 1.0 : 0.0) * (1 - tx)
                + (bio.raw(x0 + 1, y0) == MOUNTAIN ? 1.0 : 0.0) * tx;
        double b = (bio.raw(x0, y0 + 1) == MOUNTAIN ? 1.0 : 0.0) * (1 - tx)
                + (bio.raw(x0 + 1, y0 + 1) == MOUNTAIN ? 1.0 : 0.0) * tx;
        return smooth((a * (1 - ty) + b * ty - 0.08) / 0.84);
    }
    private static double smooth(double t) { t = t < 0 ? 0 : (t > 1 ? 1 : t); return t * t * (3 - 2 * t); }
    private static double lerp(double a, double b, double t) { return a + (b - a) * t; }

    public Column sample(int x, int z) { Column c = new Column(); sample(x, z, c); return c; }
    public int surfaceY(int x, int z) { return sample(x, z).surface; }

    public void sample(int x, int z, Column c) {
        double tx = x / WORLD_SCALE, tz = z / WORLD_SCALE;
        // deformação de domínio: costa e regiões ficam orgânicas, sem mudar a geografia (< 0,8 px = 320 m)
        double wx = 0.55 * nz.fbm(tx / 1700.0 + 11.3, tz / 1700.0 - 4.1, 3) + 0.14 * nz.noise(tx / 330.0, tz / 330.0 + 7.7);
        double wy = 0.55 * nz.fbm(tx / 1700.0 - 9.2, tz / 1700.0 + 2.8, 3) + 0.14 * nz.noise(tx / 330.0 + 3.1, tz / 330.0);
        double px = ox + x / bpp + wx, py = oy + z / bpp + wy;
        boolean inside = px >= 1 && py >= 1 && px < width - 1 && py < height - 1;
        double t = inside ? (sdf.bilinear(px, py) - 32768) / 512.0 : -63.0;
        double base = inside ? baseHeight(px, py) : 19.0;
        double rough = inside ? rgh.bilinear(px, py) / 2.0 : 4.0;
        int cls = inside ? bio.nearest(px, py) : 0;
        if (cls == 0 && t > 0 && inside) {            // vizinho de terra mais próximo (diferença de interpolação na costa)
            int[] d = {1, 0, -1, 0, 0, 1, 0, -1};
            cls = PLAINS;
            for (int i = 0; i < 8; i += 2) { int k = bio.raw((int) px + d[i], (int) py + d[i + 1]); if (k != 0) { cls = k; break; } }
        }
        double cold = inside ? cld.bilinear(px, py) / 255.0 : 0;
        c.coastPx = t; c.sea = t <= 0; c.river = false; c.lake = false; c.beach = false; c.flat = 0; c.water = Column.NO_WATER;

        // --- relevo
        double n = nz.fbm(tx / 900.0, tz / 900.0, 5);
        double r = nz.ridged(tx / 1400.0 + 50, tz / 1400.0 - 30, 5);
        double wr = smooth((rough - 35) / 50.0);
        double d = rough * ((1 - wr) * 0.5 * n + wr * (r * 1.15 - 0.3)) + 0.25 * rough * nz.fbm(tx / 220.0, tz / 220.0, 3)
                + 1.3 * nz.fbm(tx / 24.0, tz / 24.0, 2);
        if (cls == DESERT) {
            // Dunas longas e assimétricas: o domínio é deformado por ruído para evitar ondulações paralelas repetitivas.
            double warpX = tx + 260.0 * nz.noise(tx / 1200.0, tz / 1200.0);
            double warpZ = tz + 180.0 * nz.noise(tx / 1200.0 + 7.0, tz / 1200.0 - 11.0);
            double phase = (warpX * 0.8 + warpZ * 0.6) / 185.0 + 1.6 * nz.noise(tx / 950.0, tz / 950.0);
            double crest = 0.5 + 0.5 * Math.sin(phase);
            double dune = Math.pow(crest, 2.2);
            double secondary = nz.ridged(warpX / 430.0, warpZ / 560.0, 3);
            d += 7.5 * dune + 1.4 * (secondary - 0.5) + 0.9 * nz.fbm(tx / 85.0, tz / 85.0, 2);
        }
        // --- relevo regional em múltiplas escalas
        // O raster de altura preserva a geografia-base; esta camada dá volume onde o raster é suave.
        // Frequências longas formam elevações e vales contínuos, sem ruído bloco a bloco.
        double continental = nz.fbm(tx / 13500.0 + 17.0, tz / 13500.0 - 23.0, 3);
        double rolling = nz.fbm(tx / 3600.0 - 8.0, tz / 3600.0 + 14.0, 4);
        double ridgeField = nz.ridged(tx / 5600.0 + 41.0, tz / 5600.0 - 19.0, 4);
        double amplitude = cls == SWAMP || cls == MANGROVE ? 3.0
                : cls == DESERT || cls == BADLANDS ? 7.0
                : cls == PLAINS || cls == MEADOW || cls == SNOW_PLAINS ? 12.0 : 16.0;
        // Relevo de base contínuo: colinas largas e ondulações menores permanecem
        // presentes também na transição entre biomas, sem criar degraus na fronteira.
        amplitude += Math.max(0.0, rough - 24.0) * 0.075;
        double middleHills = nz.fbm(x / 1850.0 + 29.0, z / 1850.0 - 13.0, 3);
        double localHills = nz.fbm(x / 620.0 - 5.0, z / 620.0 + 31.0, 2);
        boolean forested = cls == FOREST_BROTTUS || cls == FOREST_MORKE || cls == FOREST_GRON
                || cls == FOREST_KARTOFFEL || cls == FOREST_VERLAAF || cls == TAIGA || cls == SNOW_TAIGA;
        // Florestas ganham lombas, pequenas ravinas e clareiras onduladas em escalas distintas.
        // A deformação é contínua e determinística; não altera rios nem os lagos cartografados.
        double forestRidges = forested ? (nz.ridged(x / 430.0 + 71.0, z / 430.0 - 37.0, 3) - 0.42) * 9.0 : 0.0;
        double forestHollows = forested ? nz.fbm(x / 155.0 + 9.0, z / 155.0 - 18.0, 2) * 3.5 : 0.0;
        double lowlandRelief = continental * (amplitude * 0.95) + rolling * (amplitude * 1.2)
                + middleHills * (cls == SWAMP || cls == MANGROVE ? 1.2 : forested ? 8.0 : 5.5)
                + localHills * (cls == SWAMP || cls == MANGROVE ? 0.7 : forested ? 3.5 : 2.0)
                + forestRidges + forestHollows
                + (ridgeField - 0.5) * Math.min(18.0, rough * 0.075);
        // A máscara categórica do bioma é suavizada por interpolação dos quatro
        // pixels vizinhos. Assim, cadeias montanhosas ganham base e perdem altura
        // gradualmente ao encontrar campos e florestas (1 px cartográfico = 400 m).
        double mountainWeight = inside ? mountainWeight(px, py) : 0.0;
        double mountainRelief = continental * 14.0 + (ridgeField - 0.40) * 78.0 + rolling * 14.0;
        double regionalRelief = lerp(lowlandRelief, mountainRelief, mountainWeight);
        double h = t > 0
                ? base + d * smooth(t / 4.0) + regionalRelief * smooth(t / 3.0)
                    + 7.0 * nz.fbm(tx / 15000.0 + 3, tz / 15000.0 - 8, 3) * smooth(t / 6.0) * (1 - wr)
                : base + d * 0.25;
        // A linha de costa é a do mapa: mar não vira terra seca, e a serra que chega à praia desce
        // em encosta até a água em vez de avançar sobre o mar.
        h = t <= 0 ? Math.min(h, SEA - 1) : Math.min(h, SEA + 1 + Math.max(0, t * COAST_CLIMB - cove(x, z)));

        // --- platôs das localidades
        if (t > 0) for (Location loc : locations) {
            if (loc.targetY == 0) continue;
            double dx = x - loc.x, dz = z - loc.z, reach = loc.flatRadius + loc.flatBlend;
            if (Math.abs(dx) > reach || Math.abs(dz) > reach) continue;
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist >= reach) continue;
            double w = 1 - smooth((dist - loc.flatRadius) / Math.max(1, loc.flatBlend));
            // Jord e o porto descem em praia até o mar, sem paredão na costa.
            if ("jord".equals(loc.id) || "porto_jord".equals(loc.id)) w *= smooth(t / 0.5);
            h = lerp(h, loc.targetY + 0.3 * nz.fbm(tx / 40.0, tz / 40.0, 2), w);
            if (w > c.flat) c.flat = w;
        }

        // --- relevo das capitais e das vilas
        if (t > 0) for (Location loc : locations) {
            boolean rock = loc.targetY > 0 && ("muzaloth".equals(loc.id) || "motry".equals(loc.id));
            boolean wild = "karamarraw".equals(loc.id) || "minas_yettus".equals(loc.id);
            if (!loc.isSettlement() && !rock && !wild) continue;
            double dx = x - loc.x, dz = z - loc.z;
            if (Math.abs(dx) > 1800 || Math.abs(dz) > 1800) continue;
            if (wild) {
                if (Math.abs(dx) < 420 && Math.abs(dz) < 420)
                    h = "karamarraw".equals(loc.id) ? CityRelief.karamarraw(dx, dz, h) : CityRelief.yettus(dx, dz, h);
                continue;
            }
            if (rock) {
                if (Math.abs(dx) < 320 && Math.abs(dz) < 320)
                    h = "motry".equals(loc.id) ? CityRelief.motry(dx, dz, h, loc.targetY)
                            : CityRelief.muzaloth(dx, dz, h, loc.targetY);
                continue;
            }
            h = "montainezz".equals(loc.id) && loc.targetY > 0
                    ? Math.min(CityRelief.montainezz(dx, dz, h, loc.targetY), SEA + 1 + t * COAST_CLIMB)
                    : CityRelief.apply(loc.id, dx, dz, h);
        }

        // --- rios
        double bestScore = 1e18; River br = null; double bs = 0, bd = 0, bhRef = 0, bw2 = 0, bbank = 0;
        // Perto da Interseção as margens ficam irregulares, abrem-se em várzea e os braços
        // compartilham o mesmo nível de água.
        double junction = smooth(1 - (Math.hypot(x, z) - 60) / 340);
        double rx = x, rz = z;
        if (junction > 0) {
            rx += junction * 24 * nz.fbm(x / 90.0 + 17.3, z / 90.0, 3);
            rz += junction * 24 * nz.fbm(x / 90.0, z / 90.0 + 41.7, 3);
        }
        if (t > -2) for (River rv : rivers) {
            if (rv.pending && !includePending) continue;
            if (x < rv.minX || x > rv.maxX || z < rv.minZ || z > rv.maxZ) continue;
            RiverHit hit = rv.nearest(rx, rz);
            double wm = 1 + 0.25 * nz.noise(tx / 500.0, tz / 500.0);
            double w2 = 0.5 * rv.width * wm, bank = Math.max(70 * WORLD_SCALE, rv.width * 1.1) + 110 * junction;
            if (hit.distance < w2 + bank) {
                double score = hit.distance / (w2 + bank);
                if (score < bestScore) { bestScore = score; br = rv; bs = hit.progress; bd = hit.distance; bw2 = w2; bbank = bank;
                    bhRef = baseHeight(ox + hit.x / bpp, oy + hit.z / bpp); }
            }
        }
        if (br != null) {
            double e = smooth(bs);
            double wl = Math.min(lerp(br.wl0, br.wl1, e), bhRef - 1.5);
            if (junction > 0) wl = lerp(wl, CONFLUENCE_LEVEL, junction);
            // Junto à foz o rio desce ao nível do mar, sem lâmina suspensa sobre a praia.
            int WL = (int) Math.floor(Math.max(SEA, Math.min(wl, SEA + Math.max(0, t) * COAST_CLIMB * 0.6)));
            if (bd < bw2) {
                double q = bd / bw2;
                h = Math.min(h, WL - 1 - Math.round(2.0 * (1 - q * q)));
                c.water = WL; c.river = true;
            } else {
                double u = smooth((bd - bw2) / bbank);
                double target = WL + 0.5 + (h - (WL + 0.5)) * u;
                h = Math.min(h, target);
                if (u < 0.35 && t > 0) h = Math.max(h, WL + 1);
            }
        }
        // --- lagos
        for (Lake lk : lakes) {
            double dx = (x - lk.x) / lk.rx, dz = (z - lk.z) / lk.rz;
            if (Math.abs(dx) > 1.3 || Math.abs(dz) > 1.3) continue;
            double q = Math.sqrt(dx * dx + dz * dz) * (1 + 0.10 * nz.fbm(tx / 2600.0 + lk.x * 0.001, tz / 2600.0, 2));
            if (q < 1) {
                h = Math.min(h, lk.level - 1 - Math.floor(7 * Math.pow(1 - q, 1.4)));
                c.water = Math.max(c.water == Column.NO_WATER ? lk.level : c.water, lk.level); c.lake = true;
            } else if (q < 1.22 && !c.river) {   // a borda do lago não fecha a foz dos rios
                double u = smooth((q - 1) / 0.22);
                h = Math.max(Math.min(h, lk.level + 0.5 + (h - (lk.level + 0.5)) * u), lk.level + 1);
            }
        }
        // --- poças de pântano
        if (t > 0 && (cls == SWAMP || cls == MANGROVE)) {
            double p = nz.fbm(tx / 110.0, tz / 110.0, 3);
            if (p > 0.18) { h = Math.min(h, SEA - 1 - Math.floor((p - 0.18) * 6)); c.water = Math.max(c.water == Column.NO_WATER ? SEA : c.water, SEA); }
        }
        // --- rio artificial de Flerin: leito entre cais de pedra
        Location flerin = byId.get("flerin");
        if (flerin != null && t > 0) {
            double dx = x - flerin.x;
            if (dx >= CityRelief.RIVER_FROM && dx <= CityRelief.RIVER_TO) {
                double off = Math.abs(z - flerin.z - CityRelief.riverZ(dx));
                if (off <= CityRelief.RIVER_HALF) {
                    int level = Math.max(SEA, (int) Math.round((double) flerin.targetY) - 1);
                    h = Math.min(h, level - 4);
                    c.water = level; c.river = true;
                } else if (off <= CityRelief.RIVER_HALF + 20) {
                    // Cais nivelado e margem suave onde o terreno é mais alto.
                    double u = Math.max(0, Math.min(1, (off - CityRelief.RIVER_HALF - CityRelief.QUAY) / 16));
                    h = lerp(flerin.targetY, h, u * u * (3 - 2 * u));
                }
            }
        }
        // --- o rio que corta Karamarraw em duas e despenca no mar, ao norte
        Location island = byId.get("karamarraw");
        if (island != null) {
            double dx = x - island.x, dz = z - island.z, off = IslandRiver.off(dx, dz);
            if (t > 0 && off < IslandRiver.REACH && dz < IslandRiver.SOURCE_Z + IslandRiver.DIKE) {
                h = IslandRiver.shape(off, dz, h);
                if (IslandRiver.water(off, dz)) { c.water = IslandRiver.LEVEL; c.river = true; }
            } else if (t <= 0 && IslandRiver.falls(off, dz, -t * 400 * WORLD_SCALE)) {
                c.water = IslandRiver.LEVEL; c.river = true;   // a queda, colada no penhasco
            }
        }
        int surface = (int) Math.round(h);
        surface = Math.max(MIN_Y + 8, Math.min(MAX_Y - 6, surface));
        if (surface < SEA && c.water == Column.NO_WATER) c.water = SEA;
        if (c.water != Column.NO_WATER && c.water <= surface) c.water = Column.NO_WATER;
        c.surface = surface; c.biomeClass = (t <= 0) ? OCEAN : cls;

        // --- bioma vanilla e blocos de superfície
        resolve(c, (int) Math.round(tx), (int) Math.round(tz), cold, cls, t, py);
        sunnyMontainezz(c, x, z);
    }

    private void resolve(Column c, int x, int z, double cold, int cls, double t, double py) {
        int s = c.surface;
        if (c.sea) {
            int depth = SEA - s; boolean frozen = cold > 0.5;
            if (frozen) c.mcBiome = depth >= 30 ? "minecraft:deep_frozen_ocean" : "minecraft:frozen_ocean";
            else c.mcBiome = depth >= 30 ? "minecraft:deep_ocean" : "minecraft:ocean";
            c.topBlock = depth < 22 ? "minecraft:sand" : ((nz.noise(x / 60.0, z / 60.0) > 0.2) ? "minecraft:clay" : "minecraft:gravel");
            c.fillerBlock = depth < 22 ? "minecraft:sand" : "minecraft:gravel"; c.fillerDepth = 3; return;
        }
        if (c.river && c.water != Column.NO_WATER && s < c.water) {
            c.mcBiome = cls == FOREST_VERLAAF ? mcBiome[cls] // riachos de Verlaaf continuam púrpuras
                    : cold > 0.5 ? "minecraft:frozen_river" : "minecraft:river";
            c.topBlock = nz.noise(x / 45.0, z / 45.0) > 0.1 ? "minecraft:gravel" : "minecraft:sand"; c.fillerBlock = "minecraft:sand"; c.fillerDepth = 3; return;
        }
        c.mcBiome = mcBiome[cls]; c.topBlock = topBlock[cls]; c.fillerBlock = fillerBlock[cls]; c.fillerDepth = 4;
        if (cls == MOUNTAIN) {
            c.mcBiome = s >= 230 ? "minecraft:jagged_peaks" : s >= 185 ? "minecraft:frozen_peaks" : s >= 140 ? "minecraft:snowy_slopes" : "minecraft:stony_peaks";
            boolean snow = s >= 205 || (s >= 160 && nz.noise(x / 17.0, z / 17.0) > 0.0);
            c.topBlock = snow ? "minecraft:snow_block" : STONE; c.fillerBlock = snow ? "minecraft:snow_block" : STONE; c.fillerDepth = 2;
        }
        boolean wet = c.lake || c.water != Column.NO_WATER;
        if (!wet && t < 2.0 && s <= SEA + 4 && cls != SWAMP && cls != MANGROVE && cls != DESERT && cls != BADLANDS && cls != MOUNTAIN) {
            c.beach = true; c.mcBiome = cold > 0.5 ? "minecraft:snowy_beach" : "minecraft:beach";
            c.topBlock = "minecraft:sand"; c.fillerBlock = "minecraft:sand"; c.fillerDepth = 3;
        }
        if (wet && !c.river) { c.topBlock = "minecraft:sand"; c.fillerBlock = "minecraft:sand"; c.fillerDepth = 3; }
        if (c.flat > 0.6 && (cls == DESERT)) { /* cidades do deserto mantêm areia compactada: sem mudança no v0.1 */ }
    }

    /**
     * Montainezz é ensolarada: o clima do vale e das encostas é mantido por magia, sem chuva nem
     * neve ({@link #MONTAINEZZ_BIOME}). O vale é verde, as encostas são de pedra clara e só os
     * cumes mais altos guardam neve.
     */
    private void sunnyMontainezz(Column c, int x, int z) {
        Location city = byId.get("montainezz");
        if (city == null || city.targetY == 0 || c.sea || c.river || c.lake || c.water != Column.NO_WATER) return;
        double wobble = 80 * nz.noise(x / 170.0, z / 170.0);
        if (Math.hypot(x - city.x, z - city.z) + wobble > 1500) return;
        c.mcBiome = MONTAINEZZ_BIOME;
        c.beach = false;
        double rise = c.surface - city.targetY + 9 * nz.noise(x / 23.0, z / 23.0);
        double patch = nz.fbm(x / 31.0 + 7, z / 31.0 - 3, 2);
        String top = rise >= 128 ? "minecraft:snow_block"
                : rise >= 88 ? (patch > 0.25 ? "minecraft:calcite" : patch < -0.3 ? "minecraft:andesite" : STONE)
                : rise >= 42 ? (patch > 0.1 ? STONE : patch < -0.35 ? "minecraft:coarse_dirt" : "minecraft:grass_block")
                : patch < -0.45 ? "minecraft:coarse_dirt" : "minecraft:grass_block";
        c.topBlock = top;
        c.fillerBlock = "minecraft:grass_block".equals(top) || "minecraft:coarse_dirt".equals(top) ? "minecraft:dirt" : STONE;
        c.fillerDepth = 2;
    }

    /** Bloco (id) em (x,y,z) dado a coluna amostrada. "minecraft:air" acima da superfície/água. */
    public String blockAt(Column c, int x, int y, int z) {
        if (y <= MIN_Y) return BEDROCK;
        if (y < MIN_Y + 5 && hash(x, y, z) % 5 >= (y - MIN_Y)) return BEDROCK;
        if (y > c.surface) return (c.water != Column.NO_WATER && y <= c.water) ? "minecraft:water" : "minecraft:air";
        int depth = c.surface - y;
        if (depth == 0) return c.topBlock;
        if (depth <= c.fillerDepth) {
            if (c.biomeClass == BADLANDS || "minecraft:terracotta".equals(c.fillerBlock)) return stripe(y);
            return c.fillerBlock;
        }
        if (y < 0 && (y < -8 || hash(x, y, z) % 9 < -y)) return DEEPSLATE;
        return STONE;
    }
    private static final String[] STRIPES = {"minecraft:terracotta", "minecraft:orange_terracotta", "minecraft:yellow_terracotta",
            "minecraft:terracotta", "minecraft:white_terracotta", "minecraft:brown_terracotta", "minecraft:red_terracotta"};
    private static String stripe(int y) { return STRIPES[((y / 2) % 7 + 7) % 7]; }
    private static int hash(int x, int y, int z) {
        int h = x * 374761393 + y * 668265263 + z * 1274126177; h = (h ^ (h >>> 13)) * 1274126177; return (h ^ (h >>> 16)) & 0x7fffffff;
    }

    /** Dados de um rio para ferramentas/visualização. */
    public static final class RiverInfo {
        public final String id, name, status; public final double width; public final double[] xs, zs; public final boolean pending;
        RiverInfo(River r) { id = r.id; name = r.name; status = r.status; width = r.width; xs = r.xs; zs = r.zs; pending = r.pending; }
    }
    public List<RiverInfo> riverInfos() { List<RiverInfo> o = new ArrayList<>(); for (River r : rivers) o.add(new RiverInfo(r)); return o; }

    /** Todos os ids de bioma vanilla que este terreno pode devolver (o BiomeSource precisa registrá-los de antemão). */
    public java.util.Set<String> allBiomeIds() {
        java.util.Set<String> o = new java.util.TreeSet<>();
        for (String b : mcBiome) if (b != null) o.add(b);
        o.add(MONTAINEZZ_BIOME);
        java.util.Collections.addAll(o, "minecraft:ocean", "minecraft:deep_ocean", "minecraft:frozen_ocean", "minecraft:deep_frozen_ocean",
                "minecraft:river", "minecraft:frozen_river", "minecraft:beach", "minecraft:snowy_beach", "minecraft:jagged_peaks",
                "minecraft:frozen_peaks", "minecraft:snowy_slopes", "minecraft:stony_peaks");
        return o;
    }

    // ------------------------------------------------------------------ consultas auxiliares
    public Location nearestLocation(int x, int z) {
        Location best = null; double bd = Double.MAX_VALUE;
        for (Location l : locations) { double dx = l.x - x, dz = l.z - z, d = dx * dx + dz * dz; if (d < bd) { bd = d; best = l; } }
        return best;
    }
    public String biomeName(int cls) { return mcBiome[cls]; }
    public double pixelX(int x) { return ox + x / bpp; }
    public double pixelY(int z) { return oy + z / bpp; }

    // ------------------------------------------------------------------ rios e lagos
    private static final class RiverHit {
        final double distance, progress, x, z;
        RiverHit(double distance, double progress, double x, double z) {
            this.distance = distance; this.progress = progress; this.x = x; this.z = z;
        }
    }

    private static final class River {
        final String id, name, status; final double width; final boolean pending;
        final double[] xs, zs, cum; final double total; double minX = 1e18, maxX = -1e18, minZ = 1e18, maxZ = -1e18;
        double wl0, wl1;
        River(String[] p, double scale) {
            id = p[0]; name = p[1]; status = p[2]; width = Double.parseDouble(p[3]) * scale; pending = status.equals("PENDENTE");
            String[] pts = p[4].split(";"); xs = new double[pts.length]; zs = new double[pts.length]; cum = new double[pts.length];
            for (int i = 0; i < pts.length; i++) { String[] xy = pts[i].split(","); xs[i] = Double.parseDouble(xy[0]) * scale; zs[i] = Double.parseDouble(xy[1]) * scale; }
            for (int i = 1; i < xs.length; i++) cum[i] = cum[i - 1] + Math.hypot(xs[i] - xs[i - 1], zs[i] - zs[i - 1]);
            total = cum[cum.length - 1];
            double m = width * 1.1 + 200 * WORLD_SCALE + width;
            for (int i = 0; i < xs.length; i++) { minX = Math.min(minX, xs[i] - m); maxX = Math.max(maxX, xs[i] + m); minZ = Math.min(minZ, zs[i] - m); maxZ = Math.max(maxZ, zs[i] + m); }
        }
        void init(VerdenTerrain t) {
            double hs = t.baseHeight(t.ox + xs[0] / t.bpp, t.oy + zs[0] / t.bpp);
            double he = t.baseHeight(t.ox + xs[xs.length - 1] / t.bpp, t.oy + zs[zs.length - 1] / t.bpp);
            wl1 = Math.max(SEA, he - 1.5); wl0 = Math.max(wl1, hs - 2.0);
        }
        RiverHit nearest(double x, double z) {
            double distance = Double.POSITIVE_INFINITY, progress = 0, nearestX = 0, nearestZ = 0;
            for (int i = 0; i + 1 < xs.length; i++) {
                double ax = xs[i], az = zs[i], bx = xs[i + 1] - ax, bz = zs[i + 1] - az;
                double lengthSquared = bx * bx + bz * bz;
                double u = lengthSquared == 0 ? 0 : ((x - ax) * bx + (z - az) * bz) / lengthSquared;
                u = u < 0 ? 0 : (u > 1 ? 1 : u);
                double cx = ax + u * bx, cz = az + u * bz, d = Math.hypot(x - cx, z - cz);
                if (d < distance) {
                    distance = d; nearestX = cx; nearestZ = cz;
                    progress = (cum[i] + u * Math.sqrt(lengthSquared)) / total;
                }
            }
            return new RiverHit(distance, progress, nearestX, nearestZ);
        }
    }
    private static final class Lake {
        final String id; final double x, z, rx, rz; final int level;
        Lake(String[] p, double scale) { id = p[0]; x = Double.parseDouble(p[1]) * scale; z = Double.parseDouble(p[2]) * scale; rx = Double.parseDouble(p[3]) * scale; rz = Double.parseDouble(p[4]) * scale; level = Integer.parseInt(p[5]); }
    }
}
