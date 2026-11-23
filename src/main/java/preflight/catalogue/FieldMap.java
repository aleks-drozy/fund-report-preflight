package preflight.catalogue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import preflight.model.FileKind;

/**
 * The field table the rules read. A field is looked up by kind and field ID, never by element name, because one
 * element name can belong to several fields (an LEI under a CCP block is not field 46 or 101).
 */
public final class FieldMap {

    static final List<String> HEADER = List.of("kind", "field_id", "xpath", "esma_name");

    private final List<FieldRow> rows;

    private FieldMap(List<FieldRow> rows) {
        this.rows = List.copyOf(rows);
    }

    /** Loads catalogue/fields.csv. */
    public static FieldMap load(Path csv) throws IOException {
        List<FieldRow> rows = new ArrayList<>();
        for (List<String> r : Csv.readTable(csv, HEADER)) {
            rows.add(new FieldRow(FileKind.valueOf(r.get(0)), r.get(1), r.get(2), r.get(3)));
        }
        return new FieldMap(rows);
    }

    public List<FieldRow> rows() {
        return rows;
    }

    /** The paths of one field from the record element, in file order; empty for a field not in the table. */
    public List<String> paths(FileKind kind, String fieldId) {
        List<String> paths = new ArrayList<>();
        for (FieldRow row : rows) {
            if (row.kind() == kind && row.fieldId().equals(fieldId)) {
                paths.add(row.xpath());
            }
        }
        return paths;
    }

    /** The last step of a path, for display only. */
    public String elementName(String xpath) {
        return xpath.substring(xpath.lastIndexOf('/') + 1);
    }
}
