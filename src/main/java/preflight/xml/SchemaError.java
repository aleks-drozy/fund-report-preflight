package preflight.xml;

/** One error reported by the XSD validator, with the line and column it gave. */
public record SchemaError(int line, int column, String message) {
}
