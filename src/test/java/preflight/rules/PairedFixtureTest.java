package preflight.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import preflight.catalogue.CodeCatalogue;
import preflight.catalogue.CodeRow;
import preflight.catalogue.Csv;
import preflight.catalogue.Status;

/**
 * Spec section 8 step 4 and acceptance criterion 5. A row of fixtures/codes/expected.csv is run when its code is
 * IMPLEMENTED or PARTIAL, kept for a later build when its code is NOT_CHECKED with reason NOT_BUILT, and fails the
 * test for any other status or an unknown code. Each fixture must trigger exactly the (code, fields) pairs of its
 * rows that are run, so a fixture whose rows are all kept must trigger none of the rules built so far.
 */
class PairedFixtureTest {

    private static final Path FIXTURES = Path.of("fixtures", "codes");
    private static final Map<String, List<List<String>>> ROWS_BY_FIXTURE = new TreeMap<>();

    @BeforeAll
    static void load() throws Exception {
        for (List<String> row : Csv.readTable(FIXTURES.resolve("expected.csv"), List.of("fixture", "code", "fields"))) {
            ROWS_BY_FIXTURE.computeIfAbsent(row.get(0), fixture -> new ArrayList<>()).add(row);
        }
    }

    @Test
    void everyFixtureTriggersExactlyItsRowsThatAreRun() throws Exception {
        List<String> problems = new ArrayList<>();
        Set<String> codesWithAFailFixture = new TreeSet<>();
        for (Map.Entry<String, List<List<String>>> entry : ROWS_BY_FIXTURE.entrySet()) {
            Set<String> expected = new TreeSet<>();
            String folder = entry.getKey().substring(0, entry.getKey().indexOf('/'));
            if (entry.getKey().contains("/fail-")
                    && entry.getValue().stream().noneMatch(row -> folder.equals(row.get(1)))) {
                problems.add(entry.getKey() + ": a fail fixture with no row for its own folder's code");
            }
            for (List<String> row : entry.getValue()) {
                String code = row.get(1);
                if (code.equals("none")) {
                    continue;
                }
                if (inScope(RuleTesting.CODES, code)) {
                    expected.add(code + " " + row.get(2));
                    if (entry.getKey().startsWith(code + "/fail-")) {
                        codesWithAFailFixture.add(code);
                    }
                } else {
                    System.out.println("kept for a later build: " + String.join(" ", row));
                }
            }
            Set<String> actual = RuleTesting.triggered(RuleTesting.read(FIXTURES.resolve(entry.getKey())));
            if (!actual.equals(expected)) {
                problems.add(entry.getKey() + ": expected " + expected + ", triggered " + actual);
            }
        }
        assertEquals(List.of(), problems);
        for (CodeRow row : RuleTesting.CODES.rows()) {
            if (row.status() == Status.IMPLEMENTED || row.status() == Status.PARTIAL) {
                assertTrue(codesWithAFailFixture.contains(row.code()), row.code() + " has no fail fixture that ran");
            }
        }
    }

    /** Every file in fixtures/codes but the hand-written CAF-011 pair has a row, so no fixture goes unrun. */
    @Test
    void everyFixtureFileHasARow() throws Exception {
        try (Stream<Path> walk = Files.walk(FIXTURES)) {
            for (Path file : walk.filter(Files::isRegularFile).toList()) {
                String name = FIXTURES.relativize(file).toString().replace('\\', '/');
                boolean listed = ROWS_BY_FIXTURE.containsKey(name) || name.equals("expected.csv");
                assertTrue(listed || name.startsWith("CAF-011/"), name + " has no row in expected.csv");
            }
        }
    }

    /** Each rule's id and codes agree with catalogue/codes.csv, so the checked figure counts what the rules report. */
    @Test
    void eachRuleReportsExactlyTheCodesTheCatalogueGivesIt() {
        Set<String> fromRules = new TreeSet<>();
        for (Rule rule : RuleSet.all()) {
            rule.codes().forEach(code -> RuleTesting.CODES.rowsOf(code).forEach(row -> assertEquals(rule.id(),
                    row.ruleId(), code)));
            fromRules.addAll(rule.codes());
        }
        assertEquals(new TreeSet<>(RuleTesting.CODES.rows().stream().filter(row -> row.status() == Status.IMPLEMENTED
                || row.status() == Status.PARTIAL).map(CodeRow::code).toList()), fromRules);
    }

    @Test
    void bothBaseFilingsTriggerNothing() throws Exception {
        assertEquals(Set.of(), RuleTesting.triggered(RuleTesting.read(Path.of("fixtures", "base", "aif-base.xml"))));
        assertEquals(Set.of(), RuleTesting.triggered(RuleTesting.read(Path.of("fixtures", "base", "aifm-base.xml"))));
    }

    @Test
    void codesOnOneFixtureCoFireOnlyAsTheTableAllows() throws Exception {
        Set<String> allowed = new TreeSet<>();
        List<String> header = List.of("code_a", "code_b", "fields");
        for (List<String> row : Csv.readTable(Path.of("catalogue", "cofire.csv"), header)) {
            allowed.add(String.join(" ", row));
        }
        List<String> problems = new ArrayList<>();
        for (Map.Entry<String, List<List<String>>> entry : ROWS_BY_FIXTURE.entrySet()) {
            List<List<String>> rows = entry.getValue();
            for (int i = 0; i < rows.size(); i++) {
                for (int j = i + 1; j < rows.size(); j++) {
                    // cofire.csv lists each pair once with code_a first; a none row is in no pair
                    List<String> a = rows.get(i);
                    List<String> b = rows.get(j);
                    if (a.get(1).compareTo(b.get(1)) > 0) {
                        a = rows.get(j);
                        b = rows.get(i);
                    }
                    String pair = a.get(1) + " " + b.get(1) + " " + a.get(2);
                    if (!a.get(2).equals(b.get(2)) || !allowed.contains(pair)) {
                        problems.add(entry.getKey() + ": " + pair + " with " + b.get(2));
                    }
                }
            }
        }
        assertEquals(List.of(), problems);
    }

    /** On a made-up catalogue, so a change to a real code's status cannot break this test. */
    @Test
    void eachRowIsRunKeptOrRefusedByItsCodesStatus(@TempDir Path tmp) throws Exception {
        CodeCatalogue codes = CodeCatalogue.load(Files.writeString(tmp.resolve("codes.csv"), """
                code,file_kind,field_id,published_severity,status,reason,rule_id,summary
                CAF-001,AIF,1,Content error,IMPLEMENTED,,SUM,a
                CAF-002,AIF,2,Content error,NOT_CHECKED,NOT_BUILT,RANK,b
                CAF-003,AIF,3,Content error,NOT_CHECKED,REFERENCE_DATA,,c
                """, StandardCharsets.UTF_8));
        assertTrue(inScope(codes, "CAF-001"));
        assertFalse(inScope(codes, "CAF-002"));
        assertThrows(AssertionError.class, () -> inScope(codes, "CAF-003"));
        assertThrows(AssertionError.class, () -> inScope(codes, "CAF-999"));
    }

    /** True to run a row, false to keep it for a later build; any other status, or no such code, fails. */
    private static boolean inScope(CodeCatalogue codes, String code) {
        for (CodeRow row : codes.rows()) {
            if (row.code().equals(code)) {
                if (row.status() == Status.IMPLEMENTED || row.status() == Status.PARTIAL) {
                    return true;
                }
                if (row.status() == Status.NOT_CHECKED && row.reason().equals("NOT_BUILT")) {
                    return false;
                }
                throw new AssertionError(code + " is " + row.status() + " " + row.reason() + ": no row may name it");
            }
        }
        throw new AssertionError(code + " is not in catalogue/codes.csv");
    }
}
