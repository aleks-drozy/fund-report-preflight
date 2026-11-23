package preflight;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The fixture limits of spec section 7. The ESMA samples are outside every limit. */
class FixtureLimitsTest {

    /** DECISIONS.md D2: the AIF base filing measured 13,599 bytes, plus 2,048. */
    private static final long MAX_BYTES = 15_647;
    private static final List<String> FIXTURE_FOLDERS = List.of("base", "codes", "schema", "security");
    private static final List<String> SECURITY_FILES = List.of("doctype.xml", "external-include.xsd", "xxe.xml");

    @Test
    void theRepoKeepsEveryLimit() throws IOException {
        assertEquals(List.of(), problems(Path.of("").toAbsolutePath()));
    }

    @Test
    void eachBrokenLimitIsReported(@TempDir Path root) throws IOException {
        write(root.resolve("fixtures/codes/CAF-003/fail-01.xml"), MAX_BYTES + 1);
        write(root.resolve("fixtures/other/stray.xml"), 10);
        write(root.resolve("fixtures/security/xxe.xml"), 10);
        for (int i = 1; i <= 16; i++) {
            write(root.resolve("fixtures/schema/CAF-001-" + i + ".xml"), 10);
        }
        assertEquals(List.of("16 XML files in fixtures/schema, limit 15",
                "fixtures/security must hold exactly " + SECURITY_FILES,
                "fixtures/codes/CAF-003/fail-01.xml is 15648 bytes",
                "fixtures/other/stray.xml is outside the four fixture folders"), problems(root));
    }

    private static List<String> problems(Path root) throws IOException {
        List<String> found = new ArrayList<>();
        Path fixtures = root.resolve("fixtures");
        List<Path> codes = RepoFiles.under(fixtures.resolve("codes"), ".xml");
        // the two hand-written CAF-011 fixtures count toward the 80, not toward the oracle's 60
        long oracle = codes.stream().filter(p -> !p.getParent().getFileName().toString().equals("CAF-011")).count();
        long together = codes.size() + RepoFiles.under(fixtures.resolve("base"), ".xml").size()
                + RepoFiles.under(root.resolve("samples/demo"), ".xml").size();
        limit(found, oracle, 60, "oracle XML files in fixtures/codes");
        limit(found, together, 80, "XML files in fixtures/codes, fixtures/base and samples/demo");
        limit(found, RepoFiles.under(fixtures.resolve("schema"), ".xml").size(), 15, "XML files in fixtures/schema");
        List<String> security = RepoFiles.under(fixtures.resolve("security"), "").stream()
                .map(p -> p.getFileName().toString()).toList();
        if (!security.isEmpty() && !security.equals(SECURITY_FILES)) {
            found.add("fixtures/security must hold exactly " + SECURITY_FILES);
        }
        List<Path> xml = new ArrayList<>(RepoFiles.under(fixtures, ".xml"));
        xml.addAll(RepoFiles.under(root.resolve("samples/demo"), ".xml"));
        for (Path file : xml) {
            String shown = RepoFiles.shown(root, file);
            if (Files.size(file) > MAX_BYTES) {
                found.add(shown + " is " + Files.size(file) + " bytes");
            }
            if (shown.startsWith("fixtures/") && !FIXTURE_FOLDERS.contains(shown.split("/")[1])) {
                found.add(shown + " is outside the four fixture folders");
            }
        }
        return found;
    }

    private static void limit(List<String> found, long count, int max, String what) {
        if (count > max) {
            found.add(count + " " + what + ", limit " + max);
        }
    }

    private static void write(Path file, long size) throws IOException {
        Files.createDirectories(file.getParent());
        Files.write(file, new byte[(int) size]);
    }
}
