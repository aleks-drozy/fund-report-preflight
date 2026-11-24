package preflight.report;

import java.io.IOException;
import java.util.List;
import preflight.xml.RefusedInputException;

/** The blocks the README shows, from the demo's files: the verdict table, and the findings of the demo file. */
public final class SampleOutput {

    /** The demo file with findings, whose findings the README shows. */
    public static final String FINDINGS_FILE = "samples/demo/demo-fund-with-findings.xml";

    /** The demo's files in sorted order: the three demo files, then ESMA's two public samples. */
    public static final List<String> DEMO_FILES = List.of("samples/demo/demo-fund-clean.xml", FINDINGS_FILE,
            "samples/demo/demo-manager-clean.xml", "samples/esma/AIFMSample.xml", "samples/esma/AIFSample.xml");

    private SampleOutput() {
    }

    public static String verdicts() throws IOException, RefusedInputException {
        return TextReport.table(FileResult.checkAll(DEMO_FILES, FileResult.ROOT));
    }

    public static String findings() throws IOException, RefusedInputException {
        return TextReport.findings(FileResult.checkAll(List.of(FINDINGS_FILE), FileResult.ROOT).get(0));
    }
}
