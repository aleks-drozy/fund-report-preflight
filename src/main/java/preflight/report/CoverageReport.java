package preflight.report;

import java.util.List;
import java.util.Locale;
import preflight.catalogue.CodeCatalogue;
import preflight.catalogue.CodeRow;
import preflight.catalogue.Status;

/**
 * COVERAGE.md (spec section 5.3): the output header line, the summary line, then one table row per published code
 * with this tool's status. Every figure is a number of codes, read from each code's first row; CoverageTest checks
 * that a code's rows share one status and reason, and that the fixtures back each status.
 */
public final class CoverageReport {

    private CoverageReport() {
    }

    /** The whole file, codes in sorted order. Lines end with a line feed on every operating system. */
    public static String format(CodeCatalogue codes) {
        StringBuilder sb = new StringBuilder("# Coverage\n\n" + TextReport.HEADER + "\n\n" + summary(codes) + "\n\n");
        sb.append("| Code | File kind | Field IDs | Severity | Status | Reason | Summary |\n");
        sb.append("|---|---|---|---|---|---|---|\n");
        for (String code : codes.codes()) {
            List<CodeRow> rows = codes.rowsOf(code);
            CodeRow row = rows.get(0);
            String ids = String.join(", ", rows.stream().map(CodeRow::fieldId).toList());
            // CAM-016 is published without a field ID
            String fieldIds = ids.isEmpty() ? "none published" : ids;
            String status = row.status().name().replace('_', ' ');
            // a bar in a summary would end its table cell
            String summary = row.summary().replace("|", "\\|");
            sb.append("| ").append(String.join(" | ", code, row.kind().name(), fieldIds, row.severity().published(),
                    status, row.reason(), summary)).append(" |\n");
        }
        return sb.toString();
    }

    /** The summary line of spec section 5.3. */
    public static String summary(CodeCatalogue codes) {
        List<CodeRow> first = codes.codes().stream().map(code -> codes.rowsOf(code).get(0)).toList();
        return String.format(Locale.ROOT, "%d of %d published codes checked in full, %d in part, %d enforced by the"
                + " ESMA schema (each shown by a fixture), %d not checked (%d of them need reference data held by the"
                + " regulator)", count(first, Status.IMPLEMENTED), first.size(), count(first, Status.PARTIAL),
                count(first, Status.SCHEMA), count(first, Status.NOT_CHECKED), countReferenceData(first));
    }

    private static long count(List<CodeRow> rows, Status status) {
        return rows.stream().filter(row -> row.status() == status).count();
    }

    private static long countReferenceData(List<CodeRow> rows) {
        return rows.stream().filter(row -> row.status() == Status.NOT_CHECKED && row.reason().equals("REFERENCE_DATA"))
                .count();
    }
}
