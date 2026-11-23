package preflight.rules;

import java.util.ArrayList;
import java.util.List;
import preflight.catalogue.CodeCatalogue;
import preflight.catalogue.FieldMap;
import preflight.model.Filing;
import preflight.model.ReportRecord;

/** The rule families that are built, in a fixed order. */
public final class RuleSet {

    private RuleSet() {
    }

    public static List<Rule> all() {
        return List.of(new PeriodRule(), new LeiRule(), new IsinRule(), new SumRule());
    }

    /** Every rule run on every record of the filing: records in file order, then rules in the order of all(). */
    public static List<Finding> check(Filing filing, CodeCatalogue codes, FieldMap fields) {
        List<Finding> found = new ArrayList<>();
        for (ReportRecord record : filing.records()) {
            for (Rule rule : all()) {
                found.addAll(rule.check(filing, record, codes, fields));
            }
        }
        return found;
    }
}
