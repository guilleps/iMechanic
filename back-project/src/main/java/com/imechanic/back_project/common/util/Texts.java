package com.imechanic.back_project.common.util;

import java.util.Locale;

/** Normalización de textos que llegan del cliente. */
public final class Texts {

    private Texts() {
    }

    /** Correos sin espacios y en minúsculas: "Ana@Mail.com " y "ana@mail.com" son la misma cuenta. */
    public static String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    /** Placas en mayúsculas, sin espacios ni guiones: "abc-123" y "ABC 123" son "ABC123". */
    public static String normalizePlate(String plate) {
        return plate == null ? null : plate.replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
    }

    /** Texto recortado; null si queda vacío. */
    public static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /** Escapa los comodines de LIKE para buscar el texto tal cual lo escribió el usuario. */
    public static String likePattern(String value) {
        String trimmed = trimToNull(value);
        if (trimmed == null) {
            return null;
        }
        String escaped = trimmed.toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return "%" + escaped + "%";
    }
}
