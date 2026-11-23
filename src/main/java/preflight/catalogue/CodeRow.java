package preflight.catalogue;

import preflight.model.FileKind;

/**
 * One row of catalogue/codes.csv: a published code and one of its field IDs (empty for CAM-016, which is published
 * without one), with this tool's status, reason, rule and own-words summary.
 */
public record CodeRow(String code, FileKind kind, String fieldId, PublishedSeverity severity, Status status,
        String reason, String ruleId, String summary) {
}
