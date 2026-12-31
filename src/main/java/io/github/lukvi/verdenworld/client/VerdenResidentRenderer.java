package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Style;
import net.minecraft.text.StringVisitable;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Renderer dos habitantes com geometria cúbica própria e textura do perfil. */
public final class VerdenResidentRenderer extends MobEntityRenderer<VerdenResidentEntity, VerdenResidentModel> {
    public VerdenResidentRenderer(EntityRendererFactory.Context context) {
        super(context, new VerdenResidentModel(context.getPart(VerdenResidentModel.LAYER)), 0.5F);
        addFeature(new RegionClothingFeature(this, context.getPart(RegionClothingFeature.LAYER)));
        addFeature(new ResidentPeopleFeature(this, context.getPart(ResidentPeopleFeature.LAYER)));
    }

    @Override
    protected void scale(VerdenResidentEntity entity, MatrixStack matrices, float amount) {
        ResidentPeople people = ResidentPeople.of(entity);
        matrices.scale(people.width, people.height, people.width);
        if (entity.isBaby()) matrices.scale(0.55F, 0.55F, 0.55F);
    }

    /** Quando cada fala começou, para o balão surgir e se escrever. */
    private record Spoken(String text, long since) { }

    private static final Map<Integer, Spoken> SPOKEN = new HashMap<>();

    /** O balão de fala: pergaminho escuro com moldura dourada e o rabicho apontando para quem fala. */
    @Override
    public void render(VerdenResidentEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertices, int light) {
        super.render(entity, yaw, tickDelta, matrices, vertices, light);
        String speech = entity.getSpeech();
        if (speech.isEmpty()) {
            SPOKEN.remove(entity.getId());
            return;
        }
        // Durante uma conversa a legenda basta.
        if (dispatcher.getSquaredDistanceToCamera(entity) > 16 * 16
                || MinecraftClient.getInstance().currentScreen instanceof ResidentDialogueScreen) return;
        long now = Util.getMeasuringTimeMs();
        Spoken said = SPOKEN.get(entity.getId());
        if (said == null || !said.text().equals(speech)) SPOKEN.put(entity.getId(), said = new Spoken(speech, now));
        long age = now - said.since();
        TextRenderer font = getTextRenderer();
        List<String> lines = font.getTextHandler().wrapLines(speech, 130, Style.EMPTY).stream()
                .map(StringVisitable::getString).toList();
        int width = 0;
        for (String line : lines) width = Math.max(width, font.getWidth(line));
        // O balão salta para fora e as letras vão aparecendo.
        float k = Math.min(1.0F, age / 160.0F);
        float pop = 1.0F + 2.2F * (k - 1) * (k - 1) * (k - 1) + 1.2F * (k - 1) * (k - 1);
        int typed = (int) (age / 22);
        int left = -width / 2 - 6, right = width / 2 + 6, top = -(lines.size() * 10 + 13), bottom = -5;

        matrices.push();
        matrices.translate(0.0, entity.getHeight() + (entity.isCustomNameVisible() ? 0.8 : 0.45), 0.0);
        matrices.multiply(dispatcher.getRotation());
        matrices.scale(0.022F * pop, -0.022F * pop, 0.022F * pop);
        var panel = vertices.getBuffer(RenderLayer.getTextBackground());
        Matrix4f m = matrices.peek().getPositionMatrix();
        int gold = 0xF0C9A25A, dark = 0xE81A1424;
        // Moldura em faixas que não se sobrepõem, para não tremeluzir.
        fill(panel, m, left + 1, top, right - 1, top + 1, gold, light);
        fill(panel, m, left + 1, bottom - 1, right - 1, bottom, gold, light);
        fill(panel, m, left, top + 1, left + 1, bottom - 1, gold, light);
        fill(panel, m, right - 1, top + 1, right, bottom - 1, gold, light);
        fill(panel, m, left + 1, top + 1, right - 1, bottom - 1, dark, light);
        fill(panel, m, -3, bottom, 3, bottom + 2, gold, light);
        fill(panel, m, -1, bottom + 2, 1, bottom + 4, gold, light);
        matrices.translate(0.0F, 0.0F, 0.4F);
        Matrix4f front = matrices.peek().getPositionMatrix();
        int y = top + 5;
        for (String line : lines) {
            if (typed > 0)
                font.draw(line.substring(0, Math.min(typed, line.length())), -font.getWidth(line) / 2.0F, y,
                        0xFFF4EBD6, false, front, vertices, TextRenderer.TextLayerType.NORMAL, 0, light);
            typed -= line.length();
            y += 10;
        }
        matrices.pop();
    }

    private static void fill(VertexConsumer panel, Matrix4f m, int x1, int y1, int x2, int y2, int color, int light) {
        panel.vertex(m, x1, y1, 0.0F).color(color).light(light);
        panel.vertex(m, x1, y2, 0.0F).color(color).light(light);
        panel.vertex(m, x2, y2, 0.0F).color(color).light(light);
        panel.vertex(m, x2, y1, 0.0F).color(color).light(light);
    }

    @Override
    public Identifier getTexture(VerdenResidentEntity entity) {
        return VerdenWorldMod.id("textures/entity/v2/resident_" + lookOf(entity) + ".png");
    }

    /** Nome da aparência; moradores comuns variam entre cinco, de forma estável por indivíduo. */
    static String lookOf(VerdenResidentEntity entity) {
        String path = profileSkin(entity).getPath();
        String name = path.substring(path.lastIndexOf('/') + 1)
                .replace(".png", "").replace("_procedural", "");
        if (!name.equals("local")) return name;
        if (!entity.isIntroductionCrowd()
                && ResidentProfile.TRAVELER.id().equals(entity.getProfileId())) return "traveler";
        int variant = Math.floorMod(entity.getUuid().hashCode(), 5);
        return variant == 0 ? "local" : "local_" + (variant + 1);
    }

    private static Identifier profileSkin(VerdenResidentEntity entity) {
        if (entity.isIntroductionCrowd()) {
            // Variações puramente visuais reutilizam skins já existentes; não
            // atribuem nomes, profissões ou identidades dos moradores ao figurante.
            return switch (Math.floorMod(entity.getIntroductionCrowdSlot(), 5)) {
                case 0 -> VerdenWorldMod.id("textures/entity/residents/amalia.png");
                case 1 -> VerdenWorldMod.id("textures/entity/residents/tomas.png");
                case 2 -> VerdenWorldMod.id("textures/entity/residents/ivo.png");
                case 3 -> VerdenWorldMod.id("textures/entity/residents/market_vendor.png");
                default -> VerdenWorldMod.id("textures/entity/residents/local.png");
            };
        }
        return entity.getResidentProfile().skin();
    }
}
