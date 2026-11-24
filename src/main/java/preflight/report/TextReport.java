package preflight.report;

import java.util.List;
import java.util.Locale;
import preflight.rules.Finding;
import preflight.xml.SchemaError;

/** The text report: the header, the verdict table with its note, then the findings of each file. */
public final class TextReport {

    public static final String HEADER = "FUND REPORT PRE-FLIGHT | AIFMD Annex IV XML, ESMA XSD v1.2 | offline, submits"
            + " nothing | not affiliated with ESMA or the Central Bank of Ireland, not a compliance tool";
    static final String ESMA_NOTE = "ESMA's public sample files are addressed to other member states; they are"
            + " checked here against the Central Bank of Ireland's published codes\n";

    private TextReport() {
    }

    /** The whole report, files in the order given. Lines end with a line feed on every operating system. */
    public static String format(List<FileResult> results) {
        StringBuilder sb = new StringBuilder(HEADER).append("\n\n").append(table(results));
        for (FileResult result : results) {
            sb.append('\n').append(findings(result));
        }
        return sb.toString();
    }

    /** One row per file, and the ESMA sample note under the table when an ESMA sample is in it. */
    public static String table(List<FileResult> results) {
        // the file column is as wide as the longest file name; each column ends in a gap of two spaces
        String row = "%-" + results.stream().mapToInt(r -> r.file().length()).max().orElse(4) + "s  %-6s%-7s%-9s%s\n";
        StringBuilder sb = new StringBuilder(String.format(Locale.ROOT, row, "FILE", "KIND", "STATE", "SCHEMA",
                "VERDICT"));
        for (FileResult r : results) {
            String schema = r.errors().isEmpty() ? "VALID" : "INVALID";
            sb.append(String.format(Locale.ROOT, row, r.file(), r.kind(), r.memberState(), schema, r.verdict()));
        }
        boolean esmaSample = results.stream().anyMatch(r -> r.file().startsWith("samples/esma/"));
        return sb.append(esmaSample ? ESMA_NOTE : "").toString();
    }

    /** Every field of every finding of one file (the file is in its first line), or its schema errors. */
    public static String findings(FileResult r) {
        String note = r.memberState().equals("IE") ? "" : "  codes from the Central Bank of Ireland's published list,"
                + " applied to a filing addressed to " + r.memberState() + "; another authority's list may differ\n";
        StringBuilder sb = new StringBuilder("FINDINGS " + r.file() + "\n" + note);
        for (SchemaError e : r.errors()) {
            sb.append(String.format(Locale.ROOT, "  schema error at line %d, column %d: %s\n", e.line(), e.column(),
                    e.message()));
        }
        if (r.errors().isEmpty() && r.findings().isEmpty()) {
            sb.append("  no findings in the checks run\n");
        }
        for (Finding f : r.findings()) {
            sb.append(String.format(Locale.ROOT, "  record %d %s | %s | field %s | %s | %s\n", f.recordIndex(),
                    f.recordName(), f.code(), f.fieldId(), Verdict.label(f.severity()), f.elementPath()));
            sb.append("    what is wrong: ").append(f.whatIsWrong()).append("\n    fix: ").append(f.fix()).append('\n');
        }
        return sb.toString();
    }
}
