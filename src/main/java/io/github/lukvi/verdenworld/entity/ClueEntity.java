package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.event.MaarizBoss;
import net.minecraft.entity.EntityType;
import net.minecraft.server.world.ServerWorld;
import io.github.lukvi.verdenworld.event.MaarizSouls;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** Uma pista sobre quem move a estátua. Cada jogador guarda as que leu. */
public final class ClueEntity extends PathAwareEntity {
    public ClueEntity(EntityType<? extends ClueEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        if (getWorld().isClient) return ActionResult.SUCCESS;
        int clue = getType() == MaarizBoss.LETTER ? 1 : getType() == MaarizBoss.SHAVINGS ? 2 : 3;
        String text = switch (clue) {
            case 1 -> "Carta sem assinatura: \"A estátua só fala quando o capitão está na cidade.\"";
            case 2 -> "Limalha que ainda se mexe. Um operário riscou na bancada: \"Ele molda sem forja. Fogo ele não encara.\"";
            default -> "Diário de bordo: \"O capitão Maroon, de casaco azul, mira o trapiche do golfo. O metal o segue como cão.\"";
        };
        player.sendMessage(Text.literal(text), false);
        boolean fresh = !player.getCommandTags().contains(MaarizBoss.CLUE_TAG + clue);
        player.addCommandTag(MaarizBoss.CLUE_TAG + clue);
        if (fresh && getWorld() instanceof ServerWorld world) MaarizSouls.onClue(world, player, clue);
        int found = MaarizBoss.clues(player);
        player.sendMessage(Text.literal(found < 3 ? "Pistas sobre o verdadeiro governante: " + found + "/3"
                : "Agora você sabe: quem governa Maariz é Maroon. Procure-o no Golfo de Davy."), true);
        playSound(SoundEvents.ITEM_BOOK_PAGE_TURN, 1.0F, 1.0F);
        return ActionResult.SUCCESS;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return !source.isSourceCreativePlayer() && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }
}
