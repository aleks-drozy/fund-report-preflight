# Fund Report Pre-flight

Checks a fund manager's regulatory report file before upload and lists each published check it fails, in plain English, with the fix.

Not affiliated with ESMA or the Central Bank of Ireland. Not a compliance tool. Submits nothing.

The verdict for each file the demo checks (three synthetic files and ESMA's two public samples), from `.\demo.cmd sample verdicts`:

```
FILE                                      KIND  STATE  SCHEMA   VERDICT
samples/demo/demo-fund-clean.xml          AIF   IE     VALID    NO FINDINGS IN THE CHECKS RUN (21 of 183 published codes checked; see COVERAGE.md)
samples/demo/demo-fund-with-findings.xml  AIF   IE     VALID    FAILS 4 PUBLISHED CHECKS (21 of 183 published codes checked; see COVERAGE.md)
samples/demo/demo-manager-clean.xml       AIFM  IE     VALID    NO FINDINGS IN THE CHECKS RUN (21 of 183 published codes checked; see COVERAGE.md)
samples/esma/AIFMSample.xml               AIFM  GB     VALID    NO FINDINGS IN THE CHECKS RUN (21 of 183 published codes checked; see COVERAGE.md)
samples/esma/AIFSample.xml                AIF   FR     VALID    FAILS 3 PUBLISHED CHECKS (21 of 183 published codes checked; see COVERAGE.md)
ESMA's public sample files are addressed to other member states; they are checked here against the Central Bank of Ireland's published codes
```

The findings for the demo file that has some, from `.\demo.cmd sample findings`:

```
FINDINGS samples/demo/demo-fund-with-findings.xml
  record 1 FICTIONAL DEMO FUND B | CAF-013 | field 24 | CONTENT ERROR | AIFCompleteDescription/AIFPrincipalInfo/AIFIdentification/AIFIdentifierLEI
    what is wrong: The check digits of the LEI TEST00FICTIONAL00113 are wrong under ISO 7064 MOD 97-10 (the method is inferred).
    fix: Copy the LEI again from its source: a character is wrong or two are swapped.
  record 1 FICTIONAL DEMO FUND B | CAF-017 | field 35 | CONTENT ERROR | AIFCompleteDescription/AIFPrincipalInfo/ShareClassIdentification/ShareClassIdentifier/ShareClassIdentifierISIN
    what is wrong: The last digit of the ISIN XXFICTION027 is not its check digit (modulus 10 double-add-double).
    fix: Copy the ISIN again from its source: a character is wrong or two are swapped.
  record 1 FICTIONAL DEMO FUND B | CAF-028 | field 46 | CONTENT ERROR | AIFCompleteDescription/AIFPrincipalInfo/AIFDescription/PrimeBrokers/PrimeBrokerIdentification/EntityIdentificationLEI
    what is wrong: The check digits of the LEI TEST00FICTIONAL00229 are wrong under ISO 7064 MOD 97-10 (the method is inferred).
    fix: Copy the LEI again from its source: a character is wrong or two are swapped.
  record 1 FICTIONAL DEMO FUND B | CAF-057 | field 78-85 | CONTENT ERROR | AIFCompleteDescription/AIFPrincipalInfo/NAVGeographicalFocus
    what is wrong: The percentages in fields 78-85 (78=0, 79=33.33, 80=0, 81=33.33, 82=0, 83=33.33, 84=0, 85=0) add up to 99.99, not exactly 100 (this tool's assumption: this code's published control states no tolerance).
    fix: Correct the percentages so that they add up to exactly 100. A field left out counts as 0.
```

What this shows:

- Preparing and reviewing regulatory reports: a verdict for each AIFMD Annex IV file before upload.
- Data quality checks traced to the regulator's published codes, for a high quality filing process.
- A plain-English fix for each finding, written for the customer who has to correct the file.
- Java, XML schema validation and JUnit 5.

Commissioned by Alex. Researched, chosen, designed, written and tested by AI agents.

## How to run

On Windows:

```
.\demo.cmd
.\demo.cmd check <file>
.\demo.cmd coverage
.\mvnw.cmd -B verify
```

Elsewhere, `./demo.sh` and `./mvnw -B verify`. The demo needs JDK 22 or newer. Its first run compiles the main
sources once with the JDK's own compiler into `target/demo-classes`; later runs start from those classes and compile
again when a source file is added, removed or newer than the last compile. It uses no Maven build and no network, and writes its report
to `report/preflight.txt` in the repo. The scripts find the repo's schemas and catalogues themselves, so a file given
to `check` or `validate` is read from the folder you are in.

Demo time, from `evidence/timings.txt` section 9 (three runs of each in a fresh clone, on one Windows 11 machine):
demo median 1.006 s, against a `java Hello.java` median of 0.814 s. The first of the three runs compiled the sources
and took 4.137 s; the other two started from the compiled classes. Before this, the demo started through the JDK
source launcher, which compiled the sources on every run: the old `demo.cmd` took a 6.365 s median in the same
session, and 32.667 s earlier the same day with the machine short of memory (section 4, recorded there as a FAIL).

`check` takes one or more files and exits 1 when any of them fails the schema or has a content error, 0 when none
does, and 2 for bad usage or a refused file. `validate <file>` runs the schema check alone.
`coverage --write COVERAGE.md` rewrites the coverage table from `catalogue/codes.csv`.

## What the verdicts mean

Each file gets one verdict. A file that fails the schema reads "FAILS THE ESMA SCHEMA (n errors)", and the content
checks do not run on it. Otherwise "FAILS n PUBLISHED CHECKS" counts the distinct codes found whose published
severity is Content error. With none it reads "NO CONTENT ERRORS IN THE CHECKS RUN, n WARNINGS", or "NO FINDINGS IN
THE CHECKS RUN" when nothing fired.

Severities are carried exactly as published. How each one affects the verdict is this tool's own choice:

| Published severity | Shown as | Counts toward "FAILS n PUBLISHED CHECKS" |
|---|---|---|
| Content error | CONTENT ERROR | yes |
| Warning | WARNING | no |
| Notification | NOTIFICATION | no |
| None | INFO | no |

These verdicts are this tool's own wording. Only the regulator's portal decides whether a filing is accepted.

ESMA's public AIF sample, addressed to FR, fails sum codes CAF-109 and CAF-111 in records 2 and 3, and CAF-129 in
record 2. `.\demo.cmd` prints those findings as they come out, with the actual values.

## Coverage

From `.\demo.cmd coverage`:

```
21 of 183 published codes checked in full, 0 in part, 0 enforced by the ESMA schema (each shown by a fixture), 162 not checked (34 of them need reference data held by the regulator)
```

The full list, code by code, is in [COVERAGE.md](COVERAGE.md), which that command writes. Each published code has
one status:

- Checked in full: every (code, field) pair is covered, by a fail fixture for a one-field code, or for a sum group by
  one fail fixture for the group plus a change to each field of the base filing, in memory, that makes the code fire.
  A pass fixture the code's boundary needs must pass too (see below).
- Checked in part: some (code, field) pairs are covered that way and some are not, and the reason names the others.
- Enforced by the ESMA schema: only with a fixture that the schema rejects on the named element. Those fixtures were
  cut for size in this build.
- Not checked, reason REFERENCE_DATA: the check needs a register, a reference table, an earlier filing or another
  database the regulator holds.
- Not checked, reason NOT_BUILT: the check could be made on one file but is not built here. The rank family, cut
  for size, is in this group.

Codes checked in full, from `catalogue/codes.csv`: CAF-003, CAF-004, CAF-013, CAF-014, CAF-017, CAF-028, CAF-039,
CAF-044, CAF-057, CAF-058, CAF-065, CAF-084, CAF-109, CAF-111, CAF-128, CAF-129, CAF-133, CAF-204, CAM-002, CAM-003,
CAM-007.

## Numbers

From `.\demo.cmd counts`:

```
Java lines (non-blank, non-comment, src/main, src/test and tools): 3247 in 65 files (cap 3250)
Longest line: 120 characters at src/main/java/preflight/report/TextReport.java:57 (limit 120)
Largest class: 149 lines in src/test/java/preflight/rules/PairedFixtureTest.java (limit 200)
```

## How it works

Safe parsing. Every file is parsed with DOCTYPE declarations refused (`refused: DOCTYPE not allowed`), external
entities off and XInclude off, so nothing an input file names is fetched or expanded.

Schema validation. Each file is validated against ESMA's XSD v1.2, committed unchanged in `schema/esma-v1.2`.
Schema includes resolve only to files in that folder, and the schema hint inside an input file is never followed.
Schema errors are listed with line and column, and the content checks run only on a file with none.

Field IDs, not names. Every rule reads a field by its ESMA field ID and its path from the record element, as listed
in `catalogue/fields.csv`. The field guide's prose has copy slips: field 214 (31 to 90 days) is described as the 91
to 180 day period, and field 215 (91 to 180 days) as the 8 to 30 day period. One element name can also serve several
fields: `EntityIdentificationLEI` is field 46 under a prime broker and field 101 under a principal exposure.

Four families are built. PERIOD checks the start and end dates against the period type and year. LEI checks the two
check digits of an LEI. ISIN checks the last digit of an ISIN. SUM checks that the percentages in a group add up to
the code's target. The RANK family (values must not rise as the rank number rises) was cut for size: its codes are
not checked, with reason NOT_BUILT, and its fixtures stay committed for a later build.

Findings and verdicts. A finding gives the file, the record with its fund or manager name, the code, the field (or a
group's range such as 78-85), the element path, the severity, what is wrong with the actual values, and the fix.
Findings are sorted by file, record, code and field, and each file gets a verdict.

## How the tests were checked

- Pass and fail fixtures written by a separate agent from the published control text and the base filings, in a
  folder without the rules: `fixtures/codes`, with the expected codes in `fixtures/codes/expected.csv` and the
  reasoning in `oracle/NOTES.md`.
- `PairedFixtureTest` runs every fixture of a built code and expects exactly the codes and fields listed for it. Two
  codes may fire on one fixture only as `catalogue/cofire.csv` allows.
- `CoverageTest` works out each code's status again from those fixtures. For each field of a sum group it also
  changes that one field of the base filing, in memory, and expects the group's code to fire.
- `SumFieldMembershipTest` makes that change at each field's own path and at the paths of other fields with the same
  element name, and prints `changes at own paths 50, at look-alikes 4`: the code fires for each of its own fields and
  for none of the look-alikes.
- `SumBoundaryTest` sets each sum at and beside its code's boundary, in memory, and checks which codes fire.
- `LeiTest` runs the check digits on ESMA's sample LEIs and tries every single-character change of them. It prints
  `1440 same-class substitutions, all fail; 10 of 1360 cross-class substitutions pass` and lists those ten.
- `IsinTest` runs the check digit on ESMA's sample ISINs and on hand-worked cases, and prints the adjacent swaps the
  method misses in `EUFR01069954`: `1-2 UEFR01069954, 2-3 EFUR01069954, 3-4 EURF01069954`.
- `SeededCheckDigitTest` prints `no violation found in 500 seeded runs (all 500 used randomness; seed 20261123; one
  random LEI body and one random ISIN body per run)`.
- Disagreements between the fixtures and the rules are logged in `DECISIONS.md`. None was found.

## Limits

- Only the codes that the coverage line counts as checked are checked. `COVERAGE.md` gives the reason for each of
  the others.
- The rank family and the schema evidence fixtures were cut for size, and so was a findings CSV. The rank codes are
  not checked (reason NOT_BUILT) and their fixtures stay committed. The text report shows every field of a finding.
- No reference data: no LEI status, no registers, no reference tables, no earlier filings.
- The LEI check uses MOD 97-10, inferred from the ISO 7064 that the Central Bank of Ireland names, and checked
  against ESMA's sample LEIs.
- An LEI with a lower-case letter is reported by this tool's own choice: the XSD allows lower case and the published
  control does not say.
- X1 and X2 periods are checked only for the year and the order of the dates.
- ISIN country prefixes are not checked (ESMA's own sample uses XX). The check digit method is the one ESMA's MiFIR
  validation rules describe.
- Where a code's published control states no tolerance, the sum must be exact at the reported precision. That is
  an assumption. CAF-204 uses its published 99 to 101. CAF-133 asks for 100 on the same fields with no band, so it
  is checked as exact.
- Only XML 1.0 files are read. Text taken from a file (names, member states, schema messages) is printed with each
  character outside printable ASCII shown as `?`.
- No bound on what one file may use: a very large invalid file can use a lot of memory and print one line per
  schema error (review finding R20 in `DECISIONS.md`, declined for lack of room under the line cap).
- The format may change in H1 2029 at the earliest (ESMA's final report on integrated reporting, May 2026).
- Rule set dated: ESMA's IT technical guidance revision 6, XSD v1.2, and the Central Bank of Ireland code list as
  read on 2026-11-22.
- Built and run on JDK 26 locally. The GitHub Actions workflow first passed on Ubuntu and Windows on 2026-11-30,
  after a fix to two tests that wrote Windows paths (`DECISIONS.md` P8).

## Next step

Map an administrator export into a filing. Named here, not built.

## Licence

The code is under the MIT licence in `LICENSE`. `NOTICE.md` gives ESMA's terms for the schema, the samples and
`catalogue/fields.csv` (reproduced with acknowledgement; not endorsed by ESMA), and says how the Central Bank of
Ireland's codes are cited: by number, with every rule restated in this repo's own words.
