package preflight.rules;

import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * The hand-written slot (spec section 11). CAF-011, a Warning: the AIF inception date (field 22) should be before
 * the reporting period start date (field 6). fixtures/codes/CAF-011/pass-01.xml has the inception date the day
 * before the base filing's start date and fail-01.xml the day after it. Neither is in fixtures/codes/expected.csv.
 */
class InceptionDateTest {

    @Test
    @Disabled("Left for Alex to write by hand: CAF-011, inception date after the period start, a Warning. "
            + "See the cheat sheet, drill 1.")
    void anInceptionDateAfterThePeriodStartIsAWarning() {
        fail("not written yet");
    }
}
