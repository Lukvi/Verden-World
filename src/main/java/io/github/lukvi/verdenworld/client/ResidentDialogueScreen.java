package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.BondUi;
import io.github.lukvi.verdenworld.network.VerdenDialogueChoicePayload;
import io.github.lukvi.verdenworld.network.VerdenDialoguePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Caixa de conversa na parte de baixo da tela: retrato, laço, fala e respostas. */
public final class ResidentDialogueScreen extends Screen {
    private static final Map<String, String> LABELS = Map.ofEntries(
            Map.entry("lugar", "Sobre este lugar"),
            Map.entry("novidades", "Alguma novidade?"),
            Map.entry("pessoa", "E você?"),
            Map.entry("ajuda", "Precisa de ajuda?"),
            Map.entry("aceitar", "Eu ajudo"),
            Map.entry("entregar", "Concluir encargo"),
            Map.entry("entregar_carta", "Tenho uma entrega"),
            Map.entry("abandonar", "Desistir do encargo"),
            Map.entry("presentear", "Dar um presente"),
            Map.entry("convidar", "Venha comigo"),
            Map.entry("grupo", "Sobre o grupo"),
            Map.entry("conversar", "Conversar"),
            Map.entry("vinculo", "♥ Nós dois"),
            Map.entry("historia", "Contar uma história"),
            Map.entry("piada", "Fazer uma piada"),
            Map.entry("elogio", "Elogiar"),
            Map.entry("vida", "Perguntar da vida"),
            Map.entry("conselho", "Pedir conselho"),
            Map.entry("flerte", "Flertar"),
            Map.entry("namorar", "Quer namorar?"),
            Map.entry("noivar", "Casa comigo?"),
            Map.entry("casar", "Celebrar casamento"),
            Map.entry("morar", "Morar aqui"),
            Map.entry("terminar", "Terminar"),
            Map.entry("terminar_sim", "Sim, terminar"),
            Map.entry("voltar", "Voltar"),
            Map.entry("adeus", "Até logo"));

    private final VerdenDialoguePayload page;
    private BondUi.Layout layout;

    public ResidentDialogueScreen(VerdenDialoguePayload page) {
        super(page.speaker());
        this.page = page;
    }

    @Override
    protected void init() {
        List<String> lines = new ArrayList<>();
        for (Text line : page.lines()) lines.add(line.getString());
        List<String[]> options = new ArrayList<>();
        for (String option : page.options())
            options.add(new String[] {option, LABELS.getOrDefault(option, option)});
        layout = BondUi.dialogue(new GuiPainter(null), width, height, lines, options);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (var spot : layout.buttons()) {
                if (!spot.contains(mouseX, mouseY)) continue;
                client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                choose(spot.id());
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void choose(String option) {
        if ("adeus".equals(option)) close();
        else ClientPlayNetworking.send(new VerdenDialogueChoicePayload(page.entityId(), option));
    }

    /** Substitui o desfoque padrão: só o painel escurece. */
    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        NbtCompound card = page.card();
        BondUi.dialogue(new GuiPainter(context), layout, new BondUi.Card(card.getString("name"),
                card.getString("role"), card.getString("stage"), card.getInt("affinity"), card.getString("status"),
                card.getString("temperament"), card.getInt("chats")), mouseX, mouseY);
        var world = MinecraftClient.getInstance().world;
        if (world != null && world.getEntityById(page.entityId()) instanceof LivingEntity speaker) {
            boolean named = speaker.isCustomNameVisible();
            speaker.setCustomNameVisible(false);
            int x = layout.portraitX(), y = layout.portraitY();
            InventoryScreen.drawEntity(context, x + 2, y + 2, x + BondUi.PORTRAIT_W - 2, y + BondUi.PORTRAIT_H - 2,
                    32, 0.0625F, mouseX, mouseY, speaker);
            speaker.setCustomNameVisible(named);
        }
    }

    @Override
    public boolean shouldPause() { return false; }
}
