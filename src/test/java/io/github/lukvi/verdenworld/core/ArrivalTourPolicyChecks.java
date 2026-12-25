package io.github.lukvi.verdenworld.core;

public final class ArrivalTourPolicyChecks {
    public static void main(String[] args) {
        require(ArrivalTourPolicy.shot(-1) == 0, "negative time clamps");
        require(ArrivalTourPolicy.shot(45) == 1, "shot two boundary");
        require(ArrivalTourPolicy.shot(90) == 2, "shot three boundary");
        require(ArrivalTourPolicy.shot(135) == 3, "shot four boundary");
        require(ArrivalTourPolicy.shot(999) == 3, "shot index bounded");
        var first = ArrivalTourPolicy.camera(0, 0);
        var middle = ArrivalTourPolicy.camera(90, 0);
        var last = ArrivalTourPolicy.camera(180, 0);
        require(first.yawOffset() < middle.yawOffset(), "panorama moves right");
        require(last.yawOffset() > middle.yawOffset(), "panorama completes sweep");
        require(ArrivalTourPolicy.fade(0) == 1.0F, "opening fade");
        require(ArrivalTourPolicy.fade(90) == 0.0F, "middle remains visible");
        require(ArrivalTourPolicy.fade(180) == 1.0F, "closing fade");
        System.out.println("ArrivalTourPolicyChecks: OK");
    }
    private static void require(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
}
