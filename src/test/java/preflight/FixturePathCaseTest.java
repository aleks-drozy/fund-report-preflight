package preflight;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import preflight.catalogue.Csv;

/** Every data path the code or a data table names exists with exactly that letter case. Linux is case-strict. */
class FixturePathCaseTest {

    /** Data files opened by a fixed path. A module that opens another adds it here. */
    private static final List<String> DATA_FILES = List.of("catalogue/codes.csv", "catalogue/fields.csv",
            "catalogue/cofire.csv", "fixtures/base/aif-base.xml", "fixtures/base/aifm-base.xml",
            "fixtures/codes/expected.csv", "samples/esma/AIFSample.xml", "samples/esma/AIFMSample.xml",
            "schema/esma-v1.2/AIFMD_DATAIF_V1.2.xsd", "schema/esma-v1.2/AIFMD_DATMAN_V1.2.xsd",
            "schema/esma-v1.2/AIFMD_REPORTING_DataTypes_V1.2.xsd");

    @Test
    void everyDataPathAndEveryFixtureInTheTablesHasItsExactCase() throws IOException {
        List<String> paths = new ArrayList<>(DATA_FILES);
        paths.addAll(column("fixtures/codes/expected.csv", "fixture", "fixtures/codes/"));
        // schema-evidence.csv names each fixture by its path from the repo root (DECISIONS.md D7)
        paths.addAll(column("catalogue/schema-evidence.csv", "fixture", ""));
        assertEquals(List.of(), problems(paths));
    }

    @Test
    void everyFolderUnderFixturesCodesIsACodeInTheCatalogue() throws IOException {
        List<String> codes = column("catalogue/codes.csv", "code", "");
        List<String> strays = new ArrayList<>();
        try (Stream<Path> folders = Files.list(Path.of("fixtures", "codes"))) {
            for (Path folder : folders.filter(Files::isDirectory).sorted().toList()) {
                if (!codes.contains(folder.getFileName().toString())) {
                    strays.add(folder.getFileName().toString());
                }
            }
        }
        assertEquals(List.of(), strays);
    }

    @Test
    void aWrongCaseAndAMissingFileAreBothReported() {
        assertEquals(List.of("Catalogue/codes.csv is not on disk with exactly that spelling",
                "catalogue/missing.csv is not on disk with exactly that spelling"),
                problems(List.of("catalogue/codes.csv", "Catalogue/codes.csv", "catalogue/missing.csv")));
    }

    /** One message per path that is missing or spelled differently on disk, letter case included. */
    private static List<String> problems(List<String> paths) {
        List<String> found = new ArrayList<>();
        for (String path : paths) {
            String onDisk;
            try {
                onDisk = RepoFiles.shown(Path.of("").toRealPath(), Path.of(path).toRealPath());
            } catch (IOException e) {
                onDisk = "missing";
            }
            if (!onDisk.equals(path)) {
                found.add(path + " is not on disk with exactly that spelling");
            }
        }
        return found;
    }

    /** One column of a CSV file, each value after the prefix. A file not written yet gives none, with a note. */
    private static List<String> column(String file, String name, String prefix) throws IOException {
        List<String> values = new ArrayList<>();
        if (!Files.exists(Path.of(file))) {
            System.out.println(file + " does not exist yet, so no paths from it were checked");
            return values;
        }
        List<List<String>> rows = Csv.parse(Files.readString(Path.of(file), StandardCharsets.UTF_8));
        int index = rows.get(0).indexOf(name);
        assertTrue(index >= 0, file + " has no column " + name);
        for (List<String> row : rows.subList(1, rows.size())) {
            values.add(prefix + row.get(index));
        }
        return values;
    }
}
