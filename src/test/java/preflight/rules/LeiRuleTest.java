package preflight.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import preflight.catalogue.PublishedSeverity;
import preflight.model.FileKind;
import preflight.model.Filing;

/** LEI: each LEI field gives its own code; an LEI element at any other path is not read. */
class LeiRuleTest {

    /** The CCP's LEI: the same element name as fields 46 and 101, but not a field any of the codes reads. */
    private static final String CCP_LEI = "AIFCompleteDescription/AIFIndividualInfo/RiskProfile/"
            + "CounterpartyRiskProfile/CCPExposures/CCPExposure/CCPIdentification/EntityIdentificationLEI";

    @Test
    void theBaseFilingsHaveNoLeiFinding() throws Exception {
        assertEquals(List.of(), RuleTesting.run(new LeiRule(), RuleTesting.base(FileKind.AIF)));
        assertEquals(List.of(), RuleTesting.run(new LeiRule(), RuleTesting.base(FileKind.AIFM)));
    }

    @Test
    void aWrongCheckDigitAtEachLeiFieldGivesThatFieldsCode() throws Exception {
        String[][] cases = {{"AIF", "24", "CAF-013"}, {"AIF", "46", "CAF-028"}, {"AIF", "101", "CAF-065"},
            {"AIFM", "22", "CAM-007"}};
        for (String[] c : cases) {
            Filing filing = RuleTesting.base(FileKind.valueOf(c[0]));
            String path = RuleTesting.FIELDS.paths(filing.kind(), c[1]).get(0);
            RuleTesting.set(filing, path, "TEST00FICTIONAL00132");
            List<Finding> found = RuleTesting.run(new LeiRule(), filing);
            assertEquals(List.of(c[2] + " " + c[1]), RuleTesting.pairs(found));
            assertEquals(path, found.get(0).elementPath());
            assertEquals("The check digits of the LEI TEST00FICTIONAL00132 are wrong under ISO 7064 MOD 97-10 (the "
                    + "method is inferred).", found.get(0).whatIsWrong());
        }
    }

    @Test
    void aLowerCaseLeiWithRightDigitsIsReportedWithTheCapitalLettersFix() throws Exception {
        Filing filing = RuleTesting.base(FileKind.AIF);
        RuleTesting.set(filing, RuleTesting.FIELDS.paths(FileKind.AIF, "24").get(0), "test00fictional00131");
        List<Finding> found = RuleTesting.run(new LeiRule(), filing);
        assertEquals(List.of("CAF-013 24"), RuleTesting.pairs(found));
        assertEquals("Write the LEI in capital letters.", found.get(0).fix());
        assertEquals(PublishedSeverity.CONTENT_ERROR, found.get(0).severity());
    }

    @Test
    void aWrongLeiAtTheCcpPathIsNotRead() throws Exception {
        Filing filing = RuleTesting.base(FileKind.AIF);
        RuleTesting.set(filing, CCP_LEI, "TEST00FICTIONAL00423");
        assertEquals(List.of(), RuleTesting.run(new LeiRule(), filing));
    }
}
