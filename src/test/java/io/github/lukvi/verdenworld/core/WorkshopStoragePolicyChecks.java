package io.github.lukvi.verdenworld.core;

public final class WorkshopStoragePolicyChecks {
    public static void main(String[] args) {
        require(WorkshopStoragePolicy.canProduce(3, 1, 3, 1),
                "exact input and output capacity is accepted");
        require(WorkshopStoragePolicy.canProduce(8, 64, 3, 4),
                "surplus ingredients and capacity are accepted");
        require(!WorkshopStoragePolicy.canProduce(2, 64, 3, 1),
                "insufficient ingredients reject the storage");
        require(!WorkshopStoragePolicy.canProduce(3, 0, 3, 1),
                "full storage rejects the production");
        require(!WorkshopStoragePolicy.canProduce(3, 3, 3, 4),
                "partial output capacity rejects the production");
        require(!WorkshopStoragePolicy.canProduce(0, 64, 0, 1),
                "zero input requirement is rejected");
        require(!WorkshopStoragePolicy.canProduce(64, 64, 1, 0),
                "zero output requirement is rejected");
        require(!WorkshopStoragePolicy.canProduce(-1, 64, 1, 1),
                "negative available input is rejected");
        require(!WorkshopStoragePolicy.canProduce(64, -1, 1, 1),
                "negative capacity is rejected");
        require(WorkshopStoragePolicy.shouldPreferConsignmentStorage(true, true, false),
                "connected marked consignment storage is preferred over an ordinary chest");
        require(!WorkshopStoragePolicy.shouldPreferConsignmentStorage(true, false, false),
                "marked storage outside market pickup range is not preferred");
        require(!WorkshopStoragePolicy.shouldPreferConsignmentStorage(false, true, false),
                "ordinary storage is never treated as consignment");
        require(!WorkshopStoragePolicy.shouldPreferConsignmentStorage(true, true, true),
                "a second consignment chest does not displace the selected one");
        System.out.println("WorkshopStoragePolicyChecks: OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
