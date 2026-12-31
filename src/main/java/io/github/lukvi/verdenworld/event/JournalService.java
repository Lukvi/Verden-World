package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.CharacterProgress;
import io.github.lukvi.verdenworld.core.FamePolicy;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.network.VerdenJournalPayload;
import io.github.lukvi.verdenworld.network.VerdenJournalRequestPayload;
import io.github.lukvi.verdenworld.player.ErrandState;
import io.github.lukvi.verdenworld.player.FameState;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.UUID;

/** Monta o diário do personagem a partir do progresso salvo no servidor. */
public final class JournalService {
    private JournalService() { }

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(VerdenJournalRequestPayload.ID, (payload, context) -> {
            if (payload.destination().startsWith(ABANDON)) abandon(context.player(), payload.destination());
            else if (payload.destination().equals(NEXT_TITLE)) nextTitle(context.player());
            else if (payload.destination().startsWith(BoardService.PREFIX))
                BoardService.handle(context.player(), payload.destination());
            else if (payload.destination().startsWith(RoadEncounterService.PREFIX))
                RoadEncounterService.buy(context.player(), payload.destination());
            else if (payload.destination().startsWith(CompanionService.PREFIX))
                CompanionService.handle(context.player(), payload.destination());
            else if (payload.destination().startsWith(RelationshipService.PREFIX))
                RelationshipService.handle(context.player(), payload.destination());
            else if (payload.destination().startsWith(PlayerSocialService.PREFIX))
                PlayerSocialService.handle(context.player(), payload.destination());
            else if (payload.destination().startsWith("loja:viagem"))
                VoyageService.handle(context.player(), payload.destination());
            else if (payload.destination().startsWith(ShopTradeService.PREFIX))
                ShopTradeService.handle(context.player(), payload.destination());
            else if (payload.destination().startsWith(CutsceneDirector.PREFIX))
                CutsceneDirector.handle(context.player(), payload.destination());
            else if (payload.destination().startsWith(CrimeService.PREFIX))
                CrimeService.handle(context.player(), payload.destination());
            else if (payload.destination().startsWith(PartyService.PREFIX))
                PartyService.handle(context.player(), payload.destination());
            else if (payload.destination().isEmpty()) send(context.player());
        });
    }

    /** Prefixo do pedido de desistência: o restante é o identificador de quem deu o encargo. */
    public static final String ABANDON = "desistir:";

    public static final String NEXT_TITLE = "titulo:proximo";

    private static void nextTitle(ServerPlayerEntity player) {
        FameState.get(player.getServerWorld()).cycleTitle(player.getUuid(),
                FamePolicy.unlocked(FameService.deeds(player)));
        send(player);
    }

    private static void abandon(ServerPlayerEntity player, String request) {
        if (request.equals(ABANDON + "loja")) {
            var jobs = io.github.lukvi.verdenworld.player.ShopJobState.get(player.getServerWorld());
            var worker = jobs.of(player.getUuid());
            if (worker.job != null && worker.job.delivery())
                ParcelService.take(player, ParcelService.shopKey(worker.origin));
            worker.job = null;
            jobs.markDirty();
            send(player);
            return;
        }
        try {
            UUID giver = UUID.fromString(request.substring(ABANDON.length()));
            ErrandState.Active errand = ErrandState.get(player.getServerWorld()).from(player.getUuid(), giver);
            if (errand != null) ParcelService.take(player, ParcelService.errandKey(errand));
            ErrandState.get(player.getServerWorld()).abandon(player.getUuid(), giver);
        } catch (IllegalArgumentException invalid) {
            return;
        }
        send(player);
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

        NbtList errands = new NbtList();
        StringBuilder targets = new StringBuilder();
        for (ErrandState.Active errand : ErrandState.get(player.getServerWorld()).active(player.getUuid())) {
            NbtCompound entry = new NbtCompound();
            entry.putString("text", QuestProgressService.describe(errand));
            entry.putString("giver", errand.giver().toString());
            errands.add(entry);
            targets.append(errand.destination()).append(',');
        }
        var worker = io.github.lukvi.verdenworld.player.ShopJobState.get(player.getServerWorld()).of(player.getUuid());
        if (worker.job != null) {
            NbtCompound entry = new NbtCompound();
            entry.putString("text", worker.job.delivery()
                    ? "Entregar encomenda de " + worker.originName + " em " + worker.job.destinationName()
                    : "Levar " + worker.job.count() + " × " + io.github.lukvi.verdenworld.core.JobPolicy
                            .itemName(worker.job.item()) + " a " + worker.originName);
            entry.putString("giver", "loja");
            errands.add(entry);
        }
        data.put("errands", errands);
        data.putString("targets", targets.toString());

        data.putString("discovered", String.join(",", progress.discoveredLocationIds(player.getUuid())));
        NbtCompound reputation = new NbtCompound();
        for (Location location : VerdenWorldMod.terrain().locations) {
            int value = progress.regionalReputation(player.getUuid(), location.region);
            if (value > 0) reputation.putInt(location.region, value);
        }
        data.put("reputation", reputation);
        data.putString("title", FameState.get(player.getServerWorld()).title(player.getUuid()));
        data.putString("titles", String.join(",", FamePolicy.unlocked(FameService.deeds(player))));
        NbtList homes = new NbtList();
        for (var property : io.github.lukvi.verdenworld.player.PropertyState.get(player.getServerWorld())
                .ownedBy(player.getUuid())) {
            Location at = VerdenWorldMod.terrain().byId.get(property.settlement());
            homes.add(net.minecraft.nbt.NbtString.of(property.kind() + " em "
                    + (at == null ? property.settlement() : at.name) + " (" + property.doorX() + ", "
                    + property.doorZ() + ")"));
        }
        data.put("homes", homes);
        ServerPlayNetworking.send(player, new VerdenJournalPayload(data));
    }
}
