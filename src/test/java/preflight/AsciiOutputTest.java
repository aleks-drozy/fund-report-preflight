package preflight;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The output of every Main command is ASCII. A module that adds a command adds it to COMMANDS. */
class AsciiOutputTest {

    private static final List<List<String>> COMMANDS = List.of(List.of(), List.of("demo"), List.of("counts"),
            List.of("no-such-command"), List.of("validate", "fixtures/base/aif-base.xml"), List.of("validate"),
            List.of("check", "samples/demo/demo-fund-with-findings.xml"), List.of("sample", "verdicts"),
            List.of("sample", "findings"), List.of("coverage"));

    @Test
    void everyCommandPrintsOnlyAscii() {
        for (List<String> command : COMMANDS) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            Main.run(command.toArray(new String[0]), new PrintStream(bytes, true, StandardCharsets.UTF_8));
            // the stream encodes as UTF-8, so any character above 127 shows up as a byte at or above 128
            byte[] printed = bytes.toByteArray();
            String text = bytes.toString(StandardCharsets.UTF_8);
            assertTrue(printed.length > 0, "nothing printed for " + command);
            assertEquals(-1, RepoFiles.firstNonAscii(printed), command + " printed: " + text);
        }
    }
}
