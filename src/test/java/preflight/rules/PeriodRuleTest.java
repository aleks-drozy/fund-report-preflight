package preflight.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import preflight.catalogue.PublishedSeverity;
import preflight.model.FileKind;
import preflight.model.Filing;

/** PERIOD: the ten cases of spec section 11, on the base filings with the period fields changed in memory. */
class PeriodRuleTest {

    /** Each period type with dates that fit it, then one with the time zones xs:date allows. */
    private static final String[][] GOOD = {{"Q1", "2025-01-01", "2025-03-31"}, {"Q2", "2025-04-01", "2025-06-30"},
        {"Q3", "2025-07-01", "2025-09-30"}, {"Q4", "2025-10-01", "2025-12-31"}, {"H1", "2025-01-01", "2025-06-30"},
        {"H2", "2025-07-01", "2025-12-31"}, {"Y1", "2025-01-01", "2025-12-31"}, {"Q4", "2025-10-01Z", "2025-12-31Z"}};

    @Test
    void eachPeriodTypeWithDatesThatFitItHasNoFinding() throws Exception {
        for (String[] good : GOOD) {
            assertEquals(List.of(), pairs(FileKind.AIF, good[0], good[1], good[2]), good[0]);
        }
    }

    @Test
    void eachPeriodTypeEndingTheDayAfterItsLastDayIsAnEndDateFinding() throws Exception {
        for (String[] good : GOOD) {
            String end = LocalDate.parse(good[2].substring(0, 10)).plusDays(1).toString();
            List<String> found = pairs(FileKind.AIF, good[0], good[1], end);
            // 2026-01-01 is also outside the reporting year, so Q4, H2 and Y1 give the code twice
            assertEquals(List.of("CAF-004 7"), found.stream().distinct().toList(), good[0] + " to " + end);
        }
    }

    @Test
    void aQuarterOrHalfYearMayStartOnAnotherPeriodsFirstDay() throws Exception {
        assertEquals(List.of(), pairs(FileKind.AIF, "Q2", "2025-01-01", "2025-06-30"));
        assertEquals(List.of(), pairs(FileKind.AIF, "H2", "2025-01-01", "2025-12-31"));
    }

    @Test
    void aStartThatIsNotAFirstDayTheTypeAllowsIsAFinding() throws Exception {
        assertEquals(List.of("CAF-003 6"), pairs(FileKind.AIF, "Q4", "2025-10-15", "2025-12-31"));
        assertEquals(List.of("CAF-003 6"), pairs(FileKind.AIF, "Y1", "2025-07-01", "2025-12-31"));
        List<Finding> found = findings(FileKind.AIF, "H2", "2025-04-01", "2025-12-31");
        assertEquals(List.of("CAF-003 6"), RuleTesting.pairs(found));
        assertEquals("Use one of these start dates for H2: 2025-01-01, 2025-07-01.", found.get(0).fix());
    }

    @Test
    void anEndAfterTheLastDayOfThePeriodIsAFinding() throws Exception {
        List<Finding> found = findings(FileKind.AIF, "Q3", "2025-07-01", "2025-10-31");
        assertEquals(List.of("CAF-004 7"), RuleTesting.pairs(found));
        assertEquals("The end date 2025-10-31 is after 2025-09-30, the last day of period Q3 2025.",
                found.get(0).whatIsWrong());
    }

    /** Q1 with a start of 1 October (any quarter's first day is allowed): no end date fits, so the fix is the start. */
    @Test
    void aStartAfterTheLastDayOfThePeriodIsOneFindingWhoseFixIsTheStart() throws Exception {
        List<Finding> found = findings(FileKind.AIF, "Q1", "2025-10-01", "2025-10-02");
        assertEquals(List.of("CAF-004 7"), RuleTesting.pairs(found));
        assertEquals("Use a start date no later than 2025-03-31, such as 2025-01-01, or correct the period type.",
                found.get(0).fix());
    }

    @Test
    void anEndEqualToOrBeforeTheStartIsAFinding() throws Exception {
        assertEquals(List.of("CAF-004 7"), pairs(FileKind.AIF, "Q4", "2025-10-01", "2025-10-01"));
        assertEquals(List.of("CAF-004 7"), pairs(FileKind.AIF, "Q4", "2025-10-01", "2025-09-30"));
    }

    @Test
    void aStartInAnotherYearIsOneStartDateFinding() throws Exception {
        assertEquals(List.of("CAF-003 6"), pairs(FileKind.AIF, "Q4", "2024-10-01", "2025-12-31"));
    }

    @Test
    void anEndInAnotherYearIsOneEndDateFinding() throws Exception {
        assertEquals(List.of("CAF-004 7"), pairs(FileKind.AIF, "X2", "2025-04-01", "2026-03-31"));
    }

    @Test
    void x1AndX2AreCheckedOnlyForYearAndOrder() throws Exception {
        assertEquals(List.of(), pairs(FileKind.AIF, "X1", "2025-02-15", "2025-11-30"));
        assertEquals(List.of("CAF-003 6"), pairs(FileKind.AIF, "X1", "2024-02-15", "2025-11-30"));
        assertEquals(List.of("CAF-004 7"), pairs(FileKind.AIF, "X2", "2025-05-17", "2025-05-17"));
    }

    @Test
    void aManagerFileGetsTheManagerCodesWithTheirPublishedSeverities() throws Exception {
        List<Finding> found = findings(FileKind.AIFM, "Q4", "2025-10-02", "2025-09-30");
        assertEquals(List.of("CAM-002 6", "CAM-003 7"), RuleTesting.pairs(found));
        assertEquals(new Finding("fixtures/base/aifm-base.xml", 1, "FICTIONAL BASE MANAGER", "CAM-002", "6",
                "ReportingPeriodStartDate", PublishedSeverity.NONE,
                "The start date 2025-10-02 is not a first day that period type Q4 allows.",
                "Use one of these start dates for Q4: 2025-01-01, 2025-04-01, 2025-07-01, 2025-10-01."), found.get(0));
        assertEquals(PublishedSeverity.CONTENT_ERROR, found.get(1).severity());
        assertTrue(found.get(1).whatIsWrong().contains("2025-09-30"), found.get(1).whatIsWrong());
    }

    /** The PERIOD findings on a base filing of that kind with the period type and the two dates changed. */
    private static List<Finding> findings(FileKind kind, String type, String start, String end) throws Exception {
        Filing filing = RuleTesting.base(kind);
        RuleTesting.set(filing, "ReportingPeriodType", type);
        RuleTesting.set(filing, "ReportingPeriodStartDate", start);
        RuleTesting.set(filing, "ReportingPeriodEndDate", end);
        return RuleTesting.run(new PeriodRule(), filing);
    }

    private static List<String> pairs(FileKind kind, String type, String start, String end) throws Exception {
        return RuleTesting.pairs(findings(kind, type, start, end));
    }
}
