package preflight;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import preflight.report.Counts;

class MainTest {

    /** The exit code and everything printed by one run of Main. */
    private record Run(int code, String printed) {
        List<String> lines() {
            return printed.lines().toList();
        }
    }

    /** The demo's whole output, made by running the demo and read through before it was committed. */
    private static final Path GOLDEN = Path.of("src", "test", "resources", "demo-report.txt");

    @Test
    void theDemoPrintsTheGoldenReportWritesItAndIsWhatNoCommandRuns() throws IOException {
        Run run = run("demo");
        assertEquals(0, run.code());
        assertEquals(normalised(Files.readString(GOLDEN, StandardCharsets.UTF_8)), normalised(run.printed()));
        // the report written in UTF-8 is the report printed, without the line that names it
        assertEquals(normalised(run.printed()), Files.readString(Main.REPORT, StandardCharsets.UTF_8)
                + "\nWritten: report/preflight.txt\n");
        assertEquals(run.printed(), run().printed());
    }

    @Test
    void checkExitsOneWhenAFileHasAContentErrorZeroWhenNoneDoesAndTwoWhenOneIsRefused(@TempDir Path tmp)
            throws IOException {
        Run fails = run("check", "samples\\demo\\demo-fund-with-findings.xml");
        assertEquals(1, fails.code());
        assertTrue(fails.lines().get(3).contains(" VALID    FAILS 4 PUBLISHED CHECKS ("), fails.printed());
        assertEquals(0, run("check", "samples/demo/demo-fund-clean.xml", "samples/demo/demo-manager-clean.xml").code());
        String doctype = copyOfAifBase(tmp, "<AIFReportingInfo ", "<!DOCTYPE AIFReportingInfo>\n<AIFReportingInfo ");
        Run refused = run("check", "samples/demo/demo-fund-clean.xml", doctype);
        assertEquals(2, refused.code());
        assertEquals(List.of("check: " + normalised(doctype) + ": refused: DOCTYPE not allowed"), refused.lines());
    }

    @Test
    void countsPrintsTheNumbersBlockAndExitsZero() {
        Run run = run("counts");
        assertEquals(0, run.code());
        assertEquals(Counts.block(), run.printed());
    }

    @Test
    void anUnknownCommandOrAValidateWithoutOneFileIsBadUsage() {
        for (String[] args : List.of(new String[] {"nonsense"}, new String[] {"validate"},
                new String[] {"validate", "a.xml", "b.xml"}, new String[] {"check"}, new String[] {"sample", "x"})) {
            Run run = run(args);
            assertEquals(2, run.code(), List.of(args).toString());
            assertEquals(Main.USAGE, run.printed().strip());
        }
    }

    @Test
    void validateExitsZeroWhenTheSchemaFindsNothing() {
        Run run = run("validate", "fixtures\\base\\aifm-base.xml");
        assertEquals(0, run.code());
        String expected = "fixtures/base/aifm-base.xml: AIFM, member state IE, 0 schema errors against ESMA XSD v1.2";
        assertEquals(List.of(expected), run.lines());
    }

    @Test
    void validateListsEachSchemaErrorWithLineAndColumnAndExitsOne(@TempDir Path tmp) throws IOException {
        String file = copyOfAifBase(tmp, "<ReportingPeriodType>Q4<", "<ReportingPeriodType>Q5<");
        Run run = run("validate", file);
        assertEquals(1, run.code());
        assertEquals(3, run.lines().size(), run.printed());
        assertEquals(file.replace('\\', '/') + ": AIF, member state IE, 2 schema errors against ESMA XSD v1.2",
                run.lines().get(0));
        assertEquals("  line 9, column 48: cvc-enumeration-valid: Value 'Q5'", run.lines().get(1).substring(0, 54));
    }

    @Test
    void validateRefusesADoctypeAndExitsTwo(@TempDir Path tmp) throws IOException {
        String file = copyOfAifBase(tmp, "<AIFReportingInfo ", "<!DOCTYPE AIFReportingInfo>\n<AIFReportingInfo ");
        Run run = run("validate", file);
        assertEquals(2, run.code());
        assertEquals(List.of(file.replace('\\', '/') + ": refused: DOCTYPE not allowed"), run.lines());
    }

    private static Run run(String... args) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        int code = Main.run(args, new PrintStream(bytes, true, StandardCharsets.UTF_8));
        return new Run(code, bytes.toString(StandardCharsets.UTF_8));
    }

    private static String copyOfAifBase(Path dir, String from, String to) throws IOException {
        String text = Files.readString(Path.of("fixtures", "base", "aif-base.xml"), StandardCharsets.UTF_8);
        Path file = dir.resolve("copy.xml");
        Files.writeString(file, text.replace(from, to), StandardCharsets.UTF_8);
        return file.toString();
    }

    /** The text with no carriage returns and forward slashes only, so it compares the same on every system. */
    private static String normalised(String text) {
        return text.replace("\r", "").replace('\\', '/');
    }
}
