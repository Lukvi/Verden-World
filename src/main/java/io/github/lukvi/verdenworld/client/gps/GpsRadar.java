package io.github.lukvi.verdenworld.client.gps;

import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.MerchantEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.mob.WaterCreatureEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.registry.Registries;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Quem está por perto, separado por tipo, para o radar do minimapa e do mapa grande. */
final class GpsRadar {
    enum Type {
        PERSON("Habitante", 0xFF66D9FF), GUARD("Guarda", 0xFF4C7BFF), MERCHANT("Comerciante", 0xFFFFCC4D),
        HOSTILE("Hostil", 0xFFFF4A3D), ANIMAL("Animal", 0xFF8FD36A), PLAYER("Jogador", 0xFFFFFFFF),
        VEHICLE("Veículo", 0xFFC58BFF);

        final String label;
        final int color;

        Type(String label, int color) {
            this.label = label;
            this.color = color;
        }
    }

    record Blip(Entity entity, Type type) {
        String name() { return entity.getDisplayName().getString(); }
    }

    private GpsRadar() { }

    /** Nulo para o que não aparece no radar (itens, efeitos, móveis). */
    static Type type(Entity e) {
        String path = Registries.ENTITY_TYPE.getId(e.getType()).getPath();
        if (e instanceof PlayerEntity) return Type.PLAYER;
        if (e instanceof BoatEntity || e instanceof AbstractMinecartEntity || path.contains("carriage")
                || path.contains("cart") || path.contains("ship") || path.contains("boat") || path.contains("vessel"))
            return Type.VEHICLE;
        if (!(e instanceof LivingEntity) || path.equals("armor_stand") || path.contains("seat")
                || path.contains("decor") || path.contains("effect")) return null;
        if (e instanceof Monster) return Type.HOSTILE;
        String profile = e instanceof VerdenResidentEntity resident ? resident.getProfileId() : "";
        String role = (path + " " + profile + " " + e.getDisplayName().getString()).toLowerCase(Locale.ROOT);
        if (role.contains("guard") || role.contains("patrol") || role.contains("guarda")) return Type.GUARD;
        if (role.contains("merchant") || role.contains("vendor") || role.contains("vendedor")
                || role.contains("mercador") || role.contains("taverneir")) return Type.MERCHANT;
        if (e instanceof VerdenResidentEntity || e instanceof MerchantEntity) return Type.PERSON;
        if (e instanceof PassiveEntity || e instanceof WaterCreatureEntity) return Type.ANIMAL;
        return Registries.ENTITY_TYPE.getId(e.getType()).getNamespace().equals("verden_world")
                ? Type.PERSON : Type.ANIMAL;
    }

    private static boolean shown(Type type) {
        GpsConfig config = GpsConfig.get();
        return switch (type) {
            case PERSON, GUARD, MERCHANT -> config.people;
            case HOSTILE -> config.hostiles;
            case ANIMAL -> config.animals;
            case PLAYER -> config.players;
            case VEHICLE -> config.vehicles;
        };
    }

    /** Só o que o jogo já carregou em volta do jogador. */
    static List<Blip> scan() {
        MinecraftClient client = MinecraftClient.getInstance();
        // Classificar todo mundo a cada quadro pesa em cidade cheia; dez vezes por segundo basta.
        long now = System.currentTimeMillis();
        if (client.world == scanned && now - scannedAt < 100) return last;
        scanned = client.world;
        scannedAt = now;
        last = read(client);
        return last;
    }

    private static Object scanned;
    private static long scannedAt;
    private static List<Blip> last = List.of();

    private static List<Blip> read(MinecraftClient client) {
        List<Blip> blips = new ArrayList<>();
        if (client.world == null || client.player == null) return blips;
        for (Entity e : client.world.getEntities()) {
            if (e == client.player || !e.isAlive() || e.isInvisible()) continue;
            Type type = type(e);
            if (type != null && shown(type)) blips.add(new Blip(e, type));
        }
        return blips;
    }

    /** Ponto do radar; a setinha diz se está acima ou abaixo. */
    static void dot(DrawContext context, int x, int y, Type type, double above) {
        int r = type == Type.ANIMAL ? 1 : 2;
        context.fill(x - r - 1, y - r, x + r + 2, y + r + 1, GpsUi.INK);
        context.fill(x - r, y - r - 1, x + r + 1, y + r + 2, GpsUi.INK);
        context.fill(x - r, y - r, x + r + 1, y + r + 1, type.color);
        if (Math.abs(above) < 5) return;
        int step = above > 0 ? -1 : 1, base = y + step * (r + 4);
        context.fill(x - 1, base, x + 2, base + 1, type.color);
        context.fill(x, base + step, x + 1, base + step + 1, type.color);
    }
}
