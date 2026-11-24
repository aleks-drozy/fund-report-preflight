package preflight;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import preflight.catalogue.Status;
import preflight.report.Counts;
import preflight.report.CoverageReport;
import preflight.report.SampleOutput;
import preflight.rules.RuleTesting;

/**
 * Criterion 13: the README's blocks are what the commands print now, its list of codes checked in full is the
 * catalogue's, and its demo time is the baseline and demo medians of the last timing in evidence/timings.txt, so a
 * figure that drifts fails the build.
 */
class ReadmeBlocksTest {

    @Test
    void theReadmeHoldsTheOutputOfSampleVerdictsSampleFindingsCountsAndTheCoverageLine() throws Exception {
        String readme = Files.readString(Path.of("README.md"), StandardCharsets.UTF_8).replace("\r", "");
        String coverage = CoverageReport.summary(RuleTesting.CODES) + "\n";
        for (String block : List.of(SampleOutput.verdicts(), SampleOutput.findings(), Counts.block(), coverage)) {
            assertTrue(readme.contains("```\n" + block + "```\n"), "README.md does not hold this block:\n" + block);
        }
        // prose wraps, so the two figures below are looked for with line breaks read as spaces
        String full = String.join(", ", RuleTesting.CODES.codes().stream()
                .filter(code -> RuleTesting.CODES.rowsOf(code).get(0).status() == Status.IMPLEMENTED).toList());
        assertTrue(readme.replace('\n', ' ').contains("full, from `catalogue/codes.csv`: " + full + "."), full);
        String all = Files.readString(Path.of("evidence/timings.txt"), StandardCharsets.UTF_8).replace("\r", "");
        List<String> medians = Pattern.compile("(?m)^ +median (\\S+ s)$").matcher(all.substring(all.lastIndexOf(
                "\nBaseline:"))).results().map(median -> median.group(1)).toList();
        assertTrue(readme.replace('\n', ' ').contains("demo median " + medians.get(1) + ", against a `java Hello.java`"
                + " median of " + medians.get(0) + "."), "README.md does not give the timing medians " + medians);
    }
}
