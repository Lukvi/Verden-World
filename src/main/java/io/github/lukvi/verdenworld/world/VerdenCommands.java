package io.github.lukvi.verdenworld.world;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.core.sim.CharacterProfile;
import io.github.lukvi.verdenworld.core.sim.GameCalendar;
import io.github.lukvi.verdenworld.core.sim.LifeProgress;
import io.github.lukvi.verdenworld.core.sim.LifeSkill;
import io.github.lukvi.verdenworld.core.sim.Place;
import io.github.lukvi.verdenworld.core.sim.Resident;
import io.github.lukvi.verdenworld.sim.Characters;
import io.github.lukvi.verdenworld.sim.SimData;
import io.github.lukvi.verdenworld.sim.SimState;
import io.github.lukvi.verdenworld.sim.LifeProgressState;
import net.minecraft.command.CommandSource;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

/** Ferramentas de validação da geografia: /verden tp <local>, /verden list, /verden where. */
public final class VerdenCommands {
    private VerdenCommands() { }

    public static void register(CommandDispatcher<ServerCommandSource> d) {
        d.register(CommandManager.literal("verden")
                .then(CommandManager.literal("tp").requires(s -> s.hasPermissionLevel(2))
                        .then(CommandManager.argument("local", StringArgumentType.word())
                                .suggests((ctx, b) -> CommandSource.suggestMatching(VerdenWorldMod.terrain().byId.keySet(), b))
                                .executes(ctx -> tp(ctx.getSource(), StringArgumentType.getString(ctx, "local")))))
                .then(CommandManager.literal("data").executes(ctx -> date(ctx.getSource())))
                .then(CommandManager.literal("habilidades").executes(ctx -> skills(ctx.getSource())))
                .then(CommandManager.literal("lugares").executes(ctx -> places(ctx.getSource())))
                .then(CommandManager.literal("moradores").executes(ctx -> residents(ctx.getSource())))
                .then(CommandManager.literal("personagem").executes(ctx -> character(ctx.getSource()))
                        .then(CommandManager.literal("refazer").requires(s -> s.hasPermissionLevel(2)).executes(ctx -> redo(ctx.getSource()))))
                .then(CommandManager.literal("list").executes(ctx -> list(ctx.getSource())))
                .then(CommandManager.literal("where").executes(ctx -> where(ctx.getSource()))));
    }

    private static int tp(ServerCommandSource src, String id) {
        VerdenTerrain t = VerdenWorldMod.terrain();
        Location l = t.byId.get(id);
        if (l == null) { src.sendError(Text.literal("Local desconhecido: " + id + " (use /verden list)")); return 0; }
        try {
            ServerPlayerEntity p = src.getPlayerOrThrow();
            ServerWorld w = src.getServer().getOverworld();
            Column c = t.sample(l.x, l.z);
            int y = Math.max(c.surface, c.hasWater() ? c.water : c.surface) + 3;
            p.teleport(w, l.x + 0.5, y, l.z + 0.5, p.getYaw(), p.getPitch());
            src.sendFeedback(() -> Text.literal(l.name + " (" + l.x + ", " + l.z + ")" + (l.pending ? "  [posição pendente de confirmação]" : "")), false);
            return 1;
        } catch (Exception e) { src.sendError(Text.literal("Apenas jogadores podem usar /verden tp")); return 0; }
    }

    private static int say(ServerCommandSource src, String text) {
        src.sendFeedback(() -> Text.literal(text), false);
        return 1;
    }

    private static int date(ServerCommandSource src) {
        return say(src, SimData.config().calendar().at(src.getServer().getOverworld().getTimeOfDay()).toString());
    }

    private static int places(ServerCommandSource src) {
        Location f = VerdenWorldMod.terrain().byId.get("flerin");
        StringBuilder sb = new StringBuilder("Lugares de Flerin (posições provisórias):");
        for (Place p : SimData.registry().places())
            if (p.locality().equals("flerin")) sb.append("\n - ").append(p.name()).append(": X=").append(f.x + p.dx()).append(" Z=").append(f.z + p.dz());
        return say(src, sb.toString());
    }

    private static int residents(ServerCommandSource src) {
        double hour = GameCalendar.hourOf(src.getServer().getOverworld().getTimeOfDay());
        StringBuilder sb = new StringBuilder("Habitantes agora:");
        for (Resident r : SimData.registry().residents()) {
            Resident.State s = r.stateAt(hour, SimData.registry());
            sb.append("\n - ").append(r.name()).append(s.walking() ? ": indo para " : ": em ").append(s.destination().name());
        }
        return say(src, sb.toString());
    }

    private static int skills(ServerCommandSource src) {
        ServerPlayerEntity player = src.getPlayer();
        if (player == null) return say(src, "Apenas jogadores têm habilidades.");
        if (!Characters.isVerden(src.getServer())) return say(src, "As habilidades cotidianas só estão disponíveis em mundos de Verden.");
        LifeProgress progress = LifeProgressState.of(src.getServer()).progress(player.getUuid());
        StringBuilder sb = new StringBuilder("Atividades cotidianas — progresso");
        for (LifeSkill skill : LifeSkill.values()) {
            sb.append("\\n - ").append(skill.displayName()).append(": nível ").append(progress.level(skill))
                    .append(" (").append(progress.experience(skill)).append(" XP; ")
                    .append(progress.experienceToNextLevel(skill)).append(" XP para o próximo nível)");
        }
        return say(src, sb.toString());
    }

    private static int character(ServerCommandSource src) {
        ServerPlayerEntity p = src.getPlayer();
        if (p == null) return say(src, "Apenas jogadores têm personagem.");
        CharacterProfile c = SimState.of(src.getServer()).character(p.getUuid());
        if (c != null) return say(src, c.describe());
        Characters.openCreator(p);
        return 1;
    }

    private static int redo(ServerCommandSource src) {
        ServerPlayerEntity p = src.getPlayer();
        if (p == null) return say(src, "Apenas jogadores têm personagem.");
        SimState.of(src.getServer()).removeCharacter(p.getUuid());
        Characters.openCreator(p);
        return 1;
    }

    private static int list(ServerCommandSource src) {
        StringBuilder sb = new StringBuilder("Locais: ");
        for (Location l : VerdenWorldMod.terrain().locations) sb.append(l.id).append(", ");
        src.sendFeedback(() -> Text.literal(sb.toString()), false);
        return 1;
    }

    private static int where(ServerCommandSource src) {
        VerdenTerrain t = VerdenWorldMod.terrain();
        int x = (int) Math.floor(src.getPosition().x), z = (int) Math.floor(src.getPosition().z);
        Column c = t.sample(x, z); Location n = t.nearestLocation(x, z);
        double km = Math.hypot(n.x - x, n.z - z) / 1000.0;
        src.sendFeedback(() -> Text.literal(String.format("Bioma: %s | Região mais próxima: %s (%s), a %.1f km | X=%d Z=%d (origem: Interseção dos Rios)", c.mcBiome, n.name, n.region, km, x, z)), false);
        return 1;
    }
}
