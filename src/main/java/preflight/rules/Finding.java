package preflight.rules;

import preflight.catalogue.CodeCatalogue;
import preflight.catalogue.PublishedSeverity;
import preflight.model.Filing;
import preflight.model.ReportRecord;

/**
 * One published check a record fails. The field is one field ID, or for a group code the range first-last. The
 * element path runs from the record element, as in catalogue/fields.csv.
 */
public record Finding(String file, int recordIndex, String recordName, String code, String fieldId,
        String elementPath, PublishedSeverity severity, String whatIsWrong, String fix) {

    /** A finding on the value a rule read, with the code's published severity from the catalogue. */
    static Finding of(Filing filing, ReportRecord record, CodeCatalogue codes, String code, FieldValue value,
            String whatIsWrong, String fix) {
        return of(filing, record, codes, code, value.fieldId(), value.path(), whatIsWrong, fix);
    }

    /** A finding on a field or on a group (its range first-last and the block that holds its fields). */
    static Finding of(Filing filing, ReportRecord record, CodeCatalogue codes, String code, String fieldId,
            String elementPath, String whatIsWrong, String fix) {
        String file = filing.path().toString().replace('\\', '/');
        return new Finding(file, record.index(), record.name(), code, fieldId, elementPath, codes.severity(code),
                whatIsWrong, fix);
    }
}
