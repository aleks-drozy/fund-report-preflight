package preflight.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.w3c.dom.Element;
import preflight.catalogue.CodeRow;
import preflight.model.ElementPaths;
import preflight.model.FileKind;
import preflight.model.Filing;

/**
 * Acceptance criterion 6 and the arithmetic row of spec section 11. Each case sets the fields of one SUM code on the
 * AIF base filing in memory, in the field order of catalogue/codes.csv (not the rule's own table): the values given,
 * "-" for a field left out, 0 for every field after the last value. Expected: the (code, fields) pairs all rules then
 * report, and the total every finding states, which pins exact BigDecimal sums and their scale. Some of these values
 * could not be written in a file: most rate types allow two decimals (178-184, 186-192 and 211-217 allow four),
 * and a sign only in fields 60 and 78 to 85 (oracle/NOTES.md, reading R11).
 */
class SumBoundaryTest {

    @ParameterizedTest(name = "{0} fields {1}: [{2}] total {3}")
    @CsvSource(delimiter = '|', textBlock = """
            CAF-133 | 40 30 10 10 5 4.5       | CAF-133 211-217                  | 99.5
            CAF-133 | 40 30 10 10 5 3         | CAF-133 211-217, CAF-204 211-217 | 98
            CAF-133 | 40.1255 30 10 10 5 5    | CAF-133 211-217                  | 100.1255
            CAF-057 | 0 33.33 0 33.33 0 33.34 |                                  |
            CAF-057 | 0 33.33 0 33.33 0 33.33 | CAF-057 78-85                    | 99.99
            CAF-057 | 33.333 33.333 33.333    | CAF-057 78-85                    | 99.999
            CAF-057 | -10 110                 |                                  |
            CAF-084 | 0 0                     |                                  |
            CAF-084 | 100 0                   |                                  |
            CAF-084 | 50 49.99                | CAF-084 119-120                  | 99.99
            CAF-084 | 0.01 0                  | CAF-084 119-120                  | 0.01
            CAF-109 | - -                     |                                  |
            CAF-109 | 99.99 -                 | CAF-109 148-149                  | 99.99
            """)
    void theTotalDecidesWhichCodesFire(String code, String values, String pairs, String total) throws Exception {
        Filing filing = RuleTesting.base(FileKind.AIF);
        List<String> given = List.of(values.split(" "));
        List<CodeRow> group = RuleTesting.CODES.rowsOf(code);
        for (int i = 0; i < group.size(); i++) {
            String path = RuleTesting.FIELDS.paths(FileKind.AIF, group.get(i).fieldId()).get(0);
            Element element = ElementPaths.select(filing.records().get(0).element(), path).get(0);
            String value = i < given.size() ? given.get(i) : "0";
            if (value.equals("-")) {
                element.getParentNode().removeChild(element);
            } else {
                element.setTextContent(value);
            }
        }
        List<Finding> findings = RuleSet.check(filing, RuleTesting.CODES, RuleTesting.FIELDS);
        assertEquals(pairs == null ? Set.of() : Set.of(pairs.split(", ")), Set.copyOf(RuleTesting.pairs(findings)));
        for (Finding finding : findings) {
            assertTrue(finding.whatIsWrong().contains(" add up to " + total + ", "), finding.whatIsWrong());
        }
    }
}
