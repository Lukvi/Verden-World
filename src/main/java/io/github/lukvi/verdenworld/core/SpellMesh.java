package io.github.lukvi.verdenworld.core;

/**
 * Modelos 3D dos feitiços, montados em código. Java puro: o jogo e a prévia desenham
 * exatamente a mesma geometria. +Z é a frente do feitiço, +Y é para cima.
 */
public final class SpellMesh {
    public interface Sink {
        void quad(float ax, float ay, float az, float bx, float by, float bz,
                  float cx, float cy, float cz, float dx, float dy, float dz, int argb);
    }

    private static final float TAU = (float) (Math.PI * 2);

    private final Sink sink;
    private final int color;
    private final int bright;
    private final int dark;
    private final float age;
    /** Linhas de uma transformação 3×4. */
    private final float[] m = {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0};
    private final float[][] stack = new float[12][12];
    private int depth;

    private SpellMesh(Sink sink, String school, float age) {
        this.sink = sink;
        this.color = ArcaneArts.color(school);
        this.bright = mix(color, 0xFFFFFF, 0.65F);
        this.dark = mix(color, 0x0B0614, 0.55F);
        this.age = age;
    }

    /** Forma de projétil de cada escola. */
    public static String projectile(String school) {
        return switch (school) {
            case "fire", "frost", "storm", "shadow", "light", "nature", "blood", "sound", "wind", "earth", "steel" ->
                    school;
            default -> "arcane";
        };
    }

    public static void build(String form, String school, float age, Sink sink) {
        SpellMesh mesh = new SpellMesh(sink, school, age);
        switch (form) {
            case "fire" -> mesh.fire();
            case "frost" -> mesh.frost();
            case "storm" -> mesh.storm();
            case "shadow" -> mesh.shadow();
            case "light" -> mesh.light();
            case "nature" -> mesh.nature();
            case "blood" -> mesh.blood();
            case "sound" -> mesh.sound();
            case "wind" -> mesh.wind();
            case "earth" -> mesh.earth();
            case "steel" -> mesh.dagger();
            case "card" -> mesh.card();
            case "circle" -> mesh.circle();
            case "wave" -> mesh.wave();
            case "shield" -> mesh.shield();
            case "slash" -> mesh.slash();
            case "spikes" -> mesh.spikes();
            case "cage" -> mesh.cage();
            case "pillar" -> mesh.pillar();
            case "totem" -> mesh.totem();
            default -> mesh.arcane();
        }
    }

    // ------------------------------------------------------------------ formas

    private void fire() {
        float pulse = 1.0F + 0.08F * sin(age * 0.9F);
        push();
        turn(age * 0.21F, age * 0.17F, 0);
        ball(0, 0, 0, 0.17F * pulse, 8, 6, 0xFF, bright, 0.0F);
        ball(0, 0, 0, 0.27F * pulse, 8, 6, 0x70, color, 0.14F);
        pop();
        for (int i = 0; i < 9; i++) {
            float angle = TAU * i / 9 + age * 0.3F;
            float reach = 0.17F + 0.05F * sin(age * 0.7F + i * 2);
            float tail = -0.55F - 0.2F * sin(age * 1.1F + i * 1.7F);
            spike(cos(angle) * reach, sin(angle) * reach, -0.02F,
                    cos(angle) * reach * 0.25F, sin(angle) * reach * 0.25F, tail, 0.085F, 0xB0,
                    i % 2 == 0 ? color : 0xFF4A1E);
        }
        orbit(6, 0.42F, 0.035F, 0.5F, bright);
    }

    private void frost() {
        push();
        turn(0, 0, age * 0.18F);
        crystal(0, 0, 0.05F, 0.14F, 0.62F, 0.34F, 6, 0xF0, mix(color, 0xFFFFFF, 0.35F));
        crystal(0, 0, 0.05F, 0.19F, 0.46F, 0.26F, 6, 0x50, color);
        for (int i = 0; i < 6; i++) {
            float angle = TAU * i / 6;
            spike(cos(angle) * 0.1F, sin(angle) * 0.1F, -0.05F, cos(angle) * 0.34F, sin(angle) * 0.34F, -0.34F,
                    0.055F, 0xE0, bright);
        }
        pop();
        orbit(5, 0.38F, 0.04F, -0.25F, bright);
        torus(0, 0, -0.28F, 0.27F, 0.012F, 20, 0xC0, color, 0);
    }

    private void storm() {
        push();
        turn(age * 0.5F, age * 0.4F, 0);
        octa(0, 0, 0, 0.17F, 0.17F, 0.17F, 0xFF, bright);
        octa(0, 0, 0, 0.24F, 0.11F, 0.11F, 0x80, color);
        pop();
        int beat = (int) (age / 2);
        for (int arc = 0; arc < 6; arc++) {
            float px = 0;
            float py = 0;
            float pz = 0;
            float dx = noise(beat, arc, 1);
            float dy = noise(beat, arc, 2);
            float dz = noise(beat, arc, 3);
            float length = Math.max(0.2F, (float) Math.sqrt(dx * dx + dy * dy + dz * dz));
            for (int step = 1; step <= 4; step++) {
                float reach = 0.13F * step / length;
                float x = dx * reach + noise(beat, arc, step * 7) * 0.07F;
                float y = dy * reach + noise(beat, arc, step * 11) * 0.07F;
                float z = dz * reach + noise(beat, arc, step * 13) * 0.07F;
                beam(px, py, pz, x, y, z, 0.026F - step * 0.004F, 0xF0, step < 3 ? bright : color);
                px = x;
                py = y;
                pz = z;
            }
        }
        push();
        turn(1.1F, age * 0.22F, 0);
        torus(0, 0, 0, 0.36F, 0.011F, 24, 0x90, color, 0);
        pop();
    }

    private void shadow() {
        push();
        turn(age * 0.13F, age * 0.19F, 0);
        ball(0, 0, 0, 0.17F, 8, 6, 0xFF, 0x160A24, 0.0F);
        ball(0, 0, 0, 0.25F, 8, 6, 0x66, color, 0.22F);
        pop();
        for (int ring = 0; ring < 3; ring++) {
            push();
            turn(ring * 1.05F + age * 0.09F, ring * 2.1F - age * 0.14F, 0);
            torus(0, 0, 0, 0.32F + ring * 0.03F, 0.016F, 24, 0xB0, color, 0);
            octa(0.32F + ring * 0.03F, 0, 0, 0.04F, 0.04F, 0.04F, 0xFF, bright);
            pop();
        }
        for (int i = 0; i < 4; i++) {
            float angle = TAU * i / 4 - age * 0.11F;
            ribbon(cos(angle) * 0.13F, sin(angle) * 0.13F, angle, 0.8F, 0.06F, dark);
        }
    }

    private void light() {
        push();
        turn(0, 0, age * 0.14F);
        ball(0, 0, 0, 0.13F, 8, 6, 0xFF, 0xFFFFFF, 0.0F);
        for (int i = 0; i < 8; i++) {
            float angle = TAU * i / 8;
            float length = i % 2 == 0 ? 0.52F : 0.32F;
            length *= 1.0F + 0.08F * sin(age * 0.5F + i);
            spike(cos(angle) * 0.09F, sin(angle) * 0.09F, 0, cos(angle) * length, sin(angle) * length, 0,
                    0.06F, 0xD8, bright);
        }
        spike(0, 0, 0.08F, 0, 0, 0.5F, 0.07F, 0xE0, bright);
        spike(0, 0, -0.08F, 0, 0, -0.62F, 0.07F, 0xA0, color);
        torus(0, 0, 0, 0.33F, 0.014F, 28, 0xC0, color, 0);
        pop();
        push();
        turn(0, age * -0.2F, 0);
        torus(0, 0, 0, 0.41F, 0.008F, 28, 0x80, color, 0);
        pop();
    }

    private void nature() {
        push();
        turn(0, 0, age * 0.16F);
        crystal(0, 0, 0, 0.13F, 0.26F, 0.22F, 7, 0xFF, 0x8A6A32);
        for (int i = 0; i < 5; i++) {
            float angle = TAU * i / 5;
            leaf(cos(angle) * 0.12F, sin(angle) * 0.12F, -0.05F, angle, 0.34F, color);
        }
        pop();
        for (int vine = 0; vine < 2; vine++) {
            float phase = vine * TAU / 2 + age * 0.3F;
            float px = cos(phase) * 0.22F;
            float py = sin(phase) * 0.22F;
            float pz = 0.15F;
            for (int step = 1; step <= 10; step++) {
                float a = phase + step * 0.6F;
                float r = 0.22F - step * 0.012F;
                float x = cos(a) * r;
                float y = sin(a) * r;
                float z = 0.15F - step * 0.08F;
                beam(px, py, pz, x, y, z, 0.022F, 0xF0, 0x3E7A2E);
                if (step % 3 == 0) leaf(x, y, z, a, 0.13F, bright);
                px = x;
                py = y;
                pz = z;
            }
        }
    }

    private void blood() {
        float beat = 1.0F + 0.12F * Math.max(0, sin(age * 0.8F));
        drop(0, 0, 0, 0.19F * beat, 0.55F, 0xFF, color);
        drop(0, 0, 0.01F, 0.25F * beat, 0.62F, 0x55, dark);
        for (int i = 0; i < 5; i++) {
            float angle = TAU * i / 5 + age * 0.35F;
            float z = -0.25F - ((age * 0.06F + i * 0.21F) % 0.6F);
            drop(cos(angle) * 0.24F, sin(angle) * 0.24F, z, 0.048F, 0.16F, 0xE0, color);
        }
        push();
        turn(1.57F, 0, age * 0.25F);
        torus(0, 0, 0, 0.3F, 0.012F, 6, 0xA0, color, 0);
        pop();
    }

    private void sound() {
        for (int i = 0; i < 4; i++) {
            float travel = (age * 0.05F + i * 0.25F) % 1.0F;
            torus(0, 0, 0.35F - travel * 0.9F, 0.1F + travel * 0.32F, 0.022F - travel * 0.014F, 24,
                    (int) (0xF0 - travel * 0xA0), i % 2 == 0 ? color : bright, 0);
        }
        for (int i = 0; i < 3; i++) {
            float angle = TAU * i / 3 + age * 0.16F;
            float x = cos(angle) * 0.3F;
            float y = sin(angle) * 0.3F;
            octa(x, y, 0, 0.065F, 0.05F, 0.05F, 0xFF, bright);
            beam(x + 0.05F, y, 0, x + 0.05F, y + 0.21F, 0, 0.012F, 0xFF, bright);
            beam(x + 0.05F, y + 0.21F, 0, x + 0.13F, y + 0.14F, 0, 0.016F, 0xFF, color);
        }
    }

    private void wind() {
        for (int strand = 0; strand < 4; strand++) {
            float phase = TAU * strand / 4 + age * 0.55F;
            float px = 0;
            float py = 0;
            float pz = 0.3F;
            for (int step = 1; step <= 12; step++) {
                float a = phase + step * 0.45F;
                float r = step * 0.028F;
                float x = cos(a) * r;
                float y = sin(a) * r;
                float z = 0.3F - step * 0.07F;
                beam(px, py, pz, x, y, z, 0.032F - step * 0.002F, 0xE0 - step * 14,
                        strand % 2 == 0 ? bright : color);
                px = x;
                py = y;
                pz = z;
            }
        }
        octa(0, 0, 0.26F, 0.07F, 0.07F, 0.12F, 0xD0, bright);
    }

    private void earth() {
        push();
        turn(age * 0.15F, age * 0.11F, age * 0.07F);
        ball(0, 0, 0, 0.27F, 7, 5, 0xFF, color, 0.3F);
        for (int i = 0; i < 6; i++) {
            float a = i * 2.4F;
            spike(cos(a) * 0.18F, sin(a) * 0.18F, cos(a * 1.7F) * 0.15F, cos(a) * 0.38F, sin(a) * 0.38F,
                    cos(a * 1.7F) * 0.32F, 0.07F, 0xFF, mix(color, 0x3A2A1C, 0.35F));
        }
        pop();
        orbit(5, 0.45F, 0.065F, 0.18F, dark);
    }

    private void dagger() {
        push();
        turn(0, 0, age * 0.6F);
        // Lâmina em losango, fio claro, guarda, cabo trançado e pomo.
        quad4(0, 0, 0.62F, 0.09F, 0, 0.3F, 0, 0.028F, 0.3F, 0, 0.028F, 0.3F, 0xFF, 0xF2F6FF);
        quad4(0, 0, 0.62F, 0, 0.028F, 0.3F, -0.09F, 0, 0.3F, -0.09F, 0, 0.3F, 0xFF, color);
        quad4(0, 0, 0.62F, -0.09F, 0, 0.3F, 0, -0.028F, 0.3F, 0, -0.028F, 0.3F, 0xFF, 0x9AA3B4);
        quad4(0, 0, 0.62F, 0, -0.028F, 0.3F, 0.09F, 0, 0.3F, 0.09F, 0, 0.3F, 0xFF, color);
        crystal(0, 0, 0.12F, 0.075F, 0.2F, 0.17F, 4, 0xFF, color);
        box(-0.17F, -0.035F, -0.09F, 0.17F, 0.035F, -0.04F, 0xFF, 0xD9B25E);
        octa(-0.18F, 0, -0.065F, 0.035F, 0.045F, 0.045F, 0xFF, 0xF4D58A);
        octa(0.18F, 0, -0.065F, 0.035F, 0.045F, 0.045F, 0xFF, 0xF4D58A);
        for (int i = 0; i < 4; i++)
            box(-0.035F, -0.035F, -0.14F - i * 0.055F, 0.035F, 0.035F, -0.095F - i * 0.055F, 0xFF,
                    i % 2 == 0 ? 0x5A3A2A : 0x7A5238);
        octa(0, 0, -0.34F, 0.06F, 0.06F, 0.06F, 0xFF, bright);
        pop();
    }

    private void card() {
        push();
        turn(0, age * 0.45F, sin(age * 0.2F) * 0.4F);
        box(-0.2F, -0.29F, -0.012F, 0.2F, 0.29F, 0.012F, 0xFF, 0xF3E8CF);
        for (float z : new float[] {0.015F, -0.015F}) {
            frame(-0.17F, -0.26F, 0.17F, 0.26F, z, 0.018F, color);
            frame(-0.13F, -0.22F, 0.13F, 0.22F, z, 0.008F, 0xC99A3E);
            quad4(0, 0.13F, z, 0.085F, 0, z, 0, -0.13F, z, -0.085F, 0, z, 0xFF, color);
            quad4(0, 0.06F, z * 1.2F, 0.04F, 0, z * 1.2F, 0, -0.06F, z * 1.2F, -0.04F, 0, z * 1.2F, 0xFF, bright);
        }
        pop();
        orbit(4, 0.38F, 0.025F, 0.4F, bright);
    }

    private void arcane() {
        push();
        turn(age * 0.2F, age * 0.27F, 0);
        octa(0, 0, 0, 0.2F, 0.26F, 0.2F, 0xF0, color);
        cubeEdges(0.21F, 0.012F, bright);
        pop();
        push();
        turn(1.2F, age * 0.18F, 0);
        torus(0, 0, 0, 0.37F, 0.014F, 24, 0xD0, color, 0);
        for (int i = 0; i < 6; i++) rune(cos(TAU * i / 6) * 0.37F, sin(TAU * i / 6) * 0.37F, 0, 0.05F, i, bright);
        pop();
    }

    // --------------------------------------------------------- construções

    /** Círculo rúnico no chão, com raio 1. */
    private void circle() {
        push();
        turn(0, age * 0.06F, 0);
        flatRing(1.0F, 0.94F, 40, 0xE0, color);
        flatRing(0.9F, 0.875F, 40, 0xC0, bright);
        flatRing(0.62F, 0.585F, 32, 0xC0, color);
        for (int i = 0; i < 12; i++) {
            float a = TAU * i / 12;
            flatRune(cos(a) * 0.76F, sin(a) * 0.76F, a, 0.085F, i, bright);
        }
        pop();
        push();
        turn(0, age * -0.09F, 0);
        for (int i = 0; i < 6; i++) {
            float a = TAU * i / 6;
            float b = TAU * (i + 2) / 6;
            flatLine(cos(a) * 0.59F, sin(a) * 0.59F, cos(b) * 0.59F, sin(b) * 0.59F, 0.022F, 0xD0, color);
        }
        flatRing(0.3F, 0.27F, 24, 0xD0, bright);
        for (int i = 0; i < 6; i++) {
            float a = TAU * i / 6;
            push();
            translate(cos(a) * 0.93F, 0.12F + 0.05F * sin(age * 0.2F + i), sin(a) * 0.93F);
            octa(0, 0, 0, 0.035F, 0.09F, 0.035F, 0xE0, bright);
            pop();
        }
        pop();
    }

    /** Onda de choque: anel duplo com cristais na borda (raio 1). */
    private void wave() {
        flatRing(1.0F, 0.86F, 40, 0xB0, color);
        flatRing(0.84F, 0.8F, 40, 0xE0, bright);
        for (int i = 0; i < 20; i++) {
            float a = TAU * i / 20;
            float high = i % 2 == 0 ? 0.3F : 0.17F;
            spike(cos(a) * 0.95F, 0, sin(a) * 0.95F, cos(a) * 1.08F, high, sin(a) * 1.08F, 0.05F, 0xD0,
                    i % 2 == 0 ? color : bright);
        }
    }

    /** Cúpula de placas hexagonais que giram em volta de quem está protegido. */
    private void shield() {
        for (int ring = 0; ring < 3; ring++) {
            float lift = -0.55F + ring * 0.55F;
            float radius = ring == 1 ? 0.92F : 0.76F;
            float spin = age * (ring == 1 ? -0.05F : 0.05F);
            for (int i = 0; i < 7; i++) {
                float a = spin + TAU * i / 7 + ring * 0.45F;
                push();
                translate(cos(a) * radius, lift, sin(a) * radius);
                turn(0, (float) Math.PI / 2 - a, 0);
                hexPlate(0.2F, 0x48, color);
                pop();
            }
        }
        push();
        translate(0, -0.95F, 0);
        flatRing(0.9F, 0.84F, 32, 0xC0, color);
        pop();
        push();
        translate(0, 1.0F, 0);
        flatRing(0.4F, 0.35F, 24, 0xC0, bright);
        pop();
    }

    /** Meia-lua de um golpe. */
    private void slash() {
        float sweep = Math.min(1.0F, age / 5.0F);
        for (int blade = 0; blade < 3; blade++) {
            float inner = 0.72F + blade * 0.14F;
            float y = (blade - 1) * 0.2F;
            for (int i = 0; i < 14; i++) {
                float t0 = i / 14.0F;
                float t1 = (i + 1) / 14.0F;
                if (t0 > sweep) break;
                float a0 = -1.25F + t0 * 2.5F;
                float a1 = -1.25F + t1 * 2.5F;
                float w0 = 0.11F * sin(t0 * 3.14159F);
                float w1 = 0.11F * sin(t1 * 3.14159F);
                quad4(sin(a0) * inner, y + t0 * 0.25F, cos(a0) * inner,
                        sin(a0) * (inner + w0), y + t0 * 0.25F, cos(a0) * (inner + w0),
                        sin(a1) * (inner + w1), y + t1 * 0.25F, cos(a1) * (inner + w1),
                        sin(a1) * inner, y + t1 * 0.25F, cos(a1) * inner,
                        (int) (0x50 + 0xA0 * t1), blade == 1 ? bright : color);
            }
        }
    }

    /** Espigões que brotam do chão. */
    private void spikes() {
        float rise = Math.min(1.0F, age / 5.0F);
        for (int i = 0; i < 11; i++) {
            float a = i * 2.39996F;
            float r = i == 0 ? 0 : 0.28F + 0.07F * i;
            float high = (i == 0 ? 1.15F : 0.85F - 0.045F * i) * rise;
            push();
            translate(cos(a) * r, 0, sin(a) * r);
            turn(-1.5708F + sin(a) * 0.3F, 0, cos(a) * 0.3F);
            crystal(0, 0, 0.1F, 0.13F, Math.max(0.05F, high), 0.1F, 5, 0xF0, i % 3 == 0 ? bright : color);
            pop();
        }
    }

    /** Barras retorcidas que prendem o alvo. */
    private void cage() {
        for (int bar = 0; bar < 8; bar++) {
            float base = TAU * bar / 8 + age * 0.03F;
            float px = cos(base) * 0.75F;
            float py = 0;
            float pz = sin(base) * 0.75F;
            for (int step = 1; step <= 8; step++) {
                float h = step / 8.0F;
                float a = base + h * 1.3F;
                float r = 0.75F - 0.45F * h * h;
                float x = cos(a) * r;
                float z = sin(a) * r;
                float y = h * 1.9F;
                beam(px, py, pz, x, y, z, 0.045F - h * 0.025F, 0xF0, bar % 2 == 0 ? color : dark);
                if (step % 3 == 0) octa(x, y, z, 0.05F, 0.08F, 0.05F, 0xFF, bright);
                px = x;
                py = y;
                pz = z;
            }
        }
        flatRing(0.85F, 0.74F, 28, 0xC0, color);
    }

    /** Coluna em redemoinho. */
    private void pillar() {
        for (int strand = 0; strand < 3; strand++) {
            float phase = TAU * strand / 3 + age * 0.25F;
            for (int step = 0; step < 24; step++) {
                float a0 = phase + step * 0.4F;
                float a1 = a0 + 0.4F;
                float y0 = step * 0.11F;
                float y1 = y0 + 0.11F;
                float r = 0.55F + 0.1F * sin(step * 0.5F - age * 0.3F);
                quad4(cos(a0) * r, y0, sin(a0) * r, cos(a1) * r, y1, sin(a1) * r,
                        cos(a1) * r, y1 + 0.18F, sin(a1) * r, cos(a0) * r, y0 + 0.18F, sin(a0) * r,
                        0x90 - step * 4, strand == 0 ? bright : color);
            }
        }
        flatRing(0.8F, 0.7F, 28, 0xD0, color);
    }

    private void totem() {
        float rise = Math.min(1.0F, age / 8.0F);
        push();
        translate(0, -1.3F * (1 - rise), 0);
        box(-0.3F, 0, -0.3F, 0.3F, 0.14F, 0.3F, 0xFF, 0x4A3A30);
        box(-0.19F, 0.14F, -0.19F, 0.19F, 0.56F, 0.19F, 0xFF, 0x7A5A3E);
        box(-0.24F, 0.56F, -0.24F, 0.24F, 0.64F, 0.24F, 0xFF, 0xC99A3E);
        box(-0.17F, 0.64F, -0.17F, 0.17F, 1.02F, 0.17F, 0xFF, 0x8A6844);
        box(-0.22F, 1.02F, -0.22F, 0.22F, 1.1F, 0.22F, 0xFF, 0xC99A3E);
        for (float side : new float[] {-1, 1}) {
            box(-0.1F, 0.82F, side * 0.172F - 0.01F, -0.04F, 0.9F, side * 0.172F + 0.01F, 0xFF, bright);
            box(0.04F, 0.82F, side * 0.172F - 0.01F, 0.1F, 0.9F, side * 0.172F + 0.01F, 0xFF, bright);
            box(-0.08F, 0.3F, side * 0.192F - 0.01F, 0.08F, 0.38F, side * 0.192F + 0.01F, 0xFF, color);
            box(side > 0 ? 0.17F : -0.44F, 0.86F, -0.04F, side > 0 ? 0.44F : -0.17F, 0.94F, 0.04F, 0xFF, 0x6A4A34);
            spike(side * 0.4F, 0.92F, 0, side * 0.54F, 1.22F, 0, 0.05F, 0xFF, color);
        }
        float hover = 1.45F + 0.07F * sin(age * 0.2F);
        push();
        translate(0, hover, 0);
        turn(0, age * 0.12F, 0);
        octa(0, 0, 0, 0.14F, 0.24F, 0.14F, 0xF0, color);
        octa(0, 0, 0, 0.19F, 0.3F, 0.19F, 0x50, bright);
        torus(0, 0, 0, 0.3F, 0.012F, 20, 0xC0, bright, 1);
        pop();
        pop();
    }

    // ------------------------------------------------------------- primitivas

    private void orbit(int count, float radius, float size, float speed, int rgb) {
        for (int i = 0; i < count; i++) {
            float a = TAU * i / count + age * speed;
            octa(cos(a) * radius, sin(a * 1.3F + i) * radius * 0.55F, sin(a) * radius, size, size * 1.5F, size,
                    0xF0, rgb);
        }
    }

    private void octa(float x, float y, float z, float rx, float ry, float rz, int alpha, int rgb) {
        float[][] ring = {{x + rx, y, z}, {x, y, z + rz}, {x - rx, y, z}, {x, y, z - rz}};
        for (int i = 0; i < 4; i++) {
            float[] a = ring[i];
            float[] b = ring[(i + 1) % 4];
            tri(a[0], a[1], a[2], b[0], b[1], b[2], x, y + ry, z, alpha, rgb);
            tri(b[0], b[1], b[2], a[0], a[1], a[2], x, y - ry, z, alpha, rgb);
        }
    }

    /** Prisma facetado ao longo de Z, com pontas na frente e atrás. */
    private void crystal(float x, float y, float z, float radius, float front, float back, int sides, int alpha,
                         int rgb) {
        for (int i = 0; i < sides; i++) {
            float a = TAU * i / sides;
            float b = TAU * (i + 1) / sides;
            float ax = x + cos(a) * radius;
            float ay = y + sin(a) * radius;
            float bx = x + cos(b) * radius;
            float by = y + sin(b) * radius;
            tri(ax, ay, z, bx, by, z, x, y, z + front, alpha, i % 2 == 0 ? rgb : mix(rgb, 0xFFFFFF, 0.25F));
            tri(bx, by, z, ax, ay, z, x, y, z - back, alpha, mix(rgb, 0x101020, 0.2F));
        }
    }

    private void spike(float bx, float by, float bz, float tx, float ty, float tz, float width, int alpha, int rgb) {
        float[] side = perpendicular(tx - bx, ty - by, tz - bz);
        float ux = side[0] * width;
        float uy = side[1] * width;
        float uz = side[2] * width;
        float vx = side[3] * width;
        float vy = side[4] * width;
        float vz = side[5] * width;
        tri(bx + ux, by + uy, bz + uz, bx + vx, by + vy, bz + vz, tx, ty, tz, alpha, rgb);
        tri(bx + vx, by + vy, bz + vz, bx - ux, by - uy, bz - uz, tx, ty, tz, alpha, rgb);
        tri(bx - ux, by - uy, bz - uz, bx - vx, by - vy, bz - vz, tx, ty, tz, alpha, rgb);
        tri(bx - vx, by - vy, bz - vz, bx + ux, by + uy, bz + uz, tx, ty, tz, alpha, rgb);
    }

    private void beam(float ax, float ay, float az, float bx, float by, float bz, float width, int alpha, int rgb) {
        if (width <= 0 || alpha <= 0) return;
        float[] side = perpendicular(bx - ax, by - ay, bz - az);
        for (int i = 0; i < 2; i++) {
            float ux = side[i * 3] * width;
            float uy = side[i * 3 + 1] * width;
            float uz = side[i * 3 + 2] * width;
            quad4(ax - ux, ay - uy, az - uz, ax + ux, ay + uy, az + uz,
                    bx + ux, by + uy, bz + uz, bx - ux, by - uy, bz - uz, alpha, rgb);
        }
    }

    /** Esfera facetada; "rough" deforma os vértices (pedra, chama). */
    private void ball(float x, float y, float z, float radius, int around, int high, int alpha, int rgb, float rough) {
        for (int j = 0; j < high; j++) {
            for (int i = 0; i < around; i++) {
                float[] a = point(i, j, around, high, radius, rough);
                float[] b = point(i + 1, j, around, high, radius, rough);
                float[] c = point(i + 1, j + 1, around, high, radius, rough);
                float[] d = point(i, j + 1, around, high, radius, rough);
                quad4(x + a[0], y + a[1], z + a[2], x + b[0], y + b[1], z + b[2],
                        x + c[0], y + c[1], z + c[2], x + d[0], y + d[1], z + d[2], alpha, rgb);
            }
        }
    }

    private float[] point(int i, int j, int around, int high, float radius, float rough) {
        float lat = (float) (-Math.PI / 2 + Math.PI * j / high);
        float lon = TAU * (i % around) / around;
        float r = radius * (j == 0 || j == high ? 1 : 1 + rough * noise(3, i % around, j));
        return new float[] {cos(lat) * cos(lon) * r, sin(lat) * r, cos(lat) * sin(lon) * r};
    }

    private void drop(float x, float y, float z, float radius, float tail, int alpha, int rgb) {
        int sides = 8;
        for (int i = 0; i < sides; i++) {
            float a = TAU * i / sides;
            float b = TAU * (i + 1) / sides;
            float ax = x + cos(a) * radius;
            float ay = y + sin(a) * radius;
            float bx = x + cos(b) * radius;
            float by = y + sin(b) * radius;
            tri(ax, ay, z, bx, by, z, x, y, z - tail, alpha, rgb);
            float fax = x + cos(a) * radius * 0.65F;
            float fay = y + sin(a) * radius * 0.65F;
            float fbx = x + cos(b) * radius * 0.65F;
            float fby = y + sin(b) * radius * 0.65F;
            quad4(ax, ay, z, bx, by, z, fbx, fby, z + radius * 0.75F, fax, fay, z + radius * 0.75F, alpha, rgb);
            tri(fax, fay, z + radius * 0.75F, fbx, fby, z + radius * 0.75F, x, y, z + radius, alpha,
                    mix(rgb, 0xFFFFFF, 0.3F));
        }
    }

    /** Anel; plano 0 = XY, 1 = XZ. */
    private void torus(float x, float y, float z, float radius, float tube, int parts, int alpha, int rgb, int plane) {
        for (int i = 0; i < parts; i++) {
            float a = TAU * i / parts;
            float b = TAU * (i + 1) / parts;
            if (plane == 0)
                beam(x + cos(a) * radius, y + sin(a) * radius, z, x + cos(b) * radius, y + sin(b) * radius, z,
                        tube, alpha, rgb);
            else
                beam(x + cos(a) * radius, y, z + sin(a) * radius, x + cos(b) * radius, y, z + sin(b) * radius,
                        tube, alpha, rgb);
        }
    }

    private void ribbon(float x, float y, float phase, float length, float width, int rgb) {
        float px = x;
        float py = y;
        float pz = 0;
        for (int step = 1; step <= 8; step++) {
            float t = step / 8.0F;
            float nx = x + sin(age * 0.35F + phase + t * 5) * 0.12F * t;
            float ny = y + cos(age * 0.3F + phase + t * 4) * 0.12F * t;
            float nz = -length * t;
            beam(px, py, pz, nx, ny, nz, width * (1 - t * 0.85F), (int) (0xC0 * (1 - t * 0.7F)), rgb);
            px = nx;
            py = ny;
            pz = nz;
        }
    }

    private void leaf(float x, float y, float z, float angle, float length, int rgb) {
        float ox = cos(angle);
        float oy = sin(angle);
        float tipX = x + ox * length * 0.55F;
        float tipY = y + oy * length * 0.55F;
        float tipZ = z - length * 0.8F;
        float midX = (x + tipX) / 2;
        float midY = (y + tipY) / 2;
        float midZ = (z + tipZ) / 2;
        float sx = -oy * length * 0.22F;
        float sy = ox * length * 0.22F;
        quad4(x, y, z, midX + sx, midY + sy, midZ, tipX, tipY, tipZ, midX - sx, midY - sy, midZ, 0xF0, rgb);
        beam(x, y, z, tipX, tipY, tipZ, length * 0.02F, 0xFF, mix(rgb, 0xFFFFFF, 0.4F));
    }

    private void hexPlate(float r, int alpha, int rgb) {
        for (int i = 0; i < 6; i++) {
            float a = TAU * i / 6;
            float b = TAU * (i + 1) / 6;
            tri(0, 0, 0, cos(a) * r, sin(a) * r, 0, cos(b) * r, sin(b) * r, 0, alpha, rgb);
            beam(cos(a) * r, sin(a) * r, 0, cos(b) * r, sin(b) * r, 0, 0.012F, 0xE0, mix(rgb, 0xFFFFFF, 0.5F));
        }
        octa(0, 0, 0, 0.035F, 0.05F, 0.02F, 0xE0, mix(rgb, 0xFFFFFF, 0.6F));
    }

    private void box(float x0, float y0, float z0, float x1, float y1, float z1, int alpha, int rgb) {
        quad4(x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1, alpha, mix(rgb, 0xFFFFFF, 0.18F));
        quad4(x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, alpha, mix(rgb, 0, 0.4F));
        quad4(x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, alpha, rgb);
        quad4(x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0, alpha, mix(rgb, 0, 0.15F));
        quad4(x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, alpha, mix(rgb, 0, 0.28F));
        quad4(x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0, alpha, mix(rgb, 0, 0.08F));
    }

    private void frame(float x0, float y0, float x1, float y1, float z, float w, int rgb) {
        beam(x0, y0, z, x1, y0, z, w / 2, 0xFF, rgb);
        beam(x0, y1, z, x1, y1, z, w / 2, 0xFF, rgb);
        beam(x0, y0, z, x0, y1, z, w / 2, 0xFF, rgb);
        beam(x1, y0, z, x1, y1, z, w / 2, 0xFF, rgb);
    }

    private void cubeEdges(float s, float w, int rgb) {
        for (float a : new float[] {-s, s}) {
            for (float b : new float[] {-s, s}) {
                beam(-s, a, b, s, a, b, w, 0xE0, rgb);
                beam(a, -s, b, a, s, b, w, 0xE0, rgb);
                beam(a, b, -s, a, b, s, w, 0xE0, rgb);
            }
        }
    }

    /** Runa vertical: três traços escolhidos pelo índice. */
    private void rune(float x, float y, float z, float s, int seed, int rgb) {
        for (int stroke = 0; stroke < 3; stroke++) {
            float ax = noise(seed, stroke, 1) > 0 ? s : -s;
            float bx = noise(seed, stroke, 2) > 0 ? s : -s;
            beam(x + ax * 0.6F, y + s - stroke * s, z, x + bx * 0.6F, y - s + stroke * s * 0.5F, z,
                    s * 0.12F, 0xFF, rgb);
        }
    }

    private void flatRune(float x, float z, float angle, float s, int seed, int rgb) {
        float ux = cos(angle);
        float uz = sin(angle);
        for (int stroke = 0; stroke < 3; stroke++) {
            float a = (noise(seed, stroke, 1) > 0 ? s : -s) * 0.7F;
            float b = (noise(seed, stroke, 2) > 0 ? s : -s) * 0.7F;
            float ra = s - stroke * s;
            float rb = -s + stroke * s * 0.5F;
            flatLine(x + ux * ra - uz * a, z + uz * ra + ux * a, x + ux * rb - uz * b, z + uz * rb + ux * b,
                    s * 0.14F, 0xF0, rgb);
        }
    }

    private void flatLine(float ax, float az, float bx, float bz, float width, int alpha, int rgb) {
        float dx = bx - ax;
        float dz = bz - az;
        float length = (float) Math.sqrt(dx * dx + dz * dz);
        if (length < 1.0E-4F) return;
        float sx = -dz / length * width;
        float sz = dx / length * width;
        quad4(ax - sx, 0, az - sz, ax + sx, 0, az + sz, bx + sx, 0, bz + sz, bx - sx, 0, bz - sz, alpha, rgb);
    }

    private void flatRing(float outer, float inner, int parts, int alpha, int rgb) {
        for (int i = 0; i < parts; i++) {
            float a = TAU * i / parts;
            float b = TAU * (i + 1) / parts;
            quad4(cos(a) * outer, 0, sin(a) * outer, cos(b) * outer, 0, sin(b) * outer,
                    cos(b) * inner, 0, sin(b) * inner, cos(a) * inner, 0, sin(a) * inner, alpha, rgb);
        }
    }

    private void tri(float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz,
                     int alpha, int rgb) {
        quad4(ax, ay, az, bx, by, bz, cx, cy, cz, cx, cy, cz, alpha, rgb);
    }

    /** Aplica a transformação e um sombreado simples por face, que dá volume. */
    private void quad4(float ax, float ay, float az, float bx, float by, float bz,
                       float cx, float cy, float cz, float dx, float dy, float dz, int alpha, int rgb) {
        float x0 = tx(ax, ay, az), y0 = ty(ax, ay, az), z0 = tz(ax, ay, az);
        float x1 = tx(bx, by, bz), y1 = ty(bx, by, bz), z1 = tz(bx, by, bz);
        float x2 = tx(cx, cy, cz), y2 = ty(cx, cy, cz), z2 = tz(cx, cy, cz);
        float x3 = tx(dx, dy, dz), y3 = ty(dx, dy, dz), z3 = tz(dx, dy, dz);
        float ux = x2 - x0, uy = y2 - y0, uz = z2 - z0;
        float vx = x3 - x1, vy = y3 - y1, vz = z3 - z1;
        float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx;
        float length = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        float light = length < 1.0E-6F ? 1.0F : 0.68F + 0.32F * Math.abs(nx * 0.35F + ny * 0.8F + nz * 0.49F) / length;
        int argb = Math.max(0, Math.min(255, alpha)) << 24 | mix(rgb, 0, 1.0F - Math.min(1.0F, light));
        sink.quad(x0, y0, z0, x1, y1, z1, x2, y2, z2, x3, y3, z3, argb);
    }

    private float tx(float x, float y, float z) { return m[0] * x + m[1] * y + m[2] * z + m[3]; }

    private float ty(float x, float y, float z) { return m[4] * x + m[5] * y + m[6] * z + m[7]; }

    private float tz(float x, float y, float z) { return m[8] * x + m[9] * y + m[10] * z + m[11]; }

    private void push() { System.arraycopy(m, 0, stack[depth++], 0, 12); }

    private void pop() { System.arraycopy(stack[--depth], 0, m, 0, 12); }

    private void translate(float x, float y, float z) {
        m[3] = tx(x, y, z);
        m[7] = ty(x, y, z);
        m[11] = tz(x, y, z);
    }

    /** Rotações em Y, depois X, depois Z (radianos). */
    private void turn(float x, float y, float z) {
        if (y != 0) rotate(2, 0, y);
        if (x != 0) rotate(1, 2, x);
        if (z != 0) rotate(0, 1, z);
    }

    private void rotate(int a, int b, float angle) {
        float c = cos(angle);
        float s = sin(angle);
        for (int row = 0; row < 3; row++) {
            float va = m[row * 4 + a];
            float vb = m[row * 4 + b];
            m[row * 4 + a] = va * c + vb * s;
            m[row * 4 + b] = vb * c - va * s;
        }
    }

    private static float[] perpendicular(float x, float y, float z) {
        float length = (float) Math.sqrt(x * x + y * y + z * z);
        if (length < 1.0E-6F) return new float[] {1, 0, 0, 0, 1, 0};
        x /= length;
        y /= length;
        z /= length;
        float ox = Math.abs(y) < 0.9F ? 0 : 1;
        float oy = Math.abs(y) < 0.9F ? 1 : 0;
        float ux = y * 0 - z * oy;
        float uy = z * ox - x * 0;
        float uz = x * oy - y * ox;
        float u = (float) Math.sqrt(ux * ux + uy * uy + uz * uz);
        ux /= u;
        uy /= u;
        uz /= u;
        return new float[] {ux, uy, uz, y * uz - z * uy, z * ux - x * uz, x * uy - y * ux};
    }

    /** Ruído determinístico entre -1 e 1. */
    private static float noise(int a, int b, int c) {
        int h = a * 374761393 + b * 668265263 + c * 1442695041;
        h = (h ^ (h >>> 13)) * 1274126177;
        return ((h >>> 8) & 0xFFFF) / 32767.5F - 1.0F;
    }

    private static int mix(int from, int to, float t) {
        int r = (int) ((from >> 16 & 255) * (1 - t) + (to >> 16 & 255) * t);
        int g = (int) ((from >> 8 & 255) * (1 - t) + (to >> 8 & 255) * t);
        int b = (int) ((from & 255) * (1 - t) + (to & 255) * t);
        return r << 16 | g << 8 | b;
    }

    private static float sin(float a) { return (float) Math.sin(a); }

    private static float cos(float a) { return (float) Math.cos(a); }
}
