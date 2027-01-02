package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.network.VerdenJournalPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/**
 * Abre a tela de livro com as páginas de um item do mod. O pedido de abrir livro do próprio jogo
 * não mostra nada para itens que não são o livro escrito, então o mod manda as páginas.
 */
final class BookPages {
    private BookPages() { }

    static void open(ServerPlayerEntity player, ItemStack stack) {
        var content = stack.get(DataComponentTypes.WRITTEN_BOOK_CONTENT);
        if (content == null) return;
        NbtList pages = new NbtList();
        for (Text page : content.getPages(false)) pages.add(NbtString.of(page.getString()));
        NbtCompound data = new NbtCompound();
        data.putString("screen", "livro");
        data.put("pages", pages);
        ServerPlayNetworking.send(player, new VerdenJournalPayload(data));
    }
}
