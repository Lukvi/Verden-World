package io.github.lukvi.verdenworld.client;

import net.minecraft.util.Util;

/** Como se comporta o corpo de quem está na conversa: fala com as mãos, concorda ou nega. */
final class DialogueActing {
    static int entity = -1;
    static boolean talking;
    static String mood = "";
    static long since;

    private DialogueActing() { }

    static void react(String next) {
        mood = next;
        since = Util.getMeasuringTimeMs();
    }

    static void clear() {
        entity = -1;
        talking = false;
        mood = "";
    }

    static void pose(net.minecraft.client.model.ModelPart head, net.minecraft.client.model.ModelPart rightArm,
                     net.minecraft.client.model.ModelPart leftArm, float time) {
        long age = Util.getMeasuringTimeMs() - since;
        boolean reacting = !mood.isEmpty() && age < 1800;
        if (reacting && mood.equals("dislike")) {
            // Braços cruzados e a cabeça dizendo que não.
            head.yaw += (float) Math.sin(age / 110.0) * 0.32F * (1.0F - age / 1800.0F);
            rightArm.pitch = -0.95F;
            rightArm.yaw = -0.65F;
            leftArm.pitch = -0.85F;
            leftArm.yaw = 0.65F;
            return;
        }
        if (reacting) {
            head.pitch += (float) Math.abs(Math.sin(age / 170.0)) * 0.24F * (1.0F - age / 1800.0F);
            if (mood.equals("love")) {
                rightArm.pitch = -1.0F;
                rightArm.yaw = -0.55F;
                leftArm.pitch = -1.0F;
                leftArm.yaw = 0.55F;
                return;
            }
        }
        if (!talking) return;
        head.pitch += (float) Math.sin(time * 0.45F) * 0.05F;
        head.roll += (float) Math.sin(time * 0.11F) * 0.06F;
        // Gesticula com uma mão e, de vez em quando, com as duas.
        rightArm.pitch = -0.55F + (float) Math.sin(time * 0.28F) * 0.3F;
        rightArm.roll = 0.12F + (float) Math.sin(time * 0.17F) * 0.12F;
        rightArm.yaw = -0.2F;
        if (Math.sin(time * 0.045F) > 0.35) {
            leftArm.pitch = -0.45F + (float) Math.sin(time * 0.31F + 1.7F) * 0.25F;
            leftArm.roll = -0.14F;
        }
    }
}
