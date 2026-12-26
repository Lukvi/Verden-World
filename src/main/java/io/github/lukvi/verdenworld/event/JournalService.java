package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.CharacterProgress;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.network.VerdenJournalPayload;
import io.github.lukvi.verdenworld.network.VerdenJournalRequestPayload;
import io.github.lukvi.verdenworld.player.ErrandState;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/** Monta o diário do personagem a partir do progresso salvo no servidor. */
public final class JournalService {
    private JournalService() { }

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(VerdenJournalRequestPayload.ID, (payload, context) -> {
            if (payload.destination().isEmpty()) send(context.player());
            else FastTravelService.travel(context.player(), payload.destination());
        });
    }

    private static void send(ServerPlayerEntity player) {
        PlayerProgressState progress = PlayerProgressState.get(player.getServerWorld());
        NbtCompound data = new NbtCompound();
        NbtCompound sheet = progress.characterSheet(player.getUuid());
        data.putString("race", sheet.getString("race"));
        data.putString("class", sheet.getString("class"));
        data.putString("subclass", sheet.getString("subclass"));

        CharacterProgress character = progress.characterProgress(player.getUuid());
        data.putString("level", character.level().toString());
        data.putString("points", character.availablePoints().toString());
        data.putString("xp", character.experienceIntoLevel() + " / " + character.experienceRequiredForLevel());
        data.putDouble("xp_ratio", character.progressToNextLevel());

        ErrandState.Active errand = ErrandState.get(player.getServerWorld()).active(player.getUuid());
        if (errand != null) {
            Location where = VerdenWorldMod.terrain().byId.get(errand.settlement());
            data.putString("errand", "Levar " + errand.amount() + " × "
                    + Registries.ITEM.get(Identifier.of(errand.itemId())).getName().getString()
                    + " a " + (where == null ? errand.settlement() : where.name)
                    + " (" + errand.monters() + " Mønters)");
        }

        data.putString("discovered", String.join(",", progress.discoveredLocationIds(player.getUuid())));
        NbtCompound reputation = new NbtCompound();
        for (Location location : VerdenWorldMod.terrain().locations) {
            int value = progress.regionalReputation(player.getUuid(), location.region);
            if (value > 0) reputation.putInt(location.region, value);
        }
        data.put("reputation", reputation);
        ServerPlayNetworking.send(player, new VerdenJournalPayload(data));
    }
}
