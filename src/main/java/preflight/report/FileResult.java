package preflight.report;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import preflight.catalogue.CodeCatalogue;
import preflight.catalogue.FieldMap;
import preflight.model.FileKind;
import preflight.model.FilingResult;
import preflight.model.Filings;
import preflight.rules.Finding;
import preflight.rules.RuleSet;
import preflight.xml.RefusedInputException;
import preflight.xml.SchemaError;
import preflight.xml.SchemaSet;

/** One file checked: the file with forward slashes, its kind and member state, its errors, findings and verdict. */
public record FileResult(String file, FileKind kind, String memberState, List<SchemaError> errors,
        List<Finding> findings, String verdict) {

    /**
     * Checks each file with the schemas and tables in the repo root. Results are sorted by file and findings by
     * record, code and field. A refused file is a RefusedInputException that names the file.
     */
    public static List<FileResult> checkAll(List<String> files) throws IOException, RefusedInputException {
        SchemaSet schemas = SchemaSet.load(Path.of("schema", "esma-v1.2"));
        CodeCatalogue codes = CodeCatalogue.load(Path.of("catalogue", "codes.csv"));
        FieldMap fields = FieldMap.load(Path.of("catalogue", "fields.csv"));
        List<FileResult> results = new ArrayList<>();
        for (String file : files) {
            String shown = file.replace('\\', '/');
            FilingResult read;
            try {
                read = Filings.read(Path.of(file), schemas);
            } catch (RefusedInputException e) {
                throw new RefusedInputException(shown + ": " + e.getMessage());
            }
            // content rules run only on a file that passes the schema (spec section 5.1)
            List<Finding> findings = read.filing().map(f -> RuleSet.check(f, codes, fields)).orElse(List.of());
            findings = findings.stream().sorted(Comparator.comparingInt(Finding::recordIndex)
                    .thenComparing(Finding::code).thenComparing(Finding::fieldId)).toList();
            String verdict = Verdict.of(read.errors(), findings) + " " + Verdict.checked(codes);
            results.add(new FileResult(shown, read.kind(), read.memberState(), read.errors(), findings, verdict));
        }
        results.sort(Comparator.comparing(FileResult::file));
        return results;
    }
}
