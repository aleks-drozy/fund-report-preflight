package preflight;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/** Criterion 16: every synthetic XML file is labelled, and its names and identifiers are plainly fictional. */
class SyntheticLabelTest {

    private static final String LABEL = "<!-- SYNTHETIC TEST FIXTURE, NOT A REGULATORY FILING -->";
    private static final Pattern NAME = Pattern.compile("<(\\w*Name)>([^<]*)<");
    private static final Pattern LEI = Pattern.compile("<(\\w*LEI)>([^<]*)<");
    private static final Pattern ISIN = Pattern.compile("<(\\w*ISIN\\w*)>([^<]*)<");

    @Test
    void everyXmlFileOutsideTheEsmaSamplesAndSecurityFixturesIsLabelled() throws IOException {
        List<String> found = new ArrayList<>();
        List<Path> files = new ArrayList<>(RepoFiles.under(Path.of("fixtures"), ".xml"));
        files.addAll(RepoFiles.under(Path.of("samples"), ".xml"));
        assertFalse(files.isEmpty(), "no XML files under fixtures or samples");
        for (Path file : files) {
            String shown = file.toString().replace('\\', '/');
            if (!shown.startsWith("samples/esma/") && !shown.startsWith("fixtures/security/")) {
                found.addAll(problems(shown, Files.readAllLines(file, StandardCharsets.UTF_8)));
            }
        }
        assertEquals(List.of(), found);
    }

    @Test
    void eachMissingLabelIsReportedAndALowerCaseFictionalLeiIsNot() {
        List<String> lines = List.of("<?xml version=\"1.0\"?>", "<AIFReportingInfo>", "<AIFName>Real Fund</AIFName>",
                "<!-- FICTIONAL LEI -->", "<AIFIdentifierLEI>549300W2Q8V34SY8MT83</AIFIdentifierLEI>",
                "<AIFIdentifierISIN>FR0000000001</AIFIdentifierISIN>", "<!-- FICTIONAL LEI -->",
                "<EntityIdentificationLEI>test00fictional00131</EntityIdentificationLEI>");
        List<String> expected = List.of("a.xml: no SYNTHETIC label directly after the declaration",
                "a.xml:3 AIFName is not FICTIONAL", "a.xml:5 AIFIdentifierLEI does not start TEST00FICTIONAL",
                "a.xml:6 AIFIdentifierISIN does not start XX", "a.xml:6 AIFIdentifierISIN has no ISIN comment");
        assertEquals(expected, problems("a.xml", lines));
        assertEquals(List.of("b.xml: no name element"), problems("b.xml", List.of("<?xml version=\"1.0\"?>", LABEL)));
    }

    private static List<String> problems(String file, List<String> lines) {
        List<String> found = new ArrayList<>();
        boolean labelled = lines.size() > 1 && lines.get(0).startsWith("<?xml") && lines.get(1).equals(LABEL);
        check(found, labelled, file + ": no SYNTHETIC label directly after the declaration");
        int names = 0;
        for (int i = 1; i < lines.size(); i++) {
            String at = file + ":" + (i + 1) + " ";
            String above = lines.get(i - 1);
            Matcher name = NAME.matcher(lines.get(i));
            while (name.find()) {
                names++;
                check(found, name.group(2).contains("FICTIONAL"), at + name.group(1) + " is not FICTIONAL");
            }
            Matcher lei = LEI.matcher(lines.get(i));
            while (lei.find()) {
                // compared ignoring case, because boundary case B17 is an LEI written in lower case (D5)
                boolean fictional = lei.group(2).toUpperCase(Locale.ROOT).startsWith("TEST00FICTIONAL");
                check(found, fictional, at + lei.group(1) + " does not start TEST00FICTIONAL");
                check(found, above.contains("<!-- FICTIONAL LEI -->"), at + lei.group(1) + " has no LEI comment");
            }
            Matcher isin = ISIN.matcher(lines.get(i));
            while (isin.find()) {
                check(found, isin.group(2).startsWith("XX"), at + isin.group(1) + " does not start XX");
                check(found, above.contains("<!-- FICTIONAL ISIN -->"), at + isin.group(1) + " has no ISIN comment");
            }
        }
        check(found, names > 0, file + ": no name element");
        return found;
    }

    private static void check(List<String> found, boolean ok, String problem) {
        if (!ok) {
            found.add(problem);
        }
    }
}
