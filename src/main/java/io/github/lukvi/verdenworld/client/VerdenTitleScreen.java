package io.github.lukvi.verdenworld.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.RotationAxis;

/** Menu inicial de Verden: uma praça de Flerin feita com blocos e modelos do próprio jogo. */
public final class VerdenTitleScreen extends Screen {
    private static boolean useVanilla;
    private static final int LIGHT = LightmapTextureManager.MAX_LIGHT_COORDINATE;
    // alvo x, y, z, zoom, giro
    private static final float[][] VIEWS = {
            {0, 1.5F, 0, 1.0F, -12}, {0, 1.2F, 2, 1.9F, 0}, {4.5F, 1, 2.5F, 2.0F, -35},
            {0, 2.5F, -5, 1.5F, 20}, {-4.5F, 1, 0, 1.9F, 30}};
    private final float[] camera = {0, 1.5F, 0, 0.7F, -40};
    private long last;

    private VerdenTitleScreen() {
        super(Text.literal("Verden"));
    }

    /** Troca o título padrão por este; o botão "Menu original" desliga a troca até fechar o jogo. */
    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!useVanilla && client.currentScreen != null && client.currentScreen.getClass() == TitleScreen.class) {
                client.setScreen(new VerdenTitleScreen());
            }
        });
    }

    @Override
    protected void init() {
        int y = height - 118;
        add("menu.singleplayer", y, () -> client.setScreen(new SelectWorldScreen(this)));
        add("menu.multiplayer", y + 22, () -> client.setScreen(new MultiplayerScreen(this)));
        add("menu.options", y + 44, () -> client.setScreen(new OptionsScreen(this, client.options)));
        add("menu.quit", y + 66, () -> client.scheduleStop());
        addDrawableChild(ButtonWidget.builder(Text.literal("Menu original"), b -> {
            useVanilla = true;
            client.setScreen(new TitleScreen());
        }).dimensions(width - 90, height - 24, 84, 18).build());
    }

    private void add(String key, int y, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.translatable(key), b -> action.run())
                .dimensions(10, y, 120, 20).build());
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    private int focus() {
        for (int i = 0; i < 3 && i < children().size(); i++) {
            if (children().get(i) instanceof ButtonWidget button && button.isSelected()) return i + 1;
        }
        return children().size() > 2 && children().get(2) instanceof ButtonWidget options && options.isSelected() ? 4 : 0;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fillGradient(0, 0, width, height, 0xFF17122E, 0xFF6B4670);
        for (int i = 0; i < 90; i++) {
            int x = (i * 137) % Math.max(1, width);
            int y = (i * 71) % Math.max(1, height / 2);
            context.fill(x, y, x + 1, y + 1, 0xFFFFF0D0);
        }
        context.draw();

        long now = Util.getMeasuringTimeMs();
        float step = last == 0 ? 0 : Math.min(1.0F, (now - last) / 280.0F);
        last = now;
        float[] goal = VIEWS[focus()];
        for (int i = 0; i < camera.length; i++) camera[i] += (goal[i] - camera[i]) * step;
        float time = (now % 3_600_000L) / 1000.0F;

        MatrixStack m = context.getMatrices();
        float scale = Math.min(width / 22.0F, height / 13.0F) * camera[3];
        m.push();
        m.translate(width / 2.0F, height * 0.56F, 500.0F);
        m.scale(scale, scale, -scale);
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180));
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180));
        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(20));
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(camera[4] + (mouseX / (float) width - 0.5F) * 10));
        m.translate(-camera[0], -camera[1], -camera[2]);
        DiffuseLighting.enableGuiDepthLighting();
        scenery(context, m, time);
        people(context, m, time, mouseX);
        context.draw();
        m.pop();
        RenderSystem.clear(0x100, false); // limpa a profundidade para os botões ficarem na frente
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawTexture(Identifier.of("verden_world", "textures/gui/menu/logo.png"),
                8, 6, 40, 45, 0, 0, 116, 130, 116, 130);
        MatrixStack m = context.getMatrices();
        m.push();
        m.translate(54, 16, 0);
        m.scale(2.5F, 2.5F, 1);
        context.drawTextWithShadow(textRenderer, "VERDEN", 0, 0, 0xEBE0C8);
        m.pop();
        context.drawTextWithShadow(textRenderer, "Praça de Flerin", 54, 40, 0xC9A35D);
    }

    /** Caixa feita com um bloco do jogo: canto mínimo (x, y, z) e tamanho (w, h, d). */
    private void box(DrawContext c, MatrixStack m, Block block, float x, float y, float z, float w, float h, float d) {
        m.push();
        m.translate(x, y, z);
        m.scale(w, h, d);
        client.getBlockRenderManager().renderBlockAsEntity(block.getDefaultState(), m,
                c.getVertexConsumers(), LIGHT, OverlayTexture.DEFAULT_UV);
        m.pop();
    }

    private void block(DrawContext c, MatrixStack m, Block block, float x, float y, float z) {
        box(c, m, block, x, y, z, 1, 1, 1);
    }

    private void scenery(DrawContext c, MatrixStack m, float time) {
        // ilha
        for (int x = -10; x <= 10; x++) {
            for (int z = -9; z <= 7; z++) {
                double r = Math.hypot(x, z + 1);
                if (r > 9.6) continue;
                block(c, m, (x * 7 + z * 13 & 7) == 0 ? Blocks.SMOOTH_SANDSTONE : Blocks.SAND, x - .5F, -1, z - .5F);
                if (r > 7.5 || z > 4) block(c, m, Blocks.SANDSTONE, x - .5F, -2, z - .5F);
                if (r < 7) box(c, m, Blocks.TERRACOTTA, x - .5F, -3 - (float) (7 - r) * .3F, z - .5F, 1, 2, 1);
            }
        }
        // zigurate
        for (int level = 0; level < 5; level++) {
            for (int x = level; x < 8 - level; x++) {
                block(c, m, level % 2 == 0 ? Blocks.CUT_SANDSTONE : Blocks.SANDSTONE, x - 4, level, -7);
                if (level < 3) block(c, m, Blocks.SANDSTONE, x - 4, level, -8);
            }
        }
        block(c, m, Blocks.SEA_LANTERN, -.5F, 5, -7);
        // muralhas, casas e toldos
        for (int side = -1; side <= 1; side += 2) {
            float tower = side * 7 - 1;
            for (int y = 0; y < 5; y++) box(c, m, Blocks.CUT_SANDSTONE, tower, y, -5, 2, 1, 2);
            box(c, m, Blocks.SPRUCE_PLANKS, tower - .2F, 5, -5.2F, 2.4F, .3F, 2.4F);
            box(c, m, Blocks.RED_WOOL, tower + .9F, 5.3F, -4.1F, .15F, 1.6F, .15F);
            box(c, m, Blocks.RED_WOOL, tower + 1, 6.3F, -4.1F, 1, .6F, .1F);
            float house = side * 7 - 1.5F;
            box(c, m, Blocks.SMOOTH_SANDSTONE, house, 0, -1.5F, 3, 2.4F, 2.5F);
            box(c, m, Blocks.SPRUCE_PLANKS, house - .2F, 2.4F, -1.7F, 3.4F, .3F, 2.9F);
            box(c, m, Blocks.DARK_OAK_PLANKS, house + 1.1F, 0, .95F, .8F, 1.4F, .1F);
            for (int i = 0; i < 6; i++) {
                box(c, m, i % 2 == 0 ? Blocks.RED_WOOL : Blocks.WHITE_WOOL, house + i * .5F, 1.9F, 1, .5F, .12F, .9F);
            }
        }
        // fonte
        box(c, m, Blocks.CHISELED_SANDSTONE, -1.5F, 0, -2.5F, 3, .5F, .4F);
        box(c, m, Blocks.CHISELED_SANDSTONE, -1.5F, 0, -.3F, 3, .5F, .4F);
        box(c, m, Blocks.CHISELED_SANDSTONE, -1.5F, 0, -2.1F, .4F, .5F, 1.8F);
        box(c, m, Blocks.CHISELED_SANDSTONE, 1.1F, 0, -2.1F, .4F, .5F, 1.8F);
        box(c, m, Blocks.LIGHT_BLUE_CONCRETE, -1.1F, 0, -2.1F, 2.2F, .3F, 1.8F);
        box(c, m, Blocks.CHISELED_SANDSTONE, -.25F, 0, -1.45F, .5F, 1.5F, .5F);
        for (int i = 0; i < 14; i++) {
            float k = (time * .7F + i / 14.0F) % 1;
            box(c, m, Blocks.LIGHT_BLUE_CONCRETE, (float) Math.cos(i * 2.4) * k, 1.5F + k * 1.2F - k * k * 2.5F,
                    -1.2F + (float) Math.sin(i * 2.4) * k, .1F, .1F, .1F);
        }
        // palmeiras
        for (float[] p : new float[][]{{-5.5F, 3}, {6.5F, 3.5F}, {4, -5}}) {
            for (int y = 0; y < 4; y++) box(c, m, Blocks.JUNGLE_LOG, p[0], y, p[1], .5F, 1, .5F);
            box(c, m, Blocks.JUNGLE_LEAVES, p[0] - 1.25F, 4, p[1], 3, .3F, .5F);
            box(c, m, Blocks.JUNGLE_LEAVES, p[0], 4.02F, p[1] - 1.25F, .5F, .3F, 3);
        }
        // tapete, mesa, mercado, palco e tochas
        box(c, m, Blocks.RED_WOOL, -2.5F, .01F, 1.4F, 5, .04F, 2.4F);
        box(c, m, Blocks.SPRUCE_PLANKS, 3.8F, .9F, 2.2F, 2.4F, .2F, 1.4F);
        box(c, m, Blocks.DARK_OAK_PLANKS, 4, 0, 2.7F, .2F, .9F, .4F);
        box(c, m, Blocks.DARK_OAK_PLANKS, 5.8F, 0, 2.7F, .2F, .9F, .4F);
        block(c, m, Blocks.LANTERN, 4.5F, 1.1F, 2.4F);
        block(c, m, Blocks.BARREL, 6.8F, 0, 1.6F);
        box(c, m, Blocks.BARREL, -7, 0, 2, .8F, .8F, .8F);
        box(c, m, Blocks.SPRUCE_PLANKS, -5.6F, 0, -.4F, 2.2F, .3F, 1.8F);
        for (int i = 0; i < 9; i++) {
            Block ring = i % 3 == 0 ? Blocks.RED_WOOL : i % 3 == 1 ? Blocks.BLACK_WOOL : Blocks.YELLOW_WOOL;
            box(c, m, ring, -4.1F + (float) Math.sin(time * 2 + i * .7F) * i * .03F, .3F + i * .14F, .6F, .18F, .16F, .18F);
        }
        block(c, m, Blocks.CAMPFIRE, -3.6F, 0, -4);
        block(c, m, Blocks.CAMPFIRE, 2.6F, 0, -4);
        for (int i = 1; i < 12; i++) {
            float k = i / 12.0F;
            box(c, m, Blocks.LANTERN, -6 + k * 12, 4.2F - (float) Math.sin(k * Math.PI), -3.4F, .6F, .6F, .6F);
        }
        camel(c, m, time);
    }

    private void camel(DrawContext c, MatrixStack m, float time) {
        box(c, m, Blocks.SMOOTH_SANDSTONE, -7.9F, 1, 3.4F, 1.7F, .9F, .9F);
        box(c, m, Blocks.SANDSTONE, -7.4F, 1.9F, 3.5F, .7F, .45F, .7F);
        for (float x : new float[]{-7.8F, -6.6F}) {
            box(c, m, Blocks.SANDSTONE, x, 0, 3.45F, .25F, 1, .25F);
            box(c, m, Blocks.SANDSTONE, x, 0, 4, .25F, 1, .25F);
        }
        float nod = (float) Math.sin(time * .8F) * .08F;
        box(c, m, Blocks.SMOOTH_SANDSTONE, -6.4F, 1.6F, 3.65F, .4F, 1 + nod, .4F);
        box(c, m, Blocks.SMOOTH_SANDSTONE, -6.45F, 2.5F + nod, 3.6F, .9F, .45F, .5F);
    }

    private void people(DrawContext c, MatrixStack m, float time, int mouseX) {
        float look = (mouseX / (float) width - 0.5F) * 1.2F;
        player(c, m, "liam", -1.9F, 0, 2, 12, look + (float) Math.sin(time * .7F) * .15F, 0);
        player(c, m, "hiraku", 1.9F, 0, 1.9F, -12, look + (float) Math.sin(time * .7F + 2) * .15F, 0);
        player(c, m, "rose", 0, 0, 2.8F, 0, look, -1.2F + (float) Math.sin(time * 2) * .08F);
        player(c, m, "encantador", -5.2F, .3F, .3F, 55, 0, -1.1F);
        mob(c, m, EntityModelLayers.CAT, Identifier.ofVanilla("textures/entity/cat/all_black.png"), 1.3F, .5F, -.3F, -20);
        mob(c, m, EntityModelLayers.PARROT, Identifier.ofVanilla("textures/entity/parrot/parrot_red_blue.png"), -5.3F, 4.3F, 3.2F, 25);
    }

    private void player(DrawContext c, MatrixStack m, String skin, float x, float y, float z, float yaw,
                        float headYaw, float armPitch) {
        ModelPart root = client.getEntityModelLoader().getModelPart(EntityModelLayers.PLAYER);
        root.getChild("head").yaw = headYaw;
        root.getChild("hat").yaw = headYaw;
        root.getChild("right_arm").pitch = armPitch;
        root.getChild("right_sleeve").pitch = armPitch;
        model(c.getVertexConsumers(), m, root,
                Identifier.of("verden_world", "textures/gui/menu/" + skin + ".png"), x, y, z, yaw);
    }

    private void mob(DrawContext c, MatrixStack m, EntityModelLayer layer, Identifier texture,
                     float x, float y, float z, float yaw) {
        model(c.getVertexConsumers(), m, client.getEntityModelLoader().getModelPart(layer), texture, x, y, z, yaw);
    }

    private static void model(VertexConsumerProvider consumers, MatrixStack m, ModelPart root, Identifier texture,
                              float x, float y, float z, float yaw) {
        m.push();
        m.translate(x, y, z);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yaw));
        m.scale(1, -1, -1); // modelos do jogo têm o eixo Y para baixo e a frente em -Z
        m.translate(0, -1.501F, 0);
        root.render(m, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(texture)), LIGHT, OverlayTexture.DEFAULT_UV);
        m.pop();
    }
}
