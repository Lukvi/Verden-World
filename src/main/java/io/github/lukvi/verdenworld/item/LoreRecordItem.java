package io.github.lukvi.verdenworld.item;

import io.github.lukvi.verdenworld.event.AbilityService;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** Relíquia de leitura: registra a descoberta sem destruir o artefato. */
public final class LoreRecordItem extends Item {
    private final String recordId;

    public LoreRecordItem(String recordId, Settings settings) {
        super(settings);
        this.recordId = recordId;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) return TypedActionResult.success(stack, true);
        if (user instanceof ServerPlayerEntity player) {
            PlayerProgressState state = PlayerProgressState.get(player.getServerWorld());
            boolean firstDiscovery = state.discoverLore(player.getUuid(), recordId);
            String title = switch (recordId) {
                case "casthiel_tablet_first" -> "Tabuleta de Casthiel: primeiro registro";
                case "casthiel_tablet_second" -> "Tabuleta de Casthiel: continuação";
                case "enchanted_notebook" -> "Caderno Enfeitiçado";
                case "rishnuu_grimoire" -> "Grimório de Rishnuu";
                case "casthiel_relic_heart" -> "Vestígio de Casthiel — Registro";
                case "silver_heart_pendant" -> "Pingente do Coração Prateado";
                case "virtuosa_record" -> "Registro de A Virtuosa";
                case "lumina_record" -> "Registro de Lumina";
                case "vindheed_manuscript" -> "Manuscrito: Vindheed, Corte da Ventania";
                case "konge_sealed_letter" -> "Carta Selada de Konge";
                default -> "Relíquia desconhecida";
            };
            if (firstDiscovery) {
                player.sendMessage(Text.literal("Nova descoberta catalogada: " + title)
                        .formatted(net.minecraft.util.Formatting.GOLD), true);
                player.getServerWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                        net.minecraft.sound.SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                        net.minecraft.sound.SoundCategory.PLAYERS, 0.8F, 0.85F);
                player.getServerWorld().spawnParticles(net.minecraft.particle.ParticleTypes.ENCHANT,
                        player.getX(), player.getBodyY(0.65), player.getZ(),
                        18, 0.35, 0.45, 0.35, 0.35);
            } else {
                player.sendMessage(Text.literal("Esta relíquia já consta no seu Caderno de Descobertas."),
                        true);
            }
            AbilityService.sendAbilityState(player);
        }
        return TypedActionResult.success(stack, false);
    }
}
