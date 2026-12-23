package io.github.lukvi.verdenworld.item;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Itens de ofícios e alimentação transcritos do catálogo público de profissões do VerdenSite. */
public final class CanonItems {
    private CanonItems() { }

    private static Item ingredient(String id) {
        return Registry.register(Registries.ITEM, VerdenWorldMod.id(id), new Item(new Item.Settings()));
    }

    private static Item food(String id, int nutrition, float saturation) {
        FoodComponent component = new FoodComponent.Builder().nutrition(nutrition).saturationModifier(saturation).build();
        return Registry.register(Registries.ITEM, VerdenWorldMod.id(id), new Item(new Item.Settings().food(component)));
    }

    // Ingredientes e matérias-primas do catálogo de profissões do VerdenSite.
    public static final Item CARNE_FRESCA = ingredient("carne_fresca");
    public static final Item SAL_GROSSO = ingredient("sal_grosso");
    public static final Item FARINHA = ingredient("farinha");
    public static final Item AGUA_PURA = ingredient("agua_pura");
    public static final Item ERVA_COMUM = ingredient("erva_comum");
    public static final Item PLANTA_FERMENTAVEL = ingredient("planta_fermentavel");
    public static final Item COGUMELO_COMUM = ingredient("cogumelo_comum");

    // Espécies de peixe nomeadas no sistema de pescaria do VerdenSite.
    public static final Item PEIXE_JHOET = food("peixe_jhoet", 1, 0.1f);
    public static final Item PEIXE_DELL_AENDER = food("peixe_dell_aender", 1, 0.1f);
    public static final Item PEIXE_OROKE = food("peixe_oroke", 1, 0.1f);
    public static final Item PEIXE_LEVERKLE = food("peixe_leverkle", 1, 0.1f);
    public static final Item OKDRE_PIXINIL = food("okdre_pixinil", 1, 0.1f);
    public static final Item OKDRE_TURINGUI = food("okdre_turingui", 1, 0.1f);
    public static final Item OKDRE_QUINRONEM = food("okdre_quinronem", 1, 0.1f);
    public static final Item PEIXE_WAERALHIQUINTUS = food("peixe_waeralhiquintus", 1, 0.1f);

    // Preparos do catálogo de receitas de cozinheiro e herborista.
    public static final Item CARNE_ASSADA = food("carne_assada", 6, 0.6f);
    public static final Item PEIXE_GRELHADO = food("peixe_grelhado", 6, 0.6f);
    public static final Item SOPA_DE_ERVAS = food("sopa_de_ervas", 6, 0.7f);
    public static final Item PAO_RUSTICO = food("pao_rustico", 5, 0.6f);
    public static final Item CALDO_DE_RAIZ_DOCE = food("caldo_de_raiz_doce", 6, 0.7f);
    public static final Item ENSOPADO_DE_CACA = food("ensopado_de_caca", 8, 0.8f);
    public static final Item TORTA_DE_PEIXE = food("torta_de_peixe", 8, 0.8f);
    public static final Item BANQUETE_DO_CACADOR = food("banquete_do_cacador", 10, 0.9f);
    public static final Item FESTIM_REAL = food("festim_real", 14, 1.0f);
    public static final Item BANQUETE_DOS_DEUSES = food("banquete_dos_deuses", 16, 1.2f);
    public static final Item CHA_DE_ERVAS = food("cha_de_ervas", 3, 0.4f);
    public static final Item INFUSAO_DE_COGUMELO = food("infusao_de_cogumelo", 4, 0.5f);

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> {
            entries.add(CARNE_FRESCA); entries.add(SAL_GROSSO); entries.add(FARINHA); entries.add(AGUA_PURA);
            entries.add(ERVA_COMUM); entries.add(PLANTA_FERMENTAVEL); entries.add(COGUMELO_COMUM);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FOOD_AND_DRINK).register(entries -> {
            entries.add(PEIXE_JHOET); entries.add(PEIXE_DELL_AENDER); entries.add(PEIXE_OROKE); entries.add(PEIXE_LEVERKLE);
            entries.add(OKDRE_PIXINIL); entries.add(OKDRE_TURINGUI); entries.add(OKDRE_QUINRONEM); entries.add(PEIXE_WAERALHIQUINTUS);
            entries.add(CARNE_ASSADA); entries.add(PEIXE_GRELHADO); entries.add(SOPA_DE_ERVAS); entries.add(PAO_RUSTICO);
            entries.add(CALDO_DE_RAIZ_DOCE); entries.add(ENSOPADO_DE_CACA); entries.add(TORTA_DE_PEIXE);
            entries.add(BANQUETE_DO_CACADOR); entries.add(FESTIM_REAL); entries.add(BANQUETE_DOS_DEUSES);
            entries.add(CHA_DE_ERVAS); entries.add(INFUSAO_DE_COGUMELO);
        });
    }
}
