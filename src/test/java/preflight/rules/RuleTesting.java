package preflight.rules;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.w3c.dom.Element;
import preflight.catalogue.CodeCatalogue;
import preflight.catalogue.FieldMap;
import preflight.model.ElementPaths;
import preflight.model.FileKind;
import preflight.model.Filing;
import preflight.model.Filings;
import preflight.xml.RefusedInputException;
import preflight.xml.SchemaSet;

/**
 * Shared by the rule tests and CoverageTest: the code and field tables, a base filing to change in memory, and the
 * membership change of spec section 5.3.
 */
public final class RuleTesting {

    public static final CodeCatalogue CODES;
    public static final FieldMap FIELDS;
    private static final SchemaSet SCHEMAS = SchemaSet.load(Path.of("schema", "esma-v1.2"));

    static {
        try {
            CODES = CodeCatalogue.load(Path.of("catalogue", "codes.csv"));
            FIELDS = FieldMap.load(Path.of("catalogue", "fields.csv"));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private RuleTesting() {
    }

    /** A schema-valid file read as a filing, with an element tree the test may change. */
    public static Filing read(Path file) throws RefusedInputException {
        return Filings.read(file, SCHEMAS).filing().orElseThrow(() -> new AssertionError(file + " fails the schema"));
    }

    /** A fresh copy of the base filing of that kind: one record, member state IE. */
    static Filing base(FileKind kind) throws RefusedInputException {
        return read(Path.of("fixtures", "base", kind == FileKind.AIF ? "aif-base.xml" : "aifm-base.xml"));
    }

    /** Sets the text of the first element at the path below the record; fails when the path finds none. */
    static void set(Filing filing, String path, String value) {
        List<Element> found = ElementPaths.select(filing.records().get(0).element(), path);
        assertFalse(found.isEmpty(), "no element at " + path);
        found.get(0).setTextContent(value);
    }

    /** What the rule reports on the filing's one record. */
    static List<Finding> run(Rule rule, Filing filing) {
        return rule.check(filing, filing.records().get(0), CODES, FIELDS);
    }

    /** Each finding as "code field", in the order found. */
    static List<String> pairs(List<Finding> findings) {
        List<String> pairs = new ArrayList<>();
        for (Finding finding : findings) {
            pairs.add(finding.code() + " " + finding.fieldId());
        }
        return pairs;
    }

    /** The (code, fields) pairs that every rule built reports on the filing, each once, written "code fields". */
    public static Set<String> triggered(Filing filing) {
        return new TreeSet<>(pairs(RuleSet.check(filing, CODES, FIELDS)));
    }

    /**
     * The membership change of spec section 5.3: a fresh AIF base filing with the number at the path (from the record
     * element) raised by 1, or by 2 for CAF-204 (accepted 99 to 101), in memory only; then every pair the rules
     * report. The base must have an element at the path. SumFieldMembershipTest calls it too.
     */
    public static Set<String> afterMembershipChange(String code, String path) throws RefusedInputException {
        Filing filing = base(FileKind.AIF);
        Element element = ElementPaths.select(filing.records().get(0).element(), path).get(0);
        BigDecimal step = code.equals("CAF-204") ? BigDecimal.TWO : BigDecimal.ONE;
        element.setTextContent(new BigDecimal(element.getTextContent().strip()).add(step).toPlainString());
        return triggered(filing);
    }
}
