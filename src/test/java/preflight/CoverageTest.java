package preflight;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import preflight.catalogue.CodeCatalogue;
import preflight.catalogue.CodeRow;
import preflight.catalogue.Csv;
import preflight.catalogue.Status;
import preflight.model.FileKind;
import preflight.report.CoverageReport;
import preflight.rules.RuleTesting;

/**
 * Criterion 9 and catalogue/codes.csv. No status is taken on trust: a (code, field) pair is covered when a fail fixture
 * names it in fixtures/codes/expected.csv (a group code with its range first-last) and every fixture in the code's
 * folder triggers exactly its rows, its required pass fixture included; for a group code, also when the membership
 * change of spec section 5.3 on that field alone makes the code fire with the range. tools/CatalogueCheck.java compares
 * the facts with the published list.
 */
class CoverageTest {

    private static final Path FIXTURES = Path.of("fixtures", "codes");
    /** The pass fixtures of boundary cases B1 to B11 (docs/FIXTURES_AND_COVERAGE.md section 7, oracle/NOTES.md). */
    private static final List<String> REQUIRED_PASS = List.of("CAF-057/pass-01.xml", "CAF-084/pass-01.xml",
            "CAF-204/pass-01.xml", "CAF-204/pass-02.xml", "CAF-003/pass-01.xml", "CAF-003/pass-02.xml",
            "CAF-004/pass-01.xml", "CAM-002/pass-01.xml", "CAF-055/pass-01.xml", "CAF-124/pass-01.xml",
            "CAF-028/pass-01.xml");

    @Test
    void all183PublishedCodesAreListedWithTheKindTheirPrefixNames() {
        List<String> codes = RuleTesting.CODES.codes();
        assertEquals(183, codes.size());
        assertEquals(162, codes.stream().filter(code -> code.matches("CAF-[0-9]{3}")).count());
        assertEquals(21, codes.stream().filter(code -> code.matches("CAM-[0-9]{3}")).count());
        for (CodeRow row : RuleTesting.CODES.rows()) {
            assertEquals(row.code().startsWith("CAF-") ? FileKind.AIF : FileKind.AIFM, row.kind(), row.code());
        }
    }

    @Test
    void statusReasonRuleAndSummaryFitTogether() {
        List<String> problems = new ArrayList<>();
        for (CodeRow row : RuleTesting.CODES.rows()) {
            String at = row.code() + " field " + row.fieldId() + ": ";
            if (row.status() != Status.NOT_CHECKED && row.summary().isEmpty()) {
                problems.add(at + "no summary");
            }
            if ((row.status() == Status.IMPLEMENTED || row.status() == Status.PARTIAL) && row.ruleId().isEmpty()) {
                problems.add(at + "no rule_id");
            }
            if (row.status() == Status.NOT_CHECKED && !List.of("REFERENCE_DATA", "NOT_BUILT").contains(row.reason())) {
                problems.add(at + "reason " + row.reason());
            }
        }
        assertEquals(List.of(), problems);
    }

    /** Every status is backed; in a made-up catalogue each status no file backs is caught, and codes are counted. */
    @Test
    void everyStatusIsBackedByTheFixturesAndTheMembershipChange(@TempDir Path tmp) throws Exception {
        assertEquals(List.of(), problems(RuleTesting.CODES, coveredPairs()));
        Path csv = Files.writeString(tmp.resolve("codes.csv"), """
                code,file_kind,field_id,published_severity,status,reason,rule_id,summary
                CAF-001,AIF,1,Content error,IMPLEMENTED,,SUM,a
                CAF-001,AIF,2,Content error,IMPLEMENTED,,SUM,a
                CAF-002,AIF,3,Warning,PARTIAL,field 4 not covered,SUM,b
                CAF-002,AIF,5,Warning,PARTIAL,field 4 not covered,SUM,b
                CAF-003,AIF,6,None,SCHEMA,,,c
                CAF-004,AIF,7,None,NOT_CHECKED,REFERENCE_DATA,,d
                CAF-004,AIF,8,None,NOT_CHECKED,NOT_BUILT,,d
                """, StandardCharsets.UTF_8);
        CodeCatalogue codes = CodeCatalogue.load(csv);
        assertEquals(List.of("CAF-001 IMPLEMENTED: not covered [2]", "CAF-002 PARTIAL: not covered [5]",
                "CAF-003 SCHEMA: the SCHEMA evidence was cut (D11)", "CAF-004: its rows differ in status or reason"),
                problems(codes, Set.of("CAF-001 1", "CAF-002 3")));
        assertEquals("1 of 4 published codes checked in full, 1 in part, 1 enforced by the ESMA schema (each shown by"
                + " a fixture), 1 not checked (1 of them need reference data held by the regulator)",
                CoverageReport.summary(codes));
    }

    @Test
    void coverageMdIsWhatTheCoverageCommandPrints() throws Exception {
        ByteArrayOutputStream printed = new ByteArrayOutputStream();
        assertEquals(0, Main.run(new String[] {"coverage"}, new PrintStream(printed, true, StandardCharsets.UTF_8)));
        assertEquals(Files.readString(Path.of("COVERAGE.md"), StandardCharsets.UTF_8).replace("\r", ""),
                printed.toString(StandardCharsets.UTF_8));
    }

    /** One message for each code whose status the covered pairs do not back (spec section 5.3). */
    private static List<String> problems(CodeCatalogue codes, Set<String> covered) {
        List<String> problems = new ArrayList<>();
        for (String code : codes.codes()) {
            List<CodeRow> rows = codes.rowsOf(code);
            CodeRow first = rows.get(0);
            List<String> open = rows.stream().map(CodeRow::fieldId).filter(id -> !covered.contains(code + " " + id))
                    .toList();
            String at = code + " " + first.status() + ": ";
            // a PARTIAL reason names every open field as a whole number, so field 21 is not found inside 211
            boolean reasonNamesEveryOpenField = List.of(first.reason().split("[^0-9]+")).containsAll(open);
            boolean partlyOpen = !open.isEmpty() && open.size() < rows.size();
            if (rows.stream().anyMatch(row -> row.status() != first.status() || !row.reason().equals(first.reason()))) {
                problems.add(code + ": its rows differ in status or reason");
            } else if (first.status() == Status.IMPLEMENTED && !open.isEmpty()
                    || first.status() == Status.PARTIAL && !(partlyOpen && reasonNamesEveryOpenField)) {
                problems.add(at + "not covered " + open);
            } else if (first.status() == Status.SCHEMA) {
                problems.add(at + "the SCHEMA evidence was cut (D11)");
            }
        }
        return problems;
    }

    /** The covered pairs, each written "code fieldId": from expected.csv, the fixtures and the membership change. */
    private static Set<String> coveredPairs() throws Exception {
        TreeMap<String, Set<String>> expected = new TreeMap<>();
        for (List<String> row : Csv.readTable(FIXTURES.resolve("expected.csv"), List.of("fixture", "code", "fields"))) {
            expected.computeIfAbsent(row.get(0), fixture -> new TreeSet<>()).add(row.get(1) + " " + row.get(2));
        }
        Set<String> shown = new TreeSet<>(); // the rows of fail fixtures that trigger exactly their rows
        Set<String> broken = new TreeSet<>(); // folders with a fixture, pass or fail, that does not
        for (String required : REQUIRED_PASS) {
            if (!expected.containsKey(required)) {
                broken.add(required.substring(0, required.indexOf('/'))); // a required pass fixture has no row
            }
        }
        for (String fixture : expected.keySet()) {
            expected.get(fixture).remove("none "); // a fixture whose one row is "none" must trigger nothing
            if (!RuleTesting.triggered(RuleTesting.read(FIXTURES.resolve(fixture))).equals(expected.get(fixture))) {
                broken.add(fixture.substring(0, fixture.indexOf('/')));
            } else if (fixture.contains("/fail-")) {
                shown.addAll(expected.get(fixture));
            }
        }
        Set<String> covered = new TreeSet<>();
        for (CodeRow row : RuleTesting.CODES.rows()) {
            List<String> ids = RuleTesting.CODES.rowsOf(row.code()).stream().map(CodeRow::fieldId).toList();
            String pair = row.code() + " " + (ids.size() == 1 ? ids.get(0) : ids.get(0) + "-" + ids.getLast());
            // a group field must also make its code fire when changed alone, at its one path in catalogue/fields.csv
            boolean group = ids.size() > 1;
            if (shown.contains(pair) && !broken.contains(row.code()) && (!group || RuleTesting.afterMembershipChange(
                    row.code(), RuleTesting.FIELDS.paths(row.kind(), row.fieldId()).get(0)).contains(pair))) {
                covered.add(row.code() + " " + row.fieldId());
            }
        }
        return covered;
    }
}
