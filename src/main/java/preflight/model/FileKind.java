package preflight.model;

import java.util.Optional;

/** The two Annex IV file kinds. The root element tells them apart; each has its own record element and XSD. */
public enum FileKind {
    AIF("AIFReportingInfo", "AIFRecordInfo", "AIFMD_DATAIF_V1.2.xsd"),
    AIFM("AIFMReportingInfo", "AIFMRecordInfo", "AIFMD_DATMAN_V1.2.xsd");

    private final String rootElement;
    private final String recordElement;
    private final String schemaFile;

    FileKind(String rootElement, String recordElement, String schemaFile) {
        this.rootElement = rootElement;
        this.recordElement = recordElement;
        this.schemaFile = schemaFile;
    }

    public String rootElement() {
        return rootElement;
    }

    public String recordElement() {
        return recordElement;
    }

    public String schemaFile() {
        return schemaFile;
    }

    /** The kind whose root element has this name, or empty for any other root. */
    public static Optional<FileKind> ofRoot(String elementName) {
        for (FileKind kind : values()) {
            if (kind.rootElement.equals(elementName)) {
                return Optional.of(kind);
            }
        }
        return Optional.empty();
    }
}
