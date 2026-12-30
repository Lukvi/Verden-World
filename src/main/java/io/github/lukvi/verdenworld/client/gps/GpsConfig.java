package io.github.lukvi.verdenworld.client.gps;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Preferências do mapa e as marcas salvas de cada mundo, em config/verden_world_gps.json. */
final class GpsConfig {
    static final String[] MODES = {"Sempre", "Dinâmico", "Desligado"};
    static final String[] CORNERS = {"Inferior esquerdo", "Superior esquerdo", "Superior direito", "Inferior direito"};
    static final String[] SIZES = {"Pequeno", "Médio", "Grande"};
    static final int[] PIXELS = {84, 104, 128};
    static final double[] ZOOMS = {0.6, 1.2, 2.4, 4.8};

    static final class Mark {
        String name, dimension;
        int x, z;
        boolean death;

        Mark(String name, String dimension, int x, int z, boolean death) {
            this.name = name;
            this.dimension = dimension;
            this.x = x;
            this.z = z;
            this.death = death;
        }
    }

    int mode, corner, size = 1, zoom = 1;
    boolean round = true, rotate = true, trail = true, speedZoom = true, explored = true;
    boolean people = true, hostiles = true, animals = true, players = true, vehicles = true;
    Map<String, List<Mark>> marks = new HashMap<>();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static GpsConfig instance;

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("verden_world_gps.json"); }

    static GpsConfig get() {
        if (instance != null) return instance;
        try {
            if (Files.exists(file()))
                instance = GSON.fromJson(Files.readString(file(), StandardCharsets.UTF_8), GpsConfig.class);
        } catch (IOException | RuntimeException e) {
            VerdenWorldMod.LOG.warn("Não li as preferências do mapa", e);
        }
        if (instance == null) instance = new GpsConfig();
        if (instance.marks == null) instance.marks = new HashMap<>();
        instance.mode = Math.floorMod(instance.mode, MODES.length);
        instance.corner = Math.floorMod(instance.corner, CORNERS.length);
        instance.size = Math.floorMod(instance.size, SIZES.length);
        instance.zoom = Math.floorMod(instance.zoom, ZOOMS.length);
        return instance;
    }

    static void save() {
        try {
            Files.writeString(file(), GSON.toJson(get()), StandardCharsets.UTF_8);
        } catch (IOException e) {
            VerdenWorldMod.LOG.warn("Não salvei as preferências do mapa", e);
        }
    }

    static String worldKey() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.isInSingleplayer() && client.getServer() != null)
            return "solo:" + client.getServer().getSaveProperties().getLevelName();
        return client.getCurrentServerEntry() != null ? "servidor:" + client.getCurrentServerEntry().address : "outro";
    }

    /** As marcas deste mundo, de todas as dimensões. */
    static List<Mark> marks() { return get().marks.computeIfAbsent(worldKey(), k -> new ArrayList<>()); }

    static String dimension() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.world == null ? "" : client.world.getRegistryKey().getValue().toString();
    }

    static List<Mark> marksHere() {
        String here = dimension();
        return marks().stream().filter(m -> here.equals(m.dimension)).toList();
    }
}
