package io.github.lukvi.verdenworld.world;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.brigadier.CommandDispatcher;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.sim.CharacterProfile;
import io.github.lukvi.verdenworld.core.sim.GameCalendar;
import io.github.lukvi.verdenworld.core.sim.LifeProgress;
import io.github.lukvi.verdenworld.core.sim.LifeSkill;
import io.github.lukvi.verdenworld.sim.Characters;
import io.github.lukvi.verdenworld.sim.LifeProgressState;
import io.github.lukvi.verdenworld.sim.Payloads;
import io.github.lukvi.verdenworld.sim.SimData;
import io.github.lukvi.verdenworld.sim.SimState;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/** Um único comando abre o painel central de Verden. As ferramentas são acessadas pela interface. */
public final class VerdenCommands {
    private VerdenCommands() { }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("verden").executes(ctx -> openDashboard(ctx.getSource())));
    }

    private static int openDashboard(ServerCommandSource source) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) {
            source.sendError(Text.literal("O painel de Verden só pode ser aberto por um jogador."));
            return 0;
        }
        if (!Characters.isVerden(source.getServer())) {
            source.sendError(Text.literal("Este painel só está disponível em mundos de Verden."));
            return 0;
        }

        JsonObject data = new JsonObject();
        CharacterProfile character = SimState.of(source.getServer()).character(player.getUuid());
        data.addProperty("hasCharacter", character != null);
        data.addProperty("character", character == null ? "Personagem ainda não criado." : character.describe());
        data.addProperty("date", SimData.config().calendar().at(source.getServer().getOverworld().getTimeOfDay()).toString());
        data.addProperty("dimension", player.getWorld().getRegistryKey().getValue().toString());
        data.addProperty("x", (int) Math.floor(player.getX()));
        data.addProperty("y", (int) Math.floor(player.getY()));
        data.addProperty("z", (int) Math.floor(player.getZ()));

        Location nearest = VerdenWorldMod.terrain().nearestLocation((int) player.getX(), (int) player.getZ());
        data.addProperty("place", nearest.name);
        data.addProperty("region", nearest.region);

        LifeProgress progress = LifeProgressState.of(source.getServer()).progress(player.getUuid());
        JsonArray skills = new JsonArray();
        for (LifeSkill skill : LifeSkill.values()) {
            JsonObject item = new JsonObject();
            item.addProperty("id", skill.name());
            item.addProperty("name", skill.displayName());
            item.addProperty("level", progress.level(skill));
            item.addProperty("xp", progress.experience(skill));
            item.addProperty("next", progress.experienceToNextLevel(skill));
            skills.add(item);
        }
        data.add("skills", skills);

        ServerPlayNetworking.send(player, new Payloads.OpenDashboard(data.toString()));
        return 1;
    }
}
