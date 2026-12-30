package io.github.lukvi.verdenworld.event;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.RangedWeaponItem;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolItem;
import net.minecraft.item.TridentItem;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Deixa qualquer item do mod deitado sobre um bloco, com o próprio modelo.
 * Usa a entidade de exibição do jogo, que guarda o item junto com o mundo.
 */
public final class PlacedItemService {
    private static final String TAG = "verden_placed";

    private PlacedItemService() { }

    public static void register() {
        // Fase tardia: portas, altares, lojas e proteções decidem antes.
        Identifier late = Identifier.of("verden_world", "place_item");
        UseBlockCallback.EVENT.addPhaseOrdering(Event.DEFAULT_PHASE, late);
        UseBlockCallback.EVENT.register(late, PlacedItemService::use);
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (!(world instanceof ServerWorld server)) return;
            for (DisplayEntity.ItemDisplayEntity shown : placed(server, new Box(pos.up()).expand(0.05D))) {
                drop(server, shown);
            }
        });
    }

    private static List<DisplayEntity.ItemDisplayEntity> placed(ServerWorld world, Box box) {
        return world.getEntitiesByClass(DisplayEntity.ItemDisplayEntity.class, box,
                shown -> shown.getCommandTags().contains(TAG));
    }

    /** Botão direito, como um bloco: coloca o item na mão ou, de mão vazia, recolhe. */
    private static ActionResult use(PlayerEntity player, World anyWorld, Hand hand, BlockHitResult hit) {
        if (hand != Hand.MAIN_HAND || player.isSpectator() || !player.getAbilities().allowModifyWorld)
            return ActionResult.PASS;
        Vec3d at = hit.getPos();
        ItemStack held = player.getStackInHand(hand);
        if (held.isEmpty()) {
            if (!(anyWorld instanceof ServerWorld world)) return ActionResult.PASS;
            List<DisplayEntity.ItemDisplayEntity> here = placed(world, new Box(at, at).expand(0.4D));
            if (here.isEmpty() || !world.canPlayerModifyAt(player, hit.getBlockPos())) return ActionResult.PASS;
            DisplayEntity.ItemDisplayEntity shown = here.get(0);
            ItemStack stack = shown.getStackReference(0).get().copy();
            shown.discard();
            player.setStackInHand(hand, stack);
            sound(world, at);
            return ActionResult.SUCCESS;
        }
        if (!Registries.ITEM.getId(held.getItem()).getNamespace().equals("verden_world")
                || held.getItem() instanceof BlockItem || hit.getSide() != Direction.UP) return ActionResult.PASS;
        // Item com função própria no botão direito (ou bloco que abre) pede Shift.
        if (!player.isSneaking() && (hasOwnAction(held.getItem())
                || opensSomething(anyWorld.getBlockState(hit.getBlockPos())))) return ActionResult.PASS;
        BlockPos above = hit.getBlockPos().up();
        if (!anyWorld.getBlockState(above).getCollisionShape(anyWorld, above).isEmpty()) return ActionResult.PASS;
        if (!(anyWorld instanceof ServerWorld world)) return ActionResult.SUCCESS;
        if (!world.canPlayerModifyAt(player, hit.getBlockPos())) return ActionResult.PASS;
        if (!placed(world, new Box(at, at).expand(0.3D)).isEmpty()) return ActionResult.SUCCESS;
        DisplayEntity.ItemDisplayEntity shown = EntityType.ITEM_DISPLAY.create(world);
        if (shown == null) return ActionResult.PASS;
        // Deitado, virado para quem colocou, um pouco menor que um bloco.
        shown.refreshPositionAndAngles(at.x, at.y + 0.03D, at.z, player.getYaw(), 90.0F);
        NbtCompound nbt = shown.writeNbt(new NbtCompound());
        nbt.putString("item_display", "fixed");
        NbtCompound shape = new NbtCompound();
        shape.put("translation", floats(0.0F, 0.0F, 0.0F));
        shape.put("scale", floats(0.7F, 0.7F, 0.7F));
        shape.put("left_rotation", floats(0.0F, 0.0F, 0.0F, 1.0F));
        shape.put("right_rotation", floats(0.0F, 0.0F, 0.0F, 1.0F));
        nbt.put("transformation", shape);
        shown.readNbt(nbt);
        shown.getStackReference(0).set(held.copyWithCount(1));
        shown.addCommandTag(TAG);
        if (!world.spawnEntity(shown)) return ActionResult.PASS;
        if (!player.getAbilities().creativeMode) held.decrement(1);
        sound(world, at);
        return ActionResult.SUCCESS;
    }

    /** Armas, armaduras, comida e tudo que tem uso próprio continuam funcionando no botão direito. */
    static boolean hasOwnAction(Item item) {
        if (item.getComponents().contains(DataComponentTypes.FOOD) || item instanceof ArmorItem
                || item instanceof ToolItem && !(item instanceof SwordItem) || item instanceof RangedWeaponItem
                || item instanceof TridentItem || item instanceof SpawnEggItem) return true;
        // Compara assinaturas, não nomes: os nomes mudam no jogo compilado.
        for (Class<?> type = item.getClass(); type != null && type.getName().startsWith("io.github.lukvi.");
                type = type.getSuperclass()) {
            for (Method method : type.getDeclaredMethods()) {
                Class<?>[] args = method.getParameterTypes();
                if (args.length == 1 && args[0] == ItemUsageContext.class) return true;
                if (args.length == 3 && args[0] == World.class && args[1] == PlayerEntity.class
                        && args[2] == Hand.class) return true;
            }
        }
        return false;
    }

    private static boolean opensSomething(BlockState state) {
        if (state.hasBlockEntity()) return true;
        for (Class<?> type = state.getBlock().getClass(); type != null && type != Block.class;
                type = type.getSuperclass()) {
            for (Method method : type.getDeclaredMethods()) {
                Class<?>[] args = method.getParameterTypes();
                if (args.length == 5 && args[0] == BlockState.class && args[1] == World.class
                        && args[2] == BlockPos.class && args[3] == PlayerEntity.class
                        && args[4] == BlockHitResult.class) return true;
            }
        }
        return false;
    }

    private static void drop(ServerWorld world, DisplayEntity.ItemDisplayEntity shown) {
        ItemStack stack = shown.getStackReference(0).get().copy();
        if (!stack.isEmpty())
            world.spawnEntity(new ItemEntity(world, shown.getX(), shown.getY() + 0.1D, shown.getZ(), stack));
        shown.discard();
    }

    private static NbtList floats(float... values) {
        NbtList list = new NbtList();
        for (float value : values) list.add(NbtFloat.of(value));
        return list;
    }

    private static void sound(ServerWorld world, Vec3d at) {
        world.playSound(null, at.x, at.y, at.z, SoundEvents.ENTITY_ITEM_FRAME_ADD_ITEM,
                SoundCategory.BLOCKS, 0.8F, 1.0F);
    }
}
