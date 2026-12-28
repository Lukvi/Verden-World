package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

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
