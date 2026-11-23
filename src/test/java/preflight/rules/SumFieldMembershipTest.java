package preflight.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import preflight.catalogue.CodeRow;
import preflight.catalogue.FieldMap;
import preflight.catalogue.FieldRow;
import preflight.model.FileKind;

/**
 * Spec sections 5.3 and 11, acceptance criterion 9. The groups come from catalogue/codes.csv: every SUM code with more
 * than one field ID, its range first-last in published order. The membership change at each group field's own path
 * makes the code fire with the range; the same change at a path of fields.csv that ends in the same element name but
 * belongs to no field of the group (field 150 for CAF-109, for example) does not.
 */
class SumFieldMembershipTest {

    @Test
    void eachFieldOfEachGroupCodeIsReadAtItsOwnPathAndNotAtALookAlike() throws Exception {
        FieldMap fields = RuleTesting.FIELDS;
        List<String> problems = new ArrayList<>();
        int[] tried = new int[2]; // own paths, look-alike paths
        for (String code : RuleTesting.CODES.codes()) {
            List<CodeRow> rows = RuleTesting.CODES.rowsOf(code);
            if (!rows.get(0).ruleId().equals("SUM") || rows.size() < 2) {
                continue; // not a group code
            }
            String pair = code + " " + rows.get(0).fieldId() + "-" + rows.getLast().fieldId();
            List<String> own = new ArrayList<>();
            rows.forEach(row -> own.addAll(fields.paths(FileKind.AIF, row.fieldId())));
            for (FieldRow field : fields.rows()) {
                boolean isOwn = own.contains(field.xpath());
                boolean lookAlike = !isOwn && field.kind() == FileKind.AIF
                        && own.stream().anyMatch(p -> fields.elementName(p).equals(fields.elementName(field.xpath())));
                if (isOwn || lookAlike) {
                    tried[isOwn ? 0 : 1]++;
                    if (RuleTesting.afterMembershipChange(code, field.xpath()).contains(pair) != isOwn) {
                        problems.add(pair + (isOwn ? " not" : "") + " reported after a change at " + field.xpath());
                    }
                }
            }
        }
        System.out.println("SumFieldMembershipTest: changes at own paths " + tried[0] + ", at look-alikes " + tried[1]);
        assertEquals(List.of(), problems);
        assertTrue(tried[1] > 0, "no look-alike path was tried");
    }
}
