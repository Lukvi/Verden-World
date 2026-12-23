package io.github.lukvi.verdenworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Compra ou venda unitária iniciada na aba Mundo do painel central. */
public record MarketTradePayload(String action, String itemId) implements CustomPayload {
    public static final Id<MarketTradePayload> ID =
            new Id<>(Identifier.of("verden_world", "market_trade"));
    public static final PacketCodec<RegistryByteBuf, MarketTradePayload> CODEC =
            PacketCodec.tuple(PacketCodecs.STRING, MarketTradePayload::action,
                    PacketCodecs.STRING, MarketTradePayload::itemId, MarketTradePayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
