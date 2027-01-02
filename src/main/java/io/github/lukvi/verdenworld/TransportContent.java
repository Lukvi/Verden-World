package io.github.lukvi.verdenworld;

import io.github.lukvi.verdenworld.entity.CaravanCamelEntity;
import io.github.lukvi.verdenworld.entity.VerdenRidingCamelEntity;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.passive.CamelEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Blocos de estrada. Andar sobre eles é um pouco mais rápido. */
public final class TransportContent {
    /** Preço, em Mønters, para ficar com um camelo de caravana. Vem selado. */
    public static final int CAMEL_PRICE = 12;
    public static final EntityType<VerdenRidingCamelEntity> RIDING_CAMEL = Registry.register(Registries.ENTITY_TYPE,
            VerdenWorldMod.id("riding_camel"), EntityType.Builder
                    .<VerdenRidingCamelEntity>create(VerdenRidingCamelEntity::new, SpawnGroup.CREATURE)
                    .dimensions(1.7F, 2.375F).build("verden_world:riding_camel"));

    private TransportContent() { }

    public static void register() {
        add("estrada_pavimento");
        add("estrada_sulco");
        FabricDefaultAttributeRegistry.register(RIDING_CAMEL, CamelEntity.createCamelAttributes());
        UseEntityCallback.EVENT.register((player, world, hand, target, hit) -> {
            // Negocia-se mostrando as moedas: clique no camelo com Mønters na mão.
            if (world.isClient || player.isSpectator() || !(target instanceof CaravanCamelEntity camel)
                    || !player.getStackInHand(hand).isOf(VerdenWorldMod.MONTER)) return ActionResult.PASS;
            return buy((ServerWorld) world, player, camel) ? ActionResult.SUCCESS : ActionResult.FAIL;
        });
    }

    private static boolean buy(ServerWorld world, PlayerEntity player, CaravanCamelEntity camel) {
        boolean free = player.getAbilities().creativeMode;
        if (!free && player.getInventory().count(VerdenWorldMod.MONTER) < CAMEL_PRICE) {
            player.sendMessage(Text.literal("O camelo custa " + CAMEL_PRICE + " Mønters."), true);
            return false;
        }
        VerdenRidingCamelEntity mount = RIDING_CAMEL.create(world);
        if (mount == null) return false;
        mount.refreshPositionAndAngles(camel.getX(), camel.getY(), camel.getZ(), camel.getYaw(), 0);
        mount.setTame(true);
        mount.saddle(new ItemStack(Items.SADDLE), SoundCategory.NEUTRAL);
        if (!world.spawnEntity(mount)) return false;
        camel.discard();
        player.sendMessage(Text.literal("O camelo é seu. Clique nele para montar."), false);
        if (!free) {
            player.getInventory().remove(stack -> stack.isOf(VerdenWorldMod.MONTER), CAMEL_PRICE,
                    player.playerScreenHandler.getCraftingInput());
        }
        return true;
    }

    private static void add(String name) {
        Block block = Registry.register(Registries.BLOCK, VerdenWorldMod.id(name),
                new Block(AbstractBlock.Settings.copy(Blocks.COBBLESTONE).velocityMultiplier(1.1F)));
        Item item = Registry.register(Registries.ITEM, VerdenWorldMod.id(name),
                new BlockItem(block, new Item.Settings()));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.BUILDING_BLOCKS).register(entries -> entries.add(item));
    }
}
