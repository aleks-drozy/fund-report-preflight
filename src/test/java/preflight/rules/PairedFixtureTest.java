package preflight.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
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
            for (List<String> row : entry.getValue()) {
                String code = row.get(1);
                if (code.equals("none")) {
                    continue;
                }
                if (inScope(code)) {
                    expected.add(code + " " + row.get(2));
                    if (entry.getKey().startsWith(code + "/fail-")) {
                        codesWithAFailFixture.add(code);
                    }
                } else {
                    System.out.println("kept for a later build: " + String.join(" ", row));
                }
            }
            Set<String> actual = triggered(FIXTURES.resolve(entry.getKey()));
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

    @Test
    void bothBaseFilingsTriggerNothing() throws Exception {
        assertEquals(Set.of(), triggered(Path.of("fixtures", "base", "aif-base.xml")));
        assertEquals(Set.of(), triggered(Path.of("fixtures", "base", "aifm-base.xml")));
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

    @Test
    void eachRowIsRunKeptOrRefusedByItsCodesStatus() {
        assertTrue(inScope("CAF-013"));
        assertFalse(inScope("CAM-016"));
        assertThrows(AssertionError.class, () -> inScope("CAF-005"));
        assertThrows(AssertionError.class, () -> inScope("CAF-999"));
    }

    /** True to run a row, false to keep it for a later build; any other status, or no such code, fails. */
    private static boolean inScope(String code) {
        for (CodeRow row : RuleTesting.CODES.rows()) {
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

    /** The (code, fields) pairs that every rule built so far reports on a file, each once. */
    private static Set<String> triggered(Path file) throws Exception {
        Set<String> pairs = new TreeSet<>();
        for (Finding finding : RuleSet.check(RuleTesting.read(file), RuleTesting.CODES, RuleTesting.FIELDS)) {
            pairs.add(finding.code() + " " + finding.fieldId());
        }
        return pairs;
    }
}
