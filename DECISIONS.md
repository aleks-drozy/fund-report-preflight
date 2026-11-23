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
