package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.core.FamePolicy;
import io.github.lukvi.verdenworld.core.RivalPolicy;
import io.github.lukvi.verdenworld.network.VerdenChroniclePayload;
import io.github.lukvi.verdenworld.player.FameState;
import io.github.lukvi.verdenworld.player.RivalState;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

/** Escreve e entrega a Crônica: o pregoeiro a abre para quem perguntar. */
public final class ChronicleService {
    private ChronicleService() { }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> dispatcher.register(
                CommandManager.literal("verden_cronica").requires(source -> source.hasPermissionLevel(2))
                        .executes(context -> {
                            open(context.getSource().getPlayerOrThrow());
                            return 1;
                        })));
    }

    /** Uma linha nova no que se conta sobre o jogador. */
    static void note(ServerWorld world, ServerPlayerEntity player, String text) {
        RivalState.get(world).log(player.getUuid(), "Dia " + (world.getTimeOfDay() / 24000L + 1) + ": " + text);
    }

    static void open(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        FameState fame = FameState.get(world);
        RivalState rivals = RivalState.get(world);
        FamePolicy.Deeds deeds = fame.deeds(player.getUuid(), 0);

        NbtCompound data = new NbtCompound();
        data.putString("name", player.getName().getString());
        data.putString("title", fame.title(player.getUuid()));
        NbtList feats = new NbtList();
        feat(feats, "Ladrões apanhados", deeds.thieves());
        feat(feats, "Duelos vencidos", deeds.duels());
        feat(feats, "Torneios vencidos", deeds.tourneys());
        feat(feats, "Crianças achadas", deeds.children());
        feat(feats, "Encargos feitos", deeds.errands());
        feat(feats, "Caçadas", deeds.hunts());
        feat(feats, "Entregas", deeds.deliveries());
        data.put("feats", feats);

        NbtList people = new NbtList();
        NbtCompound rival = rivals.sheet(player.getUuid(), "duel");
        if (rival.getInt("won") + rival.getInt("lost") > 0) person(people, rival, "Rival", false);
        NbtCompound thief = rivals.sheet(player.getUuid(), "thief");
        if (thief.getInt("won") + thief.getInt("lost") > 0) person(people, thief, "Ladrão", true);
        for (String friend : rivals.friends(player.getUuid())) {
            NbtCompound entry = new NbtCompound();
            entry.putString("name", friend);
            entry.putString("role", "Amigo");
            people.add(entry);
        }
        data.put("people", people);

        NbtList entries = new NbtList();
        rivals.entries(player.getUuid()).forEach(line -> entries.add(NbtString.of(line)));
        data.put("entries", entries);
        ServerPlayNetworking.send(player, new VerdenChroniclePayload(data));
    }

    private static void feat(NbtList list, String label, int count) {
        NbtCompound feat = new NbtCompound();
        feat.putString("label", label);
        feat.putInt("count", count);
        list.add(feat);
    }

    private static void person(NbtList list, NbtCompound sheet, String role, boolean thief) {
        NbtCompound entry = new NbtCompound();
        entry.putString("name", RivalPolicy.known(sheet.getString("name"), thief, sheet.getInt("lost"),
                sheet.getInt("face")));
        entry.putString("role", role);
        entry.putInt("won", sheet.getInt("won"));
        entry.putInt("lost", sheet.getInt("lost"));
        list.add(entry);
    }
}
