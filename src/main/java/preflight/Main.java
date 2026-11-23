package preflight;

import java.io.PrintStream;
import java.io.UncheckedIOException;
import preflight.report.Counts;

/** Command line entry point. The demo scripts start this file with the JDK source launcher. */
public final class Main {

    static final String DEMO_LINE = "Fund Report Pre-flight skeleton: build and demo wiring only, no checks yet."
            + " Not affiliated with ESMA or the Central Bank of Ireland, not a compliance tool.";
    static final String USAGE = "usage: [demo] | counts";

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
}
