package io.github.lukvi.verdenworld.sim;

import io.github.lukvi.verdenworld.core.sim.CharacterProfile;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/** Criação e aplicação do personagem. O servidor valida tudo o que vem do cliente. */
public final class Characters {
    private Characters() { }

    public static boolean isVerden(MinecraftServer s) {
        return s.getOverworld().getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator;
    }

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(Payloads.Create.ID, (payload, context) ->
                context.server().execute(() -> create(context.player(), payload.data())));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> server.execute(() -> {
            if (!isVerden(server)) return;
            CharacterProfile p = SimState.of(server).character(handler.player.getUuid());
            if (p == null) openCreator(handler.player); else applyBody(handler.player, p);
        }));
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, player, alive) -> {
            CharacterProfile p = SimState.of(player.getServer()).character(player.getUuid());
            if (p != null) applyBody(player, p);
        });
    }

    public static void openCreator(ServerPlayerEntity player) {
        if (ServerPlayNetworking.canSend(player, Payloads.OpenCreator.ID)) ServerPlayNetworking.send(player, new Payloads.OpenCreator(""));
    }

    private static void create(ServerPlayerEntity player, String data) {
        SimState state = SimState.of(player.getServer());
        if (!isVerden(player.getServer()) || state.character(player.getUuid()) != null) return;
        CharacterProfile p;
        try {
            CharacterProfile sent = CharacterProfile.parse(data);
            p = CharacterProfile.create(sent.name(), sent.choices()); // descarta dinheiro/profissão vindos do cliente
        } catch (RuntimeException e) {
            player.sendMessage(Text.literal("Não foi possível criar o personagem: " + e.getMessage()), false);
            openCreator(player);
            return;
        }
        state.setCharacter(player.getUuid(), p);
        applyBody(player, p);
        dress(player, p);
        player.sendMessage(Text.literal("Bem-vindo(a) a Flerin, " + p.name() + ". Use /verden lugares e /verden data."), false);
    }

    private static void applyBody(ServerPlayerEntity player, CharacterProfile p) {
        EntityAttributeInstance scale = player.getAttributeInstance(EntityAttributes.GENERIC_SCALE);
        if (scale != null) scale.setBaseValue(p.scale());
    }

    /** Roupas entregues uma única vez, na criação. */
    private static void dress(ServerPlayerEntity player, CharacterProfile p) {
        wear(player, EquipmentSlot.CHEST, Items.LEATHER_CHESTPLATE, CharacterProfile.COLORS[p.tunic()], "Túnica");
        wear(player, EquipmentSlot.LEGS, Items.LEATHER_LEGGINGS, CharacterProfile.COLORS[p.trousers()], "Calça");
        wear(player, EquipmentSlot.HEAD, Items.LEATHER_HELMET, CharacterProfile.COLORS[p.scarf()], "Lenço");
    }
    private static void wear(ServerPlayerEntity player, EquipmentSlot slot, Item item, int color, String name) {
        ItemStack stack = new ItemStack(item);
        stack.set(DataComponentTypes.DYED_COLOR, new DyedColorComponent(color, false));
        stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal(name));
        if (player.getEquippedStack(slot).isEmpty()) player.equipStack(slot, stack);
        else player.getInventory().offerOrDrop(stack);
    }
}
