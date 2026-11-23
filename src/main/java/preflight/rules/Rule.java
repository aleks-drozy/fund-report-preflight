package preflight.rules;

import java.util.List;
import preflight.catalogue.CodeCatalogue;
import preflight.catalogue.FieldMap;
import preflight.model.Filing;
import preflight.model.ReportRecord;

/** One rule family. It reads fields only at their paths in catalogue/fields.csv and reports only its own codes. */
public interface Rule {

    /** The family's id, as in the rule_id column of catalogue/codes.csv. */
    String id();

    /** The published codes this family reports. */
    List<String> codes();

    /** What one record of a filing that passes the schema fails, in document order; empty when it fails nothing. */
    List<Finding> check(Filing filing, ReportRecord record, CodeCatalogue codes, FieldMap fields);
}
