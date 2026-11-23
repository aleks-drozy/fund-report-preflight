package preflight.model;

import java.nio.file.Path;
import java.util.List;

/** A schema-valid file as the rules see it: its kind, the member state it is addressed to and its records. */
public record Filing(Path path, FileKind kind, String memberState, List<ReportRecord> records) {
}
