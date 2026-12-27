import io.github.lukvi.verdenworld.core.GrimoireView;
import io.github.lukvi.verdenworld.core.SpellMesh;
import io.github.lukvi.verdenworld.core.SpellUi;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** Gera imagens das telas e dos modelos de magia sem abrir o jogo (a fonte é aproximada). */
public final class PreviaMagia {
    static final int SCALE = 3;

    static final class Canvas implements SpellUi.Painter {
        final BufferedImage image;
        final Graphics2D g;

        Canvas(int w, int h, Color back) {
            image = new BufferedImage(w * SCALE, h * SCALE, BufferedImage.TYPE_INT_ARGB);
            g = image.createGraphics();
            g.setColor(back);
            g.fillRect(0, 0, w * SCALE, h * SCALE);
            g.scale(SCALE, SCALE);
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 8));
        }

        public void fill(int x1, int y1, int x2, int y2, int argb) {
            g.setColor(new Color(argb, true));
            g.fillRect(x1, y1, x2 - x1, y2 - y1);
        }

        public void text(String s, int x, int y, int argb) {
            g.setColor(Color.BLACK);
            g.drawString(s, x + 1, y + 8);
            g.setColor(new Color(argb, true));
            g.drawString(s, x, y + 7);
        }

        public int width(String s) { return s.length() * 5; }

        public void glyph(String glyph, int x, int y, int size, int argb) {
            try {
                BufferedImage source = ImageIO.read(new File(
                        "src/main/resources/assets/verden_world/textures/gui/magic/" + glyph + ".png"));
                BufferedImage tinted = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
                for (int i = 0; i < source.getWidth(); i++)
                    for (int j = 0; j < source.getHeight(); j++) {
                        int p = source.getRGB(i, j);
                        int a = (p >>> 24) * (argb >>> 24) / 255;
                        int r = (p >> 16 & 255) * (argb >> 16 & 255) / 255;
                        int gr = (p >> 8 & 255) * (argb >> 8 & 255) / 255;
                        int b = (p & 255) * (argb & 255) / 255;
                        tinted.setRGB(i, j, a << 24 | r << 16 | gr << 8 | b);
                    }
                g.drawImage(tinted, x, y, size, size, null);
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }

        public void model(String form, String school, int x, int y, int size, float age) {
            mesh(form, school, x, y, size * 0.75F, age, 18, 58);
        }

        void mesh(String form, String school, float cx, float cy, float scale, float age, double pitch, double yaw) {
            double p = Math.toRadians(pitch), t = Math.toRadians(yaw);
            List<float[]> faces = new ArrayList<>();
            SpellMesh.build(form, school, age, (ax, ay, az, bx, by, bz, qx, qy, qz, dx, dy, dz, argb) -> {
                float[] in = {ax, ay, az, bx, by, bz, qx, qy, qz, dx, dy, dz};
                float[] out = new float[10];
                for (int i = 0; i < 4; i++) {
                    double x0 = in[i * 3], y0 = in[i * 3 + 1], z0 = in[i * 3 + 2];
                    double x1 = x0 * Math.cos(t) + z0 * Math.sin(t), z1 = -x0 * Math.sin(t) + z0 * Math.cos(t);
                    double y2 = y0 * Math.cos(p) - z1 * Math.sin(p), z2 = y0 * Math.sin(p) + z1 * Math.cos(p);
                    out[i * 2] = (float) (cx + x1 * scale);
                    out[i * 2 + 1] = (float) (cy - y2 * scale);
                    out[8] += (float) z2 / 4;
                }
                out[9] = Float.intBitsToFloat(argb);
                faces.add(out);
            });
            faces.sort((a, b) -> Float.compare(a[8], b[8]));
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            for (float[] f : faces) {
                var path = new java.awt.geom.Path2D.Float();
                path.moveTo(f[0], f[1]);
                for (int i = 1; i < 4; i++) path.lineTo(f[i * 2], f[i * 2 + 1]);
                path.closePath();
                g.setColor(new Color(Float.floatToRawIntBits(f[9]), true));
                g.fill(path);
            }
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        }

        void save(String path) throws Exception { ImageIO.write(image, "png", new File(path)); }
    }

    public static void main(String[] args) throws Exception {
        String out = args[0];
        new File(out).mkdirs();
        String[][] forms = {{"fire", "fire"}, {"frost", "frost"}, {"storm", "storm"}, {"shadow", "shadow"},
                {"light", "light"}, {"nature", "nature"}, {"blood", "blood"}, {"sound", "sound"}, {"wind", "wind"},
                {"earth", "earth"}, {"steel", "steel"}, {"arcane", "arcane"}, {"card", "arcane"},
                {"circle", "arcane"}, {"wave", "fire"}, {"shield", "light"}, {"slash", "blood"},
                {"spikes", "frost"}, {"cage", "nature"}, {"pillar", "wind"}, {"totem", "fire"}};
        String[] names = {"Fogo", "Gelo", "Raio", "Sombra", "Luz", "Natureza", "Sangue", "Som", "Vento", "Terra",
                "Adaga", "Arcano", "Carta", "Círculo", "Onda", "Escudo", "Golpe", "Espinhos", "Prisão", "Pilar", "Totem"};
        Canvas models = new Canvas(7 * 80, 3 * 88, new Color(0x17131F));
        for (int i = 0; i < forms.length; i++) {
            int x = (i % 7) * 80 + 40, y = (i / 7) * 88 + 40;
            boolean big = i >= 13;
            float scale = !big ? 52 : forms[i][0].equals("totem") || forms[i][0].equals("cage") ? 30 : 30;
            float base = forms[i][0].equals("cage") || forms[i][0].equals("totem") || forms[i][0].equals("pillar")
                    ? 24 : forms[i][0].equals("spikes") ? 14 : 0;
            models.mesh(forms[i][0], forms[i][1], x, y + base, scale, 11, big ? 28 : 18, big ? 30 : 58);
            models.text(names[i], x - models.width(names[i]) / 2, (i / 7) * 88 + 76, 0xFFFFE9B0);
        }
        models.save(out + "/modelos.png");

        SpellUi.Slot[] slots = {
                new SpellUi.Slot("Pirocinese", "spell:pirocinese", 0, 0, 18),
                new SpellUi.Slot("Gelo", "spell:gelo", 2, 0.7F, 18),
                new SpellUi.Slot("Defesa Nível 1", "spell:defesa", 0, 0, 30),
                new SpellUi.Slot("", "", 0, 0, 0)};
        Canvas hud = new Canvas(200, 110, new Color(0x3B5C3A));
        SpellUi.hud(hud, 200, 110, slots, 0, 72, 100, "B", "Alt", 10);
        hud.save(out + "/hud.png");

        Canvas wheel = new Canvas(300, 240, new Color(0x3B5C3A));
        SpellUi.wheel(wheel, 300, 240, slots, 0, 11);
        wheel.save(out + "/roda.png");

        List<GrimoireView.Entry> entries = new ArrayList<>();
        for (var spell : io.github.lukvi.verdenworld.core.GrimoireSpells.ALL) {
            int slot = spell.key().equals("pirocinese") ? 0 : spell.key().equals("gelo") ? 1
                    : spell.key().equals("defesa") ? 2 : -1;
            entries.add(new GrimoireView.Entry(spell.id(), spell.name(), spell.description(), "spell:" + spell.key(),
                    spell.auraCost(), spell.cooldownTicks() / 20, slot >= 0 || entries.size() < 4, spell.price(), slot, ""));
        }
        Canvas book = new Canvas(430, 242, new Color(0x0E0B14));
        SpellUi.panel(book, 5, 5, 420, 232);
        book.fill(9, 9, 421, 31, 0xFF33284A);
        book.text("GRIMÓRIO", 15, 16, 0xFFFFD88A);
        String[] tabs = {"Caminho", "Habilidades", "• Magias"};
        for (int i = 0; i < 3; i++) {
            book.fill(113 + i * 68, 11, 179 + i * 68, 29, 0xFF6A6A6A);
            book.text(tabs[i], 146 + i * 68 - book.width(tabs[i]) / 2, 16, 0xFFFFFFFF);
        }
        GrimoireView.draw(book, 5, 5, new GrimoireView.State(entries, 0, 0, slots, -1, new GrimoireView.Labels("", "Comprar (%s Mønters)",
                "Aura %s · recarga %ss", "Clique num espaço abaixo para equipar"), 11));
        book.save(out + "/grimorio.png");
    }
}
