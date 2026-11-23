# Build plan

The manager's module plan for this repo (build step 2). The spec in the vault
(`35-job-targeted-projects/specs/fund-report-preflight.md`) and the round 2 plan are the contract; this file only
orders the work. Workers read the spec sections named in their module before writing code.

## Where step 2 left the repo

Committed in step 2 (see `DECISIONS.md`, D1 to D6):

- `fixtures/base/aif-base.xml`, `fixtures/base/aifm-base.xml`: valid against XSD v1.2 (`BaseFilingTest`).
- `catalogue/codes.csv`: the 26 implemented codes, 67 rows, with own-words summaries.
- `catalogue/fields.csv`: 73 rows with the `xpath` column (`FieldMapTest`).
- `docs/FIXTURES_AND_COVERAGE.md`: fixture format, `expected.csv` and `cofire.csv` formats, limits, the coverage
  definition and the required boundary cases B1 to B19.
- `schema/esma-v1.2/` and `samples/esma/` with `SOURCE.md` files, and `NOTICE.md`.
- Code: `preflight.model.FileKind`, `ElementPaths`; `preflight.xml.SecureXml`, `SchemaSet`, `SchemaError`,
  `RefusedInputException`; `preflight.catalogue.Csv`, `FieldRow`, `FieldMap`.
- `.\demo.cmd counts` after step 2: 888 Java lines in 18 files (cap 3250).

## Rules for every module

- Spec section 3 shared code rules (eu261 spec section 3 plus the round 2 determinism scan from the failover-bench
  spec section 3): `Locale.ROOT` everywhere, UTF-8 stated on every read and write, no `HashMap` or `HashSet` in
  `src/main`, no wall clock, no default zone or locale, no reflection, classes under 150 lines (hard 200), lines
  under 120 characters, ASCII source and output, paths printed with forward slashes, `BigDecimal` for every amount
  and percentage.
- Never edit an oracle file (`fixtures/codes/**`, `catalogue/cofire.csv`, `oracle/NOTES.md`) to make a test pass. A
  mismatch is settled by the manager per spec section 8 step 4 and logged in `DECISIONS.md`.
- A code's status in `catalogue/codes.csv` says what is built. When module 4 adds `PairedFixtureTest`, the SUM and
  RANK codes become NOT CHECKED with reason `NOT_BUILT`; modules 5 and 6 set them back to IMPLEMENTED once
  `PairedFixtureTest` passes on their rows.
- Each module stays inside its line budget (non-blank, non-comment Java lines, main plus test, from
  `.\demo.cmd counts` before and after). With the 888 lines from step 2 the budgets add up to 2,528 lines before
  the test engineer, against a target of 2,550 and a hard cap of 3,250, so the test engineer and the fixer have
  about 700 lines left under the cap.
- Size checkpoint (`DECISIONS.md` D11): after module 4 the count was 2419, over the 2,100 checkpoint, so all four
  items of the spec section 16 cut order were applied: the findings CSV, the RANK family (module 6 dropped), the
  SCHEMA evidence fixtures, and unit tests beyond the section 11 minimums. From module 5 on, each step has a hard
  ceiling (the table below and D11). A module that would go over its ceiling stops at the smallest honest version
  and reports to the manager.
- Commit when the module's tests are green, with a conventional message ending in the Co-Authored-By line. One
  Maven build at a time.

## Modules, in build order

| # | Module | Depends on | Line budget | Criteria served |
|---|---|---|---|---|
| 1 | Hygiene tests | step 2 | 200 (came in at 405) | 14, 15, 16 |
| 2 | Filing model and `validate` command | step 2 | 120 (came in at 182) | 4, 8, 3 |
| 3 | Code catalogue, `CatalogueCheck` and check digits | step 2 | 260 (came in at 348) | 7, 9, 10 |
| 4 | Rule framework, PERIOD, LEI and ISIN, `PairedFixtureTest` (checkpoint after) | 2, 3, oracle files committed | 300 (came in at 596) | 5, 7, 1 |
| 5 | SUM family | 4 | ceiling 110 | 5, 6, 9 |
| 6 | RANK family: cut at the checkpoint (D11) | | 0 | |
| 7 | Verdicts, text report, demo files and command line | 4, 5 | ceiling 230 | 2, 3, 11, 13 |
| 8 | Coverage command, `COVERAGE.md` and README | 5, 7 | ceiling 200 | 9, 13, 25, 1 |

After the cut the count is 2296. With the ceilings above, 220 lines for the test engineer and 80 for the reviews
and the fixer, the plan adds up to 3,136, 114 under the cap.

Modules 1 to 3 can be built while the oracle step runs (spec section 8: "The XML layer may be built in
parallel"). Module 4 starts after the oracle files are copied back and committed.

### Module 1. Hygiene tests

Spec sections 3, 7 (limits) and 9 criteria 14 to 16; eu261 spec section 3 for `FixturePathCaseTest`; failover-bench
spec section 3 for `DeterminismRulesTest`.

- `AsciiSourceTest`: every tracked text file is ASCII; exempt exactly the three XSD files.
- `AsciiOutputTest`: the output of every `Main` command that exists is ASCII (later modules add their commands to
  its list).
- `StructureTest`: `LineCounter` total at most 3,250, no line over 120 characters, no class over 200 lines.
- `FixturePathCaseTest`: every path named in `fixtures/codes/expected.csv` exists with exactly that case; every
  folder under `fixtures/codes` is a code in `catalogue/codes.csv`, case included. (It also read
  `catalogue/schema-evidence.csv` until that file was cut with the SCHEMA evidence fixtures, D11.)
- `DeterminismRulesTest`: the scan listed in the failover-bench spec section 3 over `src/main/java`.
- `FixtureLimitsTest`: the limits in spec section 7 with the per-file limit of 15,647 bytes from `DECISIONS.md` D2,
  and a failure for any XML file under `fixtures/` outside the four named folders.
- `SyntheticLabelTest`: criterion 16, comparing the `TEST00FICTIONAL` prefix ignoring case (D5).

Tests that need files which do not exist yet (for example `expected.csv`) pass on an empty set and say so in a
message; they must not skip, because criterion 1 allows exactly one skipped test.

Done when: `.\mvnw.cmd -B verify` is green with the seven new test classes.

### Module 2. Filing model and `validate` command

Spec sections 5.1 steps 1 to 3 and 6 (`preflight.xml`, `preflight.model`).

- `record ReportRecord(int index, String name, Element element)` (index from 1, name from `AIFName` or
  `AIFMName`), `record Filing(Path path, FileKind kind, String memberState, List<ReportRecord> records)`,
  `Filings.read(Path, SchemaSet) -> FilingResult` (either the schema errors or a `Filing`; refused input stays a
  `RefusedInputException`). Only `AIFRecordInfo` and `AIFMRecordInfo` are records; cancellation records are not.
- `Main validate <file>`: schema only; exit 0 with no errors, 1 with schema errors (each with line and column), 2
  for usage or refused input. The schema hint inside the file is never followed.
- Tests: `FilingsTest` (both base filings read with kind, member state IE and one record; the ESMA AIF sample gives
  three records and member state FR; a schema-invalid copy gives errors and no filing; a copy with a DOCTYPE is
  refused); `MainTest` cases for `validate`.
- Not here: `XmlSecurityTest` and `fixtures/security/` (test engineer).

Done when: `.\mvnw.cmd -B verify` is green and `java src\main\java\preflight\Main.java validate
fixtures\base\aif-base.xml` exits 0.

### Module 3. Code catalogue, `CatalogueCheck` and check digits

Spec sections 5.3, 5.4 (severities) and 6 (`preflight.catalogue`, `preflight.check`).

- Complete `catalogue/codes.csv`: add every (code, field ID) row of the other 157 codes from the saved CBI CSVs,
  status NOT CHECKED with reason `REFERENCE_DATA` or `NOT_BUILT` decided from each control text, CAM-016 as one
  row with an empty field ID, CAF-011 `NOT_BUILT` (the hand-written slot). No CBI message or control text copied.
  The 26 rows from step 2 stay as they are.
- `enum PublishedSeverity`, `enum Status`, `record CodeRow`, `CodeCatalogue.load(Path)` with `rows()`, `codes()`,
  `severity(String code)`, reading through `Csv.readTable`.
- `FieldMapTest.everyFieldOfAnImplementedCodeHasAPath`: change its scope from status to "every row with a
  rule_id", so it keeps checking the 26 codes while their status changes in modules 4 to 6.
- `tools/CatalogueCheck.java` (single file, source launcher, own RFC 4180 reader as spec section 5.3 says):
  prints `MATCH` or each difference; `SKIPPED: CBI CSV folder not found` and exit 0 when the folder is missing.
- `Lei.checkDigitsValid`, `Isin.checkDigitValid` as pure functions that return false, never throw, for wrong
  length or characters; an LEI with any lower-case letter returns false.
- Tests: `CodeCatalogueTest` (183 distinct codes, only codes from the CBI list, severities mapped, a summary on every
  IMPLEMENTED, PARTIAL or SCHEMA row); `LeiTest` and `IsinTest` basics (the ESMA sample identifiers and the base
  filing identifiers pass, four hand-worked ISIN cases, wrong formats and lower case return false). The sweeps and
  the transposition list are the test engineer's.

Done when: `.\mvnw.cmd -B verify` is green and `java tools\CatalogueCheck.java
C:\scratch\round2-sources\data-reporting\cbi\caf-cam-errors-csv` prints `MATCH`.

### Module 4. Rule framework, PERIOD, LEI and ISIN, `PairedFixtureTest` (size checkpoint after this module)

Spec sections 5.1 step 4, 5.2 (PERIOD, LEI, ISIN rows), 5.4 (finding fields), 6 (`preflight.rules`), 8 step 4 and
11 (Period, Paired fixtures, Hand-written slot).

- `record Finding(...)`, `interface Rule`, `RuleSet.all()`, `PeriodRule` (CAF-003, CAF-004, CAM-002, CAM-003),
  `LeiRule` (CAF-013, CAF-028, CAF-065, CAM-007), `IsinRule` (CAF-014, CAF-017, CAF-044). Each rule reads fields only
  through `FieldMap.paths` and `ElementPaths.select`; severity comes from `CodeCatalogue`; the finding text gives the
  actual values and a plain-English fix.
- Set the SUM and RANK codes to NOT CHECKED, `NOT_BUILT` (see Rules for every module).
- `PairedFixtureTest` exactly as spec section 8 step 4 and criterion 5: rows in scope by status, `none` rows, both
  base filings trigger nothing, combinations allowed only by `catalogue/cofire.csv`, `NOT_BUILT` rows skipped and
  printed as "kept for a later build", any other NOT CHECKED or unknown code fails.
- Hand-written slot: `InceptionDateTest` with `@Disabled("Left for Alex to write by hand: CAF-011, inception date
  after the period start, a Warning. See the cheat sheet, drill 1.")` and its two fixtures
  `fixtures/codes/CAF-011/pass-01.xml` and `fail-01.xml` (labelled, XSD-valid, not in `expected.csv`).
- Tests: `PeriodRuleTest` (the 10 cases in section 11), `LeiRuleTest` and `IsinRuleTest` (an edit at the field's
  path fires with the right code and field; the same edit at a look-alike path does not), `PairedFixtureTest`.
  `LeiRuleTest` and `IsinRuleTest` were removed at the checkpoint as unit tests beyond the section 11 minimums (D11).
- Any mismatch with an oracle row goes to the manager; nobody edits the oracle files.

Done when: `.\mvnw.cmd -B verify` is green with 0 failures and exactly 1 skipped. Then the manager runs
`.\demo.cmd counts` and writes the figure into `DECISIONS.md` (plan step 5); over 2,100 lines means the cut order
in spec section 16 is applied at once.

### Module 5. SUM family

Spec sections 5.2 (SUM row and the tolerance rule), 6 (`SumRule`, `SumSpec`) and 11 (Arithmetic).

- `SumRule` driven by a table of `SumSpec(code, fieldIds, target, low, high)` for the ten codes. `BigDecimal` only.
  The finding's field is the group range `first-last` (CAF-039 writes `60`). CAF-039 sums every field 60 value at
  all five strategy paths. A missing field counts as 0; a group with none of its fields reported is not checked
  (D1). CAF-133 and CAF-204 fire together only as `cofire.csv` allows.
- Set the ten SUM codes back to IMPLEMENTED once `PairedFixtureTest` passes on their rows.
- Tests: no `SumRuleTest` (cut at the checkpoint, D11: its cases are those of `SumBoundaryTest`). The module's own
  check is `PairedFixtureTest` on the SUM rows. `SumBoundaryTest` and `SumFieldMembershipTest` are the test
  engineer's.
- Ceiling: 110 net lines.

Done when: `.\mvnw.cmd -B verify` is green and `PairedFixtureTest` runs every SUM row.

### Module 6. RANK family (cut at the size checkpoint, D11; kept here for a later build)

Spec sections 5.2 (RANK row) and 11 (Rank).

- `RankRule` for CAF-055 (rank 64, value 76), CAF-072 (103, 108), CAF-083 (114, 117), CAF-118 (160, 165) and
  CAF-124 (166, 171): within each block, items without a value are skipped, equal values are allowed, and a finding
  is raised when a higher rank number carries a larger value. Values compared as `BigDecimal`.
- Set the five RANK codes back to IMPLEMENTED once `PairedFixtureTest` passes on their rows.
- Tests: `RankRuleTest` (equal values allowed, a lower rank with a higher value fails, missing ranks, the two
  counterparty lists kept apart).

Done when: `.\mvnw.cmd -B verify` is green and `PairedFixtureTest` runs every RANK row.

### Module 7. Verdicts, reports, demo files and command line

Spec sections 5.1 (headers and notes), 5.4, 6 (`preflight.report`, `preflight.Main`), 7 (`samples/demo`) and 10.

- `Verdict.of`, `record FileResult`, `TextReport.format`, `SampleOutput.verdicts()` and `findings()`. No
  `FindingsCsv` (cut at the checkpoint, D11). The text report shows every field of a finding, the element path
  included.
- `Main`: `demo` (parts 1 to 4 and 6 of spec section 10; part 5 comes in module 8; part 6 names
  `report/preflight.txt` only), `check <file>...` (no `--csv`), `sample verdicts|findings`, exit codes 0, 1, 2 and 3
  as spec section 6. Output sorted by file, record, code and field. `report/preflight.txt` written UTF-8.
- `samples/demo/demo-fund-clean.xml`, `demo-fund-with-findings.xml` (findings from at least three families,
  including a 33.33 x 3 case, a lower-case LEI and a wrong ISIN check digit, D11), `demo-manager-clean.xml`:
  labelled, XSD-valid, built from the base filings.
- Tests (section 11 minimums only, D11): `VerdictTest` (criterion 11), a golden text report for the demo, at most
  one `MainTest` case for the `check` exit codes, and the new commands added to `AsciiOutputTest`. No
  `FindingsCsvTest`.
- Ceiling: 230 net lines.

Done when: `.\mvnw.cmd -B verify` is green, `.\demo.cmd` exits 0 with the header line, and the two `check`
commands of criterion 3 exit 1 and 0.

### Module 8. Coverage command, `COVERAGE.md` and README

Spec sections 5.3, 6 (`CoverageReport`, `Counts`), 10 part 5 and 12.

- `CoverageReport.format(CodeCatalogue)`, `coverage [--write COVERAGE.md]` with the summary line, demo part 5, and
  `COVERAGE.md` written by the command. No `catalogue/schema-evidence.csv` and no `Path schemaEvidence` parameter:
  the SCHEMA evidence fixtures were cut at the checkpoint (D11), so no code has SCHEMA status.
- `CoverageTest` (criterion 9): it reads `expected.csv`, runs the fixtures and the field membership check for every
  field of every group code itself, and fails on any status no file backs. The 183-codes test moves here from
  `CodeCatalogueTest` (moved, not copied).
- Ceiling: 200 net lines.
- `README.md` per spec section 12, its blocks from `sample verdicts`, `sample findings` and `counts`. After the cut
  it describes the four families built, says the RANK family and the SCHEMA evidence were cut for size (codes NOT
  CHECKED, `NOT_BUILT`, oracle fixtures kept), and takes every code count from the `coverage` command;
  `ReadmeBlocksTest` and `ReadmeFirstScreenTest` (criterion 13). The demo and baseline medians come from
  `evidence/timings.txt`, which the DevOps rehearsal writes later; until then that line says the figures are
  pending and the docs step (plan step 10) fills it in.
- Check `NOTICE.md` and both `SOURCE.md` files against criterion 25.

Done when: `.\mvnw.cmd -B verify` is green with exactly 1 skipped, and `.\demo.cmd coverage` prints the summary
line that `COVERAGE.md` holds.

## Not in this plan (other agents' steps)

The oracle step (spec section 8; its folder and brief are recorded in `DECISIONS.md` under "Oracle step"), the test
engineer (`XmlSecurityTest` and `fixtures/security/`, `SumBoundaryTest`, `SumFieldMembershipTest`, the LEI and ISIN
sweeps; ceiling 220 lines; the SCHEMA evidence fixtures were cut at the checkpoint, D11), the four reviews and the fixer, the DevOps clean-clone rehearsal, the cheat
sheet and acceptance.
