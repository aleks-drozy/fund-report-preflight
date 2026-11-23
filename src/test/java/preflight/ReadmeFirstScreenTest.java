package preflight;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * Criterion 13: above the first "## " heading (the first screen) no prose sentence has more than 25 words and the
 * coverage summary line does not appear; nowhere does the README state a JUnit test count.
 */
class ReadmeFirstScreenTest {

    private static final Pattern TEST_COUNT = Pattern.compile("(?i)\\b\\d+ (junit )?tests?\\b|tests run");

    /** The README breaks no rule, and a made-up README that breaks each rule once is caught three times. */
    @Test
    void theReadmeKeepsTheFirstScreenRulesWhichCatchALongSentenceTheCoverageLineAndATestCount() throws Exception {
        assertEquals(List.of(), problems(Files.readString(Path.of("README.md"), StandardCharsets.UTF_8)));
        // a sentence of exactly 25 words passes; the code block's 30 words are not prose
        String words25 = "word ".repeat(24) + "end.";
        String readme = "# Title\r\n" + words25 + " One " + words25 + "\n```\n" + "x ".repeat(30) + "\n```\n"
                + "- 1 of 9 published codes checked in full\n## Below\nIt has 75 tests.\n";
        assertEquals(List.of("26 words: One " + words25, "the coverage line is above the first ## heading",
                "a JUnit test count: 75 tests"), problems(readme));
    }

    /** One message per rule broken. Code blocks and headings are not prose; a blank line or list item ends one. */
    static List<String> problems(String readme) {
        List<String> found = new ArrayList<>();
        String screen = readme.replace("\r", "").split("\n## ", 2)[0];
        String prose = screen.replaceAll("(?s)```.*?```", "\n\n").replaceAll("(?m)^(#.*|- )", "\n\n");
        for (String sentence : prose.split("(?<=[.!?])\\s+|\n\\s*\n")) {
            int words = sentence.isBlank() ? 0 : sentence.strip().split("\\s+").length;
            if (words > 25) {
                found.add(words + " words: " + sentence.strip());
            }
        }
        if (screen.contains("published codes checked in full")) {
            found.add("the coverage line is above the first ## heading");
        }
        TEST_COUNT.matcher(readme).results().forEach(count -> found.add("a JUnit test count: " + count.group()));
        return found;
    }
}
