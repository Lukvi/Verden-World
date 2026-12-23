package io.github.lukvi.verdenworld.world;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.core.VerdenCalendar;
import io.github.lukvi.verdenworld.core.PlayerProgress;
import io.github.lukvi.verdenworld.core.SkillProgress;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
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
                .then(CommandManager.literal("list").executes(ctx -> list(ctx.getSource())))
                .then(CommandManager.literal("info")
                        .then(CommandManager.argument("local", StringArgumentType.word())
                                .suggests((ctx, b) -> CommandSource.suggestMatching(VerdenWorldMod.terrain().byId.keySet(), b))
                                .executes(ctx -> info(ctx.getSource(), StringArgumentType.getString(ctx, "local")))))
                .then(CommandManager.literal("where").executes(ctx -> where(ctx.getSource())))
                .then(CommandManager.literal("calendario").executes(ctx -> calendar(ctx.getSource())))
                .then(CommandManager.literal("habilidades").executes(ctx -> skills(ctx.getSource()))));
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

    private static int list(ServerCommandSource src) {
        VerdenTerrain t = VerdenWorldMod.terrain();
        StringBuilder sb = new StringBuilder("Localidades de Verden (").append(t.locations.size()).append("):\n");
        for (Location l : t.locations) {
            if (l.isCapital()) sb.append("★ ");
            sb.append(l.name).append(" [").append(l.id).append("] — ").append(l.region);
            if (l.pending) sb.append(" (posição pendente)");
            sb.append('\n');
        }
        src.sendFeedback(() -> Text.literal(sb.toString()), false);
        return t.locations.size();
    }

    private static int info(ServerCommandSource src, String id) {
        VerdenTerrain t = VerdenWorldMod.terrain();
        Location l = t.byId.get(id);
        if (l == null) {
            src.sendError(Text.literal("Local desconhecido: " + id + " (use /verden list)"));
            return 0;
        }
        Column c = t.sample(l.x, l.z);
        String type = l.isCapital() ? "Capital" : l.kind;
        String status = l.pending ? "Posição pendente de confirmação" : l.status;
        String message = l.name + " [" + l.id + "]\n"
                + "Tipo: " + type + " | Região: " + l.region + "\n"
                + "Coordenadas: X=" + l.x + " Z=" + l.z + " | Superfície: Y=" + c.surface + "\n"
                + "Bioma: " + c.mcBiome + " | " + status + "\n"
                + "Use /verden tp " + l.id + " para viajar até lá.";
        src.sendFeedback(() -> Text.literal(message), false);
        return 1;
    }


    private static int skills(ServerCommandSource src) throws CommandSyntaxException {
        ServerPlayerEntity player = src.getPlayerOrThrow();
        PlayerProgressState saved = PlayerProgressState.get(src.getWorld());
        PlayerProgress progress = saved.get(player.getUuid());
        StringBuilder message = new StringBuilder("Habilidades do personagem\\n");
        for (PlayerProgress.Skill skill : PlayerProgress.Skill.values()) {
            SkillProgress value = progress.skill(skill);
            message.append(skillName(skill)).append(" — nível ").append(value.level());
            if (value.isMaxLevel()) {
                message.append(" (máximo)");
            } else {
                message.append(" — ").append(value.experienceIntoLevel())
                        .append("/").append(value.experienceToNextLevel()).append(" XP");
            }
            message.append('\\n');
        }
        message.append("\\nÁreas descobertas: ").append(saved.exploration(player.getUuid()).discoveredAreas());
        message.append("\\nAldeões conhecidos: ").append(saved.knownVillagerCount(player.getUuid()));
        src.sendFeedback(() -> Text.literal(message.toString()), false);
        return progress.developedSkills();
    }

    private static String skillName(PlayerProgress.Skill skill) {
        return switch (skill) {
            case FARMING -> "Agricultura";
            case FORAGING -> "Coleta";
            case FISHING -> "Pesca";
            case COOKING -> "Culinária";
            case CRAFTING -> "Artesanato";
            case MINING -> "Mineração";
            case WOODCUTTING -> "Silvicultura";
            case ANIMAL_CARE -> "Cuidado de animais";
            case EXPLORATION -> "Exploração";
            case SOCIAL -> "Socialização";
        };
    }

    private static int calendar(ServerCommandSource src) {
        VerdenCalendar.Date date = VerdenCalendar.atWorldTicks(src.getWorld().getTime());
        VerdenCalendar.ClockTime time = VerdenCalendar.atDayTicks(src.getWorld().getTimeOfDay());
        String message = "Calendário de Verden\n"
                + "Mês " + date.monthNumber() + ", dia " + date.dayOfMonth() + " — " + time.formatted() + "\n"
                + "Dia " + date.dayOfWorld() + " desde a criação deste mundo.";
        src.sendFeedback(() -> Text.literal(message), false);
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
