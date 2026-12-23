package io.github.lukvi.verdenworld.core;

/**
 * Manifesto de carga de uma remessa. A mesma regra é usada para limitar
 * o que pode ser colocado no porão/carroça sem exceder o peso de transporte.
 */
public record TransportManifest(String from, String to, String itemId,
                                int quantity, int unitWeight, RegionalLogisticsCatalog.Mode mode) {
    public int totalWeight() { return quantity * unitWeight; }

    public static TransportManifest load(RegionalTradeNetwork.Shipment shipment,
                                         int availableAtOrigin) {
        int unitWeight = RegionalLogisticsCatalog.unitWeight(shipment.itemId());
        int capacity = RegionalLogisticsCatalog.weightCapacity(
                RegionalLogisticsCatalog.Mode.valueOf(shipment.mode().name()));
        int quantity = Math.max(0, Math.min(shipment.amount(),
                Math.min(availableAtOrigin, capacity / Math.max(1, unitWeight))));
        return new TransportManifest(shipment.from(), shipment.to(), shipment.itemId(),
                quantity, unitWeight, RegionalLogisticsCatalog.Mode.valueOf(shipment.mode().name()));
    }

    public boolean isEmpty() { return quantity <= 0; }
}
