package preflight.rules;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import preflight.catalogue.CodeCatalogue;
import preflight.catalogue.FieldMap;
import preflight.model.Filing;
import preflight.model.FileKind;
import preflight.model.ReportRecord;

/**
 * Percentages in a group add up to the code's target. Where the code's published control states no tolerance, the
 * total must be exact at the reported precision (this tool's assumption); CAF-204 states 99 to 101. A field that is
 * not reported counts as 0, and a group with none of its fields reported is not checked. CAF-133 and CAF-204 read
 * the same fields, so a total outside 99 to 101 is reported under both.
 */
public final class SumRule implements Rule {

    /**
     * One SUM code: the fields whose percentages are added up and the totals it accepts. target holds one total, or
     * several joined by " or ". low and high are distances below and above each target, ends included, not bounds:
     * CAF-204 is target 100 with low 1 and high 1, so it accepts 99 to 101 (DECISIONS.md D12).
     */
    record SumSpec(String code, List<String> fieldIds, String target, BigDecimal low, BigDecimal high) {

        /** True when the total is within low below and high above a target, compared by value, not by scale. */
        boolean accepts(BigDecimal total) {
            for (BigDecimal value : targets()) {
                if (total.compareTo(value.subtract(low)) >= 0 && total.compareTo(value.add(high)) <= 0) {
                    return true;
                }
            }
            return false;
        }

        /** True when the total must equal a target at the reported precision. */
        boolean exact() {
            return low.signum() == 0 && high.signum() == 0;
        }

        /** The accepted totals in words, for example "exactly 0 or 100" or "between 99 and 101". */
        String accepted() {
            if (exact()) {
                return "exactly " + target;
            }
            List<String> bands = new ArrayList<>();
            for (BigDecimal value : targets()) {
                bands.add("between " + value.subtract(low).toPlainString() + " and " + value.add(high).toPlainString());
            }
            return String.join(" or ", bands);
        }

        /** The targets as numbers, so no caller parses the text itself. */
        List<BigDecimal> targets() {
            return List.of(target.split(" or ")).stream().map(BigDecimal::new).toList();
        }

        /** The field a finding names: the one field ID, or the group range first-last. */
        String fieldRange() {
            return fieldIds.size() == 1 ? fieldIds.get(0) : fieldIds.get(0) + "-" + fieldIds.getLast();
        }
    }

    private static final BigDecimal NO_TOLERANCE = BigDecimal.ZERO;

    /** One row per code: its fields, its target and how far below and above the target a total may be. */
    static final List<SumSpec> SPECS = List.of(
            new SumSpec("CAF-039", List.of("60"), "100", NO_TOLERANCE, NO_TOLERANCE),
            new SumSpec("CAF-057", ids(78, 85), "100", NO_TOLERANCE, NO_TOLERANCE),
            new SumSpec("CAF-058", ids(86, 93), "100", NO_TOLERANCE, NO_TOLERANCE),
            new SumSpec("CAF-084", ids(119, 120), "0 or 100", NO_TOLERANCE, NO_TOLERANCE),
            new SumSpec("CAF-109", ids(148, 149), "100", NO_TOLERANCE, NO_TOLERANCE),
            new SumSpec("CAF-111", ids(150, 151), "100", NO_TOLERANCE, NO_TOLERANCE),
            new SumSpec("CAF-128", ids(178, 184), "100", NO_TOLERANCE, NO_TOLERANCE),
            new SumSpec("CAF-129", ids(186, 192), "100", NO_TOLERANCE, NO_TOLERANCE),
            new SumSpec("CAF-133", ids(211, 217), "100", NO_TOLERANCE, NO_TOLERANCE),
            new SumSpec("CAF-204", ids(211, 217), "100", BigDecimal.ONE, BigDecimal.ONE));

    @Override
    public String id() {
        return "SUM";
    }

    @Override
    public List<String> codes() {
        return SPECS.stream().map(SumSpec::code).toList();
    }

    @Override
    public List<Finding> check(Filing filing, ReportRecord record, CodeCatalogue codes, FieldMap fields) {
        List<Finding> found = new ArrayList<>();
        if (filing.kind() != FileKind.AIF) {
            return found; // every SUM code is a fund file code
        }
        for (SumSpec spec : SPECS) {
            BigDecimal total = BigDecimal.ZERO;
            List<String> values = new ArrayList<>();
            List<String> paths = new ArrayList<>();
            boolean anyReported = false;
            for (String fieldId : spec.fieldIds()) {
                paths.addAll(fields.paths(FileKind.AIF, fieldId));
                List<FieldValue> read = FieldValue.read(record, fields, FileKind.AIF, fieldId);
                if (read.isEmpty()) {
                    values.add(fieldId + " not reported");
                }
                for (FieldValue value : read) {
                    total = total.add(new BigDecimal(value.text()));
                    values.add(fieldId + "=" + value.text());
                    anyReported = true;
                }
            }
            if (!anyReported || spec.accepts(total)) {
                continue;
            }
            String basis = spec.exact() ? "this tool's assumption: this code's published control states no tolerance"
                    : "the published tolerance";
            String fieldWord = spec.fieldIds().size() == 1 ? "field " : "fields ";
            String what = "The percentages in " + fieldWord + spec.fieldRange() + " (" + String.join(", ", values)
                    + ") add up to " + total.toPlainString() + ", not " + spec.accepted() + " (" + basis + ").";
            String fix = "Correct the percentages so that they add up to " + spec.accepted()
                    + ". A field left out counts as 0.";
            // the finding names the group: its range and the block that holds all of its fields
            String block = commonParent(paths);
            found.add(Finding.of(filing, record, codes, spec.code(), spec.fieldRange(), block, what, fix));
        }
        return found;
    }

    /** The field IDs first to last, as text. */
    private static List<String> ids(int first, int last) {
        return IntStream.rangeClosed(first, last).mapToObj(String::valueOf).toList();
    }

    /** The longest run of whole steps that every path starts with, short of a full path: the group's block. */
    private static String commonParent(List<String> paths) {
        String parent = paths.get(0).substring(0, paths.get(0).lastIndexOf('/'));
        for (String path : paths) {
            while (!path.startsWith(parent + "/")) {
                parent = parent.substring(0, parent.lastIndexOf('/'));
            }
        }
        return parent;
    }
}
