package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.clothing.ClothingItem;
import io.github.lukvi.verdenworld.core.PartyUi;
import io.github.lukvi.verdenworld.core.ShopUi;
import io.github.lukvi.verdenworld.network.VerdenJournalRequestPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** O balcão: o que a casa vende e o que compra. */
public final class ShopScreen extends Screen {
    private final List<ShopUi.Offer> offers = new ArrayList<>();
    private final List<ItemStack> icons = new ArrayList<>();
    private final UUID keeper;
    private final ShopUi.Counter counter;
    private int scroll;

    public ShopScreen(NbtCompound data) {
        super(Text.literal("Comércio"));
        keeper = data.getUuid("keeper");
        for (NbtElement element : data.getList("goods", NbtElement.COMPOUND_TYPE)) {
            NbtCompound e = (NbtCompound) element;
            ItemStack icon = new ItemStack(Registries.ITEM.get(Identifier.of(e.getString("id"))));
            icons.add(icon);
            offers.add(new ShopUi.Offer(icon.getName().getString(), e.getInt("count"), e.getInt("price"),
                    e.getInt("buyback"), e.getInt("owned"),
                    icon.getItem() instanceof ClothingItem piece
                            ? (piece.warmth > 0 ? "calor +" + piece.warmth : "frescor +" + (-piece.warmth)) : ""));
        }
        List<String> lines = new ArrayList<>();
        for (NbtElement line : data.getList("text", NbtElement.STRING_TYPE)) lines.add(line.asString());
        List<ShopUi.Action> actions = new ArrayList<>();
        for (NbtElement element : data.getList("actions", NbtElement.COMPOUND_TYPE))
            actions.add(new ShopUi.Action(((NbtCompound) element).getString("id"),
                    ((NbtCompound) element).getString("label")));
        List<String> tabs = new ArrayList<>();
        for (NbtElement tab : data.getList("tabs", NbtElement.STRING_TYPE)) tabs.add(tab.asString());
        counter = new ShopUi.Counter(data.getString("title"), data.getString("name"), data.getInt("money"),
                data.getString("message"), tabs, data.getString("view"), offers, lines, actions,
                data.contains("dice") ? data.getIntArray("dice") : null);
    }

    /** Uma compra reabre a tela com os valores novos, na mesma altura da lista. */
    ShopScreen keeping(Screen previous) {
        if (previous instanceof ShopScreen shop && shop.keeper.equals(keeper)) scroll = shop.scroll;
        return this;
    }

    private int left() { return (width - PartyUi.SCREEN_W) / 2; }

    private int top() { return (height - PartyUi.SCREEN_H) / 2; }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (var spot : ShopUi.buttons(left(), top(), counter, scroll)) {
                if (!spot.contains(mouseX, mouseY)) continue;
                client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                // "ver:aba", "comprar:3", "apostar:5"...
                String[] id = spot.id().split(":");
                ClientPlayNetworking.send(new VerdenJournalRequestPayload("loja:" + id[0] + ":" + keeper + ":" + id[1]));
                // Viagem: a tela sai da frente da cena; se o condutor recusar, o servidor a reabre.
                if (id[0].startsWith("viagem")) close();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll = Math.max(0, Math.min(Math.max(0, offers.size() - ShopUi.ROWS), scroll - (int) Math.signum(vertical)));
        return true;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x77000000);
        ShopUi.screen(new GuiPainter(context), left(), top(), counter, scroll, mouseX, mouseY);
        if (counter.view().equals("trabalho") || counter.view().equals("dados")
                || counter.view().equals("quarto")) return;
        for (int row = 0; row < ShopUi.ROWS && scroll + row < icons.size(); row++)
            context.drawItem(icons.get(scroll + row), left() + ShopUi.ICON_X, top() + ShopUi.ICON_Y + row * ShopUi.ROW_H);
    }

    @Override
    public boolean shouldPause() { return false; }
}
