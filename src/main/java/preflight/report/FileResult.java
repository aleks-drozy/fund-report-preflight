package preflight.report;

import java.io.IOException;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import preflight.catalogue.CodeCatalogue;
import preflight.catalogue.FieldMap;
import preflight.catalogue.PublishedSeverity;
import preflight.model.FileKind;
import preflight.model.FilingResult;
import preflight.model.Filings;
import preflight.rules.Finding;
import preflight.rules.RuleSet;
import preflight.xml.RefusedInputException;
import preflight.xml.SchemaError;
import preflight.xml.SchemaSet;
import preflight.xml.SecureXml;

/** One file checked: the file with forward slashes, its kind and member state, its errors, findings and verdict. */
public record FileResult(String file, FileKind kind, String memberState, List<SchemaError> errors,
        List<Finding> findings, String verdict) {

    /**
     * The repo root, where the schemas, the catalogues, the demo files and the report folder are: the folder the
     * demo scripts name in the property preflight.root, or else the current folder. Files given to check and
     * validate are found from the current folder.
     */
    public static final Path ROOT = Path.of(System.getProperty("preflight.root", "")).normalize();
    public static final Path SCHEMA_DIR = ROOT.resolve(Path.of("schema", "esma-v1.2"));
    public static final Path CODES = ROOT.resolve(Path.of("catalogue", "codes.csv"));
    public static final Path FIELDS = ROOT.resolve(Path.of("catalogue", "fields.csv"));

    /** True when the file fails the schema or has a finding whose published severity is Content error. */
    public boolean fails() {
        return !errors.isEmpty() || findings.stream().anyMatch(f -> f.severity() == PublishedSeverity.CONTENT_ERROR);
    }

    /**
     * Checks each file, found from the folder given, with the schemas and tables in the repo root. Results are sorted
     * by file and findings by record, code and field. A refused file is a RefusedInputException that names the file.
     */
    public static List<FileResult> checkAll(List<String> files, Path from) throws IOException, RefusedInputException {
        SchemaSet schemas = SchemaSet.load(SCHEMA_DIR);
        CodeCatalogue codes = CodeCatalogue.load(CODES);
        FieldMap fields = FieldMap.load(FIELDS);
        List<FileResult> results = new ArrayList<>();
        for (String file : files) {
            String shown = SecureXml.printable(file.replace('\\', '/'));
            FilingResult read;
            List<Finding> findings;
            try {
                read = Filings.read(from.resolve(file), schemas);
                // content rules run only on a file that passes the schema (spec section 5.1)
                findings = read.filing().map(f -> RuleSet.check(f, codes, fields)).orElse(List.of());
            } catch (RefusedInputException e) {
                throw new RefusedInputException(shown + ": " + e.getMessage());
            } catch (DateTimeException | NumberFormatException e) {
                // a schema-valid value no date or number type here can hold, such as the year 1000000000
                throw new RefusedInputException(shown + ": refused: a value the checks cannot read: "
                        + SecureXml.printable(e.getMessage()));
            }
            findings = findings.stream().sorted(Comparator.comparingInt(Finding::recordIndex)
                    .thenComparing(Finding::code).thenComparing(Finding::fieldId)).toList();
            String verdict = Verdict.of(read.errors(), findings) + " " + Verdict.note(codes);
            results.add(new FileResult(shown, read.kind(), read.memberState(), read.errors(), findings, verdict));
        }
        results.sort(Comparator.comparing(FileResult::file));
        return results;
    }
}
