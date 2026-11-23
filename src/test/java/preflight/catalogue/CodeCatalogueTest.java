package preflight.catalogue;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import preflight.model.FileKind;

/** catalogue/codes.csv: every published code once, as published; tools/CatalogueCheck.java compares the facts. */
class CodeCatalogueTest {

    private static CodeCatalogue catalogue;

    @BeforeAll
    static void load() throws IOException {
        catalogue = CodeCatalogue.load(Path.of("catalogue", "codes.csv"));
    }

    @Test
    void all183PublishedCodesAreListedWithTheKindTheirPrefixNames() {
        List<String> codes = catalogue.codes();
        assertEquals(183, codes.size());
        assertEquals(162, codes.stream().filter(code -> code.matches("CAF-[0-9]{3}")).count());
        assertEquals(21, codes.stream().filter(code -> code.matches("CAM-[0-9]{3}")).count());
        for (CodeRow row : catalogue.rows()) {
            assertEquals(row.code().startsWith("CAF-") ? FileKind.AIF : FileKind.AIFM, row.kind(), row.code());
        }
    }

    @Test
    void statusReasonRuleAndSummaryFitTogether() {
        List<String> problems = new ArrayList<>();
        for (CodeRow row : catalogue.rows()) {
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
}
