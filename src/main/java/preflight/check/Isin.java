package preflight.check;

/** ISIN check digit by the modulus 10 double-add-double method, as ESMA's MiFIR validation rules describe it. */
public final class Isin {

    private Isin() {
    }

    /**
     * True when the ISIN has the shape the XSD allows (two capital letters, nine capital letters or digits, one
     * digit) and its last digit is the check digit of the first eleven. False, never an exception, for anything else.
     * The country prefix is not checked against any list.
     */
    public static boolean checkDigitValid(String isin) {
        if (isin == null || !isin.matches("[A-Z]{2}[A-Z0-9]{9}[0-9]")) {
            return false;
        }
        // write the first eleven characters as digits, each letter as two (A is 10, Z is 35)
        StringBuilder digits = new StringBuilder();
        for (int i = 0; i < 11; i++) {
            digits.append(Character.digit(isin.charAt(i), 36));
        }
        // from the right, double every other digit starting with the last one, then add up all the single digits
        int sum = 0;
        boolean doubled = true;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int d = digits.charAt(i) - '0';
            if (doubled) {
                d = d * 2;
            }
            sum += d / 10 + d % 10;
            doubled = !doubled;
        }
        int check = (10 - sum % 10) % 10;
        return isin.charAt(11) - '0' == check;
    }
}
