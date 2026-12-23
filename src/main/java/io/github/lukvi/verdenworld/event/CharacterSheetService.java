package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.RpgCanon;
import io.github.lukvi.verdenworld.network.VerdenCharacterSheetPayload;
import io.github.lukvi.verdenworld.network.VerdenCharacterSheetOpenPayload;
import io.github.lukvi.verdenworld.network.VerdenCharacterSheetSubmitPayload;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.world.VerdenCommands;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.Arrays;
import java.util.List;

/** Fluxo de criação e edição da ficha RPG, sempre validado no servidor. */
public final class CharacterSheetService {
    private CharacterSheetService() { }

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                server.execute(() -> {
                    ServerPlayerEntity player = handler.player;
                    PlayerProgressState state = PlayerProgressState.get(player.getServerWorld());
                    if (!state.hasCharacterSheet(player.getUuid())) {
                        ServerPlayNetworking.send(player, new VerdenCharacterSheetPayload(""));
                    }
                }));

        ServerPlayNetworking.registerGlobalReceiver(VerdenCharacterSheetOpenPayload.ID, (payload, context) ->
                context.server().execute(() -> openEditor(context.player())));

        ServerPlayNetworking.registerGlobalReceiver(VerdenCharacterSheetSubmitPayload.ID,
                (payload, context) -> context.server().execute(() -> save(context.player(), payload)));
    }

    private static void openEditor(ServerPlayerEntity player) {
        var sheet = PlayerProgressState.get(player.getServerWorld()).characterSheet(player.getUuid());
        StringBuilder data = new StringBuilder();
        data.append(sheet.getString("race")).append('|').append(sheet.getString("class"))
                .append('|').append(sheet.getString("subclass")).append('|');
        var skills = sheet.getCompound("professional_skills");
        int count = Math.min(3, Math.max(0, skills.getInt("skill_count")));
        for (int i = 0; i < count; i++) {
            if (i > 0) data.append(',');
            data.append(skills.getString("skill_" + i));
        }
        ServerPlayNetworking.send(player, new VerdenCharacterSheetPayload(data.toString()));
    }

    private static void save(ServerPlayerEntity player, VerdenCharacterSheetSubmitPayload payload) {
        // Limites defensivos antes de consultar o catálogo ou persistir dados enviados pelo cliente.
        if (payload.race() == null || payload.characterClass() == null || payload.subclass() == null
                || payload.skills() == null
                || payload.race().length() > 64 || payload.characterClass().length() > 64
                || payload.subclass().length() > 96 || payload.skills().length() > 512) {
            player.sendMessage(Text.literal("A ficha enviada é inválida ou excede os limites permitidos."), false);
            return;
        }
        RpgCanon canon = VerdenWorldMod.rpgCanon();
        if (canon.race(payload.race()) == null
                || canon.characterClass(payload.characterClass()) == null
                || !canon.hasSubclass(payload.characterClass(), payload.subclass())) {
            player.sendMessage(Text.literal("A ficha contém uma opção inválida. Confira raça, classe e subclasse."), false);
            return;
        }

        List<String> skills = payload.skills().isBlank() ? List.of()
                : Arrays.stream(payload.skills().split(","))
                        .map(String::trim).filter(skill -> !skill.isEmpty()).distinct().toList();
        if (skills.size() > 3 || skills.stream().anyMatch(skill -> !canon.skills().containsKey(skill))) {
            player.sendMessage(Text.literal("Escolha no máximo três perícias profissionais válidas."), false);
            return;
        }

        PlayerProgressState state = PlayerProgressState.get(player.getServerWorld());
        state.saveCharacterSheet(player.getUuid(), payload.race(), payload.characterClass(),
                payload.subclass(), skills);
        player.sendMessage(Text.literal("Sua ficha de Verden foi salva."), false);
        VerdenCommands.sendPanel(player);
    }
}
