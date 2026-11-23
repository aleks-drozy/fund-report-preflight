package preflight.rules;

import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Element;
import preflight.catalogue.FieldMap;
import preflight.model.ElementPaths;
import preflight.model.FileKind;
import preflight.model.ReportRecord;

/** One element a rule read: its field ID, its path from the record element and its text without outer spaces. */
record FieldValue(String fieldId, String path, String text) {

    /**
     * Every value of the field in the record, read only at the field's own paths in catalogue/fields.csv and in
     * document order. A field with the same element name somewhere else (an LEI under a CCP block) is not read.
     */
    static List<FieldValue> read(ReportRecord record, FieldMap fields, FileKind kind, String fieldId) {
        List<FieldValue> values = new ArrayList<>();
        for (String path : fields.paths(kind, fieldId)) {
            for (Element element : ElementPaths.select(record.element(), path)) {
                values.add(new FieldValue(fieldId, path, element.getTextContent().strip()));
            }
        }
        return values;
    }
}
