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
import preflight.report.TextReport;

class MainTest {

    /** The exit code and everything printed by one run of Main. */
    private record Run(int code, String printed) {
        List<String> lines() {
            return printed.lines().toList();
        }
    }

    /** The demo's whole output, made by running the demo and read through before it was committed. */
    private static final Path GOLDEN = Path.of("src", "test", "resources", "demo-report.txt");
    private static final String ROOT = "<AIFReportingInfo ";
    private static final String DOCTYPE = "<!DOCTYPE AIFReportingInfo>\n" + ROOT;

    @Test
    void theDemoPrintsTheGoldenReportWritesItAndIsWhatRunsWithNoArguments() throws IOException {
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
        Run fails = run("check", Path.of("samples", "demo", "demo-fund-with-findings.xml").toString());
        assertEquals(1, fails.code());
        assertTrue(fails.lines().get(3).contains(" VALID    FAILS 4 PUBLISHED CHECKS ("), fails.printed());
        assertEquals(0, run("check", "samples/demo/demo-fund-clean.xml", "samples/demo/demo-manager-clean.xml").code());
        String doctype = copyOfAifBase(tmp, "copy.xml", ROOT, DOCTYPE);
        Run refused = run("check", "samples/demo/demo-fund-clean.xml", doctype);
        assertEquals(2, refused.code());
        assertEquals(List.of("check: " + normalised(doctype) + ": refused: DOCTYPE not allowed"), refused.lines());
        assertEquals(List.of("check: samples: refused: not a file"), run("check", "samples").lines());
        assertEquals(List.of("check: refused: not a valid path"), run("check", "bad\0name.xml").lines());
        assertEquals(List.of("check: pom.xml: refused: root element project is neither AIFReportingInfo nor"
                + " AIFMReportingInfo"), run("check", "pom.xml").lines());
        String nowhere = tmp.resolve("no-folder").resolve("x.md").toString();
        assertEquals(List.of("coverage: no such file or folder: " + normalised(nowhere)),
                run("coverage", "--write", nowhere).lines());
    }

    /** Text from a file is printed as one line of printable ASCII; XML 1.1, which allows control codes, is refused. */
    @Test
    void textFromTheInputIsPrintedAsOneLineOfAsciiAndXml11IsRefused(@TempDir Path tmp) throws IOException {
        String named = copyOfAifBase(tmp, "named.xml", "BASE FUND<", "&#10;FAKE LINE&#13;&#xC9;<", "25-10-01<",
                "25-10-02<");
        Run run = run("check", named, copyOfAifBase(tmp, "state.xml", "State=\"IE\"", "State=\"I&#10;E\""));
        assertEquals(1, run.code());
        assertTrue(run.printed().chars().allMatch(c -> c == '\n' || (c >= ' ' && c <= '~')), run.printed());
        assertTrue(run.lines().contains("  record 1 FICTIONAL ?FAKE LINE?? | CAF-003 | field 6 | CONTENT ERROR"
                + " | ReportingPeriodStartDate"), run.printed());
        assertTrue(run.printed().contains(" AIF   I?E    INVALID  FAILS THE ESMA SCHEMA (1 error) ("), run.printed());
        String xml11 = copyOfAifBase(tmp, "xml11.xml", "version=\"1.0\"", "version=\"1.1\"", "FUND<", "&#x1B;[31m<");
        assertEquals(List.of("check: " + normalised(xml11) + ": refused: XML version 1.1 is not read; ESMA's files are"
                + " XML 1.0"), run("check", xml11).lines());
    }

    /** A five-digit year is a finding; a year no date type here can hold is a refusal, never a stack trace. */
    @Test
    void aYearOfMoreThanFourDigitsIsAFindingOrARefusal(@TempDir Path tmp) throws IOException {
        Run typo = run("check", copyOfAifBase(tmp, "typo.xml", ">2025-10-01<", ">20250-10-01<"));
        assertEquals(1, typo.code());
        assertTrue(typo.lines().contains("    what is wrong: The start date +20250-10-01 is not in the reporting year"
                + " 2025."), typo.printed());
        String huge = copyOfAifBase(tmp, "huge.xml", "Year>2025<", "Year>1000000000<");
        assertEquals(List.of("check: " + normalised(huge) + ": refused: a value the checks cannot read: Invalid value"
                + " for Year (valid values -999999999 - 999999999): 1000000000"),
                run("check", "samples/demo/demo-fund-clean.xml", huge).lines());
    }

    /** demo.cmd and demo.sh name the repo root, so a file given to check is found from the folder the user is in. */
    @Test
    void aFileGivenToCheckIsFoundFromTheCurrentFolder(@TempDir Path tmp) throws Exception {
        copyOfAifBase(Files.createDirectories(tmp.resolve("fixtures/base")), "aif-base.xml", "00131<", "00113<");
        Process child = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(), "-cp",
                System.getProperty("java.class.path"), "-Dpreflight.root=" + Path.of("").toAbsolutePath(),
                "preflight.Main", "check", "fixtures/base/aif-base.xml").directory(tmp.toFile()).start();
        String printed = new String(child.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertEquals(1, child.waitFor(), printed);
        assertTrue(printed.contains(" | CAF-013 | field 24 | "), printed);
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
                new String[] {"validate", "a.xml", "b.xml"}, new String[] {"check"}, new String[] {"sample", "x"},
                new String[] {"demo", "x"}, new String[] {"counts", "x"})) {
            Run run = run(args);
            assertEquals(2, run.code(), List.of(args).toString());
            assertEquals(Main.USAGE, run.printed().strip());
        }
    }

    @Test
    void validateExitsZeroWhenTheSchemaFindsNothing() {
        Run run = run("validate", Path.of("fixtures", "base", "aifm-base.xml").toString());
        assertEquals(0, run.code());
        String expected = "fixtures/base/aifm-base.xml: AIFM, member state IE, 0 schema errors against ESMA XSD v1.2";
        assertEquals(List.of(TextReport.HEADER, expected), run.lines());
    }

    /** One bad value gives two validator messages at one place; both are listed, and counted as one error. */
    @Test
    void validateListsEachSchemaErrorWithLineAndColumnAndExitsOne(@TempDir Path tmp) throws IOException {
        String file = copyOfAifBase(tmp, "copy.xml", "<ReportingPeriodType>Q4<", "<ReportingPeriodType>Q5<");
        Run run = run("validate", file);
        assertEquals(1, run.code());
        assertEquals(4, run.lines().size(), run.printed());
        assertEquals(normalised(file) + ": AIF, member state IE, 1 schema error against ESMA XSD v1.2",
                run.lines().get(1));
        assertEquals("  line 9, column 48: cvc-enumeration-valid: Value 'Q5'", run.lines().get(2).substring(0, 54));
        assertTrue(run.lines().get(3).startsWith("  line 9, column 48: cvc-type.3.1.3: "), run.printed());
    }

    @Test
    void validateRefusesADoctypeAndExitsTwo(@TempDir Path tmp) throws IOException {
        String file = copyOfAifBase(tmp, "copy.xml", ROOT, DOCTYPE);
        Run run = run("validate", file);
        assertEquals(2, run.code());
        assertEquals(List.of(TextReport.HEADER, normalised(file) + ": refused: DOCTYPE not allowed"), run.lines());
    }

    private static Run run(String... args) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        int code = Main.run(args, new PrintStream(bytes, true, StandardCharsets.UTF_8));
        return new Run(code, bytes.toString(StandardCharsets.UTF_8));
    }

    /** A copy of the AIF base in the folder with each pair of from and to texts replaced; its path as text. */
    private static String copyOfAifBase(Path dir, String name, String... fromTo) throws IOException {
        String text = Files.readString(Path.of("fixtures", "base", "aif-base.xml"), StandardCharsets.UTF_8);
        for (int i = 0; i < fromTo.length; i += 2) {
            assertTrue(text.contains(fromTo[i]), "the base filing has no " + fromTo[i]);
            text = text.replace(fromTo[i], fromTo[i + 1]);
        }
        return Files.writeString(dir.resolve(name), text, StandardCharsets.UTF_8).toString();
    }

    /** The text with no carriage returns and forward slashes only, so it compares the same on every system. */
    private static String normalised(String text) {
        return text.replace("\r", "").replace('\\', '/');
    }
}
