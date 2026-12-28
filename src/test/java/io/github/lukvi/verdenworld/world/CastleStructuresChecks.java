package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** Caminha pelos castelos como um jogador caminharia e confere que os cômodos são alcançáveis. */
public final class CastleStructuresChecks {
    private static final int BIAS = 4096;

    public static void main(String[] args) throws Exception {
        VerdenTerrain t = VerdenTerrain.loadFromDir(Path.of(args[0]));
        for (CastleStructures.Site site : CastleStructures.SITES) {
            Location at = t.byId.get(site.location());
            check(at != null, "castelo sem localidade: " + site.location());
            int cx = at.x + site.dx(), cz = at.z + site.dz(), base = t.sample(cx, cz).surface + 1;
            Map<Long, String> blocks = new HashMap<>();
            CastleStructures.render(t, cx - site.halfX(), cz - site.halfZ(), cx + site.halfX(), cz + site.halfZ(),
                    (x, y, z, id) -> blocks.put(pack(x - cx, y - base, z - cz), id));
            check(CastleStructures.reserved(t, cx, cz), "área não reservada: " + site.name());
            Set<Long> seen = walk(site, blocks, CastleStructures.chambers(t, site));
            court(site, blocks, seen, CastleStructures.posts(t, site), cx, base, cz);
        }
        System.out.println("CastleStructuresChecks: ok");
    }

    private static long pack(int x, int y, int z) {
        return ((long) (x + BIAS) << 40) | ((long) (y + BIAS) << 20) | (z + BIAS);
    }

    private static boolean passable(Map<Long, String> blocks, int x, int y, int z) {
        String id = blocks.get(pack(x, y, z));
        if (id == null) return y > 3;
        return id.equals("minecraft:air") || id.endsWith("_carpet") || id.contains("lantern[") || id.contains("chain")
                || id.contains("candle") || id.contains("banner");
    }

    private static Set<Long> walk(CastleStructures.Site site, Map<Long, String> blocks,
                             java.util.List<CastleStructures.Chamber> chambers) {
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        Set<Long> seen = new java.util.HashSet<>();
        // Começa do lado de fora, diante do portão sul.
        int startZ = site.halfZ();
        for (int y = 0; y < 16 && queue.isEmpty(); y++)
            if (stands(blocks, 0, y, startZ)) add(queue, seen, 0, y, startZ);
        check(!queue.isEmpty(), "sem entrada em " + site.name());
        while (!queue.isEmpty()) {
            int[] p = queue.poll();
            for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int x = p[0] + d[0], z = p[2] + d[1];
                if (Math.abs(x) > site.halfX() || Math.abs(z) > site.halfZ()) continue;
                for (int y = p[1] + 1; y >= p[1] - 3; y--) {
                    if (y > p[1] && !passable(blocks, p[0], p[1] + 2, p[2])) continue;
                    if (stands(blocks, x, y, z)) add(queue, seen, x, y, z);
                }
            }
        }
        // Todo cômodo precisa ser alcançável a pé, a partir do portão.
        StringBuilder closed = new StringBuilder();
        int floor = 0;
        for (CastleStructures.Chamber c : chambers) {
            boolean inside = false;
            for (int x = c.x0(); x <= c.x1() && !inside; x++)
                for (int z = c.z0(); z <= c.z1() && !inside; z++)
                    inside = seen.contains(pack(x, c.y(), z));
            if (!inside) closed.append("\n    ").append(c.name()).append(" (y ").append(c.y()).append(')');
        }
        if (!closed.isEmpty()) System.out.println("  " + site.name() + " sem acesso:" + closed);
        check(chambers.size() >= 20, "poucos cômodos em " + site.name() + ": " + chambers.size());
        check(closed.isEmpty(), "cômodos inacessíveis em " + site.name());
        System.out.println("  " + site.name() + ": " + chambers.size() + " cômodos alcançáveis");

        // Todo baú precisa ter um lugar alcançável ao lado.
        int chests = 0, reached = 0;
        StringBuilder missing = new StringBuilder();
        for (Map.Entry<Long, String> e : blocks.entrySet()) {
            if (!e.getValue().startsWith("minecraft:chest")) continue;
            chests++;
            int x = (int) (e.getKey() >> 40) - BIAS, y = (int) ((e.getKey() >> 20) & 0xfffff) - BIAS;
            int z = (int) (e.getKey() & 0xfffff) - BIAS;
            boolean near = false;
            for (int dx = -2; dx <= 2; dx++) for (int dy = -1; dy <= 1; dy++) for (int dz = -2; dz <= 2; dz++)
                near |= seen.contains(pack(x + dx, y + dy, z + dz));
            if (near) reached++;
            else missing.append(" (").append(x).append(',').append(y).append(',').append(z).append(')');
        }
        check(chests >= 5, "poucos baús em " + site.name() + ": " + chests);
        check(reached == chests, "baús inalcançáveis em " + site.name() + ":" + missing);
        System.out.println("  " + site.name() + ": " + seen.size() + " posições, " + chests + " baús alcançáveis");
        return seen;
    }

    /** Todo membro da corte fica de pé, num lugar a que o jogador consegue chegar. */
    private static void court(CastleStructures.Site site, Map<Long, String> blocks, Set<Long> seen,
                              java.util.List<CastleStructures.Post> posts, int cx, int base, int cz) {
        StringBuilder bad = new StringBuilder();
        Set<String> spots = new java.util.HashSet<>();
        for (CastleStructures.Post p : posts) {
            int x = p.x() - cx, y = p.y() - base, z = p.z() - cz;
            boolean near = false;
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++)
                near |= seen.contains(pack(x + dx, y, z + dz)) || seen.contains(pack(x + dx, y - 1, z + dz));
            if (!stands(blocks, x, y, z) || !near || !spots.add(x + "," + y + "," + z))
                bad.append("\n    ").append(p.profile()).append(' ').append(x).append(',').append(y).append(',').append(z)
                        .append(near ? "" : " (longe do caminho)").append(" pés=").append(blocks.get(pack(x, y, z)))
                        .append(" chão=").append(blocks.get(pack(x, y - 1, z)));
        }
        check(posts.size() >= 8, "corte pequena em " + site.name());
        check(bad.isEmpty(), "postos ruins em " + site.name() + ":" + bad);
        System.out.println("  " + site.name() + ": " + posts.size() + " postos da corte");
    }

    private static boolean stands(Map<Long, String> blocks, int x, int y, int z) {
        return passable(blocks, x, y, z) && passable(blocks, x, y + 1, z) && !passable(blocks, x, y - 1, z);
    }

    private static void add(ArrayDeque<int[]> queue, Set<Long> seen, int x, int y, int z) {
        if (seen.add(pack(x, y, z))) queue.add(new int[]{x, y, z});
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
