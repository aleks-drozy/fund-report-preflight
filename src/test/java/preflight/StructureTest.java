package preflight;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import preflight.report.LineCounter;

/** Spec section 16 and the shared code rules: at most 3,250 Java lines, 120 characters a line, 200 lines a class. */
class StructureTest {

    @Test
    void theRepoIsInsideAllThreeLimits() {
        assertEquals(3250, LineCounter.MAX_TOTAL_LINES);
        assertEquals(120, LineCounter.MAX_LINE_LENGTH);
        assertEquals(200, LineCounter.MAX_CLASS_LINES);
        LineCounter.Totals t = LineCounter.count(Path.of(""));
        assertTrue(t.files() > 0, "no Java files were counted");
        assertTrue(t.codeLines() <= LineCounter.MAX_TOTAL_LINES, t.codeLines() + " Java lines in all");
        assertTrue(t.longestLine() <= LineCounter.MAX_LINE_LENGTH, "a line of " + t.longestLine() + " characters at "
                + t.longestLineAt());
        assertTrue(t.largestClass() <= LineCounter.MAX_CLASS_LINES, "a class of " + t.largestClass() + " lines in "
                + t.largestClassFile());
    }
}
