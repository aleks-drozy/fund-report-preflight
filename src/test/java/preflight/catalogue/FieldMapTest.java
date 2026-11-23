package preflight.catalogue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Element;
import preflight.model.ElementPaths;
import preflight.model.FileKind;
import preflight.xml.SecureXml;

/** catalogue/fields.csv: every path resolves, no two fields share a path, and same-named fields stay apart. */
class FieldMapTest {

    private static final List<String> CODES_HEADER = List.of("code", "file_kind", "field_id", "published_severity",
            "status", "reason", "rule_id", "summary");

    private static FieldMap fields;
    private static final Map<FileKind, List<Element>> RECORDS = new EnumMap<>(FileKind.class);

    @BeforeAll
    static void load() throws Exception {
        fields = FieldMap.load(Path.of("catalogue", "fields.csv"));
        RECORDS.put(FileKind.AIF, records(FileKind.AIF, "fixtures/base/aif-base.xml", "samples/esma/AIFSample.xml"));
        RECORDS.put(FileKind.AIFM,
                records(FileKind.AIFM, "fixtures/base/aifm-base.xml", "samples/esma/AIFMSample.xml"));
    }

    @Test
    void everyPathResolvesInABaseFilingOrAnEsmaSample() {
        List<String> unresolved = new ArrayList<>();
        for (FieldRow row : fields.rows()) {
            boolean found = RECORDS.get(row.kind()).stream()
                    .anyMatch(r -> !ElementPaths.select(r, row.xpath()).isEmpty());
            if (!found) {
                unresolved.add(row.kind() + " " + row.fieldId() + " " + row.xpath());
            }
        }
        assertEquals(List.of(), unresolved);
    }

    @Test
    void noTwoRowsShareAPath() {
        Map<String, String> owner = new HashMap<>();
        List<String> clashes = new ArrayList<>();
        for (FieldRow row : fields.rows()) {
            String path = row.kind() + " " + row.xpath();
            String previous = owner.putIfAbsent(path, row.fieldId());
            if (previous != null) {
                clashes.add(path + " is listed for field " + previous + " and field " + row.fieldId());
            }
        }
        assertEquals(List.of(), clashes);
    }

    @Test
    void fieldsThatShareAnElementNameHaveDifferentPaths() {
        String[][] pairs = {{"46", "101"}, {"108", "117"}, {"148", "150"}, {"149", "151"}, {"165", "171"}};
        for (String[] pair : pairs) {
            List<String> first = fields.paths(FileKind.AIF, pair[0]);
            List<String> second = fields.paths(FileKind.AIF, pair[1]);
            assertFalse(first.isEmpty(), "no path for field " + pair[0]);
            assertFalse(second.isEmpty(), "no path for field " + pair[1]);
            assertEquals(fields.elementName(first.get(0)), fields.elementName(second.get(0)));
            assertTrue(Collections.disjoint(first, second), "fields " + pair[0] + " and " + pair[1]);
        }
    }

    @Test
    void fieldSixtyHasOnePathPerStrategyBlock() {
        List<String> paths = fields.paths(FileKind.AIF, "60");
        assertEquals(5, paths.size());
        for (String path : paths) {
            assertEquals("StrategyNAVRate", fields.elementName(path));
        }
    }

    @Test
    void everyFieldOfAnImplementedCodeHasAPath() throws Exception {
        List<String> missing = new ArrayList<>();
        for (List<String> row : Csv.readTable(Path.of("catalogue", "codes.csv"), CODES_HEADER)) {
            boolean inScope = row.get(4).equals("IMPLEMENTED") || row.get(4).equals("PARTIAL");
            if (inScope && fields.paths(FileKind.valueOf(row.get(1)), row.get(2)).isEmpty()) {
                missing.add(row.get(0) + " field " + row.get(2));
            }
        }
        assertEquals(List.of(), missing);
    }

    private static List<Element> records(FileKind kind, String... files) throws Exception {
        List<Element> records = new ArrayList<>();
        for (String file : files) {
            Element root = SecureXml.parse(Path.of(file)).getDocumentElement();
            records.addAll(ElementPaths.children(root, kind.recordElement()));
        }
        return records;
    }
}
