package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.ChronicleUi;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** O livro aberto. Esc fecha. */
final class ChronicleScreen extends Screen {
    private final ChronicleUi.Data data;

    ChronicleScreen(NbtCompound nbt) {
        super(Text.literal("A Crônica"));
        List<ChronicleUi.Feat> feats = new ArrayList<>();
        for (NbtElement element : nbt.getList("feats", NbtElement.COMPOUND_TYPE)) {
            NbtCompound feat = (NbtCompound) element;
            feats.add(new ChronicleUi.Feat(feat.getString("label"), feat.getInt("count")));
        }
        List<ChronicleUi.Person> people = new ArrayList<>();
        for (NbtElement element : nbt.getList("people", NbtElement.COMPOUND_TYPE)) {
            NbtCompound person = (NbtCompound) element;
            people.add(new ChronicleUi.Person(person.getString("name"), person.getString("role"),
                    person.getInt("won"), person.getInt("lost")));
        }
        List<String> entries = new ArrayList<>();
        for (NbtElement element : nbt.getList("entries", NbtElement.STRING_TYPE)) entries.add(element.asString());
        data = new ChronicleUi.Data(nbt.getString("name"), nbt.getString("title"), feats, people, entries);
    }

    @Override
    protected void init() {
        client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.ITEM_BOOK_PAGE_TURN, 1.0F));
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x90080604);
        // Em janelas pequenas, o livro encolhe inteiro.
        float scale = Math.min(1.0F, Math.min((width - 8.0F) / ChronicleUi.W, (height - 8.0F) / ChronicleUi.H));
        var matrices = context.getMatrices();
        matrices.push();
        matrices.translate((width - ChronicleUi.W * scale) / 2.0F, (height - ChronicleUi.H * scale) / 2.0F, 0.0F);
        matrices.scale(scale, scale, 1.0F);
        ChronicleUi.book(new GuiPainter(context), 0, 0, data);
        matrices.pop();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
