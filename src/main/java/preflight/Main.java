package preflight;

import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import preflight.model.FilingResult;
import preflight.model.Filings;
import preflight.report.Counts;
import preflight.xml.RefusedInputException;
import preflight.xml.SchemaError;
import preflight.xml.SchemaSet;

/** Command line entry point. The demo scripts start this file with the JDK source launcher. */
public final class Main {

    static final String DEMO_LINE = "Fund Report Pre-flight skeleton: build and demo wiring only, no checks yet."
            + " Not affiliated with ESMA or the Central Bank of Ireland, not a compliance tool.";
    static final String USAGE = "usage: [demo] | counts | validate <file>";
    static final Path SCHEMA_DIR = Path.of("schema", "esma-v1.2");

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
        if (args.length == 0 || args[0].equals("demo")) {
            out.println(DEMO_LINE);
            return 0;
        }
        if (args[0].equals("counts")) {
            return counts(out);
        }
        if (args[0].equals("validate") && args.length == 2) {
            return validate(args[1], out);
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
            return 1;
        }
    }

    /** Schema check only: exit 0 with no schema errors, 1 with schema errors, 2 when the file is refused. */
    private static int validate(String file, PrintStream out) {
        String shown = file.replace('\\', '/');
        try {
            FilingResult result = Filings.read(Path.of(file), SchemaSet.load(SCHEMA_DIR));
            int count = result.errors().size();
            out.println(shown + ": " + result.kind() + ", member state " + result.memberState() + ", " + count
                    + (count == 1 ? " schema error" : " schema errors") + " against ESMA XSD v1.2");
            for (SchemaError error : result.errors()) {
                out.println("  line " + error.line() + ", column " + error.column() + ": " + error.message());
            }
            return count == 0 ? 0 : 1;
        } catch (RefusedInputException e) {
            out.println(shown + ": " + e.getMessage().replace('\\', '/'));
            return 2;
        } catch (UncheckedIOException e) {
            out.println("validate: cannot read the schemas in schema/esma-v1.2 (run it from the repo root)");
            return 2;
        }
    }
}
