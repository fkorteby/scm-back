package com.simple_cabinet_medical.Backend.dto.ClientConfig;

import com.simple_cabinet_medical.Backend.model.DocumentPrintMode;
import jakarta.validation.constraints.NotNull;

public class DocumentPrintModeRequest {
    @NotNull(message = "Le mode d'impression est obligatoire")
    private DocumentPrintMode documentPrintMode;

    public DocumentPrintMode getDocumentPrintMode() {
        return documentPrintMode;
    }

    public void setDocumentPrintMode(DocumentPrintMode documentPrintMode) {
        this.documentPrintMode = documentPrintMode;
    }
}
