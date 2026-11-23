package preflight.rules;

import preflight.model.FileKind;

/** A published code and the one field it checks in one kind of file. */
record CodeField(String code, FileKind kind, String fieldId) {
}
