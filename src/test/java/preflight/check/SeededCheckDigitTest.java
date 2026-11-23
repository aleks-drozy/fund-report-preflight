package preflight.check;

import static java.util.stream.Collectors.joining;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/**
 * Seeded runs (plan ground rule 24): java.util.Random with a fixed seed, and every run draws a new random LEI body and
 * a new random ISIN body, so every run uses randomness. For each body exactly one check value passes, and changing one
 * character of the passing identifier to another of its class fails: a digit for a digit or a letter for a letter in
 * the LEI, a digit for a digit in the ISIN (a letter stands for two digits, and the ISIN method may miss a change
 * of two digits at once).
 */
class SeededCheckDigitTest {

    private static final long SEED = 20261123L;
    private static final int RUNS = 500;
    private static final String DIGITS = "0123456789";
    private static final String LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    @Test
    void eachRandomBodyHasOnePassingCheckValueAndASameClassChangeFails() {
        Random random = new Random(SEED);
        for (int run = 0; run < RUNS; run++) {
            String lei18 = draw(random, DIGITS + LETTERS, 18);
            String isin11 = draw(random, LETTERS, 2) + draw(random, DIGITS + LETTERS, 9);
            // 02 to 98 are 97 numbers in a row, so they meet every remainder under 97 once: exactly one pair passes
            List<String> leis = IntStream.rangeClosed(2, 98).mapToObj(n -> lei18 + (n < 10 ? "0" : "") + n)
                    .filter(Lei::checkDigitsValid).toList();
            List<String> isins = DIGITS.chars().mapToObj(d -> isin11 + (char) d).filter(Isin::checkDigitValid).toList();
            assertEquals(List.of(1, 1), List.of(leis.size(), isins.size()), lei18 + " " + isin11);
            assertFalse(Lei.checkDigitsValid(changeOne(random, leis.get(0), false)), leis.get(0));
            assertFalse(Isin.checkDigitValid(changeOne(random, isins.get(0), true)), isins.get(0));
        }
        System.out.println("SeededCheckDigitTest: no violation found in " + RUNS + " seeded runs (all " + RUNS
                + " used randomness; seed " + SEED + "; one random LEI body and one random ISIN body per run)");
    }

    private static String draw(Random random, String pool, int length) {
        return random.ints(length, 0, pool.length()).mapToObj(n -> pool.substring(n, n + 1)).collect(joining());
    }

    /** One character, at a random position (a digit's when digitsOnly), changed to another of its own class. */
    private static String changeOne(Random random, String id, boolean digitsOnly) {
        List<Integer> places = IntStream.range(0, id.length())
                .filter(p -> !digitsOnly || Character.isDigit(id.charAt(p))).boxed().toList();
        int i = places.get(random.nextInt(places.size()));
        String pool = Character.isDigit(id.charAt(i)) ? DIGITS : LETTERS;
        char c = pool.charAt((pool.indexOf(id.charAt(i)) + 1 + random.nextInt(pool.length() - 1)) % pool.length());
        return id.substring(0, i) + c + id.substring(i + 1);
    }
}
