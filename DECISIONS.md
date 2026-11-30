# Decisions: fund-report-preflight

Non-obvious calls made while building this repo, with the date. Written by the AI agents that built it.
Sections are added as the build goes on. Every figure here comes from a command run in this repo.

## Build and toolchain log

### B1. Skeleton copied from eu261-rules-engine at tag skeleton-green (2026-11-23)

- Pre-check: a listing of `C:\Users\Alex\Projects` showed no `fund-report-preflight` folder. The folder was
  created and `git init -b main` run in it.
- Copy, in Git Bash:
  `git -C /c/Users/Alex/Projects/eu261-rules-engine archive skeleton-green | tar -x -C /c/Users/Alex/Projects/fund-report-preflight`
- The skeleton's `DECISIONS.md` was replaced by this new file.
- The edits, and only these (the list in the failover-bench spec section 3, with this repo's cap, package and
  the two edits that apply to this repo only):
  1. `pom.xml`: the artifactId is `fund-report-preflight`. Nothing else in the pom changed.
  2. Package root `rights` renamed to `preflight` (folders, `package` lines and `import` lines).
  3. `LineCounter.MAX_TOTAL_LINES` changed from 4000 to 3250. This repo only: `LineCounter.count` walks `src`
     and, when it exists, `tools`, and sorts all the files together by path, so `src/` files come first. The
     `Counts` label reads "Java lines (non-blank, non-comment, src/main, src/test and tools)". `CountsTest` now
     checks the label, the cap and that `tools/JavaCheck.java` is counted, and reads the longest line and largest
     class locations from the totals (they may now be under `tools/`). `LineCounterTest` gains one test: a file
     under `tools/` is counted after the `src/` files, and a Java file in another folder is not counted.
  4. `demo.cmd` and `demo.sh`: the last line is `java src\main\java\preflight\Main.java %*` (and
     `java src/main/java/preflight/Main.java "$@"`), with the hard-coded word `demo` removed.
  5. `Main` runs `demo` when it gets no arguments. `MainTest` checks that, and that an unknown command prints the
     usage line and exits 2. The skeleton's assertion that no arguments is bad usage was replaced, because the
     spec changes that behaviour. The demo line is a placeholder until the real demo is built.
  6. `tools/JavaCheck.java`: the fallback message names `preflight.Main demo`.
  7. `.gitattributes`: appended after the skeleton's own lines, in this order: `*.xml text eol=lf`,
     `catalogue/*.csv text eol=lf`, `fixtures/** text eol=lf`, `*.xsd -text`, `samples/esma/*.xml -text`.
- `git update-index --chmod=+x mvnw demo.sh` was run after the first `git add`.
- Unchanged: `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties`, every plugin and dependency version,
  `.gitignore`, `.github/workflows/ci.yml` and `LICENSE`. Their staged blob hashes equal the blob hashes at
  `skeleton-green` (compared with `git ls-tree` on the tag and `git ls-files -s` here).
- Open item, left as the edit list says: the pom's `<name>` element still holds the skeleton's project name.
  The edit list allows only the artifactId to change in the pom, so changing it needs its own recorded decision.

Step 1 pass condition, run on 2026-11-23 from the repo root in PowerShell:

- `.\mvnw.cmd -B verify`: BUILD SUCCESS, 13 tests run, 0 failures, 0 errors, 0 skipped.
- `.\demo.cmd`: exit 0, one line.
- `.\demo.cmd counts`: exit 0, prints
  `Java lines (non-blank, non-comment, src/main, src/test and tools): 330 in 7 files (cap 3250)`,
  `Longest line: 119 characters at src/test/java/preflight/report/LineCounterTest.java:29 (limit 120)` and
  `Largest class: 109 lines in src/main/java/preflight/report/LineCounter.java (limit 200)`.
- `.\demo.cmd nonsense`: prints the usage line, exit 2 (so arguments reach `Main`).

### B2. The author field of the commits (2026-11-24)

Every commit in this repo was made by an AI agent under this machine's git identity, so each commit's author field
shows Alex's name and email. That field does not mean Alex wrote the change: the `Co-Authored-By` line at the end of
each message names the agent. History was not rewritten and the git configuration was not changed. Before any push,
Alex decides whether to keep the field as it is (review finding R27).

## Step 2: contract documents for the oracle step (manager, 2026-11-23)

The plan's step 2 list for this repo: the two base filings green against the XSD, `catalogue/codes.csv` for the
26 implemented codes, `catalogue/fields.csv` with its parent-path column, and the coverage definition for group
codes. The fixture format and the coverage definition are in `docs/FIXTURES_AND_COVERAGE.md`.

### D1. `catalogue/codes.csv` holds the 26 implemented codes only, for now

- 67 rows (one per code and field ID), 26 codes, read from the saved CBI CSVs. Severities as published: 52 rows
  Content error, 7 Warning (CAF-133), 8 None (CAF-204 and CAM-002). Counted with a script over the file.
- The other 157 codes are added in build module 3 with their status and reason. The spec allows this ("in step 2
  only the 26 implemented codes need a summary") and the oracle is given only these rows anyway.
- Status IMPLEMENTED is the target. It is only true once `CoverageTest` (module 8) shows it; a code that fails
  the test drops to PARTIAL or NOT CHECKED with the reason, never the other way round.
- Summaries are in this repo's own words with no comma or quote in them. They state the tool's own choices where
  the published control is silent: an LEI with a lower-case letter is reported (assumption); X1 and X2 periods get
  the year and order checks only; sums with no published tolerance are exact at the reported precision
  (assumption); in a SUM group a missing field counts as 0 and a group with none of its fields reported is not
  checked; in a RANK block items without a value are skipped and equal values are allowed.

### D2. Base filings and the per-file size limit

- `fixtures/base/aif-base.xml`: content type 2 (Article 24(1) and 24(2) blocks), AIF reporting code 24, Q4 2025,
  member state IE, predominant type HFND with a 60 percent hedge fund strategy and a 40 percent real estate
  strategy. The real estate block is there so that field 60's real estate path resolves in a base filing: neither
  ESMA sample has that block. Optional elements no rule reads were left out, except the instrument name of the
  ranked instrument. The AIF leverage block is optional in the XSD and no implemented code reads it, so it is left
  out. A CCP block with a fictional LEI is kept as the target of the LEI look-alike fixture.
- `fixtures/base/aifm-base.xml`: Q4 2025, member state IE, the manager LEI and the five mandatory principal
  market and instrument entries.
- Fictional identifiers: LEIs `TEST00FICTIONAL` plus three digits plus two MOD 97-10 check digits, ISINs
  `XXFICTION` plus two digits plus a double-add-double check digit. Checked with a scratch script before commit,
  and checked again by the LEI and ISIN tests of module 3.
- Measured with `wc -c` on 2026-11-23: `aif-base.xml` 13,599 bytes, `aifm-base.xml` 2,584 bytes. Without the
  one-space indentation the AIF base is still 12,071 bytes. The XSD makes the size: 5 main instruments, 10
  principal exposures, 5 portfolio concentrations, 3 principal markets and 5 entries in each of the two
  counterparty lists are mandatory, and the 26 codes read 51 percentage fields. So the per-file limit for every
  XML fixture becomes 13,599 + 2,048 = 15,647 bytes (spec section 7). The indentation is kept so that a fixture
  diff against the base shows one changed line.

### D3. `catalogue/fields.csv` lists the fields the rules read, not only the codes' field IDs

73 rows. Besides the field IDs of the 26 codes it lists the period type and year (fields 8 and 9 in both files),
which the PERIOD rule reads, and the ranking fields 64, 103, 114, 160 and 166, which the RANK rule reads. Field 60
has five rows, one per strategy block; the private equity block's element is `PrivateEquityFundInvestmentStrategy`,
not the pattern of the other four. Field names are copied from ESMA's field guide CSV with whitespace collapsed;
`NOTICE.md` carries ESMA's disclaimer for transformed material.

### D4. Code written in step 2

`BaseFilingTest` and `FieldMapTest` need a schema validator, a safe parser and the field table, so these were
written now to the spec's interfaces: `preflight.model.FileKind`, `preflight.model.ElementPaths` (walks a path from
the record element), `preflight.xml.SecureXml`, `SchemaSet`, `SchemaError`, `RefusedInputException`,
`preflight.catalogue.Csv` (RFC 4180 reader), `FieldRow` and `FieldMap`. `SchemaSet` validates through a SAX reader
with DOCTYPEs refused, so errors keep their line and column. A scratch probe (not committed) showed an XSD whose
include names an `http` URL is refused with a message naming the system id, and a file with a DOCTYPE is refused
with `refused: DOCTYPE not allowed`; the committed tests for both are the test engineer's `XmlSecurityTest`.

### D5. Test choices in step 2

- `FieldMapTest` checks that no two rows of `fields.csv` share a path at all, which is stricter than "no two rows
  used by the 26 codes", and that every field ID of an IMPLEMENTED or PARTIAL code has a path.
- `BaseFilingTest` also validates a copy of the AIF base with one wrong value and expects an error with a line and
  column, so a validator that passed everything would fail the test.
- `SyntheticLabelTest` (module 1) must compare the `TEST00FICTIONAL` prefix ignoring case, because boundary case
  B17 is an AIF LEI written in lower case.

Step 2 build: `.\mvnw.cmd -B -q verify` exit 0 on 2026-11-23; surefire reports: FieldMapTest 5, MainTest 4,
CountsTest 1, LineCounterTest 8, BaseFilingTest 4 tests, 0 failures, 0 errors, 0 skipped.

### D6. The two SOURCE.md files are committed as `-text` with CRLF endings

Acceptance criterion 19 expects `git ls-files --eol schema samples/esma` to show `-text` and `i/crlf` for every
file, and the spec's layout puts a `SOURCE.md` in both folders. So `.gitattributes` gains two lines after the
skeleton step's lines, `schema/esma-v1.2/SOURCE.md -text` and `samples/esma/SOURCE.md -text`, and both files are
written with CRLF endings. The ESMA files themselves are unchanged (same SHA-256 as the saved archive copies).

## Oracle step

### O1. Folder made by the manager (build step 2, 2026-11-23)

Before: `ls -la /c/scratch/round2-oracle/` listed only `defined-terms-check` and `failover-bench`;
`C:\scratch\round2-oracle\fund-report-preflight` did not exist, so nothing was renamed.

Commands, in Git Bash, with the repo at commit fd61abb and a clean working tree:

```
R=/c/Users/Alex/Projects/fund-report-preflight; O=/c/scratch/round2-oracle/fund-report-preflight; S=/c/scratch/round2-sources/data-reporting
mkdir -p $O/fixtures/base $O/schema/esma-v1.2 $O/catalogue $O/sources/cbi $O/sources/esma
cp $R/fixtures/base/aif-base.xml $R/fixtures/base/aifm-base.xml $O/fixtures/base/
cp $R/schema/esma-v1.2/AIFMD_DATAIF_V1.2.xsd $R/schema/esma-v1.2/AIFMD_DATMAN_V1.2.xsd $R/schema/esma-v1.2/AIFMD_REPORTING_DataTypes_V1.2.xsd $O/schema/esma-v1.2/
cp $R/catalogue/codes.csv $R/catalogue/fields.csv $O/catalogue/
cp $S/cbi/caf-cam-errors-csv/List_of_all_CAF_Errors_AIF_.csv $S/cbi/caf-cam-errors-csv/List_of_all_CAM_Errors_AIFM_.csv $O/sources/cbi/
cp $S/esma-aifmd-it-guidance-rev6/csv-it-guidance/Technical_guidance_AIF_file.csv $S/esma-aifmd-it-guidance-rev6/csv-it-guidance/Technical_guidance_AIFM_file.csv $O/sources/esma/
```

Then `BRIEF.md` was written into the folder with an editor. It holds what spec section 8 step 1 lists: the
`expected.csv` format, the coverage definition (one fail fixture per group code, `fields` the group range), the
file budget (at most 60 XML files, at least one fail fixture per code, the pass and boundary cases B1 to B19 of
`docs/FIXTURES_AND_COVERAGE.md`), and the rule that every edit is made at the field's own path from `fields.csv`.
It also holds the `cofire.csv` format, the labels, the XSD types to respect, what `oracle/NOTES.md` must hold, and
the spec's wording rules for anything that comes back into the repo. It tells the author to work only in that
folder and not to open this repo. No source code and no tests were given.

Listing after (byte sizes from `wc -c`):

```
   10791  ./BRIEF.md
   18796  ./catalogue/codes.csv
   11426  ./catalogue/fields.csv
   13599  ./fixtures/base/aif-base.xml
    2584  ./fixtures/base/aifm-base.xml
   18824  ./schema/esma-v1.2/AIFMD_DATAIF_V1.2.xsd
   13403  ./schema/esma-v1.2/AIFMD_DATMAN_V1.2.xsd
  199757  ./schema/esma-v1.2/AIFMD_REPORTING_DataTypes_V1.2.xsd
  120832  ./sources/cbi/List_of_all_CAF_Errors_AIF_.csv
    9176  ./sources/cbi/List_of_all_CAM_Errors_AIFM_.csv
   16844  ./sources/esma/Technical_guidance_AIFM_file.csv
  191283  ./sources/esma/Technical_guidance_AIF_file.csv
```

Before that listing, one line of `BRIEF.md` was corrected to give the exact XSD types of the percentage fields
(read from the data types XSD). The copies from the repo have the same SHA-256 as the committed files
(`sha256sum`).

Files the oracle author must write, relative to that folder: `fixtures/codes/<CODE>/fail-NN.xml` and
`pass-NN.xml`, `fixtures/codes/expected.csv`, `catalogue/cofire.csv`, `oracle/NOTES.md`.

### O2. Copy-back after the author's run (manager, 2026-11-23)

The author's report: 58 XML files under `fixtures/codes` (40 fail, 18 pass; 51 fund files, 7 manager files),
`fixtures/codes/expected.csv`, `catalogue/cofire.csv` (one row) and `oracle/NOTES.md`, every XML file checked
against XSD v1.2 in that folder. These are pass and fail fixtures written by a separate agent from the published
control text and the base filings, in a folder without the rules.

Listing after the author's run, from `find . -type f | sort | xargs wc -c` in the oracle folder (byte sizes):

```
  10791 ./BRIEF.md
  18796 ./catalogue/codes.csv
     45 ./catalogue/cofire.csv
  11426 ./catalogue/fields.csv
  13599 ./fixtures/base/aif-base.xml
   2584 ./fixtures/base/aifm-base.xml
  13599 ./fixtures/codes/CAF-003/fail-01.xml
  13599 ./fixtures/codes/CAF-003/fail-02.xml
  13599 ./fixtures/codes/CAF-003/fail-03.xml
  13599 ./fixtures/codes/CAF-003/pass-01.xml
  13599 ./fixtures/codes/CAF-003/pass-02.xml
  13599 ./fixtures/codes/CAF-003/pass-03.xml
  13599 ./fixtures/codes/CAF-004/fail-01.xml
  13599 ./fixtures/codes/CAF-004/fail-02.xml
  13599 ./fixtures/codes/CAF-004/fail-03.xml
  13599 ./fixtures/codes/CAF-004/fail-04.xml
  13599 ./fixtures/codes/CAF-004/pass-01.xml
  13599 ./fixtures/codes/CAF-013/fail-01.xml
  13599 ./fixtures/codes/CAF-013/fail-02.xml
  13599 ./fixtures/codes/CAF-014/fail-01.xml
  13599 ./fixtures/codes/CAF-017/fail-01.xml
  13599 ./fixtures/codes/CAF-028/fail-01.xml
  13599 ./fixtures/codes/CAF-028/pass-01.xml
  13599 ./fixtures/codes/CAF-039/fail-01.xml
  13602 ./fixtures/codes/CAF-039/fail-02.xml
  13601 ./fixtures/codes/CAF-039/pass-01.xml
  13599 ./fixtures/codes/CAF-044/fail-01.xml
  13599 ./fixtures/codes/CAF-055/fail-01.xml
  13599 ./fixtures/codes/CAF-055/pass-01.xml
  13607 ./fixtures/codes/CAF-057/fail-01.xml
  13607 ./fixtures/codes/CAF-057/pass-01.xml
  13601 ./fixtures/codes/CAF-057/pass-02.xml
  13599 ./fixtures/codes/CAF-058/fail-01.xml
  13186 ./fixtures/codes/CAF-058/pass-01.xml
  13599 ./fixtures/codes/CAF-065/fail-01.xml
  13599 ./fixtures/codes/CAF-072/fail-01.xml
  13599 ./fixtures/codes/CAF-083/fail-01.xml
  13598 ./fixtures/codes/CAF-084/fail-01.xml
  13602 ./fixtures/codes/CAF-084/fail-02.xml
  13597 ./fixtures/codes/CAF-084/pass-01.xml
  13599 ./fixtures/codes/CAF-109/fail-01.xml
  13569 ./fixtures/codes/CAF-109/fail-02.xml
  13599 ./fixtures/codes/CAF-111/fail-01.xml
  13460 ./fixtures/codes/CAF-111/pass-01.xml
  13600 ./fixtures/codes/CAF-118/fail-01.xml
  13591 ./fixtures/codes/CAF-118/fail-02.xml
  13590 ./fixtures/codes/CAF-118/pass-01.xml
  13600 ./fixtures/codes/CAF-124/fail-01.xml
  13601 ./fixtures/codes/CAF-124/pass-01.xml
  13599 ./fixtures/codes/CAF-128/fail-01.xml
  13599 ./fixtures/codes/CAF-129/fail-01.xml
  13601 ./fixtures/codes/CAF-133/fail-01.xml
  12950 ./fixtures/codes/CAF-133/pass-01.xml
  13599 ./fixtures/codes/CAF-204/fail-01.xml
  13601 ./fixtures/codes/CAF-204/fail-02.xml
  13599 ./fixtures/codes/CAF-204/pass-01.xml
  13599 ./fixtures/codes/CAF-204/pass-02.xml
   2584 ./fixtures/codes/CAM-002/fail-01.xml
   2584 ./fixtures/codes/CAM-002/fail-02.xml
   2584 ./fixtures/codes/CAM-002/pass-01.xml
   2584 ./fixtures/codes/CAM-003/fail-01.xml
   2584 ./fixtures/codes/CAM-003/fail-02.xml
   2584 ./fixtures/codes/CAM-007/fail-01.xml
   2584 ./fixtures/codes/CAM-007/fail-02.xml
   1871 ./fixtures/codes/expected.csv
  29568 ./oracle/NOTES.md
  18824 ./schema/esma-v1.2/AIFMD_DATAIF_V1.2.xsd
  13403 ./schema/esma-v1.2/AIFMD_DATMAN_V1.2.xsd
 199757 ./schema/esma-v1.2/AIFMD_REPORTING_DataTypes_V1.2.xsd
   2813 ./scratch/Calc.class
   1775 ./scratch/Calc.java
  12330 ./scratch/Check.class
   8200 ./scratch/Check.java
   4692 ./scratch/Cofire.class
   2137 ./scratch/Cofire.java
   2791 ./scratch/CsvDump.class
   1655 ./scratch/CsvDump.java
  17314 ./scratch/Gen.class
  15669 ./scratch/Gen.java
   2189 ./scratch/GuideDump.class
    749 ./scratch/GuideDump.java
   2183 ./scratch/Steps.class
   1031 ./scratch/Steps.java
   5095 ./scratch/Validate.class
   3539 ./scratch/Validate.java
 120832 ./sources/cbi/List_of_all_CAF_Errors_AIF_.csv
   9176 ./sources/cbi/List_of_all_CAM_Errors_AIFM_.csv
  16844 ./sources/esma/Technical_guidance_AIFM_file.csv
 191283 ./sources/esma/Technical_guidance_AIF_file.csv
```

Compared with the listing in O1: the twelve files given are still there with the same sizes, and the seven files
copied from the repo and the four CBI and ESMA CSVs have the same SHA-256 as the repo copies and the saved sources
(`sha256sum`, `cmp`). New are the author's outputs (61 files) and a `scratch/` folder with the author's helper
programs (7 `.java` files and their `.class` files). `scratch/` is not an output the spec names, so it was not
copied, and neither was `BRIEF.md`.

Checks on the outputs before copying (Git Bash, read only): 58 XML files (40 `fail-`, 18 `pass-`), none over
15,647 bytes; line 2 of each is the SYNTHETIC comment; no non-ASCII byte and no CR byte in any output; no file name
in the regulator's pattern; the fixture column of `expected.csv` (61 lines with the header) names exactly the 58
files; the spec's wording, verdict and company-name greps print nothing on the outputs.

Repo before copy-back (commit 5423b29, clean tree): `fixtures/` held only `base/`, `catalogue/` held `codes.csv` and
`fields.csv`, and `oracle/` did not exist.

Copy-back command, in Git Bash:

```
R=/c/Users/Alex/Projects/fund-report-preflight; O=/c/scratch/round2-oracle/fund-report-preflight
mkdir -p $R/oracle && cp -r $O/fixtures/codes $R/fixtures/ && cp $O/catalogue/cofire.csv $R/catalogue/ && cp $O/oracle/NOTES.md $R/oracle/
```

Repo after copy-back: `git status --short` lists `catalogue/cofire.csv`, `fixtures/codes/` and `oracle/` as new, and
`fixtures/codes` holds 59 files (the 58 XML files and `expected.csv`). All 61 copied files have the same SHA-256 as
the files in the oracle folder (compared one by one with `sha256sum`). No oracle file was edited.

Build with the copied files: `.\mvnw.cmd -B verify` exit 0 on 2026-11-23, BUILD SUCCESS, 22 tests run, 0 failures,
0 errors, 0 skipped. `BaseFilingTest.everyContentFixtureAndDemoFilePassesTheSchema` validates every XML file under
`fixtures/codes` against XSD v1.2, so the 58 copied files pass the schema in this repo too.

Spec section 8 step 4: `PairedFixtureTest` is module 4 of the build plan (kept outside this repo) and does not
exist yet, so no oracle row has been run against a rule. The author's readings where the source leaves a point open
are in `oracle/NOTES.md` section 3 (R1 to R13). Each mismatch found when module 4 runs is settled by the manager as
step 4 says and logged in this file with which side changed. The disagreement log has no entries yet.

Commit: `test: paired fixtures and co-firing table from the oracle step`. Its hash is recorded in O3, in the commit
after it.

### O3. Hash of the copy-back commit (manager, 2026-11-23)

`git rev-parse HEAD` after the commit in O2: `c2f193c0eed725c2056fb61548beda8040a1fe3d` (short `c2f193c`), message
`test: paired fixtures and co-firing table from the oracle step`. `git ls-files --eol fixtures/codes
catalogue/cofire.csv oracle` shows `i/lf w/lf` for all 61 committed oracle files.

## Build modules

### D7. Module 1: hygiene tests (worker, 2026-11-23)

Seven test classes and one shared helper, all in the test package `preflight` (`AsciiOutputTest` calls the
package-private `Main.run`): `AsciiSourceTest`, `AsciiOutputTest`, `StructureTest`, `FixturePathCaseTest`,
`DeterminismRulesTest`, `FixtureLimitsTest`, `SyntheticLabelTest`, and `RepoFiles` (sorted file walk, path with
forward slashes, first non-ASCII byte). Every class except `StructureTest` and `AsciiOutputTest` has a test that
feeds its check bad input and asserts the exact problems reported.

Choices:

- `AsciiSourceTest` reads every `.java`, `.md`, `.yml`, `.cmd`, `.sh`, `.properties`, `.csv`, `.xml`, `.xsd` and
  `.txt` file, plus `LICENSE`, `mvnw`, `.gitattributes` and `.gitignore`, under every top-level entry except
  `.git`, `target` and `report`. The exemption is exactly the three files in `schema/esma-v1.2/`, and the test also
  fails if any of the three is missing. Any other XSD (for example the test engineer's security fixture) must be
  ASCII.
- `AsciiOutputTest` runs no arguments, `demo`, `counts` and an unknown command (the usage line). Each module that
  adds a command adds it to `COMMANDS`.
- `DeterminismRulesTest` scans `src/main/java`, comments included, for the failover-bench list and also for
  `java.util.HashMap` and `java.util.HashSet`, `Locale.getDefault`, `TimeZone.getDefault`, and `.toUpperCase()` and
  `.toLowerCase()` with no argument (they use the default locale; plan ground rule 29). The qualified names were
  added after a check run showed `new java.util.HashMap` slipping past `new HashMap`. The reflection names are
  left out on purpose: acceptance criterion 24 greps `src` for them, and this test file would match that grep.
- `FixturePathCaseTest` compares, with `Path.toRealPath()`, a fixed list of data files, every `fixture` value in
  `fixtures/codes/expected.csv`, and every `fixture` value in `catalogue/schema-evidence.csv`. Contract for module
  8: `schema-evidence.csv` has a column named `fixture` that holds the path from the repo root (for example
  `fixtures/schema/<CODE>-01.xml`); the test fails if the file exists without that column. While the file does
  not exist the test prints a line saying so and checks no paths from it. A module that opens another data file
  by a fixed path adds it to `DATA_FILES`.
- `FixtureLimitsTest` uses 15,647 bytes (D2) for every XML file under `fixtures/` and `samples/demo`. The oracle's
  limit of 60 counts the XML files in `fixtures/codes` outside the `CAF-011` folder, because the two hand-written
  CAF-011 fixtures count toward the 80 only. `fixtures/security`, once it exists, must hold exactly `doctype.xml`,
  `external-include.xsd` and `xxe.xml`.
- `SyntheticLabelTest` reads every XML file under `fixtures/` and `samples/` except `samples/esma` and
  `fixtures/security`. Line 1 is the declaration and line 2 the SYNTHETIC comment; every element whose name ends in
  `Name` contains FICTIONAL, and there is at least one; every element whose name ends in `LEI` starts
  `TEST00FICTIONAL` ignoring case (D5); every element with `ISIN` in its name starts `XX`. It also checks the
  `<!-- FICTIONAL LEI -->` and `<!-- FICTIONAL ISIN -->` comment on the line above each, as
  `docs/FIXTURES_AND_COVERAGE.md` section 2 asks. The 2 base filings and 58 oracle files pass.

Check run (not committed): a local clone in `C:\scratch\fund-m1-teeth` with the new tests and planted breaks: a
non-ASCII byte in a new `docs` file, a stray unlabelled XML file in `fixtures/zz/`, a main class with
`new java.util.HashMap` and a `String.format` without `Locale.ROOT`, the folder `CAF-003` renamed to `caf-003`,
and an empty folder `CAF-999`. `AsciiSourceTest`, `DeterminismRulesTest`, `FixtureLimitsTest`,
`SyntheticLabelTest` and `FixturePathCaseTest` each failed and named the planted file. On Windows a folder
`Caf-003` beside `CAF-003` is the same folder, so the case check was shown by the rename.

Build: `.\mvnw.cmd -B verify` exit 0, BUILD SUCCESS, 35 tests run, 0 failures, 0 errors, 0 skipped.

Size: `.\demo.cmd counts` printed 888 Java lines before this module and 1293 after (cap 3250), so the module is
405 lines against its budget of 200. Per file (from `LineCounter`): `SyntheticLabelTest` 78,
`FixturePathCaseTest` 74, `FixtureLimitsTest` 68, `DeterminismRulesTest` 53, `AsciiSourceTest` 51, `RepoFiles` 37,
`AsciiOutputTest` 23, `StructureTest` 21. Seven classes with their imports and a bad-input test each did not fit
in 200 lines; this is the smallest version that keeps a failure case for every check with logic of its own. With
the other budgets in the build plan (kept outside this repo) unchanged the plan now adds up to 2,733 lines before
the test engineer, above the 2,550 target and 517 under the cap. Left for the manager.

### D8. Module 2: filing model and `validate` command (worker, 2026-11-23)

`preflight.model` gains `ReportRecord`, `Filing`, `FilingResult` and `Filings.read(Path, SchemaSet)`, and `Main`
gains `validate <file>`. `Filings.read` follows spec section 5.1 steps 1 to 3: `SecureXml.parse` (a DOCTYPE is
refused before anything else is read), the kind from the root element, `ReportingMemberState` from the root, then
`SchemaSet.validate` against the kind's XSD. With schema errors the result holds them and no filing; with none it
holds the filing and an empty error list.

Choices:

- `FilingResult(kind, memberState, errors, Optional<Filing> filing)` carries the kind and member state as well, so
  module 7's verdict table can show them for a file that fails the schema. "Errors or a filing, never both" is kept
  by `Filings.read`, the only place that builds one; a check in the record's constructor was left out to stay
  nearer the line budget. Both lists are copied with `List.copyOf` where they are built.
- A root element other than `AIFReportingInfo` or `AIFMReportingInfo` is refused
  (`refused: root element <name> is neither AIFReportingInfo nor AIFMReportingInfo`, exit 2): without a kind there
  is no XSD to validate against. A file that is not well-formed or cannot be read stays a refusal, as `SecureXml`
  reports it since step 2.
- Records are the root's direct `AIFRecordInfo` or `AIFMRecordInfo` children, numbered from 1 in file order;
  `CancellationAIFRecordInfo` and `CancellationAIFMRecordInfo` are not records. The name is the record's own
  `AIFName` or `AIFMName` child, which the XSD requires, so a name nested deeper (the feeder fund names in the ESMA
  AIF sample's first record) is never read.
- `validate` prints `<file>: <kind>, member state <state>, <n> schema errors against ESMA XSD v1.2` (singular for
  1), then one indented line per error: `line <l>, column <c>: <validator message>`. The file is printed as given
  with forward slashes. Exit 0 with no schema errors, 1 with any, 2 for bad usage (no file, or more than one) or a
  refusal. When the schema folder cannot be read (run from another folder) it prints a one-line hint and exits 2.
- `MainTest`: the four existing tests now share a small `run` helper that returns the exit code and the output;
  their assertions are unchanged, and the bad-usage test also runs `validate` with no file and with two files.
  `AsciiOutputTest.COMMANDS` gains `validate fixtures/base/aif-base.xml` and `validate` with no file.
- Open point for review, not changed here: `SchemaSet` (step 2) does not set a locale for the validator's
  messages, which are the JDK's own, so on a machine with another default locale they may not be English (not
  checked). Closed on 2026-11-24 by the review fixes (R1 and R17 under "Review findings 2026-11-23"): the parser,
  the schema factory and the validator now all take their messages in `Locale.ROOT`.
- Not here: `XmlSecurityTest` and `fixtures/security/` (test engineer).

Build: `.\mvnw.cmd -B verify` exit 0, BUILD SUCCESS, 43 tests run, 0 failures, 0 errors, 0 skipped (`FilingsTest`
5, `MainTest` 7). `java src\main\java\preflight\Main.java validate fixtures\base\aif-base.xml` prints
`fixtures/base/aif-base.xml: AIF, member state IE, 0 schema errors against ESMA XSD v1.2` and exits 0.

Size: `.\demo.cmd counts` printed 1293 Java lines before this module and 1475 after (cap 3250), so the module is
182 lines against its budget of 120. Per file (non-blank, non-comment): `Main` 38 to 67, `MainTest` 42 to 81,
`FilingsTest` 66, `Filings` 33, `FilingResult` 6, `Filing` 5, `ReportRecord` 4. A first version was 224 lines;
it was cut by dropping the records' constructors and a helper, and by shorter assertions, keeping a test for every
exit code and every refusal. With the other budgets unchanged the plan now adds up to 2,795 lines before the test
engineer, 455 under the cap. Left for the manager.

### D9. Module 3: code catalogue, `CatalogueCheck` and check digits (worker, 2026-11-23)

`catalogue/codes.csv` now lists all 183 published codes in 279 rows (one per code and field ID). The 212 new rows
for the other 157 codes were written by a scratch program in `C:\scratch\fund-m3` (not committed) from the saved
CBI CSVs and a list of own-words reasons and summaries, in the order of the published list. The 67 rows from step 2
are unchanged and in place: `git diff` shows 212 insertions and no deletion. Code added: `PublishedSeverity`,
`Status`, `CodeRow` and `CodeCatalogue` (`load`, `rows`, `codes` sorted, `severity`) in `preflight.catalogue`;
`Lei.checkDigitsValid` and `Isin.checkDigitValid` in `preflight.check`; `tools/CatalogueCheck.java`.

Choices:

- The status is written `NOT_CHECKED` in the CSV, the enum constant's name, so `Status.valueOf` reads it.
- Reasons, decided from each control text: 34 codes (89 rows) `REFERENCE_DATA`, 123 codes (123 rows) `NOT_BUILT`,
  counted with `cut` and `uniq` over the file. `REFERENCE_DATA` where the control needs the ESMA register, the
  reference table of countries, currencies or markets, or another filing. Calls that needed judgement:
  - CAF-009 (EEA flag against the domicile) needs a list of which countries are in the EEA: `REFERENCE_DATA`.
  - CAF-134 to CAF-138 (monthly figures): which months a period type may report could be checked in one file, but
    "once per calendar year" needs the AIF's other filings: `REFERENCE_DATA`.
  - CAM-010: "given only when the market code type is MIC" could be checked in one file, but the MIC must also be in
    the reference table of markets: `REFERENCE_DATA`.
  - CAF-205 and CAM-025 compare the fund's reporting code with the manager's, which is in another filing:
    `REFERENCE_DATA`.
  - CAF-008: its published control text reads like a copy slip (it is about a period end date, while the message
    and the field name are about the AIF national code and an AIF reference table), so the reason follows the
    message and field name: `REFERENCE_DATA`.
  - The LEI check digit codes on other fields (CAF-076, CAF-093, CAF-114, CAF-120, CAF-126, CAF-140, CAF-142) are
    `NOT_BUILT`: `Lei.checkDigitsValid` would serve them, but their fields have no path in `fields.csv`.
- Every new row has an own-words summary (no comma, no quote), so the coverage table can say what each unchecked
  code is about, although the spec requires one only for IMPLEMENTED, PARTIAL and SCHEMA rows. A scratch program
  compared each summary with the CBI CSV text: after three summaries were reworded, none shares a run of eight words
  with it, and only one step-2 row (left unchanged) shares a run of seven. The runs of six words left are short
  phrases that name a table, a register or a field (for example "in the reference table of countries" and "when the
  market code type is").
- Field IDs are copied as published, slips included: CAF-217 to CAF-219 are published with field ID 20 although
  their field names are the risk measure buckets. `CatalogueCheck` compares facts, so the file keeps them.
- CAM-016 is one row with an empty field ID; CAF-011 is `NOT_BUILT` (the hand-written slot of module 4).
- `FieldMapTest.everyFieldOfAnImplementedCodeHasAPath` is now `everyFieldOfACodeWithARuleHasAPath`: it reads
  through `CodeCatalogue` and checks every row with a non-empty `rule_id`, so the 26 codes stay checked while modules
  4 to 6 change their status. `CodeCatalogueTest` checks that every IMPLEMENTED or PARTIAL row has a `rule_id`, so the
  new scope is never narrower than the old one.
- `CodeCatalogueTest` cannot check "only codes from the CBI list" against the list itself, because the CBI CSVs are
  not in the repo. It checks 183 distinct codes, 162 `CAF-nnn` and 21 `CAM-nnn`, and the kind each prefix names;
  `CatalogueCheck` (criterion 10) compares every code, field ID and severity with the saved list.
- `Lei.checkDigitsValid` follows spec section 6 as written: 20 capital letters or digits, letters as 10 to 35,
  remainder 1 under 97. It does not also require digits in positions 19 and 20; the XSD pattern does, so a
  schema-valid file never has letters there. A scratch sweep over the four ESMA sample LEIs gave 1,440 same-class
  substitutions all failing and 10 of 1,360 cross-class substitutions passing; requiring digits in the last two
  positions would have made it 7. The sweeps in the repo are the test engineer's.
- `Isin.checkDigitValid` accepts only the XSD's shape (two capital letters, nine capital letters or digits, one
  digit) and does not check the country prefix. Both functions test the shape with an ASCII pattern before
  `Character.digit`, which on its own would accept other scripts' digits; each test has such a case.
- The display labels and the "counts toward FAILS" rule of spec section 5.4 were in a first version of
  `PublishedSeverity` and were cut for size; they belong to module 7's `Verdict` and `VerdictTest`.
- `CatalogueCheck` has its own RFC 4180 reader (spec section 5.3), reads every `*.csv` file in the folder, skips each
  file's first row and every row whose fields are all empty, trims the code, field ID and severity, and treats a
  missing trailing column as empty. It compares the two sides as lists, taking out one copy per match, so a row
  listed twice shows as a difference. Exit 0 for `MATCH` or `SKIPPED: CBI CSV folder not found`, 1 with
  differences, 2 without one argument or when `catalogue/codes.csv` is not found (run from another folder).

Check runs (scratch, not committed), from the repo root in Git Bash:

- `java tools/CatalogueCheck.java /c/scratch/round2-sources/data-reporting/cbi/caf-cam-errors-csv`:
  `MATCH: 279 rows of code, field ID and severity agree`, exit 0.
- A copy of that folder in `C:\scratch\fund-m3\cbi-altered` with one code renamed and one severity changed: four
  lines (two only in the CBI CSVs, two only in `catalogue/codes.csv`), exit 1.
- A folder that does not exist: `SKIPPED: CBI CSV folder not found`, exit 0.
- One step-2 row appended a second time to `catalogue/codes.csv`: one line, only in `catalogue/codes.csv`, exit 1.
  The file was then restored from a copy and compared byte for byte with `cmp`.

Build: `.\mvnw.cmd -B verify` exit 0, BUILD SUCCESS, 53 tests run, 0 failures, 0 errors, 0 skipped
(`CodeCatalogueTest` 5, `LeiTest` 2, `IsinTest` 3). From PowerShell,
`java tools\CatalogueCheck.java C:\scratch\round2-sources\data-reporting\cbi\caf-cam-errors-csv` prints the same
`MATCH` line.

Size: `.\demo.cmd counts` printed 1475 Java lines before this module and 1823 after (cap 3250), so the module is 348
lines against its budget of 260. Per file (non-blank lines that are not comment lines, counted with `grep`):
`CatalogueCheck` 95, `CodeCatalogueTest` 78, `CodeCatalogue` 49, `IsinTest` 31, `Isin` 26, `LeiTest` 26,
`PublishedSeverity` 22, `Lei` 17, `CodeRow` 5, `Status` 2, and `FieldMapTest` 94 to 91. A first version was 397
lines; it was cut by dropping the section 5.4 labels, by comparing with list removal instead of a merge walk, by a
shorter CSV loop and by merging two LEI tests. The tool alone needs its own CSV reader (spec section 5.3). With the
other budgets unchanged the plan now adds up to 2,883 lines before the test engineer, 367 under the cap. Left for
the manager.

### D10. Module 4: rule framework, PERIOD, LEI and ISIN, `PairedFixtureTest` (worker, 2026-11-23)

New package `preflight.rules`: `Finding` and `Rule` as spec section 6 gives them; `RuleSet` (`all()` lists
`PeriodRule`, `LeiRule` and `IsinRule`; `check(filing, codes, fields)` runs every rule on every record, records in
file order); `FieldValue` (package-private: reads a field only through `FieldMap.paths` and `ElementPaths.select` and
keeps the path for the finding); `CodeField`; `PeriodRule`, `LeiRule`, `IsinRule`. Each finding takes its severity
from `CodeCatalogue.severity`, its file with forward slashes, its element path from `fields.csv`, and states the
actual values and a plain-English fix.

Other changes:

- `catalogue/codes.csv`: the 56 rows of the ten SUM codes and the five RANK codes go from IMPLEMENTED to NOT_CHECKED
  with reason `NOT_BUILT` (rules for every module in the build plan, kept outside this repo). `git diff --numstat`
  shows 56 lines changed, and in each only the status and reason columns differ; `rule_id` and the summary stay.
- `fixtures/codes/CAF-011/pass-01.xml` and `fail-01.xml` for the hand-written slot: copies of the AIF base with the
  inception date (field 22) set to 2025-09-30 and 2025-10-02, the day before and the day after the base start date
  2025-10-01. Only that line differs from the base (`diff`). Not in `expected.csv`. `InceptionDateTest` is
  `@Disabled` with the message of spec section 11, and its body is `fail("not written yet")`, so enabling it
  without writing it fails.

Choices:

- PERIOD gives one finding per condition broken. The first-day check compares the start with the first days in the
  start date's own year, so a start in another year (case B18) is one finding, not two. An end of 2026-01-01 for Q4
  breaks both the year and the last day, so it gives CAF-004 twice; findings with the same code and field count once
  in `PairedFixtureTest` (`docs/FIXTURES_AND_COVERAGE.md` section 3), and the verdict counts distinct codes.
- Dates and the year are read with the time zone that `xs:date` and `xs:gYear` allow at the end (`Z` or `+hh:mm`)
  removed. One `PeriodRuleTest` row has `Z` on both dates.
- LEI: a value that fails `Lei.checkDigitsValid` but passes it in capital letters gets the fix "Write the LEI in
  capital letters." and a text saying it is reported by this tool's own choice; any other failure gets a check digit
  text that calls MOD 97-10 inferred.
- `PairedFixtureTest`: a row is run when its code is IMPLEMENTED or PARTIAL, `none` rows are always run, a row whose
  code is NOT_CHECKED with `NOT_BUILT` is printed as `kept for a later build: <fixture> <code> <fields>`, and any
  other status or an unknown code fails (a test shows CAF-005, `REFERENCE_DATA`, and CAF-999 refused and CAM-016
  kept). A fixture whose rows are all kept is still run and must trigger none of the rules built so far. The
  co-firing check covers every row of `expected.csv` whatever its scope, so a `none` row that shares a fixture with
  another row also fails it. Every IMPLEMENTED or PARTIAL code must have a fail fixture of its own that ran.
- `IsinRuleTest` look-alike: in the XSD, `AIFIdentifierISIN` and `ShareClassIdentifierISIN` each sit in one complex
  type used once, and `ISINInstrumentIdentification` only in the main instrument type, so no second parent exists in
  a schema-valid file. The look-alike is an `ISINInstrumentIdentification` with a wrong digit added in memory under
  `AIFCompleteDescription`. The LEI look-alike is the CCP LEI already in the AIF base.

Oracle rows: `expected.csv` has 60 rows. `PairedFixtureTest` ran the 20 rows of the 11 built codes and the 16 `none`
rows and kept the 24 rows of SUM and RANK codes. Every row that ran passed on the first run, so there is no
mismatch for the manager, no entry in the disagreement log, and no oracle file was edited.

Check run (not committed): with `PeriodRule` changed to accept an end date equal to the start, `PairedFixtureTest`
failed on `CAF-004/fail-01.xml` and `PeriodRuleTest` failed two tests. The file was then restored from a copy. The
restored copy kept its old modified time, so the next `verify` did not recompile it and ran the changed class; after
the file's time was updated, `clean verify` was green. A worker repeating such a check should run `clean`.

Build: `.\mvnw.cmd -B clean verify` exit 0, BUILD SUCCESS, 75 tests run, 0 failures, 0 errors, 1 skipped
(`InceptionDateTest`). New tests: `PeriodRuleTest` 10, `LeiRuleTest` 4, `IsinRuleTest` 3, `PairedFixtureTest` 4.

Size: `.\demo.cmd counts` printed 1823 Java lines before this module and 2419 after (cap 3250), so the module is 596
lines against its budget of 300: 242 in `src/main` and 354 in `src/test`. Per file (non-blank lines that are not
comment lines): `PairedFixtureTest` 119, `PeriodRuleTest` 88, `PeriodRule` 86, `RuleTesting` 52, `LeiRule` 47,
`LeiRuleTest` 46, `IsinRule` 38, `IsinRuleTest` 37, `RuleSet` 23, `FieldValue` 19, `Finding` 14,
`InceptionDateTest` 12, `Rule` 11, `CodeField` 4. A first version was 608 lines; a test that compared each rule's
codes with the `rule_id` column was dropped. The ten period cases of spec section 11 and the four checks of
criterion 5 with a failure case make up most of the tests. 2419 is over the 2,100 at which spec section 16 says the
cut order is applied after this checkpoint. With the other budgets unchanged the plan now adds up to 3,179 lines
before the test engineer, 71 under the cap. Left for the manager.

### D11. Size checkpoint (plan step 5) and the cut order applied (manager, 2026-11-23)

Checkpoint figure, run from the repo root in PowerShell at commit 119eec1 with a clean tree, after
`.\mvnw.cmd -B verify` exit 0 (BUILD SUCCESS, 75 tests run, 0 failures, 0 errors, 1 skipped):

`Java lines (non-blank, non-comment, src/main, src/test and tools): 2419 in 55 files (cap 3250)`

That is 74.4 percent of the 3,250 cap and 319 lines over the checkpoint of 2,100 in spec section 16 (plan step 5:
over 65 percent of the cap means the cut order is applied now). With the module budgets of the build plan (kept
outside this repo) the plan added up to 3,179 lines before the test engineer (D10), and every module so far came in
over its budget (405 for 200, 182 for 120, 348 for 260, 596 for 300). So all four items of the cut order are applied
now, in the spec's order:

1. The findings CSV. Module 7 builds no `FindingsCsv`, no `--csv` option and no `report/findings.csv`, and has no
   `FindingsCsvTest`. The text report is kept, and it shows every field of a finding, the element path included,
   because the CSV that would have carried them is gone. Criterion 12 is not run (spec section 9 ties it to this
   item). Demo part 6 names `report/preflight.txt` only.
2. The RANK family. Module 6 is dropped: no `RankRule` and no `RankRuleTest`. CAF-055, CAF-072, CAF-083, CAF-118 and
   CAF-124 stay NOT_CHECKED with reason `NOT_BUILT`, as module 4 left them. Their `rule_id`, their summaries and the
   rank fields in `catalogue/fields.csv` stay, so a later build needs only the rule and a status change, and
   `FieldMapTest` keeps checking those paths (criterion 5's pairs 108 and 117, 165 and 171). Their oracle fixtures
   and rows stay committed, and `PairedFixtureTest` prints them as kept for a later build (spec section 8 step 4).
   The code counts in the verdict line, `COVERAGE.md` and the README come from `catalogue/codes.csv` through the
   code, never typed in.
3. The SCHEMA evidence fixtures. The test engineer writes no `fixtures/schema/` files, there is no
   `catalogue/schema-evidence.csv`, and no code gets SCHEMA status. `CoverageReport.format` takes the catalogue only
   (the spec's `Path schemaEvidence` parameter goes with the file), and the summary line's schema figure is counted
   from the catalogue, where no row has that status. `FixturePathCaseTest` no longer reads
   `catalogue/schema-evidence.csv`, so the module 8 contract in D7 is withdrawn, and the "does not exist yet" branch
   that only that file used is removed. `FixtureLimitsTest` keeps the limit for `fixtures/schema` (a spec limit).
4. Unit tests beyond the minimums of spec section 11. Removed now:
   - `LeiRuleTest` (46 lines) and `IsinRuleTest` (37). Section 11 lists neither. The (code, field) pair of every
     LEI and ISIN field is shown by the oracle fail fixtures in `PairedFixtureTest`, and the LEI look-alike by the
     oracle's CCP fixture (boundary case B11). The finding texts and element paths they asserted are pinned again by
     module 7's golden demo report: the demo findings file must carry a lower-case LEI and a wrong ISIN check digit.
     Their ISIN look-alike could only be made in memory outside the XSD, so no schema-valid case is lost.
   - Three of the five `CodeCatalogueTest` tests: the severity lookup, the CAF-011 and CAM-016 rows, and the
     unknown-severity refusal. Every code, field ID and severity is compared with the saved CBI list by
     `CatalogueCheck` in the acceptance step (criterion 10), and the severities shown are pinned by the golden demo
     report. The 183-codes test and the status, reason and summary test stay.
   - Planned tests dropped from the queue: `SumRuleTest` (module 5; its cases are those of the test engineer's
     `SumBoundaryTest`, criterion 6), `RankRuleTest` (item 2), `FindingsCsvTest` (item 1), and `MainTest` cases
     beyond one for the `check` exit codes.

Not cut and not touched (spec section 16, never cut): XML security, the restricted resolver, the oracle fixtures
(no file under `fixtures/codes`, `catalogue/cofire.csv` or `oracle/` changed), the co-firing rule, `FieldMapTest`,
`SumFieldMembershipTest` and the check-digit sweeps (both the test engineer's), the "not affiliated" line, the
SYNTHETIC labels, the README drift tests and the ASCII tests.

After the cut: `.\mvnw.cmd -B clean verify` exit 0, BUILD SUCCESS, 65 tests run, 0 failures, 0 errors, 1 skipped
(`InceptionDateTest`). `.\demo.cmd counts` then printed:

`Java lines (non-blank, non-comment, src/main, src/test and tools): 2296 in 53 files (cap 3250)`

Ceilings from here, as the net change in `.\demo.cmd counts` for each step. A step that would go over its ceiling
stops at the smallest honest version and reports to the manager; it does not record a deviation and carry on.

| Step | Ceiling | Running total |
|---|---|---|
| After the cut | | 2,296 |
| Module 5, SUM family | 110 | 2,406 |
| Module 7, verdicts, text report, demo files, command line | 230 | 2,636 |
| Module 8, coverage command, `COVERAGE.md`, README | 200 | 2,836 |
| Test engineer (`XmlSecurityTest`, `SumBoundaryTest`, `SumFieldMembershipTest`, LEI and ISIN sweeps) | 220 | 3,056 |
| Reviews and fixer | 80 | 3,136 |

That leaves 114 lines under the cap. The cut order is now used up. If a later step would still cross 3,250, more
unit tests beyond the section 11 minimums go next, in this order: `FilingsTest`; the remaining `CodeCatalogueTest`
test; the bad-input tests of `FixturePathCaseTest`, `DeterminismRulesTest`, `FixtureLimitsTest` and
`SyntheticLabelTest` (the ASCII tests are never cut); then `MainTest` cases beyond usage and exit codes. Nothing on
the stop line of spec section 16 is cut.

### D12. Module 5: SUM family (worker, 2026-11-23)

`preflight.rules.SumRule` with a package-private nested `record SumSpec(String code, List<String> fieldIds, String
target, BigDecimal low, BigDecimal high)` and a table `SumRule.SPECS` of ten rows: CAF-039 (60), CAF-057 (78 to 85),
CAF-058 (86 to 93), CAF-084 (119, 120), CAF-109 (148, 149), CAF-111 (150, 151), CAF-128 (178 to 184), CAF-129 (186
to 192), CAF-133 (211 to 217) and CAF-204 (211 to 217). `RuleSet.all()` now lists `SumRule` after `IsinRule`. Values
are read only through `FieldValue.read` (so `FieldMap.paths` and `ElementPaths.select`), at every path of the field,
and added as `BigDecimal`; the severity comes from `CodeCatalogue.severity`.

Choices:

- `low` and `high` are read as how far below and above a target a total may be, both ends included, and `target`
  holds one total or several joined by " or ". As absolute bounds they could not express CAF-084, whose accepted
  totals are exactly 0 or exactly 100 with nothing between. The rows: every exact code has target `100` (CAF-084
  `0 or 100`) with 0 and 0; CAF-204 has target `100` with 1 and 1, so 99 to 101 inclusive. Totals are compared with
  `compareTo`, so 100.00 equals 100 (exact at the reported precision, the assumption `codes.csv` states).
- `SumSpec` is nested in `SumRule` rather than in its own file, to stay under the ceiling (a first version with its
  own file was 120 lines, below). The test engineer can reach it as `SumRule.SumSpec` and the table as
  `SumRule.SPECS`, both package-private.
- The element path of a group finding is the longest run of whole steps that every path of the group's fields in
  `catalogue/fields.csv` starts with, short of a full path: the block that holds the group. It is computed from all
  the paths in `fields.csv`, not only those present in the file, so a code always names the same path. For fields
  78 to 85 it is `AIFCompleteDescription/AIFPrincipalInfo/NAVGeographicalFocus`, for 211 to 217
  `AIFCompleteDescription/AIFIndividualInfo/RiskProfile/LiquidityRiskProfile/FinancingLiquidityProfile`, and for
  CAF-039 `AIFCompleteDescription/AIFPrincipalInfo/AIFDescription`, the parent of the five strategy blocks.
- The field is the group range `first-last` from the table (`78-85`); CAF-039 writes `60`.
- A field is reported when its element is present at any of its paths. A field not reported counts as 0 and is
  listed as `<id> not reported`; a group with none of its fields reported gives no finding (D1). Every value at every
  path is added, so field 60 is summed over all strategy items of all five block types.
- The rule returns nothing for a manager file: every SUM code is a fund file code.
- The what-is-wrong text gives the values by field ID and the total, then the accepted totals and their basis, for
  example `The percentages in fields 148-149 (148=80, 149 not reported) add up to 80, not exactly 100 (this tool's
  assumption: no tolerance is published).` CAF-204 says `(the published tolerance)` instead. The fix reads `Correct
  the percentages so that they add up to exactly 100. A field left out counts as 0.` Values are named by field ID
  only, so CAF-039 shows `60=50, 60=40` without the strategy block.
- CAF-133 and CAF-204 are checked separately on the same fields. Any total outside 99 to 101 is also not 100, so the
  two fire together only there, which is the one pair in `catalogue/cofire.csv`.
- `catalogue/codes.csv`: the 51 rows of the ten codes go from NOT_CHECKED, `NOT_BUILT` to IMPLEMENTED with an empty
  reason, like the PERIOD, LEI and ISIN rows. `git diff --numstat` shows 51 lines changed, and in each only the status
  and reason columns differ.

Oracle rows: `PairedFixtureTest` ran the 25 rows of the ten SUM codes' fixtures, and all passed on the first run, so
there is no mismatch for the manager, no entry in the disagreement log, and no oracle file was edited. The only rows
printed as kept for a later build are the six RANK rows (CAF-055, CAF-072, CAF-083, CAF-118 twice, CAF-124).

A scratch program (not committed) that runs `RuleSet.check` on `samples/esma/AIFSample.xml` printed SUM findings in
records 2 and 3: CAF-109 (148=41, 149=20, total 61) and CAF-111 (150=0, 151=5.41, total 5.41) in both, and CAF-129
(total 110) in record 2. They are shown as they come out (spec section 5.1); module 7's demo will print them.

Not here (D11): no `SumRuleTest`. `SumBoundaryTest` and `SumFieldMembershipTest` are the test engineer's.

Build: `.\mvnw.cmd -B clean verify` exit 0, BUILD SUCCESS, 65 tests run, 0 failures, 0 errors, 1 skipped
(`InceptionDateTest`).

Size: `.\demo.cmd counts` printed 2296 Java lines before this module and 2402 after (cap 3250), so the module is 106
lines against its ceiling of 110, all in `SumRule`. A first version was 120 lines (2416, over the ceiling); it was
cut before commit by nesting `SumSpec`, one-line bodies for `fieldRange` and the ID range, and a shorter
common-path loop. 4 lines of the module's ceiling are left unused.

### D13. Module 7: verdicts, text report, demo files and command line (worker, 2026-11-23)

New in `preflight.report`: `Verdict` (`of`, `label`, `checked`), `record FileResult(String file, FileKind kind,
String memberState, List<SchemaError> errors, List<Finding> findings, String verdict)` with
`FileResult.checkAll(List<String> files)`, `TextReport` (`format`, `table`, `findings`) and `SampleOutput`
(`DEMO_FILES`, `verdicts()`, `findings()`). `Main` gains the real `demo`, `check <file>...` and
`sample verdicts|findings`. New data: the three files in `samples/demo` and the golden report
`src/test/resources/demo-report.txt`. Cut at the checkpoint (D11) and not built: `FindingsCsv`, `--csv`,
`report/findings.csv` and `FindingsCsvTest`; criterion 12 is not run.

Choices:

- Verdicts use the wording and singular forms of spec section 5.4. FAILS counts distinct codes with a published
  severity of Content error, so one code reported twice counts once. "n WARNINGS" counts distinct codes whose
  published severity is Warning only: a Notification or None finding (None is shown as INFO) is listed but not
  counted, so a file whose only finding is CAM-002 (None) reads "NO CONTENT ERRORS IN THE CHECKS RUN, 0 WARNINGS".
- The note after each verdict, "(n of 183 published codes checked; see COVERAGE.md)", comes from
  `Verdict.checked(CodeCatalogue)`: n is the number of distinct codes with a row IMPLEMENTED or PARTIAL, and 183 the
  number of distinct codes in `catalogue/codes.csv`. With the RANK family cut the demo prints 21 of 183.
  `COVERAGE.md` is written by module 8.
- `TextReport.format(List<FileResult>)` keeps the spec's signature. The catalogue is needed for the note, so the
  verdict with its note is made in `FileResult.checkAll`, which loads the catalogue, and carried in the record's
  `verdict` component (a component the spec's table does not name). `check` exits 1 when any verdict starts FAILS.
- `FileResult.checkAll` loads the schemas and both catalogues from the repo root, reads each file, runs
  `RuleSet.check` only on a file that passes the schema, sorts the findings by record, code and field (a stable
  sort, so CAF-004 reported twice on field 7 keeps the rule's order) and the results by file path, shown with
  forward slashes. A refused file stops the run before anything is printed: the refusal is thrown again with the
  file in front, and `Main` prints `check: <file>: refused: <reason>` and exits 2.
- Report layout: the header line of spec section 10 part 1, a blank line, the table (FILE as wide as the longest
  path, KIND, STATE, SCHEMA as VALID or INVALID, VERDICT with its note), the ESMA sample note when any file path
  starts `samples/esma/`, then one block per file headed `FINDINGS <file>`. A block holds the member-state note when
  the member state is not IE (the spec's "header for a file"), then the schema errors with line and column, or
  "no findings in the checks run", or for each finding one line `record <n> <name> | <code> | field <field> |
  <label> | <element path>` and two lines `what is wrong:` and `fix:`. So every field of a finding is shown, the
  element path included, with the file in the block's header line.
- The demo checks the five files of `SampleOutput.DEMO_FILES` in sorted order, so the blocks run: the clean fund
  file, the findings file (part 3), the clean manager file, then the ESMA manager and fund samples (part 4). Part 6 is
  a blank line and `Written: report/preflight.txt`. The file holds the printed report without those two lines,
  written as UTF-8. Report lines end in a line feed on every system (`TextReport` builds them with `\n` and `Main`
  prints the report with `print`); usage and error lines still use `println`.
- If the schema folder or a catalogue file is not found (run from another folder), `demo`, `check` and `sample`
  print `<command>: <exception message>` and exit 2. The demo scripts change to the repo root first.
- Demo files, made with `sed` from the base filings (checked with `diff` against the base): `demo-fund-clean.xml`
  changes only the fund name (FICTIONAL DEMO FUND A); `demo-manager-clean.xml` only the manager name (FICTIONAL DEMO
  MANAGER); `demo-fund-with-findings.xml` has the fund name FICTIONAL DEMO FUND B and four edits in three families:
  the fund LEI (field 24) in lower case (CAF-013, the capital-letters fix), the prime broker LEI (field 46) with its
  last digit changed from 8 to 9 (CAF-028, the check-digit text), the share class ISIN (field 35) with its check
  digit changed from 6 to 7 (CAF-017), and fields 79, 81 and 83 at 33.33 with 80 at 0, so fields 78 to 85 add up to
  99.99 (CAF-057, the 33.33 x 3 case). The prime broker edit goes beyond the brief so that the golden report also
  pins the check-digit text and path that the removed `LeiRuleTest` asserted. Sizes from `wc -c`: 13,601, 13,609 and
  2,584 bytes. `BaseFilingTest` validates them against XSD v1.2 and `SyntheticLabelTest` checks their labels.
- The five phrases of criterion 11 are written only in `VerdictTest`; a whole-word, any-case grep of `src`,
  `samples`, `catalogue`, `docs`, `fixtures`, `oracle`, `DECISIONS.md` and `NOTICE.md` finds them in no other file.
  Module 4's `Rule.java` had one of them inside a javadoc comment; the comment was reworded (no code changed).

Tests (spec section 11 minimums only, D11):

- `preflight.report.VerdictTest` (criterion 11): each severity's label; one code twice and a Warning give
  "FAILS 1 PUBLISHED CHECK"; two codes give the plural; Warning, Notification and None counts; no findings; schema
  errors decide first, singular "1 error". A second test runs the forbidden-phrase pattern over
  `TextReport.format` on the demo's five files (the demo prints that report and one fixed line; `check` prints the
  same report on the files it is given) and shows the pattern catching two planted phrases but not "already".
  Module 8 should add the `coverage` output to this scan.
- `MainTest`: the two demo tests are replaced by one golden test: the demo exits 0, its output equals
  `src/test/resources/demo-report.txt` with carriage returns removed and backslashes turned into forward slashes,
  `report/preflight.txt` equals the output without the last line, and no command prints the same as `demo`. The
  golden file was made by running `java src/main/java/preflight/Main.java demo` and removing carriage returns, then
  read line by line before commit: the SUM totals add up, the LEI and ISIN texts and element paths are the rules'
  own, and the ESMA sample findings are those the scratch run in D12 printed. One new case covers `check`: exit 1
  and a FAILS verdict for the findings file (given with backslashes), 0 for the two clean files, 2 with the refusal
  line for a copy of the AIF base with a DOCTYPE. The usage test adds `check` with no file and `sample x`.
- `AsciiOutputTest.COMMANDS` adds `check` on the findings file, `sample verdicts` and `sample findings`.
  `FixturePathCaseTest.DATA_FILES` adds the three demo files and the golden file.

Smallest honest version: a first complete version was 322 net lines, over the ceiling of 230 (D11). It was cut
before commit, in steps of 273, 250 and 240 lines, to 230:

- `VerdictTest` no longer runs `check` on every XML file under `fixtures/codes`; it scans the report on the demo's
  files. That covers the LEI, ISIN and SUM texts and the ESMA sample findings, but not the PERIOD texts.
- `MainTest` has no case for exit 1 on a schema failure or exit 0 on a file with a Warning only; `VerdictTest`
  covers the verdicts behind them. Checked by the module 7 worker with one-off commands in PowerShell instead:
  `java src\main\java\preflight\Main.java check fixtures\codes\CAF-204\pass-01.xml` exits 0 with
  "NO CONTENT ERRORS IN THE CHECKS RUN, 1 WARNING", and `check` on a copy of the AIF base with period type Q5 in
  `C:\scratch\fund-m7` exits 1 with "FAILS THE ESMA SCHEMA (2 errors)" and both errors at line 9, column 48.
- The "run it from the repo root" hint for `demo`, `check` and `sample`, a pluralising helper (inlined), a separate
  report method in `Main` (inlined into `run`), and an `AsciiOutputTest` entry for `check` with no file (the usage
  line is already covered).

Build: `.\mvnw.cmd -B verify` exit 0, BUILD SUCCESS, 67 tests run, 0 failures, 0 errors, 1 skipped
(`InceptionDateTest`). `.\demo.cmd` exits 0 and prints the header line first.
`java src\main\java\preflight\Main.java check samples\demo\demo-fund-with-findings.xml` exits 1 with the verdict
"FAILS 4 PUBLISHED CHECKS (21 of 183 published codes checked; see COVERAGE.md)", and
`java src\main\java\preflight\Main.java check samples\demo\demo-fund-clean.xml samples\demo\demo-manager-clean.xml`
exits 0.

Size: `.\demo.cmd counts` printed 2402 Java lines before this module and 2632 after (cap 3250), so the module is 230
lines against its ceiling of 230, with none left. Per file (non-blank lines that are not comment lines, before and
after): `Verdict` 37, `FileResult` 41, `TextReport` 49, `SampleOutput` 17, `VerdictTest` 42, `Main` 67 to 93,
`MainTest` 81 to 95, `AsciiOutputTest` 23 to 25, `FixturePathCaseTest` 69 to 71.

### D14. Module 8: coverage command, `COVERAGE.md` and README (worker, 2026-11-23)

New: `preflight.report.CoverageReport` (`format(CodeCatalogue)` and `summary(CodeCatalogue)`),
`CodeCatalogue.rowsOf(code)`, `Main coverage [--write <file>]`, demo part 5, `COVERAGE.md` (written by
`.\demo.cmd coverage --write COVERAGE.md`), `README.md`, and the tests `CoverageTest`, `ReadmeBlocksTest` and
`ReadmeFirstScreenTest`. In the test helper `preflight.rules.RuleTesting`: `triggered(Filing)` and the membership
change `afterMembershipChange(code, path)`.

Choices:

- `CoverageReport.format` takes the catalogue only: there is no `catalogue/schema-evidence.csv` (D11). `COVERAGE.md` is
  a `# Coverage` title, the summary line of spec section 5.3, then a table with one row per code in code order: code,
  file kind, field IDs joined with ", " ("none published" for CAM-016), the published severity, the status written
  with a space (`NOT CHECKED`), the reason as in the CSV, and the summary (a `|` in it would be escaped; none has one).
  The summary line sits above the table so a reader of the file sees it first.
- Every figure in the summary line is a number of codes, taken from each code's first row. `CoverageTest` fails when
  the rows of one code differ in status or reason, so the first row speaks for the code. The reference-data figure
  counts NOT_CHECKED codes whose reason is `REFERENCE_DATA`. The line printed now:
  `21 of 183 published codes checked in full, 0 in part, 0 enforced by the ESMA schema (each shown by a fixture), 162
  not checked (34 of them need reference data held by the regulator)`.
- `coverage --write <file>` writes the file and prints the same text, with no extra line, so the output of either
  form equals `COVERAGE.md`. Any other arguments are bad usage (exit 2); the usage line names the command.
- Demo part 5 is a blank line, the summary line and `full list: COVERAGE.md`, printed before
  `Written: report/preflight.txt`. `report/preflight.txt` keeps the three lines, because the written report is
  everything printed before that last line, as `MainTest` already checks. The golden
  `src/test/resources/demo-report.txt` gains exactly those three lines (`diff` against a fresh demo run showed
  nothing else).
- `CoverageTest` is in package `preflight` so it can run `Main.run` with `coverage` and compare the output with
  `COVERAGE.md` (carriage returns removed, since git may check `.md` files out with CRLF). For this `RuleTesting`
  became public (the class, `CODES`, `FIELDS`, `read`, `triggered` and `afterMembershipChange`); its other helpers
  stay package-private.
- How `CoverageTest` decides a pair is covered, all from the files: the rows of `fixtures/codes/expected.csv` are
  grouped by fixture, and a fixture "triggers exactly its rows" when the set of (code, fields) pairs that every built
  rule reports on it equals the set of its rows (a `none` row means the empty set). A (code, field ID) pair is covered
  when (a) a fail fixture that triggers exactly its rows has a row naming the code with its fields (the field ID, or
  first-last of the code's field IDs in published order), (b) every fixture in the code's own folder, pass fixtures
  included, triggers exactly its rows (the "required pass fixture passes" part of section 5.3), and (c) for a group
  code, the membership change on that field makes the rules report the code with the range. A fixture with a row for
  a code that is not built (the RANK rows) does not trigger exactly its rows, so it covers nothing.
- Then: every row of an IMPLEMENTED code must be covered; a PARTIAL code needs a covered row, an open row, and its
  reason naming every open field ID as a whole number (so 21 is not found inside 211); any SCHEMA row fails (D11);
  NOT_CHECKED rows need nothing. On this repo: 62 IMPLEMENTED rows of 21 codes, all covered; the membership change
  ran on 50 fields of 9 group codes (counted with `awk` over `catalogue/codes.csv`); every one of the 58 fixtures in
  `expected.csv` was run. No PARTIAL code exists, so the PARTIAL and SCHEMA branches are shown on a made-up catalogue
  in a temporary folder inside the same test, which also shows the summary counting codes, not rows.
- The membership change takes a path, not a field ID, so the test engineer's `SumFieldMembershipTest` can call the
  same helper at a colliding path (for example field 150's path for CAF-109) and there is no second copy. It reads a
  fresh AIF base filing, raises the number at the path by 1 (by 2 for CAF-204, accepted 99 to 101) in memory, and
  returns every pair the rules then report. It fails with an exception when the base has no element at the path.
  `CoverageTest` calls it at the field's path in `catalogue/fields.csv`: every field of a group code has exactly one
  path there (field 60 has five, but CAF-039 is a one-field code and needs no membership change).
- Both tests of `CodeCatalogueTest` moved into `CoverageTest` unchanged except that they read `RuleTesting.CODES`:
  `all183PublishedCodesAreListedWithTheKindTheirPrefixNames`, as the brief says, and
  `statusReasonRuleAndSummaryFitTogether` too, which saved that class's own imports and loader against the ceiling.
  `CodeCatalogueTest.java` was then deleted, so neither test exists twice and neither was weakened.
- `PairedFixtureTest` now calls the shared `RuleTesting.triggered` instead of its own copy; its checks are unchanged.
- `AsciiOutputTest.COMMANDS` adds `coverage`; the forbidden-phrase scan in `VerdictTest` adds the coverage table
  (criterion 11 names `coverage`); `FixturePathCaseTest.DATA_FILES` adds `COVERAGE.md` and `README.md`.
- README (spec section 12): written from a template whose four blocks a scratch script in `C:\scratch\fund-m8` (not
  committed) filled from `sample verdicts`, `sample findings`, `counts` and the summary line of `coverage`.
  `ReadmeBlocksTest` checks that each of the four is a fenced block of the README, byte for byte. Any later change to
  the Java line count must refresh the README's `counts` block, or `ReadmeBlocksTest` fails (that is its job). No
  code count is typed in README prose: counts appear only in the blocks the commands print. The first screen is the
  title, the first line, the not-affiliated line, the verdict and findings blocks, the "what this shows" lines and the
  role line from spec section 12 item 5, a draft for Alex to confirm. It describes the four families built and says
  the RANK family, the SCHEMA evidence fixtures and the findings CSV were cut for size. The field 214 and 215 slips
  were read from the rows for those fields in the saved ESMA field guide CSV, and the H1 2029 line from the saved
  text of ESMA's final report on integrated reporting. The demo and baseline medians are marked pending until
  `evidence/timings.txt` exists (docs step). "How the tests were checked" names `LeiTest` and `IsinTest` as they are
  now (sample identifiers and hand-worked cases); the check-digit sweeps, `SumBoundaryTest` and
  `SumFieldMembershipTest` are the test engineer's, and the docs step should add them to that section once they exist.
- `ReadmeFirstScreenTest`: the first screen is the text above the first line that starts `## `; code blocks and
  heading lines are not prose; a sentence ends at `.`, `!` or `?` followed by space, at a blank line or at a list
  item; words are split on spaces. A test count is digits followed by "test", "tests" or "JUnit tests", or the words
  "tests run", anywhere in the README, case ignored. The coverage line is found on the first screen by its phrase
  "published codes checked in full".
- Criterion 25 check: `NOTICE.md`, `schema/esma-v1.2/SOURCE.md` and `samples/esma/SOURCE.md` each contain
  "not endorsed by ESMA" (`grep -c`). `NOTICE.md`'s disclaimer for `catalogue/fields.csv` had a full stop added inside
  each of its two quotes; both were removed, so the text inside the ASCII quotes now matches the saved legal notice
  word for word. `LICENSE`, `COVERAGE.md`, `DECISIONS.md` and `.github/workflows/ci.yml` exist, and
  `java tools\JavaCheck.java` exits 0. This file holds the checkpoint count (D11), the base filing sizes (D2), the
  oracle step record (O1 to O3) and the disagreement log, which has no entries: no oracle row has disagreed with a
  rule (O2, D10, D12), and `CoverageTest` ran every fixture here without a mismatch.

Check run (not committed): a copy of the tree in `C:\scratch\fund-m8\teeth` with `SumRule` made to ignore field 217
and CAF-002's row set to IMPLEMENTED. `CoverageTest` failed with `CAF-002 IMPLEMENTED: not covered [5], CAF-133
IMPLEMENTED: not covered [217], CAF-204 IMPLEMENTED: not covered [211, 212, 213, 214, 215, 216, 217]`, and its
`COVERAGE.md` test failed too (the catalogue had changed). `PairedFixtureTest` had one failure, but CAF-133 field 217
was caught only by the membership change. The copy was deleted afterwards.

Build: `.\mvnw.cmd -B verify` exit 0, BUILD SUCCESS, 71 tests run, 0 failures, 0 errors, 1 skipped
(`InceptionDateTest`). `CoverageTest` 4 (two of them moved from `CodeCatalogueTest`, which had 2), `ReadmeBlocksTest`
1, `ReadmeFirstScreenTest` 1. `.\demo.cmd coverage` exits 0 and its third line is the summary line, equal to line 3
of `COVERAGE.md`.

Size: `.\demo.cmd counts` printed 2632 Java lines before this module and 2832 after (cap 3250), so the module is 200
lines against its ceiling of 200, with none left. Per file (non-blank lines that are not comment lines, before and
after): `CoverageTest` 126, `CoverageReport` 34, `ReadmeFirstScreenTest` 37, `ReadmeBlocksTest` 21, `Main` 93 to 107,
`RuleTesting` 52 to 65, `CodeCatalogue` 49 to 52, `VerdictTest` 42 to 44, `PairedFixtureTest` 119 to 112,
`CodeCatalogueTest` 43 to 0 (deleted after its tests moved). A first complete version was 2915 (283 lines). It was
cut before commit, in steps of 2872, 2841 and 2832:

- `CoverageReport` reads each code's rows through the new `CodeCatalogue.rowsOf` instead of a map of first rows.
- `coverage --write` prints no "Written:" line, and `CoverageTest` compares `COVERAGE.md` with the output of
  `coverage` alone, so `--write` has no test of its own (it writes the same text to a file).
- The membership change is made at the field's first path in `catalogue/fields.csv` (each group field has one), and
  the helper fails instead of returning nothing when the base lacks the element.
- `ReadmeFirstScreenTest` finds prose with two replacements instead of a line loop.
- `statusReasonRuleAndSummaryFitTogether` moved with the 183-codes test, and `PairedFixtureTest` uses the shared
  `triggered`.
- The made-up catalogue and the made-up README checks are in the same test methods as the real ones, so each class
  has one method fewer.

With the ceilings in D11 the test engineer (220) and the reviews and fixer (80) bring the plan to 3,132, 118 under the
cap.

## Testing team

### D15. Test engineer: security fixtures, boundaries, membership, check-digit sweeps, seeded runs (2026-11-23)

Plan step 6 and spec sections 11 and 17 item 2, by an agent that wrote none of the modules under test. New:
`fixtures/security/` (`xxe.xml`, `doctype.xml`, `external-include.xsd`, each labelled test-only, ASCII, LF),
`XmlSecurityTest`, `SumBoundaryTest`, `SumFieldMembershipTest` and `SeededCheckDigitTest`; one new test each in
`LeiTest` (the substitution sweep) and `IsinTest` (the transposition list). No main code changed, and no oracle file
(`fixtures/codes/**`, `catalogue/cofire.csv`, `oracle/NOTES.md`) was edited. Not written, because they were cut at
the checkpoint (D11): the `fixtures/schema/` SCHEMA evidence fixtures, `FindingsCsvTest` and `RankRuleTest`.

Choices:

- `XmlSecurityTest` (criterion 8, four tests). The two DOCTYPE files are one parameterised test with two cases; each
  must be refused with `refused: DOCTYPE not allowed` by `SecureXml.parse` and by `SchemaSet.validate` (the SAX path
  the validator uses). `xxe.xml` declares an external entity that names a file that does not exist, so a parser that
  read DOCTYPEs would fail with another message. `external-include.xsd` includes a URL under the reserved `.invalid`
  domain; `SchemaSet.compile` must throw `IllegalArgumentException` with the message naming that system id. The
  schema-hint test adds `xsi:noNamespaceSchemaLocation="AIFMD_DATMAN_V1.2.xsd"` to a copy of the AIF base in a
  temporary folder and expects no schema error. A scratch probe (not committed) showed that a validator that follows
  hints asks for that file and reports `cvc-elt.1.a: Cannot find the declaration of element 'AIFReportingInfo'`, so
  the hint would change the result if it were followed. No test opens a socket: every input is a local file and the
  include is refused before any lookup.
- `SumBoundaryTest` (criterion 6 and the arithmetic row, 11 cases). Each case sets the fields of one SUM code in
  memory on the AIF base filing, in the field order of `catalogue/codes.csv`, not the rule's own `SumSpec` table, so
  the groups come from the published list. A value `-` removes the element; fields after the last value given are set
  to 0. Each case checks the set of (code, fields) pairs that all rules report, and that every finding states the
  exact total (for example `add up to 99.999, `), which pins `BigDecimal` addition and its scale. Cases: 99.5 (CAF-133
  only), 98 (both), 33.33 + 33.33 + 33.34 (none; the total 100.00 is compared with 100 by value), 33.33 x 3 (CAF-057,
  99.99), 33.333 x 3 (CAF-057, 99.999), -10 and 110 (none: a negative value enters the sum with its sign, as oracle
  reading R11 says), CAF-084 at 0 and 0, at 100 and 0 (none) and at 50 and 49.99 (fires), CAF-109 with both fields
  left out (not checked) and with 148 at 99.99 and 149 left out (fires, 99.99). Three decimals, and negative values in
  fields other than 60 and 78 to 85, are schema errors in a file, so those cases are made in memory only.
  Corrected on 2026-11-24 (R44 under "Review findings 2026-11-23"): that is true of the two-decimal rate types only.
  Fields 178 to 184, 186 to 192 and 211 to 217 are typed `UnsignedDecimal15p4Type` (up to four decimals) in the XSD,
  so a value such as 40.1255 there is schema-valid in a file.
- `SumFieldMembershipTest` (spec 5.3 and 11). The groups are the SUM codes of `catalogue/codes.csv` with more than one
  field ID, range first-last in published order. For each group field the shared helper
  `RuleTesting.afterMembershipChange` (D14) changes that field alone at its own path and the code must fire with the
  range; the same change at every AIF path of `catalogue/fields.csv` that ends in the same element name but belongs
  to no field of the group must not make it fire. The test prints the counts and fails if no look-alike path was
  tried. Run output: `SumFieldMembershipTest: changes at own paths 50, at look-alikes 4` (fields 148 and 150, 149
  and 151, each way).
- `LeiTest` sweep (criterion 7). Every single-character substitution (0 to 9 and A to Z) of the four ESMA sample LEIs
  is checked with `Lei.checkDigitsValid` and with a second computation of MOD 97-10 in the test (the whole expanded
  number taken mod 97 with `BigInteger`); the two must agree on every substitution, so the printed list of
  cross-class substitutions that pass is exactly what MOD 97-10 gives. Every same-class one must fail. Run output:
  `LeiTest: 1440 same-class substitutions, all fail; 10 of 1360 cross-class substitutions pass:`, then the ten, one
  per line.
- `IsinTest` transpositions (criterion 7). The sample ISIN `EUFR01069954` was picked because its list is the longest:
  a scratch run over the five sample ISINs found missed adjacent swaps in it (three), in `FR0000131104` and
  `FR0118153370` (one each, the swap of `F` and `R`), and none in the two `XX` ones. Two adjacent letters stand for two
  two-digit blocks, and swapping them moves every digit by two places, so the double-add-double sum is unchanged; no
  two adjacent digits of this ISIN are 0 and 9. The test asserts the list `1-2 UEFR01069954`, `2-3 EFUR01069954`,
  `3-4 EURF01069954` and prints it.
- `SeededCheckDigitTest` (plan step 6 and ground rule 24). `java.util.Random` with the fixed seed 20261123, 500
  runs; each run draws a new random LEI body (18 characters) and a new random ISIN body (2 letters, then 9 letters or
  digits), so every run uses randomness and no run without it is counted. For each body exactly one
  check value passes (the LEI pairs 02 to 98 are 97 numbers in a row, so they meet every remainder under 97 once), and
  one random change of the passing identifier fails: a digit for a digit or a letter for a letter in the LEI, a digit
  for a digit in the ISIN (a letter for a letter can change two digits at once, which the ISIN method may miss). Run
  output, the wording for any evidence that cites it: `SeededCheckDigitTest: no violation found in 500 seeded runs (all
  500 used randomness; seed 20261123; one random LEI body and one random ISIN body per run)`.

Full comparison with the oracle's expected results. Besides `PairedFixtureTest` and `CoverageTest`, a scratch program
(`C:\scratch\fund-te\Compare.java`, not committed, run with `java -cp target/classes` from the repo root after the
build) read every fixture of `fixtures/codes/expected.csv` through `Filings.read` and `RuleSet.check`, RANK rows
included, and printed the oracle's set beside the code's: 58 fixtures and 60 rows; 52 fixtures the same; 6 fixtures
differ, and they are exactly the six RANK rows (CAF-055, CAF-072 and CAF-083 fail-01, CAF-118 fail-01 and fail-02,
CAF-124 fail-01), where the oracle expects the code and the build reports nothing because the RANK family was cut
(D11). `PairedFixtureTest` prints those six as kept for a later build (spec section 8 step 4). Every fixture of a built
code, every pass fixture and every `none` row agrees, and none of the 58 files fails the schema. The oracle's readings
were also checked against the rules beyond the fixtures: R1, R3 and R4 (exact sums, CAF-084's two targets, CAF-204's
inclusive band) and R2 and R11 (a field left out counts as 0, a group with none of its fields is not checked,
negative values keep their sign) in `SumBoundaryTest`; R10 (look-alike paths) in `SumFieldMembershipTest`. No
disagreement was found on any built code, so the disagreement log still has no entries.

Check runs (a scratch clone of the working tree in `C:\scratch\fund-te\teeth`, not committed, each with
`.\mvnw.cmd -B test` on the named test classes):

1. Six planted changes at once: CAF-204's band widened to 98 to 102, CAF-133 reading only fields 211 to 216, `Lei`
   leaving out the last character, `Isin` dropping the tens digit of a doubled digit, `SecureXml.parse` no longer
   refusing DOCTYPEs, and the include resolver passing an `http` system id on instead of refusing it. Every new test
   class failed: `XmlSecurityTest` 3 of 4 (both DOCTYPE cases, nothing thrown; the include, `IllegalStateException`
   instead of the refusal), `LeiTest` 2 of 3 (the sweep on `54930072Q8V34SY8MT83`), `IsinTest` 3 of 4 (the
   transposition list came out empty), `SeededCheckDigitTest`, `SumFieldMembershipTest` and all 11
   `SumBoundaryTest` cases (here mixed with LEI and ISIN findings on the base).
2. Only CAF-204's band widened: `SumBoundaryTest` failed exactly one case (the total of 98 gave CAF-133 alone) and
   `SumFieldMembershipTest` failed on the seven fields of CAF-204; `SeededCheckDigitTest` passed.
3. Only `Isin` dropping the tens digit: `SeededCheckDigitTest` failed on its ISIN line (a one-digit change of
   `EM11LYOM1BK9` still passed).

Build: `.\mvnw.cmd -B verify` exit 0, BUILD SUCCESS, 90 tests run, 0 failures, 0 errors, 1 skipped
(`InceptionDateTest`). New or changed classes: `XmlSecurityTest` 4, `SumBoundaryTest` 11, `SumFieldMembershipTest`
1, `SeededCheckDigitTest` 1, `LeiTest` 2 to 3, `IsinTest` 3 to 4. The README's `counts` block was refreshed from
`.\demo.cmd counts` (`ReadmeBlocksTest` checks it); no other README text changed. The "How the tests were checked"
section still names only the basics of `LeiTest` and `IsinTest`; adding the sweeps, the boundary and membership tests
and the seeded line, with figures from a run, is left to the docs step (D14).

Size: `.\demo.cmd counts` printed 2832 Java lines before this step and 3052 after (cap 3250), so the step is 220 lines
against its ceiling of 220, with none left. Per file (non-blank lines that are not comment lines, before and after):
`SumBoundaryTest` 48, `XmlSecurityTest` 42, `SumFieldMembershipTest` 41, `SeededCheckDigitTest` 41, `LeiTest` 26 to
59, `IsinTest` 31 to 46. A first complete version was 263 lines. It was cut before commit to 220: the two DOCTYPE
tests became one parameterised test, `SumBoundaryTest` went from 24 cases to 11 (dropping cases that an oracle
fixture already runs, such as totals of 99 and 101, or that repeat a kind kept, such as 98.99 beside 98), the
two seeded tests became one loop, and the membership test became one pass over `catalogue/fields.csv` per group. The
reviews and the fixer have 198 lines left under the cap.

## Review findings 2026-11-23

Plan step 8, by the fixer agent on 2026-11-24, from the findings of the code, security, honesty and adversarial
reviews of commit a1ee159. They are numbered R1 to R44 in the order the reviews gave them. Each entry says what was
done: fixed, with the test that shows it where a test can, or declined with the reason.

Starting point. An earlier run of this step had left uncommitted edits in the working tree (made on 2026-11-23 from
about 14:45 UTC; nothing committed). They were read in full before anything was changed. They followed these
findings, but several lines had lost their backslashes (for example a `replace` of the backslash character and the
character class in `SecureXml.printable`), `SchemaSet.compile` had a broken catch block and `MainTest` had a string
with a raw line break, so the tree did not compile. Those lines were repaired, and each edit was checked against its
finding and completed here. The entries below describe the finished state.

Code review:

- R1 (major, Xerces messages in the default locale). Fixed. `SecureXml.LOCALE`, the Xerces property
  `http://apache.org/xml/properties/locale`, is set to `Locale.ROOT` on the DOM factory in `SecureXml.parse`, the SAX
  reader in `SecureXml.saxReader`, the schema factory in `SchemaSet.compile` and the validator in
  `SchemaSet.validate`. Test: `XmlSecurityTest.theMessagesDoNotDependOnTheDefaultLocale` sets the default locale to
  `Locale.GERMANY` in try/finally and expects `cvc-pattern-valid: Value 'ie'` and `cvc-enumeration-valid: Value 'Q5'`
  on one broken copy (this covers R17 too). `AsciiOutputTest` was not given a broken copy, because its commands take
  repo files and `fixtures/security` must keep its three files; the ASCII check of a schema-invalid file is in
  `MainTest.textFromTheInputIsPrintedAsOneLineOfAsciiAndXml11IsRefused` (member state `I&#10;E`). One-off check:
  `java "-Duser.language=de" "-Duser.country=DE" -cp target\classes preflight.Main validate` on a copy with period
  type Q5 printed the English `cvc-enumeration-valid: Value 'Q5' ...` message.
- R2 (major, the not-affiliated line missing from two outputs). Fixed. `TextReport.HEADER` is public; `validate`
  prints it first and `CoverageReport.format` puts it under `# Coverage`. `COVERAGE.md` was rewritten with
  `java src/main/java/preflight/Main.java coverage --write COVERAGE.md`, and `CoverageTest` keeps the file and the
  output equal. Both `validate` tests in `MainTest` expect the header line. The golden demo report holds no coverage
  table, so this change did not touch it.
- R3 (minor, `Rule.id()` and `Rule.codes()` unused). Fixed with
  `PairedFixtureTest.eachRuleReportsExactlyTheCodesTheCatalogueGivesIt`: every row of every code a rule reports has
  that rule's id in `rule_id`, and the codes of all rules are exactly the IMPLEMENTED and PARTIAL codes, so the
  figure in the verdict note counts what the rules report. `FieldMap.elementName` stays: it is in the spec's
  interface.
- R4 (minor, `SumSpec` low and high). Fixed. `SumSpec.targets()` parses the targets once and both `accepts` and
  `accepted` loop over it, so no path reads a joined target as one number; `accepted()` writes one band per target.
  The record's javadoc says low and high are distances from the target, not bounds, gives the CAF-204 example and
  points to D12. The ten table rows behave as before (`SumBoundaryTest`, `PairedFixtureTest`).
- R5 (minor, a made-up `FieldValue` for a group). Fixed. `Finding.of` has a variant that takes the field ID and the
  element path; the `FieldValue` variant calls it, and `SumRule` calls it with the group range and the block.
- R6 (minor, the pipeline in a record, paths written twice, exit code from wording). Fixed in part.
  `FileResult.fails()` (schema errors, or any finding whose published severity is Content error) decides the exit
  code of `check`. The repo root and the three paths are public constants of `FileResult` (`ROOT`, `SCHEMA_DIR`,
  `CODES`, `FIELDS`) that `Main`, `Counts` and `SampleOutput` use. Declined: moving `checkAll` into a class of its
  own, which the finding made optional; the cap leaves no room (see Size below).
- R7 (minor, loose arguments). Fixed. `counts` and `demo` take no further argument (otherwise bad usage, exit 2), a
  `counts` failure exits 2, and the two mixed conditions have parentheses. A folder is refused with
  `refused: not a file`, a name the system cannot make a path of with `refused: not a valid path` (exit 2, no stack
  trace), and a file to write in a missing folder gets `no such file or folder: <path>`. Tests in `MainTest`: `demo x`
  and `counts x` in the usage test; `check samples`, `check` on a name holding a NUL character, and `coverage --write`
  into a missing folder.
- R8 (minor, `refused: refused:`). Fixed: `refuseEntity` throws `external entity <id>` and the catch adds `refused: `
  once. A file cannot reach this branch (its DOCTYPE is refused first), so there is no test.
- R9 (minor, names). Fixed: `Verdict.note`, `SampleOutput.FINDINGS_FILE` (used in `DEMO_FILES` and `findings()`), and
  `MainTest.theDemoPrintsTheGoldenReportWritesItAndIsWhatRunsWithNoArguments`.
- R10 (minor, packed lines). Fixed: `CoverageReport.format` builds each row from named locals, the reference-data
  figure has its own helper `countReferenceData`, and `CoverageTest.problems` uses the named booleans
  `reasonNamesEveryOpenField` and `partlyOpen` (the same logic: the made-up catalogue still gives the same messages).
- R11 (minor, the sweep count not asserted). Fixed: `LeiTest` asserts that `4 * 20 * 35` substitutions were tried.
- R12 (minor, CAF-084 tested near 100 only). Fixed: `SumBoundaryTest` adds `CAF-084 | 0.01 0`, which fires with the
  total 0.01.
- R13 (minor, a wrong comment). Fixed in `IsinTest.fourHandWorkedCases`: the eleventh character changed from 1 to 2.
- R14 (minor, checks that pass on nothing). Fixed: `BaseFilingTest` no longer skips a missing folder and needs at
  least as many files as there are distinct fixtures in `expected.csv`, plus the three demo files;
  `FixtureLimitsTest` no longer skips the three-file check when `fixtures/security` is empty.
- R15 (minor, the phrase scan and `inScope`). Fixed: `VerdictTest` also scans `TextReport.format` over every XML file
  under `fixtures/codes`, which adds the PERIOD texts that D13 left out for size, and
  `PairedFixtureTest.eachRowIsRunKeptOrRefusedByItsCodesStatus` runs `inScope` on a made-up catalogue in a temporary
  folder, so an edit to a real code's status cannot break it.

Security review:

- R16 (major, text from the input printed as it is). Fixed. `SecureXml.printable` turns every character outside
  space to tilde into `?`. It is applied to the root name, the member state and the record names in `Filings.read`,
  to each schema error message in the `SchemaSet` collector, to the refusal messages of `SecureXml.refusal`,
  `SecureXml.parse` and `SchemaSet.validate`, to the file names `check` and `validate` show, and to the error lines
  `Main` prints. A file whose XML declaration is not version 1.0 is refused with `refused: XML version 1.1 is not
  read; ESMA's files are XML 1.0`, because 1.1 is what lets control characters in as references. Test:
  `MainTest.textFromTheInputIsPrintedAsOneLineOfAsciiAndXml11IsRefused`, on copies in a temporary folder (so
  `fixtures/security` keeps three files): a fund name holding `&#10;`, `&#13;` and `&#xC9;` with a start date of
  2025-10-02, and a member state of `I&#10;E`. Every character printed is printable ASCII or a line feed, the finding
  header is one line (`record 1 FICTIONAL ?FAKE LINE?? | CAF-003 | ...`) and the table row shows `I?E`. A 1.1 copy
  with `&#x1B;[31m` in the name is refused.
- R17 (major, the default locale). Fixed with R1, same test. `SecureXml.refusal` now treats only a message that
  starts `DOCTYPE is disallowed` as a DOCTYPE (R40). The open point in D8 is closed with a note.
- R18 (minor, a five-digit year stops the run). Fixed with R34.
- R19 (minor, each file read twice). Fixed. `Filings.read` reads the bytes once with `SecureXml.read`; the DOM is
  parsed from them and the validator reads the same bytes through an `InputSource` whose system id is the file's URI,
  so line and column numbers are unchanged. No test: a file that changes between two reads cannot be staged without a
  race, and every test that reads a file now goes through this path.
- R20 (minor, no bound on what one input may use). Declined. Keeping only the first n errors while counting the rest
  changes what `FilingResult` carries and what the verdict counts, and a size limit for a refusal would need a figure
  that no saved source gives. Neither fits in the lines left under the cap. Left open: a very large invalid file can
  still use a lot of memory and print one line per schema error.
- R21 (minor, hint and resolver cases). Fixed in part. `XmlSecurityTest.anIncludeOrImportOutsideTheSchemaFolderIsRefused`
  compiles an XSD in a temporary folder that includes a `file:` URI outside the folder, includes `../x.xsd`, or
  imports from an `http` URL under `.invalid`; each throws `IllegalArgumentException` naming the system id.
  `theSchemaHintInsideAnInputFileIsNotFollowed` now has three cases: the local hint and a remote hint change nothing,
  and a root in the namespace `urn:x` with a remote `xsi:schemaLocation` gets only `cvc-` errors. Not added: a UNC
  `file://host/share` case. The review's probe found it refused on Windows, but on Linux `Path.of` throws its own
  `IllegalArgumentException` with another message, so the assertion would depend on the operating system.
- R22 (minor, tokens the scan missed). Fixed. `DeterminismRulesTest.BANNED` adds `LocalTime.now`, `ZonedDateTime.now`,
  `OffsetDateTime.now`, `Year.now`, `YearMonth.now`, `Clock.`, `new Date(`, `Calendar.getInstance`, `printf(`,
  `out.format(`, `ofPattern(` and `new Scanner(`, and one more scan line shows three of them reported. A text scan
  cannot tell a `PrintStream` call from another method named `format`, so that form is matched as `out.format(`, the
  name `Main` uses. The XML messages rely on the R1 test.

Honesty review:

- R23 (major, "no tolerance is published" is wrong for CAF-133). Fixed. The basis in `SumRule`'s finding text reads
  `this tool's assumption: this code's published control states no tolerance`. The CAF-133 summary in
  `catalogue/codes.csv` says its control asks for 100 with no band and that CAF-204 on the same fields accepts 99 to
  101; the other exact SUM summaries say the code's published control states no tolerance. The README Limits line is
  reworded to match. `COVERAGE.md`, the README findings block and `src/test/resources/demo-report.txt` were made
  again by the commands; a `diff` of the golden report against a fresh demo run showed only the SUM basis texts and
  the R43 change. Reading R1 in `oracle/NOTES.md` keeps the old summary wording: it is oracle output, so it is left
  unedited.
- R24 (major, the coverage bullets overstate the fixtures). Fixed: the README's "Checked in full" and "Checked in
  part" bullets follow spec section 5.3 (a fail fixture for a one-field code; for a sum group one fail fixture plus the
  in-memory change to each field; the required pass fixture must pass).
- R25 (minor, How the tests were checked). Fixed: hand-worked cases are named for `IsinTest` only, and the section
  adds `SumFieldMembershipTest`, `SumBoundaryTest`, the `LeiTest` sweep, the `IsinTest` swap list and the
  `SeededCheckDigitTest` line, each figure copied from this step's own `.\mvnw.cmd -B verify` output.
- R26 (minor, "each demo file" over a table with ESMA's samples). Fixed: "The verdict for each file the demo checks
  (three synthetic files and ESMA's two public samples), ...", 20 words.
- R27 (minor, the author field of the commits). Logged as B2 in the build log; history and the git configuration are
  unchanged. Noted for Alex in the step report: he decides before any push.
- R28 (minor, D13 worded an agent's check as a person's). Fixed in D13: "Checked by the module 7 worker with one-off commands in
  PowerShell instead".
- R29 (minor, `docs/FIXTURES_AND_COVERAGE.md`). Fixed: a dated note under the heading (the RANK cut at D11, 21 of the
  26 codes built), and the size limit worded as the measured size of `fixtures/base/aif-base.xml`, kept indented
  (D2), plus 2,048 bytes.
- R30 (minor, the five banned verdict phrases stored in the repo). Recorded: `VerdictTest` is the one exception to
  ground rule 30, and the spec forces it, because criterion 11 needs a test of exactly those phrases. Its regular
  expression and its planted test string are the only places they are written. The acceptance checker must not copy
  that pattern into `evidence/acceptance.txt` (repeated in the step report).
- R31 (minor, the pom's `<name>` is the skeleton's). Declined here: the skeleton edit list allows only the
  artifactId to change in the pom (B1), so the change needs the orchestrator's or the chair's decision, asked for in
  the step report. Until then the `Building ...` line of a Maven log stays out of every evidence file.
- R32 (minor, no disagreement log section). Fixed: `## Disagreement log` at the end of this file.
- R33 (minor, a figure in the build's private notes, kept outside this repo). Those notes are read-only for this
  step, so it goes to the orchestrator in the step report. The demo prints `FAILS 3 PUBLISHED CHECKS` for ESMA's AIF
  sample: CAF-109 and CAF-111 in records 2 and 3, and CAF-129 in record 2.

Adversarial review:

- R34 (major, a five-digit year passes the XSD and stops `check`). Fixed. `PeriodRule` reads an xs:date whose year
  has five or more digits by putting the plus sign in front that `LocalDate.parse` needs, so `20250-10-01` gives the
  finding `The start date +20250-10-01 is not in the reporting year 2025.` A year that `LocalDate` cannot hold, or a
  number that `Integer.parseInt` cannot, is caught in `FileResult.checkAll` and refused with the file's name
  (`refused: a value the checks cannot read: ...`, exit 2, no stack trace). Test:
  `MainTest.aYearOfMoreThanFourDigitsIsAFindingOrARefusal` (the typo: exit 1 and that finding; a reporting year of
  1000000000 beside a clean file: the one refusal line). Declined: catching every `RuntimeException` per file, which
  would also turn a programming error into a refusal. As before (D13), a refused file stops the run before anything
  is printed, so the other files are not reported rather than misreported.
- R35 (major, the scripts changed to the repo folder). Fixed. `demo.cmd` and `demo.sh` no longer change folder: they
  start `JavaCheck.java` and `Main.java` by their full paths and pass `-Dpreflight.root=<repo>`. `FileResult.ROOT`
  reads that property (the current folder when it is not set), and the schemas, the catalogues, the demo files,
  `counts` and `report/` are found from it, while a file given to `check` or `validate` is found from the current
  folder. Test: `MainTest.aFileGivenToCheckIsFoundFromTheCurrentFolder` starts a child JVM in a temporary folder that
  holds `fixtures/base/aif-base.xml` with wrong LEI check digits and expects CAF-013 and exit 1. Run once through the
  script as well: from `C:\scratch\fund-fix8\other`, `demo.cmd check fixtures\base\aif-base.xml` printed CAF-013 on
  field 24 and exited 1. The README's "How to run" says how files are found.
- R36 (major, a status can lose the fixture behind it). Fixed. `CoverageTest.REQUIRED_PASS` lists the pass fixtures
  of B1 to B11 (`docs/FIXTURES_AND_COVERAGE.md` section 7, `oracle/NOTES.md` section 7); one without a row in
  `expected.csv` leaves its folder's code uncovered, and a listed file that is missing fails the read.
  `PairedFixtureTest.everyFixtureFileHasARow` fails on any file in `fixtures/codes` with no row, other than
  `expected.csv` and the hand-written CAF-011 pair, and `everyFixtureTriggersExactlyItsRowsThatAreRun` fails a fail
  fixture with no row for its own folder's code. D14's "no status is taken on trust" holds again with these.
- R37 (minor, file suffixes matched in one case only). Fixed: `RepoFiles.under` and `BaseFilingTest.xmlFiles` compare
  suffixes in any case (`Locale.ROOT`), and R36's row check fails on a `fail-03.XML` with no row.
- R38 (minor, two fixes that no end date can meet). Fixed. When the start date is after the last day of the named
  period, `PeriodRule` gives one end-date finding (CAF-004 or CAM-003) whose fix points at the start, for example
  `Use a start date no later than 2025-03-31, such as 2025-01-01, or correct the period type.`, and leaves out the
  end-date fixes. The code stays the end date's, because such a start (1 October for Q1) passes its own control,
  which allows any quarter's first day. Test: `PeriodRuleTest.aStartAfterTheLastDayOfThePeriodIsOneFindingWhoseFixIsTheStart`.
- R39 (minor, one bad value counted as two schema errors). Fixed: `Verdict.counted` leaves out the validator's general
  message that follows the one on a bad value at the same place (`cvc-type.3.1.3` for an element, `cvc-attribute.3`
  for an attribute); every message is still listed, and `validate` prints the same count. Tests: `VerdictTest` (an
  error and its follow-on give `(1 error)`) and `MainTest.validateListsEachSchemaErrorWithLineAndColumnAndExitsOne`
  (period type Q5: `1 schema error`, both messages listed).
- R40 (minor, an element named DOCTYPE taken for a DOCTYPE). Fixed: `refusal()` matches only a message that starts
  `DOCTYPE is disallowed`, which is English under every default locale since R1. Test: the end of
  `XmlSecurityTest.theMessagesDoNotDependOnTheDefaultLocale` (`<DOCTYPE>INIT</FilingType>` gives `refused: not
  well-formed XML at line 5, ...`).
- R41 (minor, bad file arguments). Fixed with R7: `refused: not a valid path` and `refused: not a file`, exit 2.
- R42 (minor, the verdict note after a schema failure and on manager files). Declined: spec section 5.4 fixes the
  note's wording after every verdict, so a change is a spec decision for the orchestrator (asked in the step report).
- R43 (minor, an own-choice finding in the demo headline). Fixed. The fund LEI (field 24) in
  `samples/demo/demo-fund-with-findings.xml` is now `TEST00FICTIONAL00113`, its two check digits swapped, so CAF-013
  fires on the check digits the published control names; the verdict is still `FAILS 4 PUBLISHED CHECKS`. One of the
  four, CAF-057 (33.33 x 3), still rests on the exact-sum assumption, because the spec requires that case. The golden
  report and the README findings block came from the commands. The lower-case finding text is no longer pinned by the
  golden report (D11 relied on it after `LeiRuleTest` was cut); that case's code and field stay pinned by the oracle
  fixture `CAF-013/fail-02.xml` (B17) in `PairedFixtureTest`.
- R44 (minor, a wrong statement in D15, and the reason of CAF-005). D15 corrected in place with a dated note: fields
  178 to 184, 186 to 192 and 211 to 217 allow four decimals in a file. `SumBoundaryTest` adds `40.1255 30 10 10 5 5`
  on fields 211 to 217 (CAF-133 only, total 100.1255), and its class comment says which fields allow four decimals.
  The case is made in memory like the others, not read from a file, to stay under the cap. CAF-005 keeps the reason
  REFERENCE_DATA: its control is about reporting periods across a fund's filings, which the regulator holds; one file
  with several records of the same fund can show only some overlaps, and no rule for that is built. The judgement is
  logged here, and the figure the coverage line prints (34) is unchanged.

Check runs (a scratch copy of the tree in `C:\scratch\fund-fix8\teeth`, not committed, deleted afterwards), with
`.\mvnw.cmd -B test` on the named classes:

1. Four planted changes at once: no `Locale.ROOT` on the parser, the schema factory or the validator; `refusal()` back
   to `contains("DOCTYPE")`; `printable` returning its input; `CAF-084/pass-01.xml` and its row removed. Run on
   `XmlSecurityTest`, `MainTest`, `CoverageTest` and `PairedFixtureTest`: 3 failures, one in each of the first three
   (the German `cvc-pattern-valid: Wert 'ie' ...` message; the text test; `CAF-084 IMPLEMENTED: not covered [119,
   120]`).
2. Only the `contains("DOCTYPE")` change: `XmlSecurityTest` failed once, at the element named DOCTYPE.

Size. `.\demo.cmd counts` printed 3052 Java lines before this step (cap 3250). With every fix above, the tree held
3303 lines (the 3237 below plus `FilingsTest`'s 66, counted per file by a scratch program that applies the
`LineCounter` rule), 53 over the hard cap. So the cut order was applied as D11 left it: after the spec's four items,
`FilingsTest` comes first, and it is cut whole. What it checked is still checked elsewhere: the kind, member state
and record names of a filing, cancellation records left out, by the golden demo report (ESMA's samples),
`PairedFixtureTest` and `PeriodRuleTest`; a schema-invalid copy with line and column by `BaseFilingTest` and
`MainTest`; a DOCTYPE by `XmlSecurityTest` and `MainTest`; and the refusal of another root element by one new
assertion in `MainTest` (`check pom.xml`). After the cut `.\demo.cmd counts` printed
`Java lines (non-blank, non-comment, src/main, src/test and tools): 3237 in 65 files (cap 3250)`, 13 lines under the
cap. Per file, before and after: `Main` 107 to 120, `Filings` 33 to 34, `CoverageReport` 34 to 40, `FileResult` 41 to
55, `Verdict` 37 to 43, `Finding` 14 to 18, `PeriodRule` 86 to 97, `SumRule` 106 to 111, `SchemaSet` 134 to 140,
`SecureXml` 82 to 107, `CoverageTest` 126 to 136, `DeterminismRulesTest` 53 to 56, `MainTest` 95 to 144,
`RepoFiles` 37 to 38, `LeiTest` 59 to 60, `FilingsTest` 66 to 0, `VerdictTest` 44 to 53, `PairedFixtureTest` 112 to
149, `PeriodRuleTest` 88 to 95, `SumBoundaryTest` 48 to 50, `BaseFilingTest` 75 to 78, `XmlSecurityTest` 42 to 80.
The README's `counts` block was refreshed from the command. If a later step needs lines, D11's list continues with the
bad-input tests of `FixturePathCaseTest`, `DeterminismRulesTest`, `FixtureLimitsTest` and `SyntheticLabelTest`, then
`MainTest` cases beyond usage and exit codes.

Build: `.\mvnw.cmd -B verify` exit 0, BUILD SUCCESS, 99 tests run, 0 failures, 0 errors, 1 skipped
(`InceptionDateTest`).

Left for the orchestrator: R20 (no bound on resource use), R31 (the pom's name, needs a decision), R33 (the figure
in the private notes), R42 (the note's wording, a spec decision), and the notes of R27 (for Alex) and R30 (acceptance
checker). Their state on 2026-11-26 is in P6 of the publish-readiness pass at the end of this file.

## Clean-clone rehearsal

### C1. Clean clone, cold cache, five runs and demo timing (DevOps agent, plan step 9, 2026-11-24)

Run in a fresh `git clone` of commit cb70b2a in `C:\scratch\fund-report-preflight-clone`. The figures are in
`evidence/timings.txt`, written with an editor as UTF-8. The clone, the cold repository folder, the `Hello.java`
folder and the log folder were deleted afterwards.

- Nothing broke on the clean clone, so no file was changed to fix one. `bash ./mvnw -B verify` and `bash ./demo.sh`
  in Git Bash exited 0. The cold-cache build exited 0 with every download from Maven Central. Five
  `.\mvnw.cmd -B verify` runs in a row were green, each with 99 tests run, 0 failures, 0 errors and 1 skipped, and
  left no tracked file changed.
- Cold repository folder name. Plan step 9 names `C:\scratch\<slug>-cold-repo`, and this step's brief named
  `C:\scratch\fund-report-preflight-cold-repo`, so that folder was used, empty before the run. The spec's criterion 20
  names `C:\scratch\fund-cold-repo`. Both are empty scratch folders, so the result does not depend on the name.
- Demo timing: FAIL under the protocol. Baseline median 2.295 s, demo median 32.667 s: over 30 s and over 10 times
  the baseline (22.950 s), under the 120 s hard limit. The baseline is under 3 s, so the run was checked for a loop
  or a network call. The same demo run from the Maven-compiled classes took 4.400 s against 26.689 s through the
  source launcher, and a Flight Recorder run recorded no socket read or write and 859 of 861 execution samples in
  the in-memory compiler. The time is the source launcher compiling the 36 main source files on every run. No code
  was changed for the figure, as the protocol says. Whether the demo time criterion is met is left for the
  orchestrator and the manager.
- The README's "Demo time: pending" line was not filled in here: the module plan leaves it to the docs step (plan
  step 10), which takes the medians from `evidence/timings.txt`.
- Git checks: `mvnw` and `demo.sh` are mode 100755; `samples/demo`, `fixtures`, `catalogue`, `mvnw` and `demo.sh` are
  `i/lf` and `w/lf`; `schema` and `samples/esma` are `-text` and `i/crlf`; `demo.cmd` and `mvnw.cmd` are `w/crlf`.
  `fixtures/security/external-include.xsd` shows `attr/-text`, because `*.xsd -text` comes after
  `fixtures/** text eol=lf` in `.gitattributes`; it is still `i/lf` and `w/lf`, so nothing was changed.
- Workflow file: the same blob as the skeleton's, and it matches the spec (Ubuntu and Windows, Temurin 25,
  `./mvnw -B verify`, `./demo.sh`, the Surefire reports uploaded). It has not been run. This rehearsal ran on this
  Windows machine only and does not cover the workflow's Ubuntu leg.

## Docs step

### D16. README from the finished code (technical writer, plan step 10, 2026-11-24)

Spec section 12, checked line by line against the code at commit 2201bf4. The cheat sheet is not part of this step:
it is a separate agent's step (spec section 17 item 8) and is kept outside this repo, so nothing of it is here.

- Blocks. `.\demo.cmd sample verdicts`, `.\demo.cmd sample findings` and `.\demo.cmd coverage` printed exactly the
  blocks the README already held. The `counts` block changed only through this step's test lines (below) and was
  refreshed from `.\demo.cmd counts`.
- `COVERAGE.md`. Rewritten with `.\demo.cmd coverage --write COVERAGE.md`; `git status` showed no change, and
  `CoverageTest` keeps the file equal to the command's output.
- First screen. "What this shows" is now four bullets, worded as spec section 12 item 4 lists them: preparing
  and reviewing regulatory reports, data quality checks traced to the published codes, plain-English fixes for the
  customer, Java with XML schema validation and JUnit 5. CI is not in the list. The role line is R2-D38's text word
  for word, after the words "Role line, a draft for Alex to confirm:".
- Demo time. The line that said "pending" now gives the two medians from `evidence/timings.txt` (C1), says where the
  time goes (the source launcher compiling the main sources, from the profile in that file) and that the file
  records the time as over the build's target and under its 120 s limit. These figures are read from that file, as
  spec section 12 item 6 asks, not measured again here. `ReadmeBlocksTest` now fails if the README sentence and the
  two `median` lines of the file disagree, and `FixturePathCaseTest.DATA_FILES` adds `evidence/timings.txt`, which
  the test opens by a fixed path.
- Coverage. Spec item 8 asks which codes are checked, so the section lists the codes checked in full, taken from
  `catalogue/codes.csv` with `awk`. `ReadmeBlocksTest` fails if that list differs from the IMPLEMENTED codes of the
  catalogue, so CAF-011 moving to IMPLEMENTED (the hand-written slot) will ask for the README to be updated.
- ESMA's AIF sample. One sentence under the severity table names its findings, from
  `.\demo.cmd check samples\esma\AIFSample.xml` (exit 1): CAF-109 and CAF-111 in records 2 and 3, CAF-129 in
  record 2. No count is typed; the verdict block that shows it is drift-tested. The sentence itself has no test,
  because the cap leaves no lines for one.
- "How the tests were checked". Every figure it quotes (`SumFieldMembershipTest`, `LeiTest`, `IsinTest`,
  `SeededCheckDigitTest`) was printed the same by this step's `.\mvnw.cmd -B verify`.
- Wording checks run on the tree (patterns from the spec, not stored here): no company name, no banned wording token
  in the files the spec names, no em or en dash outside `schema`, no `CHEAT_SHEET.md`.

Size: `.\demo.cmd counts` printed 3237 Java lines before this step and 3247 after (cap 3250). A first version of the
test was 3250; it was made shorter (no `Collectors` import, one fewer local) before the build.

Build: `.\mvnw.cmd -B verify` exit 0, BUILD SUCCESS, 99 tests run, 0 failures, 0 errors, 1 skipped
(`InceptionDateTest`).

## Disagreement log

No entries. `PairedFixtureTest` and `CoverageTest` ran every row of a built code with no mismatch (D10, D12, D14,
D15). The six RANK rows are kept for a later build (D11, D15).

### Orchestrator decision 2026-11-24: the pom's display name

- The pom's `<name>` element now reads `Fund Report Pre-flight` instead of the display name copied from the skeleton repo. Until
  now every Maven build printed the other project's name in its "Building ..." line.
- Why the edit list did not cover it: spec section 3 keeps the toolchain byte for byte (the wrapper, its
  properties, and every plugin and dependency version) so that the proven build is not disturbed. The display
  name is not part of the toolchain. No version, plugin or dependency changed; the diff is one line.
- Decided by the session that ran the round 2 build, after the acceptance step, closing the open item that the
  skeleton, review and acceptance steps left for this decision.

### Orchestrator decision 2026-11-24: the demo runs from compiled classes

- Alex decided that the demo should run from compiled classes, after the acceptance step recorded criterion 2's
  time as a FAIL (32.667 s median against a 2.295 s baseline, 14.2 to 1). The source launcher compiled all 36 main
  source files in memory on every run; section 5 of `evidence/timings.txt` found 859 of 861 profile samples in
  that compiler.
- `demo.cmd` and `demo.sh` now compile once with `javac --release 21 -encoding UTF-8 -sourcepath src/main/java`
  into `target/demo-classes` and start `preflight.Main` from there. They compile again when a source file is newer
  than the last compile (`demo.sh`: `find -newer` against a `.compiled` stamp; `demo.cmd`: `xcopy /D /L` against a
  copy of the sources in `target/demo-sources`). javac comes with the JDK, so the demo still uses no Maven and no
  network, as criterion 2 requires.
- `tools/JavaCheck.java` now runs only before a compile. A later run with a JDK older than 21 on the path stops
  with Java's own UnsupportedClassVersionError instead of JavaCheck's message. JavaCheck still asks for JDK 22, as
  the spec's README line does, although the compiled classes need only 21; it is left as it was so that no counted
  Java line changed.
- Java changes: the comment above `Main`, and `ReadmeBlocksTest`, which now reads the baseline and demo medians of
  the last timing in `evidence/timings.txt` (from the last line that starts `Baseline:`) instead of the first, so
  the README must quote the newest figures. The test was rewritten within the same three counted lines, so `counts`
  still prints 3247. The output checks and the re-timing are in section 8 of `evidence/timings.txt`: demo median
  0.988 s against a 0.955 s baseline, PASS. The acceptance record is left as it was, with an addendum pointing here.
- Decided by Alex and made by the session that ran the round 2 build: commit c085e45 and the docs commit that adds
  this entry.

### Review of the demo change 2026-11-24 (separate reviewer, on eb9a063)

Verdict APPROVE WITH FIXES. Every finding, and what was done:
- R1 (major): `demo.cmd` used `exit /b 3` inside parenthesised blocks with more lines after it, and cmd then exits
  0, so a failed JDK check or compile looked like success. Fixed in 6e91c3b: labels instead of blocks. A compile
  error and a failing JDK check now exit 3 (`evidence/timings.txt` section 9).
- R2 (major): the bare `find` in the stale check resolves to Git's `find.exe` when Git's `usr\bin` comes first on
  PATH; that reads `/c` as the C: drive and walks it. Fixed: `%SystemRoot%\System32\find.exe`. A repeat run of
  `demo.cmd` started from Git Bash took 0.639 s.
- R3 (minor): a deleted source file, a rename that keeps the date (`demo.sh`) and an edit saved during a compile
  were not noticed, and the README said "only when a source file has changed". Fixed: `demo.sh` keeps the file list
  in its stamp and writes the stamp before the compile starts; `demo.cmd` copies the sources before the compile,
  moves the copy into place only after it succeeds, and also checks the other way for removed files. The README now
  says "when a source file is added, removed or changed".
- R4 (minor): the README's 5.941 s figure timed `Main.java` alone, not the old `demo.cmd`, which also ran the JDK
  check; section 8 mixed units. Fixed: section 9 times the old `demo.cmd` itself (6.365 s median) and the README
  quotes that; section 8 gives memory in KB and says what its comparison timed.
- R5 (minor): the demo needed a `javac` on PATH, which could be older than the `java` that JavaCheck checked.
  Fixed: both scripts compile with `java -m jdk.compiler/com.sun.tools.javac.Main`, the same `java`.
- R6 (minor): `ReadmeBlocksTest` checks only the baseline and demo medians; the first-run time and the comparison
  figure in that README paragraph are not checked. Accepted: no counted lines are free (3,247 of 3,250) and the
  checked scope is what it was before the change. If `timings.txt` loses its `Baseline:` lines, the test errors.
- R7 (minor): JavaCheck's comment said it runs before the demo. Fixed: "before they compile the demo" (a comment,
  so `counts` is unchanged).
- R8 (minor): section 8 did not say which tree its `verify` run covered. Fixed: c085e45's and eb9a063's.
- The reviewer's own timing of eb9a063 (baseline median 0.787 s, demo median 0.852 s, PASS) is recorded in
  section 8.

### Re-review of the demo change 2026-11-24 (same reviewer, on 80f767f)

- Verdict APPROVE. R1 to R5, R7 and R8 confirmed fixed by command in the reviewer's own clones (one with a space
  and parentheses in its path); R6 confirmed as accepted, and the test still fails when the README's median drifts.
  No new fault from the fixes: the reverse `xcopy` only lists, the move step never failed in about 25 compiles, and
  the output stayed byte-identical to the source launcher's on 8 commands.
- One nit, taken: `demo.sh` compares dates only, so a content edit that carries an older date (a date-preserving
  restore such as `cp -p` or an unzip) is not noticed; `demo.cmd` does notice it. The README said "added, removed
  or changed" and now says "added, removed or newer than the last compile".
- Not tested by the reviewer: the GitHub Actions run itself (the Ubuntu leg was approximated with MSYS `dash`), a
  real JDK older than 22, and a `move` blocked by another program holding a handle on `demo-sources-next`.

## Publish-readiness pass (2026-11-26)

- Run by an AI agent that wrote no module of this repo. The pass builds nothing new: it takes out of the repo what
  points at the build's private notes, hardens the workflow file and settles the findings left open for it, with no
  behaviour change. Nothing was pushed, no remote was added, no tag was moved and no history was rewritten.
- Decision ids such as R2-D28, R2-D35 and R2-D38, plan step numbers such as "plan step 9" or "section (d) step 11",
  ground rule numbers such as "plan ground rule 29", and "the plan" or "the module plan" refer to the build log, the
  plan and the module build plan, all kept outside this repo. The build spec, cited by section number throughout
  this file, is kept outside this repo too.
- Before any edit, at `1517c72`: `.\mvnw.cmd -B "-DargLine=-Xmx512m" verify` with `MAVEN_OPTS` `-Xmx512m` gave BUILD
  SUCCESS, `Tests run: 99, Failures: 0, Errors: 0, Skipped: 1`; `.\demo.cmd counts` gave 3247 counted lines in 65
  files (cap 3250); `.\demo.cmd` exited 0, and its output and `report/preflight.txt` were saved outside the repo for
  the comparison at the end.

### P1. The build plan is kept outside the repo (2026-11-26)

- `docs/BUILD_PLAN.md`, the module plan the build manager wrote in build step 2, was copied to a private store
  outside this repo from the committed blob (`git show HEAD:docs/BUILD_PLAN.md` at `1517c72`), with a header added
  above the copied text. `cmp` of the copied part against the blob found no difference. The file was then removed
  with `git rm`; `docs/` keeps `FIXTURES_AND_COVERAGE.md`. The plan stays in the git history; whether that history
  is rewritten before any push is for Alex to decide.
- Every reference to it was changed, 4 in this file: the oracle step's note that `PairedFixtureTest` is module 4 of
  the plan, the budgets under D7 and D11, and the `NOT_BUILT` rule under D10. Each now names the build plan, kept
  outside this repo, and its paragraph was rewrapped. The README, `docs/FIXTURES_AND_COVERAGE.md`, the evidence
  files and the code never named the file.

### P2. Wording that pointed at the private notes (2026-11-26)

- The publish wording check (the patterns typed on the command line only, never written into the repo) was run
  over every tracked file outside `schema/`. Apart from the build plan (P1) and the drill message (P3), it found
  these places, each changed here:
  1. R27 under "Review findings 2026-11-23" named the private notes as the place for its note. It now says the
     note went to Alex in the step report.
  2. R33 named the private notes store and the report kept in it. It now says the figure is in the build's
     private notes, kept outside this repo. The figure and the demo's output it quotes are unchanged.
  3. The "Left for the orchestrator" line at the end of the same section named that store and report too, in
     R33's and R27's brackets. It now names neither, and points at P6, which gives each item's state today.
  4. D16 said the cheat sheet lives in the private notes store. It now says the cheat sheet is kept outside this
     repo.
  5. D16's "First screen" bullet said where the four "What this shows" bullets took their words from. It now says
     they are worded as spec section 12 item 4 lists them, which is where the build took them from.
  6. The first line of `evidence/acceptance.txt` and of `evidence/timings.txt` named the round of the private
     plan. Each now reads "plan section (d) step 11" (or step 9), like the other plan references here.
  7. `evidence/acceptance.txt` criterion 26 gave the cheat sheet's full path in the private notes store, and
     listed the nine section names of spec section 13, two of which are the notes' own headings. It now says the
     cheat sheet exists outside this repo, at the path spec section 13 names, with the frontmatter of its store,
     an H1 and a Last updated line, and a heading for each of the nine items, and it names seven of them. The
     recorded result, PASS, is unchanged; the block is one line shorter.
- Every other match is an ordinary word and is left as it is. "applied" means a cut order or a reading put into
  effect ("the cut order is applied now", `oracle/NOTES.md` section 3), and in the demo's own output ("applied to a
  filing addressed to", from `TextReport.java` line 45 and pinned by `src/test/resources/demo-report.txt`), which
  must stay byte for byte. "plan" is the build plan or the plan kept outside this repo.
- A company-name check over every tracked file matched only one ESMA field name, which is part of the subject
  (CAF-021, field 38), in `catalogue/codes.csv` and `COVERAGE.md`. The code reads the first and writes the second
  from it, so neither is edited.
- Left as recorded: acceptance criterion 24, which checked that no cheat sheet file is tracked, and D16's last
  bullet, which records the same check. Each is still true.
- Kept, with Alex to decide: the role line of the README and the lead-in above it that marks it a draft, and the
  pom's group id `portfolio`, taken unchanged from the skeleton (B1). This pass leaves `pom.xml` as it is.

### P3. The drill test message names no missing file (2026-11-26)

- The `@Disabled` text of `InceptionDateTest`, the one skipped test, named Alex and pointed readers at a cheat
  sheet that is not in the repo. Only the string literal changed, to "A practice exercise left unimplemented on
  purpose.", split over the same two lines as before ("A practice exercise left " on line 16,
  `+ "unimplemented on purpose."` on line 17), so no counted line was added or removed. No other change: the
  Javadoc above it, which names CAF-011 and its two fixtures, and the test body are as they were, and CAF-011 is
  still `NOT_BUILT` in `catalogue/codes.csv`.
- `.\demo.cmd counts` after the edit printed the same bytes as before the pass (`fc /b`): 3247 counted lines in 65
  files, longest line 120 characters, largest class 149 lines, so the README numbers block and its drift test
  still hold. Free memory was read before the run.
- D10, which says the test is disabled with the message of spec section 11, and `evidence/acceptance.txt`
  criterion 1, which calls the skipped class the hand-written slot for CAF-011, record their own steps and are left
  as they are.

### P4. The workflow file pinned and hardened (2026-11-26)

- `.github/workflows/ci.yml` named each action by its movable major tag. No finding in this file asked for more, but
  a movable tag lets the action's owner change the code a run gets. So:
  1. Each `uses:` is pinned to the full 40-character commit id of the newest full release tag in the major version
     the file named, with that tag in a comment:
     `actions/checkout@d23441a48e516b6c34aea4fa41551a30e30af803 # v6.1.0`,
     `actions/setup-java@b6effb05e454b25005698d916606bdc6ffcbf961 # v5.7.0` and
     `actions/upload-artifact@b7c566a772e6b6bfb58ed0dc250532a479d7789f # v6.0.0`.
  2. The checkout step has `persist-credentials: false`, so its token is not left in the clone's git config.
  3. The `build` job has `timeout-minutes: 30`. The default is 360 minutes, so a hung build or demo would
     otherwise hold a runner for hours.
  4. The top-level `permissions:` block with `contents: read` was already there and is unchanged; no job needs
     more, upload-artifact included. The runner labels, the Temurin 25 setup, every `run` line and the upload's
     paths are unchanged.
- How the ids were found: `git ls-remote https://github.com/actions/<name> "refs/tags/v*"` for each action, run on
  2026-11-26. None of the three chosen tags has a peeled `^{}` line in that listing, so each is a lightweight tag
  and its id is the commit id. The moving major tags peel to the same commits: `v6` of checkout, `v5` of
  setup-java and `v6` of upload-artifact each list the same id as the pinned full tag.
- Newer major versions exist and were not taken, because a new major is a change to try on a first run, not a pin:
  checkout `v7.0.1`, setup-java `v6.3.0` and upload-artifact `v7.0.2` were the newest tags listed that day.
- The file is no longer the skeleton's blob, which B1, C1 and section 7 of `evidence/timings.txt` describe (spec
  section 3 asked for the CI file as in the skeleton). Each records the file as it was then and is left as
  recorded.
- The workflow has still never run. README Limits says so, and that line changes only after a first green run.

### P5. README Limits name the declined R20 (2026-11-26)

- R20 under "Review findings 2026-11-23" was declined, because neither fix fits in the lines left under the cap,
  and the README did not say so. Its Limits section now has one line more: there is no bound on what one file may
  use, so a very large invalid file can use a lot of memory and print one line per schema error. Markdown only: no
  code or test changed. The README tests (`ReadmeBlocksTest`, `ReadmeFirstScreenTest`) ran in the checks of P7.

### P6. The open items, restated with their state on 2026-11-26

Earlier entries leave items for the manager, for the orchestrator or for Alex, and the review findings section ends
on a list "left for the orchestrator". Their state after this pass:

1. R20, no bound on what one file may use: still declined in the code, for the reason R20 gives. README Limits now
   says so (P5).
2. R31, the pom's display name: done by "Orchestrator decision 2026-11-24: the pom's display name" above, commit
   `22b2e53`. The pom's `<name>` is `Fund Report Pre-flight`. That decision also closes B1's open item on the same
   name.
3. R33, the figure in the private notes: settled there, where the claim was corrected to the three published checks
   the demo prints for ESMA's AIF sample (R2-D42). Nothing in the repo changed for it.
4. R42, the wording of the verdict note after a schema failure and on manager files: unchanged. Spec section 5.4
   fixes that wording, no change to it is recorded, and the note reads as before.
5. R27's note, the author field of every commit: unchanged (B2). History is not rewritten, and no email address is
   written into the repo. Alex decides before any push.
6. R30's note to the acceptance checker: kept. `evidence/acceptance.txt` says the patterns run from the spec and
   are not written there, and this pass wrote none into the repo or into a commit message.
7. C1's open question, whether the demo time criterion is met: settled by "Orchestrator decision 2026-11-24: the
   demo runs from compiled classes" above and the re-timing in sections 8 and 9 of `evidence/timings.txt`, both
   PASS. The acceptance record keeps its FAIL, with the addendum under it.
8. The budget overruns that D7, D8, D9 and D10 left for the manager: settled at the size checkpoint, D11, where the
   cut order was applied. Every later step stayed under the hard cap of 3,250, which `StructureTest` enforces (3247
   now).
9. R6 of the demo review, the README timing figures that `ReadmeBlocksTest` does not check: still accepted, for the
   reason given there (3 counted lines are left under the cap).
10. CAF-011 is still the empty hand-written slot, with a disabled test (P3) and its two fixtures kept.
11. Not yet tested, as the re-review of the demo change says: a run of the workflow itself, a real JDK older than
    22, and a `move` blocked by another program.

For Alex to decide, none of them done here: the README role line and its draft lead-in; whether the git history is
rewritten or squashed before any push, since it still holds the build plan and the wording P2 and P3 changed, and
since commit ids in this file and the evidence would then break; a first run of the workflow, on a private copy
first, before the README Limits line about it changes; the pom's group id (P2); and whether ESMA's terms, as
`NOTICE.md` gives them, allow the schema, the samples and `catalogue/fields.csv` to be published with the code.

### P7. Checks after the pass (2026-11-26)

- Run in the repo after P1 to P6 were committed, one run at a time, `MAVEN_OPTS` `-Xmx512m`:
  1. `.\mvnw.cmd -B "-DargLine=-Xmx512m" clean verify`: BUILD SUCCESS, `Tests run: 99, Failures: 0, Errors: 0,
     Skipped: 1`, the same as before the pass. The skipped test is `InceptionDateTest`, and the Surefire report
     gives the P3 text as its reason. `StructureTest`, `ReadmeBlocksTest`, `ReadmeFirstScreenTest`,
     `AsciiSourceTest` and `AsciiOutputTest` passed.
  2. `.\demo.cmd`: exit 0. The `clean` had removed the compiled demo classes, so this run compiled them first. Its
     output equals the output saved before the pass, byte for byte (`fc /b`), and so does the report it writes,
     `report/preflight.txt`.
  3. `.\demo.cmd counts`: the same bytes as before the pass (`fc /b`), 3247 counted lines in 65 files (cap 3250).
- The publish wording check, a company-name check and a check for both dashes, with the patterns typed on the
  command line only, over every tracked file outside `schema/`: no match apart from the ordinary words P2 lists,
  the ESMA field name P2 names and the record of the removed file in P1. Every file this pass touched holds ASCII
  only. Each new commit message was read back with `git log --format=%B` and checked the same way.
- One P2 bullet was reworded in the commit that adds this entry, so that it no longer names the company in that
  ESMA field name; what it records is unchanged.
- `git remote -v` prints nothing. The repo has no tag, and none was added.
- Free memory was read before every Maven, demo and java run of this pass, against a floor of 1,536 MB: 2901, 2875
  and 2896 MB before the three runs before any edit, and 2839 MB before the P3 counts run. Before the checks above
  the first reading was 1485 MB, so the run waited; a reading two minutes later gave 2037 MB, then 2051, 1964 and
  2032 MB before the three runs. Every reading is in `C:\scratch\round4-memory.log`, outside the repo. A last
  `.\mvnw.cmd -B verify` ran after this entry was committed.

### P8. Publishing, and the first workflow run (2026-11-30)

- Alex decided on 2026-11-30 to publish the repo now and to learn it later. The README role line is confirmed as
  written and its draft lead-in is removed (commit ec87694). History, tags and the author email are left as they
  are; only `main` is pushed.
- ESMA's terms: its legal notice allows reproduction with the source acknowledged. `NOTICE.md` and the two
  `SOURCE.md` files already name ESMA as the source and say the repo is not endorsed by it.
- The repo went to GitHub as a private copy first. The workflow's first run passed on Windows and failed on Ubuntu:
  two tests in `MainTest` passed paths written with backslashes (`samples\demo\...` and `fixtures\base\...`), which
  Linux reads as one file name, so `check` and `validate` refused them with exit code 2. Both now build the path
  with `Path.of(...)`, which gives each system its own separator. No file under `src/main` changed.
- `.\mvnw.cmd -B verify` after the change: BUILD SUCCESS, `Tests run: 99, Failures: 0, Errors: 0, Skipped: 1`.
- The workflow then passed on both legs for that commit (6419223), and the repo was made public on 2026-11-30.
  The README line that said the workflow had not run now says so.
