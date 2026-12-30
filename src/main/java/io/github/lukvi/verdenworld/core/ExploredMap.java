package io.github.lukvi.verdenworld.core;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * O que o jogador já viu, um ponto por bloco, em regiões de 256×256 gravadas numa pasta.
 * Zero quer dizer nunca visto. Usar de uma só linha de execução; a gravação roda em outra.
 */
public final class ExploredMap {
    public static final int SIDE = 256;
    private static final int CAPACITY = 200;

    public static final class Region {
        public final int[] colors = new int[SIDE * SIDE];
        /** Sobe a cada mudança, para quem desenha saber que precisa redesenhar. */
        public int version;
        private boolean dirty;
    }

    private final Path folder;
    private final Set<Long> onDisk = new HashSet<>();
    private final Map<Long, Region> loaded = new LinkedHashMap<>(64, 0.75F, true);
    /** Cópias ainda na fila de gravação; valem mais que o arquivo. */
    private final Map<Long, int[]> writing = new ConcurrentHashMap<>();
    private final ExecutorService writer = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "verden-mapa-gravacao");
        thread.setDaemon(true);
        return thread;
    });

    public ExploredMap(Path folder) {
        this.folder = folder;
        if (!Files.isDirectory(folder)) return;
        try (var files = Files.list(folder)) {
            files.forEach(file -> {
                String[] parts = file.getFileName().toString().split("[_.]");
                if (parts.length != 4 || !parts[0].equals("r") || !parts[3].equals("bin")) return;
                try {
                    onDisk.add(key(Integer.parseInt(parts[1]), Integer.parseInt(parts[2])));
                } catch (NumberFormatException ignored) {
                    // Arquivo estranho na pasta: fica de fora.
                }
            });
        } catch (IOException ignored) {
            // Sem listar, o histórico antigo só aparece quando o jogador voltar ao lugar.
        }
    }

    private static long key(int rx, int rz) { return (long) rx << 32 | rz & 0xFFFFFFFFL; }

    private Path file(long key) { return folder.resolve("r_" + (int) (key >> 32) + "_" + (int) key + ".bin"); }

    public boolean has(int rx, int rz) {
        long key = key(rx, rz);
        return loaded.containsKey(key) || onDisk.contains(key);
    }

    public boolean isLoaded(int rx, int rz) { return loaded.containsKey(key(rx, rz)); }

    /** A região, lida do disco se preciso; nula se nunca vista e {@code create} for falso. */
    public Region region(int rx, int rz, boolean create) {
        long key = key(rx, rz);
        Region region = loaded.get(key);
        if (region != null) return region;
        if (!create && !onDisk.contains(key)) return null;
        region = new Region();
        int[] pending = writing.get(key);
        if (pending != null) System.arraycopy(pending, 0, region.colors, 0, pending.length);
        else if (onDisk.contains(key)) read(file(key), region.colors);
        loaded.put(key, region);
        for (Iterator<Map.Entry<Long, Region>> old = loaded.entrySet().iterator();
             loaded.size() > CAPACITY && old.hasNext(); ) {
            var entry = old.next();
            if (entry.getValue().dirty) write(entry.getKey(), entry.getValue());
            old.remove();
        }
        return region;
    }

    public void set(int x, int z, int argb) {
        Region region = region(Math.floorDiv(x, SIDE), Math.floorDiv(z, SIDE), true);
        int at = Math.floorMod(x, SIDE) + Math.floorMod(z, SIDE) * SIDE;
        if (region.colors[at] == argb) return;
        region.colors[at] = argb;
        region.version++;
        region.dirty = true;
    }

    /** A cor vista nesse bloco, ou zero; não lê o disco. */
    public int peek(int x, int z) {
        Region region = loaded.get(key(Math.floorDiv(x, SIDE), Math.floorDiv(z, SIDE)));
        return region == null ? 0 : region.colors[Math.floorMod(x, SIDE) + Math.floorMod(z, SIDE) * SIDE];
    }

    public void save() {
        loaded.forEach((key, region) -> {
            if (region.dirty) write(key, region);
        });
    }

    /** Grava o que falta e espera terminar. */
    public void close() {
        save();
        writer.shutdown();
        try {
            writer.awaitTermination(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void write(long key, Region region) {
        region.dirty = false;
        onDisk.add(key);
        int[] copy = region.colors.clone();
        writing.put(key, copy);
        writer.execute(() -> {
            try {
                Files.createDirectories(folder);
                Path temp = folder.resolve("gravando.tmp");
                try (var out = new DataOutputStream(new GZIPOutputStream(Files.newOutputStream(temp)))) {
                    ByteBuffer bytes = ByteBuffer.allocate(copy.length * 4);
                    bytes.asIntBuffer().put(copy);
                    out.write(bytes.array());
                }
                Files.move(temp, file(key), StandardCopyOption.REPLACE_EXISTING);
                writing.remove(key, copy);
            } catch (IOException e) {
                // A cópia fica na memória e vale até a próxima gravação.
                System.err.println("Verden: não gravei o mapa explorado: " + e);
            }
        });
    }

    private static void read(Path file, int[] into) {
        byte[] bytes = new byte[into.length * 4];
        try (var in = new DataInputStream(new GZIPInputStream(Files.newInputStream(file)))) {
            in.readFully(bytes);
            ByteBuffer.wrap(bytes).asIntBuffer().get(into);
        } catch (IOException e) {
            System.err.println("Verden: região do mapa ilegível " + file + ": " + e);
        }
    }
}
