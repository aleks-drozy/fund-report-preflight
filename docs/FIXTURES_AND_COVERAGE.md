# Fixtures and coverage

The contract between the paired fixtures, the rules and the coverage figures. Written in build step 2, before any
rule exists. The oracle step works from the same text (its brief repeats it), so a change here after the oracle
step is a recorded decision in `DECISIONS.md`.

Note added 2026-11-24 (review fixes): the RANK family was cut at the size checkpoint (`DECISIONS.md` D11); 21 of the 26 codes are
built. The 26 below are the codes the oracle step wrote fixtures for.

## 1. Base filings

- `fixtures/base/aif-base.xml`: one fund record, AIF content type 2, Q4 2025, member state IE. It carries every
  block the 26 implemented codes read, with values that trigger none of them.
- `fixtures/base/aifm-base.xml`: one manager record, Q4 2025, member state IE, with the manager LEI.
- Both pass ESMA's XSD v1.2 (`BaseFilingTest`).
- Every path the rules read is in `catalogue/fields.csv` (`kind, field_id, xpath, esma_name`). `xpath` runs from the
  record element (`AIFRecordInfo` or `AIFMRecordInfo`) to the element. A field with several alternative parents
  (field 60) has one row per path. `FieldMapTest` checks that every path resolves in a base filing or an ESMA
  sample and that no two rows share a path.

## 2. Fixture files

- `fixtures/codes/<CODE>/fail-NN.xml` and `fixtures/codes/<CODE>/pass-NN.xml`, NN from 01, `<CODE>` written as in
  `catalogue/codes.csv` (for example `CAF-057`).
- Each file is a copy of a base filing with one small edit, or the smallest set of edits the case needs. Every
  edit is made at the field's own path from `catalogue/fields.csv`. Every file stays valid against XSD v1.2
  (`BaseFilingTest` checks every file).
- A `fail-NN` file must trigger its folder's code. A `pass-NN` file must not trigger its folder's code; its rows in
  `expected.csv` say what it does trigger, often nothing.
- Labels (`SyntheticLabelTest`): line 1 is the XML declaration and line 2 is exactly
  `<!-- SYNTHETIC TEST FIXTURE, NOT A REGULATORY FILING -->`; every name element (fund, manager, share class,
  entity, instrument) contains FICTIONAL; every LEI starts `TEST00FICTIONAL` (compared ignoring case, so the
  lower-case LEI case can exist) with `<!-- FICTIONAL LEI -->` on the line before it; every ISIN starts `XX` with
  `<!-- FICTIONAL ISIN -->` on the line before it.
- UTF-8, ASCII only, LF line endings. No file name ends in `_AIF.xml` or `_AIM.xml` in any case.

## 3. `fixtures/codes/expected.csv`

Header `fixture,code,fields`. One row per (fixture, expected code):

- `fixture`: the path relative to `fixtures/codes`, with forward slashes, for example `CAF-133/fail-01.xml`.
- `code`: a code from `catalogue/codes.csv`, or `none` for a fixture that must trigger none of the 26 codes (then
  it is the fixture's only row and `fields` is empty).
- `fields`: the field ID for a single-field code (for example `24`); for a group code (a SUM code with several
  field IDs) the group range `first-last`. The group ranges are: CAF-057 `78-85`, CAF-058 `86-93`, CAF-084
  `119-120`, CAF-109 `148-149`, CAF-111 `150-151`, CAF-128 `178-184`, CAF-129 `186-192`, CAF-133 `211-217`, CAF-204
  `211-217`. CAF-039 has one field and writes `60`.

Rows are sorted by fixture, then code. Every fixture file has at least one row and every row names a file that
exists. `PairedFixtureTest` passes on a fixture when the set of (code, fields) pairs the rules report for it equals
the set of its rows. Two findings with the same code and fields (for example two prime brokers with bad LEIs)
count once.

## 4. `catalogue/cofire.csv`

Header `code_a,code_b,fields`. One row per unordered pair of codes in `catalogue/codes.csv` that share at least one
field ID in the published CBI list; `code_a` sorts before `code_b`; `fields` is the shared field IDs as a range
`first-last`, or one ID. A fixture with more than one expected code passes only if every pair of its codes has a
row. Expected content for the 26 codes: CAF-133 with CAF-204 on `211-217`.

## 5. Limits

From spec section 7, enforced by `FixtureLimitsTest`:

- At most 60 XML files in `fixtures/codes` from the oracle step, for the 26 codes. At most 80 XML files in
  `fixtures/codes`, `fixtures/base` and `samples/demo` together (the two hand-written CAF-011 fixtures count here).
- At most 15 XML files in `fixtures/schema`. `fixtures/security` holds exactly its three files.
- Per-file size: an XSD-valid AIF base with the needed blocks is over 8 KB, so the limit is the measured size of
  `fixtures/base/aif-base.xml`, kept indented so that fixture diffs show one line (D2), plus 2,048 bytes. The
  figures are in `DECISIONS.md` (D2).

## 6. Coverage definition

Coverage is counted per (code, field ID) pair from the CBI list (spec section 5.3). A pair is covered when:

- single-field code: a fail fixture's row in `expected.csv` names the code with that field ID, and
  `PairedFixtureTest` passes on that fixture;
- group code (a SUM code with several field IDs): a fail fixture's row names the code with the group range,
  `PairedFixtureTest` passes on it, and `SumFieldMembershipTest` shows that changing that one field alone in the
  base filing (in memory, at the field's own path, by +1 for an exact target and +2 for CAF-204's 99 to 101) makes
  the rule report the code with the group range. One fixture covers the group; the membership test shows each
  field is read.

A pass fixture is required for every boundary listed in section 7 below. Then:

- IMPLEMENTED: every pair of the code is covered and its required pass fixtures pass.
- PARTIAL: at least one pair covered and at least one not; the reason names the uncovered field IDs.
- SCHEMA: only with a row in `catalogue/schema-evidence.csv` naming a committed fixture in `fixtures/schema/` that
  the XSD rejects with an error on the named element. The SCHEMA evidence fixtures were cut at the size checkpoint
  (`DECISIONS.md` D11), so no code has this status in this build.
- NOT CHECKED: everything else, reason `REFERENCE_DATA` (needs a register, a reference table, an earlier filing or
  another database the regulator holds) or `NOT_BUILT`.

`CoverageTest` computes all of this from the files; no status is taken on trust.

## 7. Required boundary cases

Pass fixtures (the folder's code must not fire):

| Id | Folder | Edit to the base | Expected rows |
|---|---|---|---|
| B1 | CAF-057 | three of fields 78 to 85 are 33.33, 33.33 and 33.34, the rest 0 | none |
| B2 | CAF-084 | fields 119 and 120 both 0 | none |
| B3 | CAF-204 | fields 211 to 217 add up to exactly 99 | CAF-133 `211-217` |
| B4 | CAF-204 | fields 211 to 217 add up to exactly 101 | CAF-133 `211-217` |
| B5 | CAF-003 | type Q2, start 1 January (first day of another quarter), end 30 June | none |
| B6 | CAF-003 | type H2, start 1 January (first day of the other half), end 31 December | none |
| B7 | CAF-004 | end date before the last day of the named period, later than the start, same year | none |
| B8 | CAM-002 | manager file: type Q2, start 1 January, end 30 June | none |
| B9 | CAF-055 | position values at ranks 1 and 2 equal | none |
| B10 | CAF-124 | each counterparty list still falls with rank, but a value in one list is above a higher-ranked value in the other | none |
| B11 | CAF-028 | wrong check digits in the CCP LEI, an `EntityIdentificationLEI` outside the paths of fields 24, 46 and 101 | none |

Fail fixtures at a boundary:

| Id | Folder | Edit to the base | Expected rows |
|---|---|---|---|
| B12 | CAF-057 | three of fields 78 to 85 are 33.33 each, the rest 0 (sum 99.99) | CAF-057 `78-85` |
| B13 | CAF-133 | fields 211 to 217 add up to 99.5 | CAF-133 `211-217` |
| B14 | CAF-204 | fields 211 to 217 add up to 98 | CAF-133 `211-217` and CAF-204 `211-217` |
| B15 | CAF-084 | fields 119 and 120 add up to a value strictly between 0 and 100 | CAF-084 `119-120` |
| B16 | CAF-004 | end date equal to the start date | CAF-004 `7` |
| B17 | CAF-013 | the AIF LEI in lower case, check digits otherwise right | CAF-013 `24` |
| B18 | CAF-003 | start date in a different year from the reporting year | CAF-003 `6` |
| B19 | CAF-004 | end date after the last day of the named period | CAF-004 `7` |

Every one of the 26 codes also has at least one fail fixture of its own.
