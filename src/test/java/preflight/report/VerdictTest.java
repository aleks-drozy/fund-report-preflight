package preflight.report;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import preflight.catalogue.PublishedSeverity;
import preflight.rules.Finding;
import preflight.rules.RuleTesting;
import preflight.xml.SchemaError;

/** Criterion 11: the labels and verdicts of spec section 5.4, and the phrases no output may use. */
class VerdictTest {

    /** The phrases no output may contain, as whole words in any case. This file is the only place they are written. */
    private static final Pattern FORBIDDEN = Pattern.compile(
            "\\b(will be rejected|ready|valid filing|compliant|approved)\\b", Pattern.CASE_INSENSITIVE);

    @Test
    void eachSeverityHasItsLabelOnlyAContentErrorCountsTowardFailsAndOneIsSingular() {
        assertEquals(List.of("CONTENT ERROR", "WARNING", "NOTIFICATION", "INFO"),
                Stream.of(PublishedSeverity.values()).map(Verdict::label).toList());
        // codes A, B and C are three distinct codes; a verdict counts distinct codes, not findings
        assertEquals("FAILS 1 PUBLISHED CHECK", verdict("A CONTENT_ERROR", "A CONTENT_ERROR", "B WARNING"));
        assertEquals("FAILS 2 PUBLISHED CHECKS", verdict("A CONTENT_ERROR", "B CONTENT_ERROR", "C NONE"));
        assertEquals("NO CONTENT ERRORS IN THE CHECKS RUN, 1 WARNING", verdict("A WARNING", "B NOTIFICATION"));
        assertEquals("NO CONTENT ERRORS IN THE CHECKS RUN, 0 WARNINGS", verdict("A NONE"));
        assertEquals("NO FINDINGS IN THE CHECKS RUN", verdict());
        SchemaError err = new SchemaError(9, 48, "cvc-enumeration-valid");
        assertEquals("FAILS THE ESMA SCHEMA (1 error)", Verdict.of(List.of(err), List.of(finding("A CONTENT_ERROR"))));
        assertEquals("FAILS THE ESMA SCHEMA (2 errors)", Verdict.of(List.of(err, err), List.of()));
        // the validator's general message after the one on a bad value is listed but not counted
        SchemaError followOn = new SchemaError(9, 48, "cvc-type.3.1.3: The value 'Q5' of element is not valid.");
        assertEquals("FAILS THE ESMA SCHEMA (1 error)", Verdict.of(List.of(err, followOn), List.of()));
    }

    /** The demo prints this report and the coverage line; check prints the report, coverage the whole table. */
    @Test
    void noReportOnTheDemoOrFixtureFilesAndNoCoverageTableUsesAForbiddenPhrase() throws Exception {
        assertEquals(List.of(), forbidden(TextReport.format(FileResult.checkAll(SampleOutput.DEMO_FILES,
                FileResult.ROOT))));
        // check on every content fixture, so the PERIOD texts are scanned too
        try (Stream<Path> walk = Files.walk(Path.of("fixtures", "codes"))) {
            List<String> fixtures = walk.map(Path::toString).filter(name -> name.endsWith(".xml")).sorted().toList();
            assertEquals(List.of(), forbidden(TextReport.format(FileResult.checkAll(fixtures, Path.of("")))));
        }
        assertEquals(List.of(), forbidden(CoverageReport.format(RuleTesting.CODES)));
        assertEquals(List.of("Ready", "will be REJECTED"), forbidden("Ready to file, it will be REJECTED; already."));
    }

    /** The verdict on findings each written "CODE SEVERITY", for example "B WARNING". */
    private static String verdict(String... findings) {
        return Verdict.of(List.of(), Stream.of(findings).map(VerdictTest::finding).toList());
    }

    private static Finding finding(String codeAndSeverity) {
        String[] parts = codeAndSeverity.split(" ");
        return new Finding("a", 1, "FUND", parts[0], "24", "A/B", PublishedSeverity.valueOf(parts[1]), "what", "fix");
    }

    private static List<String> forbidden(String text) {
        return FORBIDDEN.matcher(text).results().map(MatchResult::group).toList();
    }
}
