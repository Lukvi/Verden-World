package io.github.lukvi.verdenworld.core;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Dados estáveis de um habitante, separados da entidade Minecraft.
 *
 * Estes campos são um contrato técnico para perfis futuros. Não criam NPCs,
 * nomes, profissões, moradias ou costumes canônicos por conta própria.
 */
public record InhabitantProfile(
        String id,
        String displayName,
        String homeLocationId,
        String workLocationId,
        DailyRoutine routine
) {
    private static final Pattern ID_PATTERN = Pattern.compile("[a-z0-9][a-z0-9_.-]{0,63}");

    public InhabitantProfile {
        id = requireId(id, "id");
        displayName = Objects.requireNonNull(displayName, "displayName").strip();
        if (displayName.isEmpty() || displayName.length() > 80)
            throw new IllegalArgumentException("Nome de exibição deve ter entre 1 e 80 caracteres");
        homeLocationId = optionalId(homeLocationId, "homeLocationId");
        workLocationId = optionalId(workLocationId, "workLocationId");
        Objects.requireNonNull(routine, "routine");
    }

    private static String optionalId(String value, String field) {
        return value == null ? null : requireId(value, field);
    }

    private static String requireId(String value, String field) {
        Objects.requireNonNull(value, field);
        if (!ID_PATTERN.matcher(value).matches())
            throw new IllegalArgumentException(field + " inválido: " + value);
        return value;
    }
}
