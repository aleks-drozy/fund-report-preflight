package preflight.catalogue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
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
    void eachCodeHasOneSeverityAndTheLookupReturnsIt() {
        for (CodeRow row : catalogue.rows()) {
            assertEquals(catalogue.severity(row.code()), row.severity(), row.code() + " field " + row.fieldId());
        }
        assertEquals(PublishedSeverity.CONTENT_ERROR, catalogue.severity("CAF-003"));
        assertEquals(PublishedSeverity.WARNING, catalogue.severity("CAF-133"));
        assertEquals(PublishedSeverity.NONE, catalogue.severity("CAM-002"));
        assertEquals(PublishedSeverity.NOTIFICATION, catalogue.severity("CAM-016"));
        assertThrows(IllegalArgumentException.class, () -> catalogue.severity("CAF-999"));
        assertThrows(IllegalArgumentException.class, () -> PublishedSeverity.ofPublished("content error"));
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

    @Test
    void camSixteenHasNoFieldIdAndCafElevenIsLeftForTheHandWrittenCheck() {
        List<String> found = new ArrayList<>();
        for (CodeRow row : catalogue.rows()) {
            if (row.code().equals("CAF-011") || row.code().equals("CAM-016")) {
                found.add(row.code() + " [" + row.fieldId() + "] " + row.status() + " " + row.reason());
            }
        }
        assertEquals(List.of("CAF-011 [22] NOT_CHECKED NOT_BUILT", "CAM-016 [] NOT_CHECKED NOT_BUILT"), found);
    }

    @Test
    void anUnknownSeverityIsRefusedWithItsRow(@TempDir Path tmp) throws IOException {
        Path csv = tmp.resolve("codes.csv");
        String header = String.join(",", CodeCatalogue.HEADER);
        Files.writeString(csv, header + "\nCAF-003,AIF,6,Severe,IMPLEMENTED,,PERIOD,x\n", StandardCharsets.UTF_8);
        IOException e = assertThrows(IOException.class, () -> CodeCatalogue.load(csv));
        assertTrue(e.getMessage().endsWith("row 2: unknown published severity: Severe"), e.getMessage());
    }
}
