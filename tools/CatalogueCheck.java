import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Acceptance step only, from the repo root: java tools/CatalogueCheck.java <folder of the saved CBI CSVs>. Compares
 * every (code, field ID, severity) in catalogue/codes.csv with the saved CBI CSVs and prints MATCH or each
 * difference. The CBI files are not in the repo, so a missing folder prints SKIPPED and exits 0.
 */
public class CatalogueCheck {

    public static void main(String[] args) throws IOException {
        Path catalogue = Path.of("catalogue", "codes.csv");
        if (args.length != 1 || !Files.isRegularFile(catalogue)) {
            System.out.println("usage, from the repo root: java tools/CatalogueCheck.java <folder of the CBI CSVs>");
            System.exit(2);
        }
        Path folder = Path.of(args[0]);
        if (!Files.isDirectory(folder)) {
            System.out.println("SKIPPED: CBI CSV folder not found");
            return;
        }
        List<String> onlyPublished = new ArrayList<>();
        try (DirectoryStream<Path> files = Files.newDirectoryStream(folder, "*.csv")) {
            for (Path file : files) {
                // CBI columns: code, message, control, field name, field ID, severity
                onlyPublished.addAll(facts(file, 4, 5));
            }
        }
        // codes.csv columns: code, file_kind, field_id, published_severity, ...
        List<String> ours = facts(catalogue, 2, 3);
        List<String> onlyOurs = new ArrayList<>();
        for (String fact : ours) {
            // remove takes out one copy only, so a row listed twice on one side still shows as a difference
            if (!onlyPublished.remove(fact)) {
                onlyOurs.add(fact);
            }
        }
        if (onlyPublished.isEmpty() && onlyOurs.isEmpty()) {
            System.out.println("MATCH: " + ours.size() + " rows of code, field ID and severity agree");
            return;
        }
        Collections.sort(onlyPublished);
        Collections.sort(onlyOurs);
        for (String fact : onlyPublished) {
            System.out.println("only in the CBI CSVs:        " + fact);
        }
        for (String fact : onlyOurs) {
            System.out.println("only in catalogue/codes.csv: " + fact);
        }
        System.exit(1);
    }

    /** "code | field ID | severity" for each row after the header that is not empty, with each value trimmed. */
    static List<String> facts(Path file, int field, int severity) throws IOException {
        List<List<String>> rows = parse(Files.readString(file, StandardCharsets.UTF_8));
        List<String> facts = new ArrayList<>();
        for (int i = 1; i < rows.size(); i++) {
            List<String> row = rows.get(i);
            if (!String.join("", row).isBlank()) {
                facts.add(value(row, 0) + " | " + value(row, field) + " | " + value(row, severity));
            }
        }
        return facts;
    }

    /** A column's value trimmed, or empty for a short row (trailing empty columns do not matter). */
    static String value(List<String> row, int column) {
        return column < row.size() ? row.get(column).trim() : "";
    }

    /** RFC 4180: a quoted field may hold commas, doubled quotes and line breaks. */
    static List<List<String>> parse(String text) {
        List<List<String>> rows = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            String next = i + 1 < text.length() ? text.substring(i + 1, i + 2) : "";
            if (quoted && c == '"' && next.equals("\"")) {
                // two quotes inside a quoted field stand for one
                field.append('"');
                i++;
            } else if (c == '"') {
                quoted = !quoted;
            } else if (quoted || (c != ',' && c != '\n' && c != '\r')) {
                field.append(c);
            } else {
                // a comma ends the field; a line break (CR, LF or CR LF) ends the field and the row
                row.add(field.toString());
                field.setLength(0);
                if (c != ',') {
                    rows.add(row);
                    row = new ArrayList<>();
                    if (c == '\r' && next.equals("\n")) {
                        i++;
                    }
                }
            }
        }
        if (field.length() > 0 || !row.isEmpty()) {
            row.add(field.toString());
            rows.add(row);
        }
        return rows;
    }
}
