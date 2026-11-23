package preflight.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import preflight.xml.RefusedInputException;
import preflight.xml.SchemaSet;

class FilingsTest {

    private static final Path AIF_BASE = Path.of("fixtures", "base", "aif-base.xml");
    private static final SchemaSet SCHEMAS = SchemaSet.load(Path.of("schema", "esma-v1.2"));

    @Test
    void bothBaseFilingsHaveTheirKindIrelandAndOneNamedRecord() throws Exception {
        assertEquals("AIF IE [1 FICTIONAL BASE FUND AIFRecordInfo]", summary(AIF_BASE));
        assertEquals("AIFM IE [1 FICTIONAL BASE MANAGER AIFMRecordInfo]",
                summary(Path.of("fixtures", "base", "aifm-base.xml")));
    }

    @Test
    void theEsmaSamplesGiveTheirRecordsButNotTheirCancellations() throws Exception {
        // AIFSample.xml has two cancellation records after its three AIFRecordInfo elements, AIFMSample.xml one
        assertEquals("AIF FR [1 AIF TEST2 AIFRecordInfo, 2 AIFM 1 - Currency Fund 2 AIFRecordInfo,"
                + " 3 AIF - Fund 1 AIFRecordInfo]", summary(Path.of("samples", "esma", "AIFSample.xml")));
        assertEquals("AIFM GB [1 AIFM 1 AIFMRecordInfo]", summary(Path.of("samples", "esma", "AIFMSample.xml")));
    }

    @Test
    void aSchemaInvalidCopyGivesItsErrorsWithLineAndColumnAndNoFiling(@TempDir Path tmp) throws Exception {
        Path file = copyOfAifBase(tmp, "<ReportingPeriodType>Q4<", "<ReportingPeriodType>Q5<");
        FilingResult result = Filings.read(file, SCHEMAS);
        assertEquals(FileKind.AIF, result.kind());
        assertEquals("IE", result.memberState());
        assertTrue(result.filing().isEmpty());
        assertEquals(List.of("9:48", "9:48"), result.errors().stream().map(e -> e.line() + ":" + e.column()).toList());
        assertTrue(result.errors().get(0).message().contains("'Q5'"), result.errors().get(0).message());
    }

    @Test
    void aCopyWithADoctypeIsRefused(@TempDir Path tmp) throws Exception {
        Path file = copyOfAifBase(tmp, "<AIFReportingInfo ", "<!DOCTYPE AIFReportingInfo>\n<AIFReportingInfo ");
        RefusedInputException e = assertThrows(RefusedInputException.class, () -> Filings.read(file, SCHEMAS));
        assertEquals("refused: DOCTYPE not allowed", e.getMessage());
    }

    @Test
    void aFileWithAnotherRootElementIsRefused(@TempDir Path tmp) throws Exception {
        Path file = tmp.resolve("other.xml");
        Files.writeString(file, "<?xml version=\"1.0\"?>\n<Other/>\n", StandardCharsets.UTF_8);
        RefusedInputException e = assertThrows(RefusedInputException.class, () -> Filings.read(file, SCHEMAS));
        assertEquals("refused: root element Other is neither AIFReportingInfo nor AIFMReportingInfo", e.getMessage());
    }

    /** Kind, member state and each record as "index name element", so one assertion checks a whole filing. */
    private static String summary(Path file) throws RefusedInputException {
        Filing filing = Filings.read(file, SCHEMAS).filing().orElseThrow();
        assertEquals(file, filing.path());
        List<String> records = filing.records().stream()
                .map(r -> r.index() + " " + r.name() + " " + r.element().getLocalName()).toList();
        return filing.kind() + " " + filing.memberState() + " " + records;
    }

    private static Path copyOfAifBase(Path dir, String from, String to) throws IOException {
        String text = Files.readString(AIF_BASE, StandardCharsets.UTF_8);
        assertTrue(text.contains(from), "the base filing has no " + from);
        Path file = dir.resolve("copy.xml");
        Files.writeString(file, text.replace(from, to), StandardCharsets.UTF_8);
        return file;
    }
}
