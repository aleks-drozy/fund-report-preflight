package preflight.xml;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import preflight.model.FileKind;

/** The base filings, every content fixture and every demo file pass ESMA's XSD v1.2, so rules test content only. */
class BaseFilingTest {

    private static final Path AIF_BASE = Path.of("fixtures", "base", "aif-base.xml");
    private static final Path AIFM_BASE = Path.of("fixtures", "base", "aifm-base.xml");

    private static SchemaSet schemas;

    @BeforeAll
    static void loadSchemas() {
        schemas = SchemaSet.load(Path.of("schema", "esma-v1.2"));
    }

    @Test
    void bothBaseFilingsPassTheSchema() throws Exception {
        assertEquals(FileKind.AIF, kindOf(AIF_BASE));
        assertEquals(FileKind.AIFM, kindOf(AIFM_BASE));
        assertEquals(List.of(), schemas.validate(AIF_BASE, FileKind.AIF));
        assertEquals(List.of(), schemas.validate(AIFM_BASE, FileKind.AIFM));
    }

    @Test
    void bothEsmaSamplesPassTheSchema() throws Exception {
        assertEquals(List.of(), schemas.validate(Path.of("samples", "esma", "AIFSample.xml"), FileKind.AIF));
        assertEquals(List.of(), schemas.validate(Path.of("samples", "esma", "AIFMSample.xml"), FileKind.AIFM));
    }

    @Test
    void everyContentFixtureAndDemoFilePassesTheSchema() throws Exception {
        List<String> failures = new ArrayList<>();
        List<Path> files = xmlFiles(Path.of("fixtures", "codes"), Path.of("samples", "demo"));
        // at least every fixture expected.csv names, plus the three demo files, so an empty folder cannot pass
        long named = Files.readAllLines(Path.of("fixtures", "codes", "expected.csv")).stream().skip(1)
                .map(line -> line.split(",")[0]).distinct().count();
        assertTrue(files.size() >= named + 3, files.size() + " files for " + named + " fixtures");
        for (Path file : files) {
            List<SchemaError> errors = schemas.validate(file, kindOf(file));
            if (!errors.isEmpty()) {
                failures.add(file + ": " + errors.get(0));
            }
        }
        assertEquals(List.of(), failures);
    }

    @Test
    void aBrokenCopyOfTheBaseIsReportedWithLineAndColumn(@TempDir Path tmp) throws Exception {
        String text = Files.readString(AIF_BASE, StandardCharsets.UTF_8);
        String broken = text.replace("<ReportingPeriodType>Q4</ReportingPeriodType>",
                "<ReportingPeriodType>Q5</ReportingPeriodType>");
        assertFalse(text.equals(broken));
        Path file = tmp.resolve("broken.xml");
        Files.writeString(file, broken, StandardCharsets.UTF_8);
        List<SchemaError> errors = schemas.validate(file, FileKind.AIF);
        assertFalse(errors.isEmpty());
        assertEquals(9, errors.get(0).line());
        assertTrue(errors.get(0).column() > 0);
    }

    private static FileKind kindOf(Path file) throws RefusedInputException {
        String root = SecureXml.parse(file).getDocumentElement().getLocalName();
        return FileKind.ofRoot(root).orElseThrow(() -> new AssertionError(file + ": unknown root " + root));
    }

    private static List<Path> xmlFiles(Path... dirs) throws IOException {
        List<Path> files = new ArrayList<>();
        for (Path dir : dirs) {
            try (Stream<Path> walk = Files.walk(dir)) {
                // any case of the suffix, so a file named .XML is checked too
                walk.filter(p -> p.toString().toLowerCase(Locale.ROOT).endsWith(".xml")).sorted().forEach(files::add);
            }
        }
        return files;
    }
}
