package preflight.xml;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import preflight.model.FileKind;

/**
 * Acceptance criterion 8 and the XML security row of spec section 11. Every input is a local file: the external
 * entity names a file that does not exist and every remote name is a host under .invalid, and each is refused or
 * ignored before it is looked up, so no test here opens a socket. Inputs made here are in a temporary folder, so
 * fixtures/security keeps its three files.
 */
class XmlSecurityTest {

    private static final Path SECURITY = Path.of("fixtures", "security");
    private static final SchemaSet SCHEMAS = SchemaSet.load(Path.of("schema", "esma-v1.2"));
    private static final String XSI = "xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" ";

    /** xxe.xml declares an external entity; doctype.xml is a plain DOCTYPE with nothing in it. */
    @ParameterizedTest
    @ValueSource(strings = {"xxe.xml", "doctype.xml"})
    void aDoctypeIsRefusedByTheParserAndByTheValidator(String name) {
        Path file = SECURITY.resolve(name);
        assertEquals("refused: DOCTYPE not allowed",
                assertThrows(RefusedInputException.class, () -> SecureXml.parse(file)).getMessage());
        assertEquals("refused: DOCTYPE not allowed",
                assertThrows(RefusedInputException.class, () -> SCHEMAS.validate(file, FileKind.AIF)).getMessage());
    }

    @Test
    void aSchemaIncludeThatNamesAnHttpUrlIsRefusedWithItsSystemId() {
        Exception e = assertThrows(IllegalArgumentException.class,
                () -> SchemaSet.compile(SECURITY.resolve("external-include.xsd"), SECURITY));
        assertEquals("refused: schema include outside security: http://schemas.example.invalid/never-fetched.xsd",
                e.getMessage());
    }

    /** A file: URI outside the folder, a ../ path and an xs:import are refused like the http include. */
    @ParameterizedTest
    @ValueSource(strings = {"include schemaLocation=\"file:///C:/Windows/x.xsd\"",
        "include schemaLocation=\"../x.xsd\"",
        "import namespace=\"urn:x\" schemaLocation=\"http://schemas.example.invalid/x.xsd\""})
    void anIncludeOrImportOutsideTheSchemaFolderIsRefused(String reference, @TempDir Path tmp) throws Exception {
        Path xsd = Files.writeString(tmp.resolve("s.xsd"), "<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\">"
                + "<xs:" + reference + "/></xs:schema>", StandardCharsets.UTF_8);
        String systemId = reference.substring(reference.lastIndexOf("=\"") + 2, reference.length() - 1);
        Exception e = assertThrows(IllegalArgumentException.class, () -> SchemaSet.compile(xsd, tmp));
        assertEquals("refused: schema include outside " + tmp.getFileName() + ": " + systemId, e.getMessage());
    }

    /** Hints are never followed: a local or remote one changes nothing; a foreign namespace gives schema errors. */
    @ParameterizedTest
    @ValueSource(strings = {"xsi:noNamespaceSchemaLocation=\"AIFMD_DATMAN_V1.2.xsd\"",
        "xsi:noNamespaceSchemaLocation=\"http://schemas.example.invalid/x.xsd\"",
        "xmlns=\"urn:x\" xsi:schemaLocation=\"urn:x http://schemas.example.invalid/x.xsd\""})
    void theSchemaHintInsideAnInputFileIsNotFollowed(String hint, @TempDir Path tmp) throws Exception {
        // followed, the first hint would load the manager schema, which declares no AIFReportingInfo
        String base = Files.readString(Path.of("fixtures", "base", "aif-base.xml"), StandardCharsets.UTF_8);
        String text = base.replace("<AIFReportingInfo ", "<AIFReportingInfo " + XSI + hint + " ");
        assertEquals(base.length() + XSI.length() + hint.length() + 1, text.length());
        Path hinted = Files.writeString(tmp.resolve("hinted.xml"), text, StandardCharsets.UTF_8);
        List<SchemaError> errors = SCHEMAS.validate(hinted, FileKind.AIF);
        assertEquals(hint.startsWith("xmlns="), !errors.isEmpty(), errors.toString());
        assertTrue(errors.stream().allMatch(error -> error.message().startsWith("cvc-")), errors.toString());
    }

    /** Ground rule 29: under a German default locale the messages stay English, so a DOCTYPE is still told apart. */
    @Test
    void theMessagesDoNotDependOnTheDefaultLocale(@TempDir Path tmp) throws Exception {
        Locale before = Locale.getDefault();
        Locale.setDefault(Locale.GERMANY);
        try {
            String base = Files.readString(Path.of("fixtures", "base", "aif-base.xml"), StandardCharsets.UTF_8);
            Path bad = Files.writeString(tmp.resolve("bad.xml"), base.replace("State=\"IE\"", "State=\"ie\"")
                    .replace("Type>Q4<", "Type>Q5<"), StandardCharsets.UTF_8);
            String errors = SCHEMAS.validate(bad, FileKind.AIF).toString();
            assertTrue(errors.contains("message=cvc-pattern-valid: Value 'ie'"), errors);
            assertTrue(errors.contains("message=cvc-enumeration-valid: Value 'Q5'"), errors);
            assertEquals("refused: DOCTYPE not allowed", assertThrows(RefusedInputException.class,
                    () -> SecureXml.parse(SECURITY.resolve("doctype.xml"))).getMessage());
            // an element named DOCTYPE makes a file that is not well-formed, not a file with a DOCTYPE
            Path named = Files.writeString(tmp.resolve("named.xml"), base.replace("<FilingType>", "<DOCTYPE>"),
                    StandardCharsets.UTF_8);
            assertTrue(assertThrows(RefusedInputException.class, () -> SecureXml.parse(named)).getMessage()
                    .startsWith("refused: not well-formed XML at line 5, column "));
        } finally {
            Locale.setDefault(before);
        }
    }
}
