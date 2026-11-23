package preflight.catalogue;

import preflight.model.FileKind;

/**
 * One row of catalogue/fields.csv: a field ID, one path to its element from the record element, and the field
 * name from ESMA's field guide. A field under several alternative parents has one row per path.
 */
public record FieldRow(FileKind kind, String fieldId, String xpath, String esmaName) {
}
