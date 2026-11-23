package preflight.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Element;
import preflight.model.ElementPaths;
import preflight.model.FileKind;
import preflight.model.Filing;

/** ISIN: each ISIN field gives its own code; an ISIN element at any other path is not read. */
class IsinRuleTest {

    @Test
    void theBaseFilingHasNoIsinFinding() throws Exception {
        assertEquals(List.of(), RuleTesting.run(new IsinRule(), RuleTesting.base(FileKind.AIF)));
    }

    @Test
    void aWrongCheckDigitAtEachIsinFieldGivesThatFieldsCode() throws Exception {
        String[][] cases = {{"25", "CAF-014"}, {"35", "CAF-017"}, {"68", "CAF-044"}};
        for (String[] c : cases) {
            Filing filing = RuleTesting.base(FileKind.AIF);
            RuleTesting.set(filing, RuleTesting.FIELDS.paths(FileKind.AIF, c[0]).get(0), "XXFICTION019");
            List<Finding> found = RuleTesting.run(new IsinRule(), filing);
            assertEquals(List.of(c[1] + " " + c[0]), RuleTesting.pairs(found));
            assertEquals("The last digit of the ISIN XXFICTION019 is not its check digit (modulus 10 "
                    + "double-add-double).", found.get(0).whatIsWrong());
        }
    }

    @Test
    void anIsinElementAtAnotherPathIsNotRead() throws Exception {
        // the XSD gives these ISIN elements no second parent, so the look-alike is added in memory
        Filing filing = RuleTesting.base(FileKind.AIF);
        Element info = ElementPaths.select(filing.records().get(0).element(), "AIFCompleteDescription").get(0);
        Element stray = info.getOwnerDocument().createElementNS(null, "ISINInstrumentIdentification");
        stray.setTextContent("XXFICTION019");
        info.appendChild(stray);
        assertEquals(1, ElementPaths.select(filing.records().get(0).element(),
                "AIFCompleteDescription/ISINInstrumentIdentification").size());
        assertEquals(List.of(), RuleTesting.run(new IsinRule(), filing));
    }
}
