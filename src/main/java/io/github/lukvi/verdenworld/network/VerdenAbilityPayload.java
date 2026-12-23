package io.github.lukvi.verdenworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Ações de aprendizado, equipamento e execução do repertório RPG. */
public record VerdenAbilityPayload(String action, String abilityId, int slot) implements CustomPayload {
    public static final Id<VerdenAbilityPayload> ID =
            new Id<>(Identifier.of("verden_world", "ability_action"));
    public static final PacketCodec<RegistryByteBuf, VerdenAbilityPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.STRING, VerdenAbilityPayload::action,
                    PacketCodecs.STRING, VerdenAbilityPayload::abilityId,
                    PacketCodecs.VAR_INT, VerdenAbilityPayload::slot,
                    VerdenAbilityPayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
