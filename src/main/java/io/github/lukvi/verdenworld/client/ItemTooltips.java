package io.github.lukvi.verdenworld.client;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

/** Descrição de cada item de Verden, lida dos arquivos de idioma. */
final class ItemTooltips {
    private ItemTooltips() { }

    static void register() {
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            Identifier id = Registries.ITEM.getId(stack.getItem());
            if (!id.getNamespace().equals("verden_world")) return;
            String key = "tooltip.verden_world." + id.getPath();
            int at = Math.min(1, lines.size());
            if (I18n.hasTranslation(key)) {
                lines.add(at++, Text.translatable(key).formatted(Formatting.GRAY, Formatting.ITALIC));
            }
            if (I18n.hasTranslation(key + ".use")) {
                lines.add(at, Text.translatable(key + ".use").formatted(Formatting.GOLD));
            }
        });
    }
}
