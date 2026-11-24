package preflight.check;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Lei.checkDigitsValid: known LEIs, bad input and the substitution sweep of acceptance criterion 7. */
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

    @Test
    void everySameClassSubstitutionOfTheSampleLeisFailsAndTheCrossClassOnesThatPassAreListed() {
        List<String> passing = new ArrayList<>();
        int[] tried = new int[2]; // same-class and cross-class substitutions
        for (String lei : KNOWN_GOOD.subList(0, 4)) {
            for (int i = 0; i < lei.length(); i++) {
                for (char c : "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray()) {
                    if (c == lei.charAt(i)) {
                        continue;
                    }
                    String changed = lei.substring(0, i) + c + lei.substring(i + 1);
                    boolean same = Character.isDigit(c) == Character.isDigit(lei.charAt(i));
                    // the rule and a second computation of MOD 97-10 agree on every substitution
                    assertEquals(mod97(changed) == 1, Lei.checkDigitsValid(changed), changed);
                    assertFalse(same && Lei.checkDigitsValid(changed), changed);
                    tried[same ? 0 : 1]++;
                    if (Lei.checkDigitsValid(changed)) {
                        passing.add(lei + " position " + (i + 1) + " " + lei.charAt(i) + " to " + c + ": " + changed);
                    }
                }
            }
        }
        System.out.println("LeiTest: " + tried[0] + " same-class substitutions, all fail; " + passing.size() + " of "
                + tried[1] + " cross-class substitutions pass:");
        passing.forEach(line -> System.out.println("  " + line));
        // four LEIs, 20 positions, 35 other characters each: every substitution was tried
        assertEquals(4 * 20 * 35, tried[0] + tried[1]);
    }

    /** The remainder under 97 of the LEI with each letter written as two digits, taken whole with BigInteger. */
    static int mod97(String lei) {
        StringBuilder digits = new StringBuilder();
        lei.chars().forEach(c -> digits.append(Character.digit(c, 36)));
        return new BigInteger(digits.toString()).mod(BigInteger.valueOf(97)).intValue();
    }
}
