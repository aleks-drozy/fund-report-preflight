package preflight.rules;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import preflight.catalogue.CodeCatalogue;
import preflight.catalogue.FieldMap;
import preflight.model.Filing;
import preflight.model.FileKind;
import preflight.model.ReportRecord;

/**
 * Reporting period dates: CAF-003 and CAF-004 in fund files, CAM-002 and CAM-003 in manager files. The start date
 * (field 6) is a first day the period type (field 8) allows; the end date (field 7) is later than the start and not
 * after the last day of the period the type names; both are in the reporting year (field 9). X1 and X2 name no
 * period, so for them only the year and the order are checked.
 */
public final class PeriodRule implements Rule {

    @Override
    public String id() {
        return "PERIOD";
    }

    @Override
    public List<String> codes() {
        return List.of("CAF-003", "CAF-004", "CAM-002", "CAM-003");
    }

    @Override
    public List<Finding> check(Filing filing, ReportRecord record, CodeCatalogue codes, FieldMap fields) {
        FileKind kind = filing.kind();
        String startCode = kind == FileKind.AIF ? "CAF-003" : "CAM-002";
        String endCode = kind == FileKind.AIF ? "CAF-004" : "CAM-003";
        FieldValue startValue = FieldValue.read(record, fields, kind, "6").get(0);
        FieldValue endValue = FieldValue.read(record, fields, kind, "7").get(0);
        String type = FieldValue.read(record, fields, kind, "8").get(0).text();
        int year = Integer.parseInt(withoutZone(FieldValue.read(record, fields, kind, "9").get(0).text()));
        LocalDate start = LocalDate.parse(withoutZone(startValue.text()));
        LocalDate end = LocalDate.parse(withoutZone(endValue.text()));

        List<Finding> found = new ArrayList<>();
        if (start.getYear() != year) {
            found.add(Finding.of(filing, record, codes, startCode, startValue, "The start date " + start
                    + " is not in the reporting year " + year + ".", "Use a start date in " + year + "."));
        }
        // compared in the start date's own year, so a start in the wrong year is reported once, above
        List<LocalDate> allowed = allowedStarts(type, start.getYear());
        if (!allowed.isEmpty() && !allowed.contains(start)) {
            List<String> inYear = allowedStarts(type, year).stream().map(LocalDate::toString).toList();
            found.add(Finding.of(filing, record, codes, startCode, startValue, "The start date " + start
                    + " is not a first day that period type " + type + " allows.",
                    "Use one of these start dates for " + type + ": " + String.join(", ", inYear) + "."));
        }
        if (end.getYear() != year) {
            found.add(Finding.of(filing, record, codes, endCode, endValue, "The end date " + end
                    + " is not in the reporting year " + year + ".", "Use an end date in " + year + "."));
        }
        if (!end.isAfter(start)) {
            found.add(Finding.of(filing, record, codes, endCode, endValue, "The end date " + end
                    + " is not later than the start date " + start + ".", "Use an end date after " + start + "."));
        }
        Optional<LocalDate> last = lastDay(type, year);
        if (last.isPresent() && end.isAfter(last.get())) {
            found.add(Finding.of(filing, record, codes, endCode, endValue, "The end date " + end + " is after "
                    + last.get() + ", the last day of period " + type + " " + year + ".",
                    "Use an end date no later than " + last.get() + "."));
        }
        return found;
    }

    /** The start dates a type allows in a year: any quarter's first day, either half's, or 1 January for Y1. */
    private static List<LocalDate> allowedStarts(String type, int year) {
        List<Integer> months = switch (type.charAt(0)) {
            case 'Q' -> List.of(1, 4, 7, 10);
            case 'H' -> List.of(1, 7);
            case 'Y' -> List.of(1);
            default -> List.of(); // X1 and X2: the published control names no start day
        };
        List<LocalDate> dates = new ArrayList<>();
        for (int month : months) {
            dates.add(LocalDate.of(year, month, 1));
        }
        return dates;
    }

    /** The last day of the period the type names in a year; empty for X1 and X2, which name no period. */
    private static Optional<LocalDate> lastDay(String type, int year) {
        int month = switch (type) {
            case "Q1" -> 3;
            case "Q2", "H1" -> 6;
            case "Q3" -> 9;
            case "Q4", "H2", "Y1" -> 12;
            default -> 0;
        };
        return month == 0 ? Optional.empty() : Optional.of(YearMonth.of(year, month).atEndOfMonth());
    }

    /** The value without the time zone (Z, +01:00 or -05:00) that xs:date and xs:gYear allow at the end. */
    private static String withoutZone(String text) {
        return text.replaceFirst("(Z|[+-][0-9]{2}:[0-9]{2})$", "");
    }
}
