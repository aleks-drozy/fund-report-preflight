package preflight;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import preflight.report.Counts;
import preflight.report.CoverageReport;
import preflight.report.SampleOutput;
import preflight.rules.RuleTesting;

/** Criterion 13: the README's blocks are what the commands print now, so a figure that drifts fails the build. */
class ReadmeBlocksTest {

    @Test
    void theReadmeHoldsTheOutputOfSampleVerdictsSampleFindingsCountsAndTheCoverageLine() throws Exception {
        String readme = Files.readString(Path.of("README.md"), StandardCharsets.UTF_8).replace("\r", "");
        String coverage = CoverageReport.summary(RuleTesting.CODES) + "\n";
        for (String block : List.of(SampleOutput.verdicts(), SampleOutput.findings(), Counts.block(), coverage)) {
            assertTrue(readme.contains("```\n" + block + "```\n"), "README.md does not hold this block:\n" + block);
        }
    }
}
