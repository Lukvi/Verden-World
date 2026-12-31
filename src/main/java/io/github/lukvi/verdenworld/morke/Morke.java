package io.github.lukvi.verdenworld.morke;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.MorkeCave;
import io.github.lukvi.verdenworld.entity.MorkeistEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

public final class Morke {
    public static final EntityType<MorkeistEntity> ACOLYTE = type("morke_acolito");
    public static final EntityType<MorkeistEntity> CONJURER = type("morke_conjurador");
    public static final EntityType<MorkeistEntity> GUARDIAN = type("morke_guardiao");
    public static final EntityType<MorkeistEntity> FARK = type("fark");
    private static Item scythe;

    private Morke() { }

    private static EntityType<MorkeistEntity> type(String name) {
        return EntityType.Builder.<MorkeistEntity>create(MorkeistEntity::new, SpawnGroup.MONSTER)
                .dimensions(0.6F, 1.95F).maxTrackingRange(10).build("verden_world:" + name);
    }

    public static void register() {
        entity("morke_acolito", ACOLYTE, 24, 4, 0.30);
        entity("morke_conjurador", CONJURER, 20, 2, 0.26);
        entity("morke_guardiao", GUARDIAN, 50, 7, 0.24);
        entity("fark", FARK, 220, 9, 0.29);
        scythe = new SwordItem(ToolMaterials.NETHERITE, new Item.Settings()
                .attributeModifiers(SwordItem.createAttributeModifiers(ToolMaterials.NETHERITE, 4, -2.8F)));
        Registry.register(Registries.ITEM, VerdenWorldMod.id("foice_fark"), scythe);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> entries.add(scythe));
        for (String name : new String[] {"runa_morke_azul", "runa_morke_roxa"}) {
            Block rune = new Block(AbstractBlock.Settings.create().strength(3.0F, 6.0F).luminance(state -> 7)
                    .sounds(BlockSoundGroup.STONE));
            Registry.register(Registries.BLOCK, VerdenWorldMod.id(name), rune);
            Registry.register(Registries.ITEM, VerdenWorldMod.id(name), new BlockItem(rune, new Item.Settings()));
        }
        ServerTickEvents.END_WORLD_TICK.register(Morke::tick);
    }

    private static void entity(String name, EntityType<MorkeistEntity> type, double health, double damage, double speed) {
        Registry.register(Registries.ENTITY_TYPE, VerdenWorldMod.id(name), type);
        FabricDefaultAttributeRegistry.register(type, HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, health).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, damage)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, speed).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 20));
    }

    /** Lembra quando a seita foi reunida; ela volta três dias de jogo depois. */
    private static final class Gathered extends PersistentState {
        long at = -1;

        @Override
        public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
            nbt.putLong("at", at);
            return nbt;
        }
    }

    private static void tick(ServerWorld world) {
        if (world.getRegistryKey() != World.OVERWORLD || world.getTime() % 40 != 0 || world.getPlayers().isEmpty()) return;
        Location site = VerdenWorldMod.terrain().byId.get(MorkeCave.SITE);
        if (site == null || world.getPlayers().stream().noneMatch(p ->
                !p.isSpectator() && Math.hypot(p.getX() - site.x, p.getZ() - site.z) < 48)) return;
        Gathered state = world.getPersistentStateManager().getOrCreate(new PersistentState.Type<>(Gathered::new,
                (nbt, lookup) -> {
                    Gathered loaded = new Gathered();
                    loaded.at = nbt.getLong("at");
                    return loaded;
                }, null), "verden_morke");
        if (state.at >= 0 && world.getTime() - state.at < 72000) return;
        int floor = MorkeCave.floor(VerdenWorldMod.terrain());
        BlockPos center = new BlockPos(site.x, floor, site.z);
        // Só depois da caverna gerada e das entidades carregadas; mundos antigos ficam como estão.
        if (!world.shouldTickEntity(center) || !world.getBlockState(center.add(-1, 2, -3)).isOf(
                net.minecraft.block.Blocks.CRYING_OBSIDIAN)) return;
        spawn(world, FARK, center.add(-1, 2, -5), new ItemStack(scythe));
        for (int[] p : new int[][] {{-8, -3}, {6, -3}, {-1, 5}})
            spawn(world, CONJURER, center.add(p[0], 0, p[1]), new ItemStack(Items.BLAZE_ROD));
        for (int[] p : new int[][] {{-6, 4}, {4, 4}, {7, -8}, {-9, -8}, {-18, -3}, {-28, -2}})
            spawn(world, ACOLYTE, center.add(p[0], 0, p[1]), new ItemStack(Items.IRON_SWORD));
        for (int[] p : new int[][] {{-3, 8}, {1, 8}})
            spawn(world, GUARDIAN, center.add(p[0], 0, p[1]), new ItemStack(Items.IRON_AXE));
        state.at = world.getTime();
        state.markDirty();
    }

    private static void spawn(ServerWorld world, EntityType<MorkeistEntity> type, BlockPos at, ItemStack weapon) {
        MorkeistEntity mob = type.create(world);
        if (mob == null) return;
        mob.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
        mob.equipStack(EquipmentSlot.MAINHAND, weapon);
        mob.setEquipmentDropChance(EquipmentSlot.MAINHAND, 0);
        mob.setPersistent();
        world.spawnEntity(mob);
    }
}
