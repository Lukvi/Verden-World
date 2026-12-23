package io.github.lukvi.verdenworld.sim;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.sim.PlaceRegistry;
import io.github.lukvi.verdenworld.core.sim.SimConfig;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

/** Carrega configuração e registros. Arquivos em config/verden_world/ acrescentam ou substituem os do mod. */
public final class SimData {
    private static SimConfig config;
    private static PlaceRegistry registry;
    private SimData() { }

    public static SimConfig config() { return config; }
    public static PlaceRegistry registry() { return registry; }

    public static void load() {
        Path dir = FabricLoader.getInstance().getConfigDir();
        Properties p = new Properties();
        Path file = dir.resolve("verden_world.properties");
        try {
            if (Files.exists(file)) try (Reader r = Files.newBufferedReader(file)) { p.load(r); }
            else Files.writeString(file, "dias_por_mes=30\nmeses_por_ano=12\nano_inicial=1\nmoradores=true\nraio_moradores=80\n");
        } catch (IOException e) { VerdenWorldMod.LOG.warn("Configuração não lida: {}", e.toString()); }
        config = SimConfig.from(p);
        registry = new PlaceRegistry();
        registry.loadPlaces(resource("places.txt"));
        registry.loadPlaces(local(dir.resolve("verden_world/places.txt")));
        registry.loadResidents(resource("residents.txt"));
        registry.loadResidents(local(dir.resolve("verden_world/residents.txt")));
        registry.errors.forEach(VerdenWorldMod.LOG::warn);
    }
    private static List<String> resource(String name) {
        try (InputStream in = SimData.class.getResourceAsStream("/verden_world/sim/" + name)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
        } catch (IOException e) { throw new IllegalStateException("Falha ao ler " + name, e); }
    }
    private static List<String> local(Path p) {
        try { return Files.exists(p) ? Files.readAllLines(p) : List.of(); }
        catch (IOException e) { VerdenWorldMod.LOG.warn("Não li {}: {}", p, e.toString()); return List.of(); }
    }
}
