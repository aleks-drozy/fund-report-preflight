package preflight;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Source, docs and data files are ASCII. Exactly the three ESMA XSD files are exempt: they stay byte for byte. */
class AsciiSourceTest {

    private static final List<String> EXEMPT = List.of("schema/esma-v1.2/AIFMD_DATAIF_V1.2.xsd",
            "schema/esma-v1.2/AIFMD_DATMAN_V1.2.xsd", "schema/esma-v1.2/AIFMD_REPORTING_DataTypes_V1.2.xsd");
    private static final String[] TEXT_FILES = {".java", ".md", ".yml", ".cmd", ".sh", ".properties", ".csv",
        ".xml", ".xsd", ".txt", "LICENSE", "mvnw", ".gitattributes", ".gitignore"};
    private static final List<String> NOT_WALKED = List.of(".git", "target", "report");
    private static final Path ROOT = Path.of("").toAbsolutePath();

    @Test
    void everyTextFileExceptTheThreeXsdFilesIsAscii() throws IOException {
        List<String> failures = new ArrayList<>();
        List<String> exemptSeen = new ArrayList<>();
        for (Path file : textFiles()) {
            int at = RepoFiles.firstNonAscii(Files.readAllBytes(file));
            String shown = RepoFiles.shown(ROOT, file);
            if (EXEMPT.contains(shown)) {
                exemptSeen.add(shown);
            } else if (at >= 0) {
                failures.add(shown + " has a non-ASCII byte at offset " + at);
            }
        }
        assertEquals(List.of(), failures);
        assertEquals(EXEMPT, exemptSeen, "each exempt file must exist under its exact name");
    }

    @Test
    void aNonAsciiByteIsFoundAtItsOffset() {
        assertEquals(-1, RepoFiles.firstNonAscii("EUR 250 -> PASS".getBytes(StandardCharsets.UTF_8)));
        // "EUR " then a euro sign, which UTF-8 writes as the three bytes E2 82 AC
        byte[] euro = {'E', 'U', 'R', ' ', (byte) 0xE2, (byte) 0x82, (byte) 0xAC};
        assertEquals(4, RepoFiles.firstNonAscii(euro));
    }

    private static List<Path> textFiles() throws IOException {
        List<Path> files = new ArrayList<>();
        try (Stream<Path> top = Files.list(ROOT)) {
            for (Path entry : top.sorted().toList()) {
                if (!NOT_WALKED.contains(entry.getFileName().toString())) {
                    files.addAll(RepoFiles.under(entry, TEXT_FILES));
                }
            }
        }
        return files;
    }
}
