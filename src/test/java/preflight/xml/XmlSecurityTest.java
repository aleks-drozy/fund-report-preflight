package preflight.xml;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import preflight.model.FileKind;

/**
 * Acceptance criterion 8 and the XML security row of spec section 11. Every input is a local file: the external
 * entity names a file that does not exist and the include names a host under .invalid, and both are refused before
 * either is looked up, so no test here opens a socket.
 */
class XmlSecurityTest {

    private static final Path SECURITY = Path.of("fixtures", "security");
    private static final SchemaSet SCHEMAS = SchemaSet.load(Path.of("schema", "esma-v1.2"));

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

    @Test
    void theSchemaHintInsideAnInputFileIsNotFollowed(@TempDir Path tmp) throws Exception {
        // followed, this hint would load the manager schema, which declares no AIFReportingInfo, and give an error
        String hint = "xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" "
                + "xsi:noNamespaceSchemaLocation=\"AIFMD_DATMAN_V1.2.xsd\"";
        String base = Files.readString(Path.of("fixtures", "base", "aif-base.xml"), StandardCharsets.UTF_8);
        String text = base.replace("<AIFReportingInfo ", "<AIFReportingInfo " + hint + " ");
        assertEquals(base.length() + hint.length() + 1, text.length());
        Path hinted = Files.writeString(tmp.resolve("hinted.xml"), text, StandardCharsets.UTF_8);
        assertEquals(List.of(), SCHEMAS.validate(hinted, FileKind.AIF));
    }
}
