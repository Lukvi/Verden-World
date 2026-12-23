package io.github.lukvi.verdenworld.core.sim;

import java.util.Properties;

/** Configuração da simulação (config/verden_world.properties). Valores inválidos voltam ao padrão. */
public record SimConfig(GameCalendar calendar, boolean residents, int residentRadius) {
    public static SimConfig from(Properties p) {
        return new SimConfig(new GameCalendar(num(p, "dias_por_mes", 30, 1, 100), num(p, "meses_por_ano", 12, 1, 24), num(p, "ano_inicial", 1, 0, 100000)),
                !"false".equalsIgnoreCase(p.getProperty("moradores", "true").trim()), num(p, "raio_moradores", 80, 16, 128));
    }
    private static int num(Properties p, String k, int def, int min, int max) {
        try { int v = Integer.parseInt(p.getProperty(k, "").trim()); return v < min || v > max ? def : v; }
        catch (NumberFormatException e) { return def; }
    }
}
