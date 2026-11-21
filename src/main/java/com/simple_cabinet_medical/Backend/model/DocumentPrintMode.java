package com.simple_cabinet_medical.Backend.model;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum DocumentPrintMode {
    PRINT,
    DOWNLOAD_PDF,
    DOWNLOAD_WORD;

    @JsonCreator
    public static DocumentPrintMode fromValue(String value) {
        if (value == null) {
            return null;
        }

        return switch (value.trim().toUpperCase()) {
            case "PRINT", "IMPRIME", "IMPRIMER" -> PRINT;
            case "DOWNLOAD_PDF", "PDF", "TELECHARGE_PDF", "TELECHARGER_PDF" -> DOWNLOAD_PDF;
            case "DOWNLOAD_WORD", "WORD", "TELECHARGE_WORD", "TELECHARGER_WORD" -> DOWNLOAD_WORD;
            default -> throw new IllegalArgumentException("Mode d'impression invalide: " + value);
        };
    }
}
