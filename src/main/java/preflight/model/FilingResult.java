package preflight.model;

import java.util.List;
import java.util.Optional;
import preflight.xml.SchemaError;

/** What reading one file gave: its kind and member state, and either its schema errors or (with none) its filing. */
public record FilingResult(FileKind kind, String memberState, List<SchemaError> errors, Optional<Filing> filing) {
}
