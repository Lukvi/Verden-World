package io.github.lukvi.verdenworld.core;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Encargos cotidianos pedidos por moradores. Gameplay original, ligado ao ofício de cada lugar. */
public final class ErrandPolicy {
    public record Errand(String itemId, int amount, int monters, int experience, String request) { }

    private static final Map<String, List<Errand>> ERRANDS = Map.ofEntries(
            Map.entry("jord", List.of(
                    e("minecraft:coal", 8, 6, "As lamparinas da minha rua estão fracas. Preciso de carvão."),
                    e("minecraft:iron_ingot", 4, 9, "Um portão de ferro pede conserto. Traga-me lingotes."))),
            Map.entry("flerin", List.of(
                    e("minecraft:clay_ball", 16, 6, "A parede rachou. Com argila eu faço adobe novo."),
                    e("minecraft:wheat", 12, 5, "Falta palha e grão na despensa. Traga trigo."))),
            Map.entry("nagdaar", List.of(
                    e("minecraft:bread", 4, 3, "Em casa não há o que comer. Qualquer pão serve. Não posso pagar muito."),
                    e("minecraft:wheat", 8, 3, "O telhado de palha não aguenta outra chuva. Trigo ajudaria."))),
            Map.entry("veroogh", List.of(
                    e("minecraft:leather", 5, 9, "Tenho encomenda de mantos e me falta couro."),
                    e("minecraft:spruce_log", 10, 6, "A lareira não pode apagar neste frio. Traga lenha de abeto."))),
            Map.entry("montainezz", List.of(
                    e("minecraft:pink_petals", 6, 6, "Quero enfeitar a entrada do templo com pétalas rosas."),
                    e("minecraft:candle", 4, 8, "As velas do templo estão no fim."))),
            Map.entry("geerd", List.of(
                    e("minecraft:carrot", 10, 5, "A panela de sopa não pode parar. Traga cenouras."),
                    e("minecraft:oak_log", 10, 6, "Os viajantes chegam gelados. Preciso de lenha."))),
            Map.entry("villaes", List.of(
                    e("minecraft:cod", 6, 6, "A rede voltou vazia. Pode arranjar bacalhau?"),
                    e("minecraft:string", 6, 6, "Preciso de linha para remendar a rede."))),
            Map.entry("okse", List.of(
                    e("minecraft:oak_planks", 24, 7, "Um barco precisa de tábuas antes da maré."),
                    e("minecraft:poppy", 6, 4, "Meu jardim sofreu com o vento. Traga algumas papoulas."))),
            Map.entry("verfaeg", List.of(
                    e("minecraft:white_wool", 6, 8, "Sem lã não termino o tapete."),
                    e("minecraft:torch", 12, 5, "Quero a porta bem iluminada de noite. Traga tochas."))),
            Map.entry("rodi", List.of(
                    e("minecraft:lantern", 2, 8, "Lanterna apagada na porta chama agouro. Preciso de duas."),
                    e("minecraft:oak_planks", 20, 6, "A passarela sobre o canal está podre."))),
            Map.entry("hjam", List.of(
                    e("minecraft:stick", 24, 4, "A tenda quase voou. Preciso de estacas."),
                    e("minecraft:charcoal", 8, 6, "A fogueira desta noite depende de carvão vegetal."))));

    private static final List<Errand> GENERIC = List.of(
            e("minecraft:bread", 6, 5, "Pode me arranjar um pouco de pão?"),
            e("minecraft:oak_log", 8, 5, "Estou sem madeira para os consertos."),
            e("minecraft:torch", 10, 4, "Preciso de tochas em casa."));

    private ErrandPolicy() { }

    private static Errand e(String item, int amount, int monters, String request) {
        return new Errand(item, amount, monters, 20 + monters * 2, request);
    }

    public static List<Errand> options(String settlementId) {
        return settlementId == null ? GENERIC : ERRANDS.getOrDefault(settlementId, GENERIC);
    }

    /** Mesmo morador, mesmo dia: mesmo pedido. */
    public static Errand offer(String settlementId, UUID resident, long day) {
        List<Errand> options = options(settlementId);
        return options.get((int) Math.floorMod(resident.hashCode() * 31L + day, (long) options.size()));
    }
}
