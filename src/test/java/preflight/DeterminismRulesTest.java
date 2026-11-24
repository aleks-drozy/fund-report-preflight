package preflight;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The determinism scan from the failover-bench spec section 3, over src/main/java, comments included. */
class DeterminismRulesTest {

    /**
     * Wall clock, default zone and locale, sleeps, threads, unseeded randomness and hash order. printf and a
     * PrintStream's format (written out.format here) and a DateTimeFormatter pattern take the default locale.
     */
    private static final List<String> BANNED = List.of("System.currentTimeMillis", "System.nanoTime", "Instant.now",
            "LocalDate.now", "LocalDateTime.now", "LocalTime.now", "ZonedDateTime.now", "OffsetDateTime.now",
            "Year.now", "YearMonth.now", "Clock.", "new Date(", "Calendar.getInstance", "ZoneId.systemDefault",
            "Thread.sleep", "new Thread", "Math.random", "new Random()", "new HashMap", "new HashSet",
            "java.util.HashMap", "java.util.HashSet", ".formatted(", "printf(", "out.format(", "ofPattern(",
            "new Scanner(", "Locale.getDefault", "TimeZone.getDefault", ".toUpperCase()", ".toLowerCase()");
    private static final String FORMAT = "String.format(";

    @Test
    void mainCodeUsesNoneOfTheBannedCalls() throws IOException {
        List<String> found = new ArrayList<>();
        List<Path> files = RepoFiles.under(Path.of("src", "main", "java"), ".java");
        assertFalse(files.isEmpty(), "no Java files under src/main/java");
        for (Path file : files) {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            found.addAll(violations(file.toString().replace('\\', '/'), lines));
        }
        assertEquals(List.of(), found);
    }

    @Test
    void theScanReportsEachBannedCallWithItsLine() {
        List<String> lines = List.of("long t = System.currentTimeMillis();", "s = String.format(\"%d\", n);",
                "s = String.format(Locale.ROOT, \"%d\", n);", "m = new HashMap<>();", "m = new LinkedHashMap<>();",
                "s = new java.util.HashSet<>();", "t = ZonedDateTime.now(Clock.systemUTC()); out.printf(\"%d\", n);");
        assertEquals(List.of("A.java:1 System.currentTimeMillis", "A.java:2 String.format without Locale.ROOT",
                "A.java:4 new HashMap", "A.java:6 java.util.HashSet", "A.java:7 ZonedDateTime.now", "A.java:7 Clock.",
                "A.java:7 printf("), violations("A.java", lines));
    }

    private static List<String> violations(String file, List<String> lines) {
        List<String> found = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            for (String banned : BANNED) {
                if (line.contains(banned)) {
                    found.add(file + ":" + (i + 1) + " " + banned);
                }
            }
            // String.format takes the default locale unless Locale.ROOT is its first argument
            for (int at = line.indexOf(FORMAT); at >= 0; at = line.indexOf(FORMAT, at + 1)) {
                if (!line.startsWith("Locale.ROOT", at + FORMAT.length())) {
                    found.add(file + ":" + (i + 1) + " String.format without Locale.ROOT");
                }
            }
        }
        return found;
    }
}
