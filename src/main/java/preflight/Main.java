package preflight;

import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import preflight.catalogue.CodeCatalogue;
import preflight.model.FilingResult;
import preflight.model.Filings;
import preflight.report.Counts;
import preflight.report.CoverageReport;
import preflight.report.FileResult;
import preflight.report.SampleOutput;
import preflight.report.TextReport;
import preflight.report.Verdict;
import preflight.xml.RefusedInputException;
import preflight.xml.SchemaError;
import preflight.xml.SchemaSet;
import preflight.xml.SecureXml;

/**
 * Command line entry point. The demo scripts start this file with the JDK source launcher and name the repo root in
 * the property preflight.root, so files given to check and validate are found from the folder the user is in.
 */
public final class Main {

    static final String USAGE = "usage: [demo] | check <file>... | validate <file> | coverage [--write <file>]"
            + " | sample verdicts|findings | counts";
    static final Path REPORT = FileResult.ROOT.resolve(Path.of("report", "preflight.txt"));

    private Main() {
    }

    public static void main(String[] args) {
        int code = run(args, System.out);
        System.out.flush();
        if (code != 0) {
            System.exit(code);
        }
    }

    /** Runs one command and returns the exit code: 0 success, 1 failed check, 2 bad usage. No command is demo. */
    static int run(String[] args, PrintStream out) {
        String command = args.length == 0 ? "demo" : args[0];
        if (command.equals("counts") && args.length == 1) {
            return counts(out);
        }
        if (command.equals("validate") && args.length == 2) {
            return validate(args[1], out);
        }
        boolean demo = command.equals("demo") && args.length <= 1;
        try {
            // demo is parts 1 to 4 and 6 of the spec's demo; check prints the same report on the files it is given
            if (demo || (command.equals("check") && args.length > 1)) {
                List<FileResult> results = demo ? FileResult.checkAll(SampleOutput.DEMO_FILES, FileResult.ROOT)
                        : FileResult.checkAll(List.of(args).subList(1, args.length), Path.of(""));
                String report = TextReport.format(results);
                out.print(report);
                if (!demo) {
                    // exit 1 when any file fails the schema or has a content error
                    return results.stream().anyMatch(FileResult::fails) ? 1 : 0;
                }
                // part 5: the coverage summary line, which the written report keeps too
                String part5 = "\n" + CoverageReport.summary(CodeCatalogue.load(FileResult.CODES))
                        + "\nfull list: COVERAGE.md\n";
                out.print(part5);
                Files.createDirectories(REPORT.getParent());
                Files.writeString(REPORT, report + part5, StandardCharsets.UTF_8);
                out.print("\nWritten: report/preflight.txt\n");
                return 0;
            }
            if (command.equals("coverage") && (args.length == 1 || (args.length == 3 && args[1].equals("--write")))) {
                // --write prints the same text it writes, so COVERAGE.md is the output of either form
                String table = CoverageReport.format(CodeCatalogue.load(FileResult.CODES));
                if (args.length == 3) {
                    Files.writeString(Path.of(args[2]), table, StandardCharsets.UTF_8);
                }
                out.print(table);
                return 0;
            }
            if (command.equals("sample") && args.length == 2 && List.of("verdicts", "findings").contains(args[1])) {
                out.print(args[1].equals("verdicts") ? SampleOutput.verdicts() : SampleOutput.findings());
                return 0;
            }
        } catch (NoSuchFileException e) {
            // a file to write in a folder that does not exist, or (run from another folder) a catalogue not found
            out.println(SecureXml.printable(command + ": no such file or folder: " + e.getFile().replace('\\', '/')));
            return 2;
        } catch (RefusedInputException | IOException | UncheckedIOException e) {
            // a refused file, or (run from another folder) a schema file not found
            out.println(SecureXml.printable(command + ": " + e.getMessage().replace('\\', '/')));
            return 2;
        } catch (InvalidPathException e) {
            out.println(command + ": refused: not a valid path");
            return 2;
        }
        out.println(USAGE);
        return 2;
    }

    private static int counts(PrintStream out) {
        try {
            out.print(Counts.block());
            return 0;
        } catch (UncheckedIOException e) {
            out.println("counts: " + e.getMessage().replace('\\', '/') + " (run it from the repo root)");
            return 2;
        }
    }

    /**
     * Schema check only, under the output header: exit 0 with no schema errors, 1 with schema errors, 2 when the file
     * is refused. The count is the verdict's count; every message is listed.
     */
    private static int validate(String file, PrintStream out) {
        String shown = SecureXml.printable(file.replace('\\', '/'));
        out.println(TextReport.HEADER);
        try {
            FilingResult result = Filings.read(Path.of(file), SchemaSet.load(FileResult.SCHEMA_DIR));
            long count = Verdict.counted(result.errors());
            out.println(shown + ": " + result.kind() + ", member state " + result.memberState() + ", " + count
                    + (count == 1 ? " schema error" : " schema errors") + " against ESMA XSD v1.2");
            for (SchemaError error : result.errors()) {
                out.println("  line " + error.line() + ", column " + error.column() + ": " + error.message());
            }
            return count == 0 ? 0 : 1;
        } catch (RefusedInputException e) {
            out.println(shown + ": " + e.getMessage());
            return 2;
        } catch (InvalidPathException e) {
            out.println(shown + ": refused: not a valid path");
            return 2;
        } catch (UncheckedIOException e) {
            out.println("validate: cannot read the schemas in schema/esma-v1.2 (run it from the repo root)");
            return 2;
        }
    }
}
