package preflight.rules;

import java.util.ArrayList;
import java.util.List;
import preflight.catalogue.CodeCatalogue;
import preflight.catalogue.FieldMap;
import preflight.check.Isin;
import preflight.model.Filing;
import preflight.model.FileKind;
import preflight.model.ReportRecord;

/**
 * ISIN check digit (CAF-014, CAF-017, CAF-044) by the modulus 10 double-add-double method, as ESMA's MiFIR
 * validation rules describe it. The country prefix is not checked.
 */
public final class IsinRule implements Rule {

    private static final List<CodeField> CHECKS = List.of(new CodeField("CAF-014", FileKind.AIF, "25"),
            new CodeField("CAF-017", FileKind.AIF, "35"), new CodeField("CAF-044", FileKind.AIF, "68"));

    @Override
    public String id() {
        return "ISIN";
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
            for (FieldValue isin : FieldValue.read(record, fields, check.kind(), check.fieldId())) {
                if (!Isin.checkDigitValid(isin.text())) {
                    found.add(Finding.of(filing, record, codes, check.code(), isin, "The last digit of the ISIN "
                            + isin.text() + " is not its check digit (modulus 10 double-add-double).",
                            "Copy the ISIN again from its source: a character is wrong or two are swapped."));
                }
            }
        }
        return found;
    }
}
