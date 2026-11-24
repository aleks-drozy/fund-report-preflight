package preflight.check;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Isin.checkDigitValid: known ISINs, hand-worked cases, bad input and the transpositions it misses. */
class IsinTest {

    /** The five ISINs in ESMA's AIF sample (one with the prefix EU, two with XX), then the base filing's three. */
    private static final List<String> KNOWN_GOOD = List.of("EUFR01069954", "FR0000131104", "FR0118153370",
            "XX0000131104", "XX0118153370", "XXFICTION018", "XXFICTION026", "XXFICTION034");

    @Test
    void theEsmaSampleAndBaseFilingIsinsPass() {
        for (String isin : KNOWN_GOOD) {
            assertTrue(Isin.checkDigitValid(isin), isin);
        }
    }

    @Test
    void fourHandWorkedCases() {
        // XXFICTION01 as digits: 33 33 15 18 12 29 18 24 23 0 1. Doubling every other digit from the right and adding
        // the single digits gives 72, so the check digit is (10 - 2) mod 10 = 8; 9 is wrong.
        assertTrue(Isin.checkDigitValid("XXFICTION018"));
        assertFalse(Isin.checkDigitValid("XXFICTION019"));
        // XX000000001 as digits: 3333000000001. Doubled from the right: 2 + 3 + 6 + 3 + 6 = 20, check digit 0.
        assertTrue(Isin.checkDigitValid("XX0000000010"));
        // The eleventh character changed from 1 to 2: XX000000002 gives 4 + 3 + 6 + 3 + 6 = 22, so the check digit
        // must be 8.
        assertFalse(Isin.checkDigitValid("XX0000000020"));
    }

    @Test
    void wrongFormatsReturnFalseWithoutThrowing() {
        // the last one ends in an Arabic-Indic digit eight, which Character.digit alone would accept
        List<String> bad = Arrays.asList(null, "", "XXFICTION01", "XXFICTION0188", "xxfiction018", "X1FICTION018",
                "XXFICTION01A", "XXFICTI N018", "XXFICTION01" + (char) 0x0668);
        for (String isin : bad) {
            assertFalse(Isin.checkDigitValid(isin), String.valueOf(isin));
        }
    }

    @Test
    void theAdjacentTranspositionsTheMethodMissesInOneSampleIsinAreListed() {
        // Two adjacent letters stand for two two-digit blocks (E, U, F and R are 14, 30, 15 and 27); swapping them
        // moves every digit by two places, so each keeps whether it is doubled and the sum is unchanged. No two
        // adjacent digits of this ISIN are 0 and 9, the digit swap the method misses; every other swap is caught.
        String isin = "EUFR01069954";
        List<String> missed = new ArrayList<>();
        for (int i = 0; i + 1 < isin.length(); i++) {
            String swapped = isin.substring(0, i) + isin.charAt(i + 1) + isin.charAt(i) + isin.substring(i + 2);
            if (!swapped.equals(isin) && Isin.checkDigitValid(swapped)) {
                missed.add((i + 1) + "-" + (i + 2) + " " + swapped);
            }
        }
        System.out.println("IsinTest: adjacent swaps in " + isin + " that still pass: " + missed);
        assertEquals(List.of("1-2 UEFR01069954", "2-3 EFUR01069954", "3-4 EURF01069954"), missed);
    }
}
