package preflight.catalogue;

/** A code's severity, written exactly as the published list writes it. */
public enum PublishedSeverity {
    CONTENT_ERROR("Content error"),
    WARNING("Warning"),
    NOTIFICATION("Notification"),
    NONE("None");

    private final String published;

    PublishedSeverity(String published) {
        this.published = published;
    }

    /** The text in the published list and in catalogue/codes.csv. */
    public String published() {
        return published;
    }

    /** The severity written exactly as this text; any other text is an IllegalArgumentException. */
    public static PublishedSeverity ofPublished(String text) {
        for (PublishedSeverity severity : values()) {
            if (severity.published.equals(text)) {
                return severity;
            }
        }
        throw new IllegalArgumentException("unknown published severity: " + text);
    }
}
