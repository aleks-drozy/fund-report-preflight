package preflight.check;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The basics of Lei.checkDigitsValid. The substitution sweeps are the test engineer's. */
class LeiTest {

    /** The four LEIs in ESMA's sample files, then the five fictional LEIs of the base filings. */
    private static final List<String> KNOWN_GOOD = List.of("549300W2Q8V34SY8MT83", "969500AA77L4ZJXJ0T02",
            "VTOUP9FCHUXIINML4787", "ZNHTL6O2WODTKMPF1Z48", "TEST00FICTIONAL00131", "TEST00FICTIONAL00228",
            "TEST00FICTIONAL00325", "TEST00FICTIONAL00422", "TEST00FICTIONAL00519");

    @Test
    void theEsmaSampleAndBaseFilingLeisPass() {
        for (String lei : KNOWN_GOOD) {
            assertTrue(Lei.checkDigitsValid(lei), lei);
        }
    }

    @Test
    void wrongCheckDigitsLengthsCharactersAndLowerCaseReturnFalseWithoutThrowing() {
        // two changed check digits first; the last one ends in an Arabic-Indic digit three, which
        // Character.digit alone would accept
        List<String> bad = Arrays.asList("TEST00FICTIONAL00132", "549300W2Q8V34SY8MT84", null, "",
                "549300W2Q8V34SY8MT8", "549300W2Q8V34SY8MT833", "549300W2Q8V34SY8MT8 ", "549300-2Q8V34SY8MT83",
                "549300w2q8v34sy8mt83", "TEST00fictional00131", "549300W2Q8V34SY8MT8" + (char) 0x0663);
        for (String lei : bad) {
            assertFalse(Lei.checkDigitsValid(lei), String.valueOf(lei));
        }
    }
}
