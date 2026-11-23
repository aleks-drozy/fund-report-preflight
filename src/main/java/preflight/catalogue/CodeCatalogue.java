package preflight.catalogue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import preflight.model.FileKind;

/** The published codes with this tool's status for each (catalogue/codes.csv, one row per code and field ID). */
public final class CodeCatalogue {

    static final List<String> HEADER = List.of("code", "file_kind", "field_id", "published_severity", "status",
            "reason", "rule_id", "summary");

    private final List<CodeRow> rows;

    private CodeCatalogue(List<CodeRow> rows) {
        this.rows = List.copyOf(rows);
    }

    /** Loads catalogue/codes.csv. An unknown kind, severity or status is an IOException naming its row. */
    public static CodeCatalogue load(Path csv) throws IOException {
        List<List<String>> table = Csv.readTable(csv, HEADER);
        List<CodeRow> rows = new ArrayList<>();
        for (int i = 0; i < table.size(); i++) {
            List<String> r = table.get(i);
            try {
                PublishedSeverity severity = PublishedSeverity.ofPublished(r.get(3));
                Status status = Status.valueOf(r.get(4));
                rows.add(new CodeRow(r.get(0), FileKind.valueOf(r.get(1)), r.get(2), severity, status, r.get(5),
                        r.get(6), r.get(7)));
            } catch (IllegalArgumentException e) {
                // row 1 of the file is the header
                throw new IOException(csv + ": row " + (i + 2) + ": " + e.getMessage(), e);
            }
        }
        return new CodeCatalogue(rows);
    }

    public List<CodeRow> rows() {
        return rows;
    }

    /** The distinct codes, sorted. */
    public List<String> codes() {
        TreeSet<String> codes = new TreeSet<>();
        for (CodeRow row : rows) {
            codes.add(row.code());
        }
        return List.copyOf(codes);
    }

    /** The rows of one code in file order (published order); empty for a code not in the table. */
    public List<CodeRow> rowsOf(String code) {
        return rows.stream().filter(row -> row.code().equals(code)).toList();
    }

    /** The published severity of a code; a code not in the table is an IllegalArgumentException. */
    public PublishedSeverity severity(String code) {
        for (CodeRow row : rows) {
            if (row.code().equals(code)) {
                return row.severity();
            }
        }
        throw new IllegalArgumentException("code not in catalogue/codes.csv: " + code);
    }
}
