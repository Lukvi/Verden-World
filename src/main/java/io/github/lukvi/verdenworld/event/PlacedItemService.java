package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.network.VerdenPlaceItemPayload;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.List;

/**
 * Deixa qualquer item do mod deitado sobre um bloco, com o próprio modelo.
 * Usa a entidade de exibição do jogo, que guarda o item junto com o mundo.
 */
public final class PlacedItemService {
    private static final String TAG = "verden_placed";

    private PlacedItemService() { }

    public static void register() {
        PayloadTypeRegistry.playC2S().register(VerdenPlaceItemPayload.ID, VerdenPlaceItemPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(VerdenPlaceItemPayload.ID,
                (payload, context) -> context.server().execute(() -> use(context.player())));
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

    private static void use(ServerPlayerEntity player) {
        if (player.isSpectator() || !player.getAbilities().allowModifyWorld) return;
        HitResult result = player.raycast(4.5D, 0.0F, false);
        if (!(result instanceof BlockHitResult hit) || result.getType() != HitResult.Type.BLOCK) return;
        ServerWorld world = player.getServerWorld();
        if (!world.canPlayerModifyAt(player, hit.getBlockPos())) return;
        Vec3d at = hit.getPos();
        List<DisplayEntity.ItemDisplayEntity> here = placed(world, new Box(at, at).expand(0.4D));
        if (!here.isEmpty()) {
            DisplayEntity.ItemDisplayEntity shown = here.get(0);
            ItemStack stack = shown.getStackReference(0).get().copy();
            shown.discard();
            if (!player.getInventory().insertStack(stack)) player.dropItem(stack, false);
            sound(world, at);
            return;
        }
        ItemStack held = player.getStackInHand(Hand.MAIN_HAND);
        if (held.isEmpty() || !Registries.ITEM.getId(held.getItem()).getNamespace().equals("verden_world")) {
            player.sendMessage(Text.translatable("message.verden_world.place_item.hold"), true);
            return;
        }
        BlockPos above = hit.getBlockPos().up();
        if (hit.getSide() != Direction.UP || !world.getBlockState(above).getCollisionShape(world, above).isEmpty()) {
            player.sendMessage(Text.translatable("message.verden_world.place_item.top"), true);
            return;
        }
        DisplayEntity.ItemDisplayEntity shown = EntityType.ITEM_DISPLAY.create(world);
        if (shown == null) return;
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
        if (!world.spawnEntity(shown)) return;
        if (!player.getAbilities().creativeMode) held.decrement(1);
        sound(world, at);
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
