package preflight.report;

import java.util.List;
import preflight.catalogue.CodeCatalogue;
import preflight.catalogue.CodeRow;
import preflight.catalogue.PublishedSeverity;
import preflight.catalogue.Status;
import preflight.rules.Finding;
import preflight.xml.SchemaError;

/**
 * A file's verdict in this tool's own wording (spec section 5.4). Severities are carried as published; only a content
 * error counts toward FAILS. Only the regulator's portal decides whether a filing is accepted.
 */
public final class Verdict {

    private Verdict() {
    }

    /** Schema errors decide first; then the number of distinct codes with a content error; then the warnings. */
    public static String of(List<SchemaError> errors, List<Finding> findings) {
        // a count of 1 takes the singular: "1 error", "1 PUBLISHED CHECK", "1 WARNING"
        if (!errors.isEmpty()) {
            long count = counted(errors);
            return "FAILS THE ESMA SCHEMA (" + count + (count == 1 ? " error)" : " errors)");
        }
        long failed = codesWith(findings, PublishedSeverity.CONTENT_ERROR);
        if (failed > 0) {
            return "FAILS " + failed + (failed == 1 ? " PUBLISHED CHECK" : " PUBLISHED CHECKS");
        }
        if (findings.isEmpty()) {
            return "NO FINDINGS IN THE CHECKS RUN";
        }
        long warnings = codesWith(findings, PublishedSeverity.WARNING);
        return "NO CONTENT ERRORS IN THE CHECKS RUN, " + warnings + (warnings == 1 ? " WARNING" : " WARNINGS");
    }

    /** How a published severity is shown: its name in capitals, except None, which is shown as INFO. */
    public static String label(PublishedSeverity severity) {
        return severity == PublishedSeverity.NONE ? "INFO" : severity.name().replace('_', ' ');
    }

    /**
     * The schema errors a verdict counts. After the error on a bad value the validator reports a general one at the
     * same place (cvc-type.3.1.3 for an element, cvc-attribute.3 for an attribute); that one is listed, not counted.
     */
    public static long counted(List<SchemaError> errors) {
        String followOn = "cvc-(type\\.3\\.1\\.3|attribute\\.3):.*";
        long own = errors.stream().filter(e -> !e.message().matches(followOn)).count();
        return errors.isEmpty() ? 0 : Math.max(1, own);
    }

    /** The note after every verdict. Both figures are counted from the catalogue, never typed in. */
    public static String note(CodeCatalogue codes) {
        long checked = codes.rows().stream().filter(row -> row.status() == Status.IMPLEMENTED
                || row.status() == Status.PARTIAL).map(CodeRow::code).distinct().count();
        return "(" + checked + " of " + codes.codes().size() + " published codes checked; see COVERAGE.md)";
    }

    /** The number of distinct codes among the findings with that severity. */
    private static long codesWith(List<Finding> findings, PublishedSeverity severity) {
        return findings.stream().filter(f -> f.severity() == severity).map(Finding::code).distinct().count();
    }
}
