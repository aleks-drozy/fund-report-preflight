package preflight.check;

/**
 * LEI check digits under ISO 7064 MOD 97-10. The published control names only ISO 7064, so MOD 97-10 is inferred;
 * the four LEIs in ESMA's sample files pass it.
 */
public final class Lei {

    private Lei() {
    }

    /**
     * True when the LEI is 20 capital letters or digits and, with each letter written as a two-digit number (A is 10,
     * Z is 35), the whole number leaves 1 when divided by 97. False, never an exception, for anything else: null,
     * another length, a lower-case letter or any other character.
     */
    public static boolean checkDigitsValid(String lei) {
        if (lei == null || !lei.matches("[A-Z0-9]{20}")) {
            return false;
        }
        int remainder = 0;
        for (char c : lei.toCharArray()) {
            int value = Character.digit(c, 36);
            // a letter stands for two decimal digits, so it moves the number on by two places instead of one
            int shift = value < 10 ? 10 : 100;
            remainder = (remainder * shift + value) % 97;
        }
        return remainder == 1;
    }
}
