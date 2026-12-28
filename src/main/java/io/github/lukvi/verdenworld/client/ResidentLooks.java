package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import java.util.Set;

/** Gerado por tools/arte/criaturas.py; edite o script, não este arquivo. */
final class ResidentLooks {
    private ResidentLooks() { }

    static final String[] HEAD = {"nose", "hair_long", "hair_sides", "bun", "beard", "hat_brim", "hat_crown", "hood", "helmet", "crown"};
    static final String[] BODY = {"skirt", "cape", "satchel", "collar"};

    static void addExtras(ModelPartData p_head, ModelPartData p_body) {
        p_head.addChild("nose", ModelPartBuilder.create().uv(56, 110)
                .cuboid(-0.8F, -3.8F, -4.9F, 1.6F, 2.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hair_long", ModelPartBuilder.create().uv(52, 83)
                .cuboid(-4.4F, -7.0F, 3.2F, 8.8F, 11.0F, 1.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hair_sides", ModelPartBuilder.create().uv(36, 97)
                .cuboid(-4.5F, -8.4F, -3.8F, 9.0F, 3.0F, 8.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("bun", ModelPartBuilder.create().uv(108, 97)
                .cuboid(-2.5F, -10.0F, 1.0F, 5.0F, 4.0F, 4.5F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("beard", ModelPartBuilder.create().uv(28, 110)
                .cuboid(-3.0F, -1.8F, -4.8F, 6.0F, 3.6F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hat_brim", ModelPartBuilder.create().uv(0, 83)
                .cuboid(-6.5F, -7.8F, -6.5F, 13.0F, 1.0F, 13.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hat_crown", ModelPartBuilder.create().uv(74, 83)
                .cuboid(-4.3F, -11.0F, -4.3F, 8.6F, 3.4F, 8.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hood", ModelPartBuilder.create().uv(0, 64)
                .cuboid(-4.6F, -9.0F, -3.6F, 9.2F, 9.6F, 8.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("helmet", ModelPartBuilder.create().uv(0, 97)
                .cuboid(-4.5F, -9.4F, -4.5F, 9.0F, 4.0F, 9.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("skirt", ModelPartBuilder.create().uv(38, 64)
                .cuboid(-4.6F, 9.0F, -2.8F, 9.2F, 8.5F, 5.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("cape", ModelPartBuilder.create().uv(70, 64)
                .cuboid(-4.5F, 0.0F, 2.2F, 9.0F, 14.0F, 0.7F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("satchel", ModelPartBuilder.create().uv(44, 110)
                .cuboid(-1.2F, 7.0F, -2.0F, 3.6F, 4.0F, 1.8F),
                ModelTransform.pivot(-2.6F, 2.6F, -1.2F));
        p_body.addChild("collar", ModelPartBuilder.create().uv(0, 110)
                .cuboid(-4.4F, -0.4F, -2.5F, 8.8F, 1.8F, 5.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("crown", ModelPartBuilder.create().uv(72, 97)
                .cuboid(-4.4F, -10.6F, -4.4F, 8.8F, 2.4F, 8.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
    }

    static Set<String> hidden(String look) {
        return switch (look) {
            case "amalia" -> Set.of("beard", "cap_top", "cape", "crown", "hair_long", "hat_brim", "hat_crown", "helmet", "hood", "patrol_shield", "patrol_spear", "satchel", "vendor_cap");
            case "tomas" -> Set.of("bun", "cap_top", "cape", "collar", "crown", "hair_long", "helmet", "hood", "patrol_shield", "patrol_spear", "skirt", "vendor_apron", "vendor_cap");
            case "ivo" -> Set.of("bun", "cap_top", "cape", "crown", "hair_long", "hat_brim", "hat_crown", "helmet", "hood", "patrol_shield", "patrol_spear", "skirt", "vendor_cap");
            case "lina" -> Set.of("beard", "bun", "cap_top", "cape", "crown", "hat_brim", "hat_crown", "helmet", "hood", "patrol_shield", "patrol_spear", "satchel", "vendor_cap");
            case "nagdaar_patrol" -> Set.of("bun", "cap_top", "collar", "crown", "hair_long", "hair_sides", "hat_brim", "hat_crown", "hood", "satchel", "skirt", "vendor_apron", "vendor_cap");
            case "market_vendor" -> Set.of("bun", "cape", "crown", "hair_long", "hat_brim", "hat_crown", "helmet", "hood", "patrol_shield", "patrol_spear", "skirt");
            case "traveler" -> Set.of("beard", "bun", "cap_top", "collar", "crown", "hair_long", "hair_sides", "hat_brim", "hat_crown", "helmet", "patrol_shield", "patrol_spear", "skirt", "vendor_apron", "vendor_cap");
            case "local_2" -> Set.of("beard", "bun", "cap_top", "cape", "collar", "crown", "hat_brim", "hat_crown", "helmet", "hood", "patrol_shield", "patrol_spear", "satchel", "vendor_apron", "vendor_cap");
            case "local_3" -> Set.of("beard", "bun", "cap_top", "cape", "collar", "crown", "hair_long", "helmet", "hood", "patrol_shield", "patrol_spear", "satchel", "skirt", "vendor_apron", "vendor_cap");
            case "local_4" -> Set.of("beard", "cap_top", "cape", "crown", "hair_long", "hat_brim", "hat_crown", "helmet", "hood", "patrol_shield", "patrol_spear", "satchel", "vendor_cap");
            case "local_5" -> Set.of("bun", "cap_top", "collar", "crown", "hair_long", "hat_brim", "hat_crown", "helmet", "hood", "patrol_shield", "patrol_spear", "satchel", "skirt", "vendor_apron", "vendor_cap");
            case "guard_flerin" -> Set.of("beard", "bun", "cap_top", "collar", "crown", "hair_long", "hair_sides", "hat_brim", "hat_crown", "hood", "satchel", "skirt", "vendor_apron", "vendor_cap");
            case "guard_jord" -> Set.of("beard", "bun", "cap_top", "collar", "crown", "hair_long", "hair_sides", "hat_brim", "hat_crown", "hood", "satchel", "skirt", "vendor_apron", "vendor_cap");
            case "guard_veroogh" -> Set.of("beard", "bun", "cap_top", "collar", "crown", "hair_long", "hair_sides", "hat_brim", "hat_crown", "hood", "satchel", "skirt", "vendor_apron", "vendor_cap");
            case "guard_nagdaar" -> Set.of("bun", "cap_top", "collar", "crown", "hair_long", "hair_sides", "hat_brim", "hat_crown", "hood", "satchel", "skirt", "vendor_apron", "vendor_cap");
            case "rainha_lena" -> Set.of("beard", "bun", "cap_top", "hair_long", "hat_brim", "hat_crown", "helmet", "hood", "patrol_shield", "patrol_spear", "satchel", "vendor_apron", "vendor_cap");
            case "rei_konge" -> Set.of("beard", "bun", "cap_top", "hat_brim", "hat_crown", "helmet", "hood", "patrol_shield", "patrol_spear", "satchel", "skirt", "vendor_apron", "vendor_cap");
            case "rainha_harley" -> Set.of("beard", "bun", "cap_top", "cape", "hat_brim", "hat_crown", "helmet", "hood", "patrol_shield", "patrol_spear", "satchel", "vendor_apron", "vendor_cap");
            case "rei_kizaki" -> Set.of("bun", "cap_top", "collar", "hat_brim", "hat_crown", "helmet", "hood", "patrol_shield", "patrol_spear", "satchel", "skirt", "vendor_apron", "vendor_cap");
            case "cavaleiro_esmeralda" -> Set.of("beard", "bun", "cap_top", "collar", "crown", "hair_long", "hair_sides", "hat_brim", "hat_crown", "hood", "satchel", "skirt", "vendor_apron", "vendor_cap");
            case "arauto" -> Set.of("beard", "bun", "cap_top", "cape", "crown", "hair_long", "helmet", "hood", "patrol_shield", "patrol_spear", "skirt", "vendor_apron", "vendor_cap");
            default -> Set.of("beard", "bun", "cap_top", "cape", "crown", "hair_long", "hat_brim", "hat_crown", "helmet", "hood", "patrol_shield", "patrol_spear", "satchel", "skirt", "vendor_apron", "vendor_cap");
        };
    }
}
