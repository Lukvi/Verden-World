package io.github.lukvi.verdenworld.morke;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.MorkeCave;
import io.github.lukvi.verdenworld.entity.CrowEntity;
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
    public static final EntityType<MorkeistEntity> SHADOW = type("morke_sombra");
    public static final EntityType<CrowEntity> CROW = EntityType.Builder.<CrowEntity>create(CrowEntity::new,
            SpawnGroup.MONSTER).dimensions(0.6F, 0.6F).maxTrackingRange(10).build("verden_world:morke_corvo");
    private static Item scythe;

    private static Item cloak, crown;
    private static final String HERO = "verden_heroi_mork";
    private static final String[] WHISPERS = {"…Mörk vê…", "…a coroa pesa menos se você ajoelhar…",
            "…eles não saíram pela porta…", "…Fark te esperava…"};

    public static boolean disguised(net.minecraft.entity.LivingEntity entity) {
        return entity.getEquippedStack(EquipmentSlot.HEAD).isOf(crown)
                && entity.getEquippedStack(EquipmentSlot.CHEST).isOf(cloak);
    }

    /** A notícia corre: quem derrubou Fark é pago na próxima cidade em que entrar. */
    public static void fallen(java.util.Collection<net.minecraft.server.network.ServerPlayerEntity> players) {
        for (var player : players) {
            player.addCommandTag(HERO);
            player.sendMessage(net.minecraft.text.Text.literal("Leve a notícia a uma cidade."), false);
        }
    }

    private static void reward(net.minecraft.server.network.ServerPlayerEntity player) {
        if (!player.getCommandTags().contains(HERO)) return;
        for (Location town : VerdenWorldMod.terrain().locations) {
            if (town.pending || !town.isSettlement()
                    || Math.hypot(player.getX() - town.x, player.getZ() - town.z) > 120) continue;
            player.removeCommandTag(HERO);
            player.getInventory().offerOrDrop(new ItemStack(VerdenWorldMod.MONTER, 64));
            player.getInventory().offerOrDrop(new ItemStack(VerdenWorldMod.MONTER, 64));
            player.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                    net.minecraft.entity.effect.StatusEffects.HERO_OF_THE_VILLAGE, 12000));
            player.sendMessage(net.minecraft.text.Text.literal("A seita de Mörk caiu! A cidade paga 128 Mønters.")
                    .formatted(net.minecraft.util.Formatting.GOLD), false);
            return;
        }
    }

    private static BlockPos sealPos(Location site, int index) {
        int[] at = MorkeCave.SEALS[index];
        return new BlockPos(site.x + at[0], MorkeCave.floor(VerdenWorldMod.terrain()) + at[1], site.z + at[2]);
    }

    private static void light(ServerWorld world, Location site, int index) {
        BlockPos pos = sealPos(site, index);
        world.setBlockState(pos, Registries.BLOCK.get(VerdenWorldMod.id("runa_morke_roxa")).getDefaultState());
        world.playSound(null, pos, net.minecraft.sound.SoundEvents.BLOCK_BEACON_ACTIVATE,
                net.minecraft.sound.SoundCategory.BLOCKS, 1.0F, 0.6F);
        var lit = Registries.BLOCK.get(VerdenWorldMod.id("runa_morke_roxa"));
        for (int i = 0; i < 3; i++) if (!world.getBlockState(sealPos(site, i)).isOf(lit)) return;
        int floor = MorkeCave.floor(VerdenWorldMod.terrain());
        for (int x = -2; x <= 1; x++)
            for (int y = 0; y < 5; y++)
                world.removeBlock(new BlockPos(site.x + x, floor + y, site.z + 10), false);
        world.playSound(null, sealPos(site, 0), net.minecraft.sound.SoundEvents.BLOCK_IRON_DOOR_OPEN,
                net.minecraft.sound.SoundCategory.BLOCKS, 3.0F, 0.4F);
    }

    /** Chamado quando uma magia é lançada: acende o selo do mesmo elemento que estiver perto. */
    public static void onCast(net.minecraft.server.network.ServerPlayerEntity player, String school) {
        Location site = VerdenWorldMod.terrain().byId.get(MorkeCave.SITE);
        if (site == null) return;
        String element = io.github.lukvi.verdenworld.core.SpellCombos.element(school);
        String[] elements = {"fire", "ice", "storm"};
        ServerWorld world = player.getServerWorld();
        for (int i = 0; i < 3; i++)
            if (elements[i].equals(element) && player.getBlockPos().isWithinDistance(sealPos(site, i), 7.0)
                    && world.getBlockState(sealPos(site, i)).isOf(
                            Registries.BLOCK.get(VerdenWorldMod.id(MorkeCave.SEAL_IDS[i])))) light(world, site, i);
    }

    /** Sem magia, uma oferenda do elemento também serve. */
    private static net.minecraft.util.ActionResult offer(net.minecraft.entity.player.PlayerEntity player, World world,
            net.minecraft.util.Hand hand, net.minecraft.util.hit.BlockHitResult hit) {
        String id = Registries.BLOCK.getId(world.getBlockState(hit.getBlockPos()).getBlock()).getPath();
        for (int i = 0; i < 3; i++) {
            if (!id.equals(MorkeCave.SEAL_IDS[i])) continue;
            ItemStack held = player.getStackInHand(hand);
            boolean fits = i == 0 ? held.isOf(Items.FLINT_AND_STEEL) || held.isOf(Items.FIRE_CHARGE)
                    : i == 1 ? held.isOf(Items.BLUE_ICE) || held.isOf(Items.SNOWBALL)
                    : held.isOf(Items.LIGHTNING_ROD) || held.isOf(Items.COPPER_INGOT);
            if (!world.isClient) {
                Location site = VerdenWorldMod.terrain().byId.get(MorkeCave.SITE);
                if (fits) light((ServerWorld) world, site, i);
                else player.sendMessage(net.minecraft.text.Text.literal(
                        new String[] {"O selo pede fogo.", "O selo pede gelo.", "O selo pede tempestade."}[i]), true);
            }
            return net.minecraft.util.ActionResult.success(world.isClient);
        }
        return net.minecraft.util.ActionResult.PASS;
    }

    private static Item wearable(String name, net.minecraft.item.ArmorItem.Type type) {
        var material = Registry.registerReference(Registries.ARMOR_MATERIAL, VerdenWorldMod.id(name),
                new net.minecraft.item.ArmorMaterial(java.util.Map.of(type, 2), 10,
                        net.minecraft.sound.SoundEvents.ITEM_ARMOR_EQUIP_LEATHER,
                        () -> net.minecraft.recipe.Ingredient.ofItems(Items.WHITE_WOOL),
                        java.util.List.of(new net.minecraft.item.ArmorMaterial.Layer(VerdenWorldMod.id(name))), 0.0F, 0.0F));
        Item item = new net.minecraft.item.ArmorItem(material, type, new Item.Settings().maxDamage(type.getMaxDamage(15)));
        Registry.register(Registries.ITEM, VerdenWorldMod.id(name), item);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> entries.add(item));
        return item;
    }

    /** Acende ou apaga os olhos da estátua. */
    public static void statueEyes(ServerWorld world, boolean lit) {
        Location site = VerdenWorldMod.terrain().byId.get(MorkeCave.SITE);
        if (site == null) return;
        int floor = MorkeCave.floor(VerdenWorldMod.terrain());
        var eye = Registries.BLOCK.get(VerdenWorldMod.id("runa_morke_roxa")).getDefaultState();
        for (int[] at : MorkeCave.EYES)
            world.setBlockState(new BlockPos(site.x + at[0], floor + at[1], site.z + at[2]),
                    lit ? eye : net.minecraft.block.Blocks.BLACKSTONE.getDefaultState());
    }

    /** Golpe da estátua: avisa com um clarão e acerta quem continuar ali um segundo e meio depois. */
    private record Doom(ServerWorld world, net.minecraft.util.math.Vec3d at, MorkeistEntity source, long due) { }

    private static final java.util.List<Doom> DOOMS = new java.util.ArrayList<>();

    public static void doom(ServerWorld world, net.minecraft.util.math.Vec3d at, MorkeistEntity source) {
        DOOMS.add(new Doom(world, at, source, world.getTime() + 30));
    }

    private static void strike(ServerWorld world) {
        for (var it = DOOMS.iterator(); it.hasNext(); ) {
            Doom doom = it.next();
            if (doom.world() != world) continue;
            var p = doom.at();
            if (world.getTime() < doom.due()) {
                world.spawnParticles(net.minecraft.particle.ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y + 0.1, p.z,
                        4, 0.9, 0.05, 0.9, 0.0);
                continue;
            }
            it.remove();
            if (!doom.source().isAlive()) continue;
            world.spawnParticles(net.minecraft.particle.ParticleTypes.SONIC_BOOM, p.x, p.y + 0.8, p.z, 1, 0, 0, 0, 0);
            for (var player : world.getPlayers())
                if (player.squaredDistanceTo(p) < 3.5)
                    player.damage(world.getDamageSources().indirectMagic(doom.source(), doom.source()), 7.0F);
        }
    }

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
        entity("morke_sombra", SHADOW, 16, 5, 0.34);
        Registry.register(Registries.ENTITY_TYPE, VerdenWorldMod.id("morke_corvo"), CROW);
        FabricDefaultAttributeRegistry.register(CROW, HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 6).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 12));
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
        cloak = wearable("manto_morke", net.minecraft.item.ArmorItem.Type.CHESTPLATE);
        crown = wearable("coroa_morke", net.minecraft.item.ArmorItem.Type.HELMET);
        for (String name : MorkeCave.SEAL_IDS) {
            Block seal = new Block(AbstractBlock.Settings.create().strength(-1.0F, 3600000.0F).luminance(state -> 4)
                    .sounds(BlockSoundGroup.STONE));
            Registry.register(Registries.BLOCK, VerdenWorldMod.id(name), seal);
            Registry.register(Registries.ITEM, VerdenWorldMod.id(name), new BlockItem(seal, new Item.Settings()));
        }
        net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register(Morke::offer);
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
        strike(world);
        if (world.getRegistryKey() == World.OVERWORLD && world.getTime() % 200 == 0)
            for (var player : world.getPlayers()) {
                reward(player);
                // Sussurros para quem anda pela caverna.
                Location cave = VerdenWorldMod.terrain().byId.get(MorkeCave.SITE);
                if (cave != null && Math.hypot(player.getX() - cave.x, player.getZ() - cave.z) < 36
                        && player.getY() < MorkeCave.floor(VerdenWorldMod.terrain()) + 9 && world.random.nextInt(3) == 0)
                    player.sendMessage(net.minecraft.text.Text.literal(WHISPERS[world.random.nextInt(WHISPERS.length)])
                            .formatted(net.minecraft.util.Formatting.DARK_PURPLE), true);
            }
        // No modo pacífico os monstros somem; não vale a pena reunir a seita.
        if (world.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) return;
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
        for (int x = -2; x <= 1; x++)
            for (int y = 0; y < 5; y++)
                world.setBlockState(center.add(x, y, 10), net.minecraft.block.Blocks.REINFORCED_DEEPSLATE.getDefaultState());
        for (int i = 0; i < 3; i++)
            world.setBlockState(sealPos(site, i),
                    Registries.BLOCK.get(VerdenWorldMod.id(MorkeCave.SEAL_IDS[i])).getDefaultState());
        spawn(world, FARK, center.add(-1, 2, -5), new ItemStack(scythe));
        for (int[] p : new int[][] {{-8, -3}, {6, -3}, {-1, 5}})
            spawn(world, CONJURER, center.add(p[0], 0, p[1]), new ItemStack(Items.BLAZE_ROD));
        for (int[] p : new int[][] {{-6, 4}, {4, 4}, {7, -8}, {-9, -8}, {-18, -3}, {-28, -2}})
            spawn(world, ACOLYTE, center.add(p[0], 0, p[1]), new ItemStack(Items.IRON_SWORD));
        for (int[] p : new int[][] {{-3, 8}, {1, 8}})
            spawn(world, GUARDIAN, center.add(p[0], 0, p[1]), new ItemStack(Items.IRON_AXE));
        for (int[] p : new int[][] {{0, -3}, {-9, 5}, {8, 6}, {-14, -3}}) {
            var crow = CROW.create(world);
            if (crow == null) continue;
            crow.refreshPositionAndAngles(center.getX() + p[0] + 0.5, floor + (p[0] == -14 ? 2.2 : 4.5),
                    center.getZ() + p[1] + 0.5, 0, 0);
            crow.setPersistent();
            world.spawnEntity(crow);
        }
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
