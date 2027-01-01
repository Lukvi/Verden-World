package io.github.lukvi.verdenworld;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;

/** Itens próprios das missões da Prosa. Modelos em tools/arte/prosa_itens.py. */
public final class ProsaContent {
    private static final java.util.List<Item> ALL = new java.util.ArrayList<>();

    public static final Item FLOR_DE_LUNIA = item("flor_de_lunia", 1);
    public static final Item PAPOULA_RUBRA = item("papoula_rubra", 64);
    public static final Item FEIXE_DE_LENHA = item("feixe_de_lenha", 64);
    public static final Item FEIXE_DE_TRIGO = item("feixe_de_trigo", 64);
    public static final Item FIEIRA_DE_PEIXES = item("fieira_de_peixes", 16);
    public static final Item BARRA_FORJADA = item("barra_forjada", 64);
    public static final Item CANTARO_DAGUA = item("cantaro_dagua", 1);
    public static final Item ARCHOTE_VIGIA = item("archote_vigia", 64);
    public static final Item LANTERNA_VOTIVA = item("lanterna_votiva", 16);
    public static final Item NOVELO_RUBRO = item("novelo_rubro", 64);

    private ProsaContent() { }

    private static Item item(String name, int max) {
        Item item = Registry.register(Registries.ITEM, VerdenWorldMod.id(name), new Item(new Item.Settings().maxCount(max)));
        ALL.add(item);
        return item;
    }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(RegistryKey.of(RegistryKeys.ITEM_GROUP, VerdenWorldMod.id("verden")))
                .register(entries -> ALL.forEach(entries::add));
    }
}
