package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.PlayerProgress;
import io.github.lukvi.verdenworld.core.SkyPolicy;
import io.github.lukvi.verdenworld.core.SkyUi;
import io.github.lukvi.verdenworld.network.VerdenStarPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** O Céu de Verden. */
public final class SkyScreen extends Screen {
    private PlayerProgress progress = PlayerProgress.empty();
    private final Set<String> lit = new HashSet<>();
    private int age;

    public SkyScreen(NbtCompound data) {
        super(Text.literal("O Céu de Verden"));
        update(data);
    }

    void update(NbtCompound data) {
        progress = PlayerProgress.empty();
        NbtCompound skills = data.getCompound("xp");
        for (PlayerProgress.Skill skill : PlayerProgress.Skill.values())
            progress = progress.earning(skill, skills.getLong(skill.name()));
        lit.clear();
        if (!data.getString("lit").isEmpty()) lit.addAll(Arrays.asList(data.getString("lit").split(",")));
    }

    @Override public void tick() { age++; }

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) { }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        SkyUi.sky(new GuiPainter(context), width, height, progress, lit,
                SkyUi.hit(mouseX, mouseY, width, height), age);
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int[] at = SkyUi.hit(mouseX, mouseY, width, height);
        if (at != null) ClientPlayNetworking.send(new VerdenStarPayload(
                SkyPolicy.Sign.values()[at[0]].stars.get(at[1]).id()));
        return true;
    }

    @Override public boolean shouldPause() { return false; }
}
