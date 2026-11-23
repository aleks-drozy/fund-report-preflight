package preflight.rules;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import preflight.catalogue.CodeCatalogue;
import preflight.catalogue.FieldMap;
import preflight.check.Lei;
import preflight.model.Filing;
import preflight.model.FileKind;
import preflight.model.ReportRecord;

/**
 * LEI check digits (CAF-013, CAF-028, CAF-065, CAM-007) under ISO 7064 MOD 97-10. The published control names only
 * ISO 7064, so MOD 97-10 is inferred. An LEI with a lower-case letter is reported by this tool's own choice: the
 * schema allows lower case and the published control does not say.
 */
public final class LeiRule implements Rule {

    private static final List<CodeField> CHECKS = List.of(new CodeField("CAF-013", FileKind.AIF, "24"),
            new CodeField("CAF-028", FileKind.AIF, "46"), new CodeField("CAF-065", FileKind.AIF, "101"),
            new CodeField("CAM-007", FileKind.AIFM, "22"));

    @Override
    public String id() {
        return "LEI";
    }

    @Override
    public List<String> codes() {
        return CHECKS.stream().map(CodeField::code).toList();
    }

    @Override
    public List<Finding> check(Filing filing, ReportRecord record, CodeCatalogue codes, FieldMap fields) {
        List<Finding> found = new ArrayList<>();
        for (CodeField check : CHECKS) {
            if (check.kind() != filing.kind()) {
                continue;
            }
            for (FieldValue lei : FieldValue.read(record, fields, check.kind(), check.fieldId())) {
                if (Lei.checkDigitsValid(lei.text())) {
                    continue;
                }
                if (Lei.checkDigitsValid(lei.text().toUpperCase(Locale.ROOT))) {
                    found.add(Finding.of(filing, record, codes, check.code(), lei, "The LEI " + lei.text()
                            + " has lower-case letters (reported by this tool's own choice).",
                            "Write the LEI in capital letters."));
                } else {
                    found.add(Finding.of(filing, record, codes, check.code(), lei, "The check digits of the LEI "
                            + lei.text() + " are wrong under ISO 7064 MOD 97-10 (the method is inferred).",
                            "Copy the LEI again from its source: a character is wrong or two are swapped."));
                }
            }
        }
        return found;
    }
}
