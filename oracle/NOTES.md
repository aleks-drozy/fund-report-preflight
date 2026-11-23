# Oracle notes: paired fixtures for the 26 codes

These notes give, for every fixture under `fixtures/codes`, the edit made to the base filing, the control
text relied on (paraphrased), and the arithmetic or date reasoning behind its rows in `fixtures/codes/expected.csv`.
Sources used: `catalogue/codes.csv` (summary column), `catalogue/fields.csv` (paths), the two CBI error lists, the
XSD v1.2 files, and the base filings. ESMA field guide prose is not relied on (see the brief, section 1); the guide
was used only for field IDs, element names and types.

Totals: 58 XML files (51 fund files, 7 manager files), 60 rows in `expected.csv`, 1 row in `catalogue/cofire.csv`.

## 1. Path shorthand

Paths start at the record element (`AIFRecordInfo` or `AIFMRecordInfo`), as in `catalogue/fields.csv`.

- `PI` = `AIFCompleteDescription/AIFPrincipalInfo`
- `RP` = `AIFCompleteDescription/AIFIndividualInfo/RiskProfile`
- `CRP` = `RP/CounterpartyRiskProfile`
- `LRP` = `RP/LiquidityRiskProfile`

## 2. Base values (both base filings trigger none of the 26 codes)

| Item | Base value | Arithmetic |
|---|---|---|
| Fields 6, 7, 8, 9 (both files) | 2025-10-01, 2025-12-31, Q4, 2025 | start is a quarter start in 2025; end 31 Dec is the Q4 limit and after the start |
| Field 24 | TEST00FICTIONAL00131 | MOD 97 = 1 (section 4) |
| Field 46 | TEST00FICTIONAL00228 | MOD 97 = 1 |
| Field 101 (rank 1 principal exposure) | TEST00FICTIONAL00325 | MOD 97 = 1 |
| CCP LEI (not a field of any of the 26 codes) | TEST00FICTIONAL00422 | MOD 97 = 1 |
| Field 22 (manager file) | TEST00FICTIONAL00519 | MOD 97 = 1 |
| Fields 25, 35, 68 | XXFICTION018, XXFICTION026, XXFICTION034 | check digits 8, 6, 4 are right (section 4) |
| Field 60 | hedge fund 60, real estate 40 | 60 + 40 = 100 |
| Fields 78 to 85 | 0, 10, 10, 60, 0, 20, 0, 0 | sum 100 |
| Fields 86 to 93 | 0, 10, 10, 60, 0, 20, 0, 0 | sum 100 |
| Fields 119, 120 | 100, 0 | sum 100 |
| Fields 148, 149 | 80, 20 | sum 100 |
| Fields 150, 151 | 60, 40 | sum 100 |
| Fields 178 to 184 | 30, 20, 20, 10, 10, 5, 5 | sum 100 |
| Fields 186 to 192 | 10, 20, 30, 20, 10, 5, 5 | sum 100 |
| Fields 211 to 217 | 40, 30, 10, 10, 5, 5, 0 | sum 100 |
| Field 76 by rank 1 to 5 | 5000000, 3000000, none, none, none | falls with rank |
| Field 108 by rank 1 to 5 | 5000000, 3000000, none, none, none | falls with rank |
| Field 117 by rank 1 to 3 | 6000000, 2000000, none | falls with rank |
| Field 165 by rank 1 to 5 | 10, 5, none, none, none | falls with rank |
| Field 171 by rank 1 to 5 | 8, 4, none, none, none | falls with rank |

## 3. Readings applied where the source leaves a point open

Each reading is applied the same way in every fixture.

- R1. Exact sums. For CAF-039, CAF-057, CAF-058, CAF-109, CAF-111, CAF-128, CAF-129 and CAF-133 the total must equal
  100 exactly at the reported precision, because no tolerance is published (summary column). So 99.99, 99.5 and
  100.01 are findings.
- R2. Missing fields. A field of a SUM group that is absent counts as 0; a group with none of its fields present is
  not checked (summary column). In XSD v1.2 the fields 78 to 85, 119 and 120 are required, so only the optional
  groups can be tested this way: 86 to 93 (whole `AUMGeographicalFocus` block is optional), 148 to 151 (each rate
  and each block optional), 211 to 217 (whole `FinancingLiquidityProfile` block optional).
- R3. CAF-084 target. The total of fields 119 and 120 must be exactly 0 or exactly 100 (control text names both
  targets; no tolerance).
- R4. CAF-204 bounds. The control raises the code when the total is below 99 or above 101, so 99 and 101 themselves
  are not findings (inclusive band). CAF-204 does not replace CAF-133: both are evaluated on every file.
- R5. RANK. Within one list, take the items that carry a value, in rank order; each value must be at most the value
  of the nearest higher-ranked item that carries a value. Equal values are allowed. An item without a value is left
  out of the chain; it is not treated as 0 and it does not break the chain. Fields 165 and 171 are two separate
  lists and are never compared with each other.
- R6. Start date. For Q1 to Q4 any of the four quarter starts is allowed, not only the start of the named quarter;
  for H1 and H2 either half-year start is allowed; for Y1 only 1 January. The control lists the allowed values per
  frequency, not per period, and the summary says the same. For X1 and X2 the control names no allowed start, so only
  the year is checked (summary column). Field guide prose about start days is not relied on.
- R7. End date. The year the end date must match is the reporting year (field 9), the same year the start-date
  control names; this agrees with the summary and with case B18 (start in 2024, end in 2025, reporting year 2025:
  CAF-003 only). An end date equal to the start date is a finding (control says the end must be greater than the
  start). For X1 and X2 the control names no limit, so only the year and the order are checked (summary column). No
  fixture places an X1 end date after 30 September, so no expected row depends on whether X1 would be capped there.
- R8. LEI check digits. ISO 7064 MOD 97-10 over all 20 characters, letters mapped A=10 to Z=35 and digits kept; the
  LEI is right when the number mod 97 equals 1. The control names only ISO 7064; MOD 97-10 is the summary's inference.
  Any lower-case letter is reported even when the digits work out after mapping the letter (summary assumption, case
  B17); this applies to CAM-007 as well as the three CAF LEI codes, because its summary carries the same assumption.
- R9. ISIN check digit. Letters of the first 11 characters mapped A=10 to Z=35, then the modulus 10 double-add-double
  method over the resulting digit string from the right, doubling the rightmost digit; check digit = (10 - sum mod
  10) mod 10. The country prefix is not checked (summary column), so the `XX` prefix plays no part.
- R10. Field identity is the path in `catalogue/fields.csv`. An `EntityIdentificationLEI` outside the paths of fields
  24, 46 and 101 (for example the CCP LEI under `CRP/CCPExposures/CCPExposure/CCPIdentification`) is read by none of
  the 26 codes.
- R11. Field 60 is summed over every `StrategyNAVRate` in every strategy block of every type listed in
  `catalogue/fields.csv`. Negative values are allowed by the XSD type `SignedRate15p2Type` and enter the sum with
  their sign; the same holds for fields 78 to 85.
- R12. `cofire.csv`: a field ID is compared within one file kind. The fund list and the manager list number their
  fields against different field guides, so ID 6 in the fund list and ID 6 in the manager list are different
  fields, and a fund code and a manager code can never fire on the same file. The two cross-kind matches (CAF-003
  with CAM-002 on ID 6, CAF-004 with CAM-003 on ID 7) are therefore not rows. Within the fund list only CAF-133 and
  CAF-204 share IDs (211 to 217); within the manager list no two codes share an ID.
- R13. Edits that are not the case's own field: where a case needs another field changed to keep the item coherent,
  the smallest such change was made and is listed. In the two CAF-118 gap fixtures the `CounterpartyExposureFlag` of
  ranks 2 and 3 was set to match whether a rate is present; no code among the 26 reads that flag.

## 4. Check digit arithmetic

LEI, piecewise MOD 97 for TEST00FICTIONAL00131. Mapping T=29, E=14, S=28, F=15, I=18, C=12, O=24, N=23, A=10,
L=21 gives the 33-digit number 291428290015181229182423102100131.

- 291428290 mod 97 = 35 (97 x 3004415 = 291428255; 291428290 - 291428255 = 35)
- 350151812 mod 97 = 48
- 482918242 mod 97 = 56
- 563102100 mod 97 = 28
- 28131 mod 97 = 1 (97 x 290 = 28130)

The five base LEIs differ only in character 18 (1 to 5) and in the two check digits, so their last three
characters are 131, 228, 325, 422 and 519 and their digit strings agree on the first 30 digits. The piecewise steps
therefore reach remainder 28 before the last chunk for every one, and the last chunks 28131, 28228, 28325, 28422,
28519 equal 97 x 290 + 1, 97 x 291 + 1, 97 x 292 + 1, 97 x 293 + 1 and 97 x 294 + 1, so each gives remainder 1. Changing the last digit by +1 adds 1 to the number, giving remainder 2;
changing it by -1 subtracts 1, giving remainder 0. Either way the remainder is not 1.

ISIN, XXFICTION01 + check digit. X=33, F=15, I=18, C=12, T=29, O=24, N=23 gives 33331518122918242301. From the
right, doubling every second digit starting with the rightmost: 1->2, 0, 3->6, 2, 4->8, 2, 8->16->7, 1, 9->18->9, 2,
2->4, 1, 8->16->7, 1, 5->10->1, 1, 3->6, 3, 3->6, 3. Sum = 72, check digit (10 - 2) mod 10 = 8, so XXFICTION018 is
right. For XXFICTION02 and XXFICTION03 only the rightmost digit changes (doubled: 4 and 6 instead of 2), sums 74 and
76, check digits 6 and 4: XXFICTION026 and XXFICTION034 are right. A last digit of 9, 7 or 5 in place of 8, 6 or 4
is therefore wrong.

## 5. Control texts relied on (paraphrased)

- CAF-003 and CAM-002 (field 6): for quarterly types the start must be one of 1 Jan, 1 Apr, 1 Jul, 1 Oct; for
  half-yearly types one of 1 Jan, 1 Jul; for the yearly type 1 Jan; and the start must fall in the reporting year.
- CAF-004 and CAM-003 (field 7): the end must not be later than the closing day of the period that the type and the
  reporting year describe (31 Mar for Q1, 30 Jun for Q2 and H1, 30 Sep for Q3, 31 Dec for Q4, H2 and Y1); it must
  be strictly later than the start; and it must be in the same year.
- CAF-013, CAF-028, CAF-065, CAM-007 (fields 24, 46, 101, 22): the two final check digits of the LEI must be right
  under ISO 7064.
- CAF-014, CAF-017, CAF-044 (fields 25, 35, 68): the final check digit of the ISIN must be right.
- CAF-039 (field 60): all reported strategy NAV percentages together should make 100.
- CAF-055, CAF-072, CAF-083, CAF-118, CAF-124 (fields 76, 108, 117, 165, 171): values must agree with the ranks,
  the first-ranked value being at least the second-ranked one, and so on.
- CAF-057 (78 to 85): the regional NAV percentages together should make 100.
- CAF-058 (86 to 93): the regional AuM percentages together should make 100.
- CAF-084 (119, 120): professional plus retail should make 100 or 0, and both are given as 0 when nothing is known.
- CAF-109 (148, 149) and CAF-111 (150, 151): regulated exchange plus OTC should make 100, for securities and for
  derivatives respectively.
- CAF-128 (178 to 184) and CAF-129 (186 to 192): the portfolio and investor liquidity buckets should make 100.
- CAF-133 (211 to 217): the financing liquidity buckets should make 100 (published as a warning).
- CAF-204 (211 to 217): raised when the same buckets total less than 99 or more than 101.

## 6. Fixtures

Each entry: edit (field ID, path, old value -> new value), then the reasoning. "Others" names the codes that read
the edited fields or are otherwise close and states why they do not fire. Every code not named reads none of the
edited fields and keeps its base result (no finding).

### CAF-003 (fund file, field 6)

**CAF-003/fail-01.xml** (case B18). Field 6, `ReportingPeriodStartDate`: 2025-10-01 -> 2024-10-01.
1 Oct is a quarter start, but the year 2024 differs from the reporting year 2025, so CAF-003 fires. Others: CAF-004,
end 2025-12-31 is in 2025, later than 2024-10-01, and not after 2025-12-31 (Q4), so no finding (R7).
Rows: CAF-003 `6`.

**CAF-003/fail-02.xml**. Field 6: 2025-10-01 -> 2025-10-15. For Q4 the start must be 01-01, 04-01, 07-01 or
10-01; 10-15 is none of them, so CAF-003 fires. Others: CAF-004, end 2025-12-31 is later than 2025-10-15, in 2025,
not after 31 Dec. Rows: CAF-003 `6`.

**CAF-003/fail-03.xml**. Field 8, `ReportingPeriodType`: Q4 -> H2; field 6: 2025-10-01 -> 2025-04-01. For H2 the
start must be 01-01 or 07-01; 04-01 is a quarter start but not a half-year start, so CAF-003 fires. Others: CAF-004,
end 2025-12-31 is not after the H2 limit 31 Dec, later than the start, in 2025. Rows: CAF-003 `6`.

**CAF-003/pass-01.xml** (case B5). Field 8: Q4 -> Q2; field 6: 2025-10-01 -> 2025-01-01; field 7,
`ReportingPeriodEndDate`: 2025-12-31 -> 2025-06-30. For Q2 any quarter start is allowed (R6); 01-01 is one, year
2025 matches. CAF-004: 30 Jun is not after the Q2 limit 30 Jun, later than 1 Jan, in 2025. Rows: `none`.

**CAF-003/pass-02.xml** (case B6). Field 8: Q4 -> H2; field 6: 2025-10-01 -> 2025-01-01; end stays 2025-12-31.
For H2 either half-year start is allowed (R6); 01-01 is one, year matches. CAF-004: 31 Dec is the H2 limit, later
than the start, in 2025. Rows: `none`.

**CAF-003/pass-03.xml**. Field 8: Q4 -> X1; field 6: 2025-10-01 -> 2025-02-15; field 7: 2025-12-31 -> 2025-09-30.
The control names no allowed start for X1, so only the year is checked (R6): 2025 matches. CAF-004: for X1 only year
and order (R7): 2025-09-30 is in 2025 and later than 2025-02-15. Rows: `none`.

### CAF-004 (fund file, field 7)

**CAF-004/fail-01.xml** (case B16). Field 7: 2025-12-31 -> 2025-10-01. The end equals the start 2025-10-01, and
the control requires the end to be strictly later, so CAF-004 fires. Others: CAF-003, start unchanged. Rows:
CAF-004 `7`.

**CAF-004/fail-02.xml** (case B19). Field 8: Q4 -> Q3; field 6: 2025-10-01 -> 2025-07-01; field 7: 2025-12-31 ->
2025-10-31. The Q3 limit for 2025 is 2025-09-30; 2025-10-31 is 31 days after it, so CAF-004 fires. The end is in
2025 and later than the start, so only the period limit is broken. Others: CAF-003, 07-01 is a quarter start and in
2025. Rows: CAF-004 `7`.

**CAF-004/fail-03.xml**. Field 7: 2025-12-31 -> 2025-09-30. The end is one day before the start 2025-10-01, so the
order condition fails and CAF-004 fires. Others: CAF-003, start unchanged. Rows: CAF-004 `7`.

**CAF-004/fail-04.xml**. Field 8: Q4 -> X2; field 6: 2025-10-01 -> 2025-04-01; field 7: 2025-12-31 -> 2026-03-31.
For X2 the year and the order are checked (R7); the end year 2026 differs from the reporting year 2025, so CAF-004
fires. Others: CAF-003, X2 start checked for year only, 2025 matches. Rows: CAF-004 `7`.

**CAF-004/pass-01.xml** (case B7). Field 7: 2025-12-31 -> 2025-11-30. 30 Nov is before the Q4 limit 31 Dec, later
than the start 1 Oct, in 2025. An end before the period limit is allowed by the control (less or equal). Rows:
`none`.

### CAF-013 (fund file, field 24, `PI/AIFIdentification/AIFIdentifierLEI`)

**CAF-013/fail-01.xml** (case B17). Field 24: TEST00FICTIONAL00131 -> test00fictional00131. Mapping letters without
regard to case gives the same number as the base, remainder 1, so the digits work out; the LEI has lower-case
letters, which R8 reports. Rows: CAF-013 `24`.

**CAF-013/fail-02.xml**. Field 24: TEST00FICTIONAL00131 -> TEST00FICTIONAL00132. Last chunk 28132 = 97 x 290 + 2,
remainder 2, not 1. Rows: CAF-013 `24`.

### CAF-014 (fund file, field 25, `PI/AIFIdentification/AIFIdentifierISIN`)

**CAF-014/fail-01.xml**. Field 25: XXFICTION018 -> XXFICTION019. Right check digit is 8 (section 4); 9 is wrong.
Rows: CAF-014 `25`.

### CAF-017 (fund file, field 35, `PI/ShareClassIdentification/ShareClassIdentifier/ShareClassIdentifierISIN`)

**CAF-017/fail-01.xml**. Field 35: XXFICTION026 -> XXFICTION027. Right check digit is 6; 7 is wrong. Rows:
CAF-017 `35`.

### CAF-028 (fund file, field 46, `PI/AIFDescription/PrimeBrokers/PrimeBrokerIdentification/EntityIdentificationLEI`)

**CAF-028/fail-01.xml**. Field 46: TEST00FICTIONAL00228 -> TEST00FICTIONAL00229. Last chunk 28229 = 97 x 291 + 2,
remainder 2. Rows: CAF-028 `46`.

**CAF-028/pass-01.xml** (case B11). CCP LEI at `CRP/CCPExposures/CCPExposure/CCPIdentification/EntityIdentificationLEI`
(not field 24, 46 or 101): TEST00FICTIONAL00422 -> TEST00FICTIONAL00423. Remainder 28423 - 97 x 293 = 2, so the
check digits are wrong, but no code among the 26 reads this path (R10). Fields 24, 46 and 101 are unchanged. Rows:
`none`.

### CAF-039 (fund file, field 60, `PI/AIFDescription/<type>InvestmentStrategies/<type>Strategy/StrategyNAVRate`)

**CAF-039/fail-01.xml**. Field 60 in the hedge fund block: 60 -> 50. Sum 50 + 40 = 90, not 100. Rows: CAF-039 `60`.

**CAF-039/fail-02.xml**. Field 60 in the hedge fund block: 60 -> 60.01. Sum 60.01 + 40 = 100.01, not exactly 100
(R1). Rows: CAF-039 `60`.

**CAF-039/pass-01.xml**. Field 60 in the hedge fund block: 60 -> 120; field 60 in the real estate block: 40 -> -20.
Sum 120 + (-20) = 100 (R11). Rows: `none`.

### CAF-044 (fund file, field 68, `PI/MainInstrumentsTraded/MainInstrumentTraded/ISINInstrumentIdentification`)

**CAF-044/fail-01.xml**. Field 68 (rank 1): XXFICTION034 -> XXFICTION035. Right check digit is 4; 5 is wrong. Rows:
CAF-044 `68`.

### CAF-055 (fund file, field 76, `PI/MainInstrumentsTraded/MainInstrumentTraded/PositionValue`)

**CAF-055/fail-01.xml**. Field 76 at rank 2: 3000000 -> 6000000. Rank 2 value 6000000 is above rank 1 value
5000000, so the values rise with rank. Others: CAF-072 reads field 108, unchanged. Rows: CAF-055 `76`.

**CAF-055/pass-01.xml** (case B9). Field 76 at rank 2: 3000000 -> 5000000. Ranks 1 and 2 are both 5000000; equal
values are allowed (R5); ranks 3 to 5 carry no value. Rows: `none`.

### CAF-057 (fund file, fields 78 to 85, `PI/NAVGeographicalFocus/*NAVRate`)

**CAF-057/fail-01.xml** (case B12). Field 79 `AsiaPacificNAVRate`: 10 -> 33.33; field 80 `EuropeNAVRate`: 10 -> 0;
field 81 `EEANAVRate`: 60 -> 33.33; field 83 `NorthAmericaNAVRate`: 20 -> 33.33. Fields 78, 82, 84, 85 stay 0.
Sum 0 + 33.33 + 0 + 33.33 + 0 + 33.33 + 0 + 0 = 99.99, not exactly 100 (R1). Rows: CAF-057 `78-85`.

**CAF-057/pass-01.xml** (case B1). As fail-01 but field 83: 20 -> 33.34. Sum 33.33 + 33.33 + 33.34 = 100.00, the
other five fields 0. Rows: `none`.

**CAF-057/pass-02.xml**. Field 80 `EuropeNAVRate`: 10 -> 20; field 84 `SouthAmericaNAVRate`: 0 -> -10. Sum
0 + 10 + 20 + 60 + 0 + 20 + (-10) + 0 = 100 (R11). Rows: `none`.

### CAF-058 (fund file, fields 86 to 93, `PI/AUMGeographicalFocus/*AUMRate`)

**CAF-058/fail-01.xml**. Field 89 `EEAAUMRate`: 60 -> 50. Sum 0 + 10 + 10 + 50 + 0 + 20 + 0 + 0 = 90. Rows:
CAF-058 `86-93`.

**CAF-058/pass-01.xml**. Block `PI/AUMGeographicalFocus` removed (all of fields 86 to 93, base values listed in
section 2 -> absent; the block is optional in the XSD). No field of the group is present, so the group is not checked
(R2). Others: CAF-057 reads fields 78 to 85, unchanged (sum 100). Rows: `none`.

### CAF-065 (fund file, field 101, `PI/PrincipalExposures/PrincipalExposure/CounterpartyIdentification/EntityIdentificationLEI`)

**CAF-065/fail-01.xml**. Field 101 (rank 1): TEST00FICTIONAL00325 -> TEST00FICTIONAL00326. Last chunk 28326 =
97 x 292 + 2, remainder 2. Rows: CAF-065 `101`.

### CAF-072 (fund file, field 108, `PI/MostImportantConcentration/PortfolioConcentrations/PortfolioConcentration/AggregatedValueAmount`)

**CAF-072/fail-01.xml**. Field 108 at rank 2: 3000000 -> 6000000, above rank 1 value 5000000. Others: CAF-083 reads
field 117 (principal markets), unchanged. Rows: CAF-072 `108`.

### CAF-083 (fund file, field 117, `PI/MostImportantConcentration/AIFPrincipalMarkets/AIFPrincipalMarket/AggregatedValueAmount`)

**CAF-083/fail-01.xml**. Field 117 at rank 2: 2000000 -> 7000000, above rank 1 value 6000000. Others: CAF-072 reads
field 108, unchanged. Rows: CAF-083 `117`.

### CAF-084 (fund file, fields 119 and 120, `PI/MostImportantConcentration/InvestorConcentration`)

**CAF-084/fail-01.xml** (case B15). Field 119 `ProfessionalInvestorConcentrationRate`: 100 -> 60. Sum 60 + 0 = 60,
strictly between 0 and 100, neither target (R3). Rows: CAF-084 `119-120`.

**CAF-084/fail-02.xml**. Field 120 `RetailInvestorConcentrationRate`: 0 -> 0.01. Sum 100 + 0.01 = 100.01, neither
0 nor 100 exactly (R3). Rows: CAF-084 `119-120`.

**CAF-084/pass-01.xml** (case B2). Field 119: 100 -> 0; field 120 stays 0. Sum 0, one of the two targets. Rows:
`none`.

### CAF-109 (fund file, fields 148 and 149, `CRP/TradingClearingMechanism/TradedSecurities`)

**CAF-109/fail-01.xml**. Field 148 `RegulatedMarketRate`: 80 -> 70. Sum 70 + 20 = 90. Others: CAF-111 reads the
derivatives rates (60 + 40 = 100), unchanged. Rows: CAF-109 `148-149`.

**CAF-109/fail-02.xml**. Field 149 `OTCRate` (20) removed; the element is optional in the XSD. Field 148 is still
present, so the group is checked and the missing field counts as 0 (R2): 80 + 0 = 80. Rows: CAF-109 `148-149`.

### CAF-111 (fund file, fields 150 and 151, `CRP/TradingClearingMechanism/TradedDerivatives`)

**CAF-111/fail-01.xml**. Field 150 `RegulatedMarketRate`: 60 -> 50. Sum 50 + 40 = 90. Others: CAF-109 reads the
securities rates, unchanged. Rows: CAF-111 `150-151`.

**CAF-111/pass-01.xml**. Block `CRP/TradingClearingMechanism/TradedDerivatives` removed (fields 150 = 60 and
151 = 40 -> absent; the block is optional in the XSD). No field of the group is present, so it is not checked (R2).
Others: CAF-109, securities block unchanged (sum 100). Rows: `none`.

### CAF-118 (fund file, field 165, `CRP/FundToCounterpartyExposures/FundToCounterpartyExposure/CounterpartyTotalExposureRate`)

**CAF-118/fail-01.xml**. Field 165 at rank 2: 5 -> 15, above rank 1 value 10. Others: CAF-124 reads field 171,
unchanged. Rows: CAF-118 `165`.

**CAF-118/fail-02.xml**. Field 165 at rank 2: 5 -> absent (rank 2 flag true -> false); field 165 at rank 3: absent
-> 12 (rank 3 flag false -> true) (R13). Valued items in rank order: rank 1 = 10, rank 3 = 12. Rank 2 is left out of
the chain (R5), so rank 3 is compared with rank 1: 12 > 10, the values rise. Rows: CAF-118 `165`.

**CAF-118/pass-01.xml**. Same structure as fail-02 with rank 3 = 8. Valued items: rank 1 = 10, rank 3 = 8; 8 <= 10.
The missing rank 2 is not treated as 0, so there is no comparison of 8 with 0 (R5). Rows: `none`.

### CAF-124 (fund file, field 171, `CRP/CounterpartyToFundExposures/CounterpartyToFundExposure/CounterpartyTotalExposureRate`)

**CAF-124/fail-01.xml**. Field 171 at rank 2: 4 -> 12, above rank 1 value 8. Others: CAF-118 reads field 165,
unchanged. Rows: CAF-124 `171`.

**CAF-124/pass-01.xml** (case B10). Field 171 at rank 1: 8 -> 4.5. List 171 is 4.5, 4 (falls); list 165 is 10, 5
(falls). Field 165 rank 2 (5) is above field 171 rank 1 (4.5), but the two lists are separate (R5). Rows: `none`.

### CAF-128 (fund file, fields 178 to 184, `LRP/PortfolioLiquidityProfile`)

**CAF-128/fail-01.xml**. Field 178 `PortfolioLiquidityInDays0to1Rate`: 30 -> 25. Sum 25 + 20 + 20 + 10 + 10 + 5 + 5
= 95. Rows: CAF-128 `178-184`.

### CAF-129 (fund file, fields 186 to 192, `LRP/InvestorLiquidityProfile`)

**CAF-129/fail-01.xml**. Field 186 `InvestorLiquidityInDays0to1Rate`: 10 -> 15. Sum 15 + 20 + 30 + 20 + 10 + 5 + 5
= 105. Rows: CAF-129 `186-192`.

### CAF-133 (fund file, fields 211 to 217, `LRP/FinancingLiquidityProfile`)

**CAF-133/fail-01.xml** (case B13). Field 216 `TotalFinancingInDays181to365Rate`: 5 -> 4.5. Sum 40 + 30 + 10 + 10 +
5 + 4.5 + 0 = 99.5. CAF-133: not exactly 100 (R1), fires. CAF-204: 99 <= 99.5 <= 101, no finding (R4). Rows:
CAF-133 `211-217`.

**CAF-133/pass-01.xml**. Block `LRP/FinancingLiquidityProfile` removed (field 211 to 217 values 40, 30, 10, 10, 5,
5, 0 and the financing amount -> absent; the block is optional in the XSD). No field of the group is present, so
neither CAF-133 nor CAF-204 checks it (R2). Rows: `none`.

### CAF-204 (fund file, fields 211 to 217, `LRP/FinancingLiquidityProfile`)

**CAF-204/fail-01.xml** (case B14). Field 216: 5 -> 3. Sum 40 + 30 + 10 + 10 + 5 + 3 + 0 = 98. CAF-204: 98 < 99,
fires. CAF-133: 98 is not 100, fires. Rows: CAF-133 `211-217`, CAF-204 `211-217` (pair listed in `cofire.csv`).

**CAF-204/fail-02.xml**. Field 217 `TotalFinancingInDays365MoreRate`: 0 -> 1.5. Sum 100 + 1.5 = 101.5. CAF-204:
101.5 > 101, fires. CAF-133: not 100, fires. Rows: CAF-133 `211-217`, CAF-204 `211-217`.

**CAF-204/pass-01.xml** (case B3). Field 216: 5 -> 4. Sum 40 + 30 + 10 + 10 + 5 + 4 + 0 = 99. CAF-204: 99 is not
below 99, no finding (R4). CAF-133: 99 is not 100, fires. Rows: CAF-133 `211-217`.

**CAF-204/pass-02.xml** (case B4). Field 217: 0 -> 1. Sum 100 + 1 = 101. CAF-204: 101 is not above 101, no finding.
CAF-133: 101 is not 100, fires. Rows: CAF-133 `211-217`.

### CAM-002 (manager file, field 6)

**CAM-002/fail-01.xml**. Field 6: 2025-10-01 -> 2025-10-02. Not one of the four quarter starts, so CAM-002 fires.
Others: CAM-003, end 2025-12-31 later than the start, in 2025, not after 31 Dec. Rows: CAM-002 `6`.

**CAM-002/fail-02.xml**. Field 6: 2025-10-01 -> 2024-10-01. Quarter start, but year 2024 is not the reporting year
2025, so CAM-002 fires. Others: CAM-003, end 2025-12-31 is in the reporting year 2025 and later than the start (R7).
Rows: CAM-002 `6`.

**CAM-002/pass-01.xml** (case B8). Field 8: Q4 -> Q2; field 6: 2025-10-01 -> 2025-01-01; field 7: 2025-12-31 ->
2025-06-30. 01-01 is a quarter start (R6) in 2025. CAM-003: 30 Jun is the Q2 limit, later than 1 Jan, in 2025. Rows:
`none`.

### CAM-003 (manager file, field 7)

**CAM-003/fail-01.xml**. Field 7: 2025-12-31 -> 2025-09-30. One day before the start 2025-10-01, so the order
condition fails. Others: CAM-002, start unchanged. Rows: CAM-003 `7`.

**CAM-003/fail-02.xml**. Field 8: Q4 -> Q3; field 6: 2025-10-01 -> 2025-07-01; field 7: 2025-12-31 -> 2025-10-31.
The Q3 limit is 2025-09-30; 2025-10-31 is after it. Others: CAM-002, 07-01 is a quarter start in 2025. Rows: CAM-003
`7`.

### CAM-007 (manager file, field 22, `AIFMCompleteDescription/AIFMIdentifier/AIFMIdentifierLEI`)

**CAM-007/fail-01.xml**. Field 22: TEST00FICTIONAL00519 -> TEST00FICTIONAL00518. Last chunk 28518 = 97 x 294,
remainder 0, not 1. Rows: CAM-007 `22`.

**CAM-007/fail-02.xml**. Field 22: TEST00FICTIONAL00519 -> test00fictional00519. Digits work out after mapping
(remainder 1) but the LEI has lower-case letters (R8). Rows: CAM-007 `22`.

## 7. Required cases

| Case | File | Rows |
|---|---|---|
| B1 | CAF-057/pass-01.xml | none |
| B2 | CAF-084/pass-01.xml | none |
| B3 | CAF-204/pass-01.xml | CAF-133 211-217 |
| B4 | CAF-204/pass-02.xml | CAF-133 211-217 |
| B5 | CAF-003/pass-01.xml | none |
| B6 | CAF-003/pass-02.xml | none |
| B7 | CAF-004/pass-01.xml | none |
| B8 | CAM-002/pass-01.xml | none |
| B9 | CAF-055/pass-01.xml | none |
| B10 | CAF-124/pass-01.xml | none |
| B11 | CAF-028/pass-01.xml | none |
| B12 | CAF-057/fail-01.xml | CAF-057 78-85 |
| B13 | CAF-133/fail-01.xml | CAF-133 211-217 |
| B14 | CAF-204/fail-01.xml | CAF-133 211-217, CAF-204 211-217 |
| B15 | CAF-084/fail-01.xml | CAF-084 119-120 |
| B16 | CAF-004/fail-01.xml | CAF-004 7 |
| B17 | CAF-013/fail-01.xml | CAF-013 24 |
| B18 | CAF-003/fail-01.xml | CAF-003 6 |
| B19 | CAF-004/fail-02.xml | CAF-004 7 |

Coverage: every one of the 26 codes has at least one fail fixture (40 fail files, 18 pass files). Each group code
has a fail fixture naming its group range.

## 8. cofire.csv

Field IDs per code, from the Id column of the two CBI lists: CAF-003 6; CAF-004 7; CAF-013 24; CAF-014 25; CAF-017
35; CAF-028 46; CAF-039 60; CAF-044 68; CAF-055 76; CAF-057 78 to 85; CAF-058 86 to 93; CAF-065 101; CAF-072 108;
CAF-083 117; CAF-084 119, 120; CAF-109 148, 149; CAF-111 150, 151; CAF-118 165; CAF-124 171; CAF-128 178 to 184;
CAF-129 186 to 192; CAF-133 211 to 217; CAF-204 211 to 217; CAM-002 6; CAM-003 7; CAM-007 22. Within one file kind
the only shared IDs are 211 to 217 (CAF-133 and CAF-204), giving the single row `CAF-133,CAF-204,211-217`. The
cross-kind matches on IDs 6 and 7 are left out under R12.

## Disagreements

None found. Points that were close but are not disagreements:

- CAF-004 and CAM-003: the control's "same year" does not say same as what; the summary says the reporting year.
  Read as the reporting year (R7), which the control's start-date sibling also uses and case B18 confirms.
- CAF-003, CAF-004, CAM-002, CAM-003 for X1 and X2: the control lists no allowed start and no end limit for these
  types, so the summary's year-only (start) and year-and-order (end) checks fill a gap rather than contradict it.
- LEI codes: the control names ISO 7064 and says nothing about letter case; MOD 97-10 and the lower-case finding
  come from the summary and the brief.
- CAF-204 severity is None in the CBI list and in `codes.csv`; CAF-133 is a Warning in both. No conflict.

## XSD check

Every one of the 58 XML files under `fixtures/codes` was validated against XSD v1.2 (`AIFMD_DATAIF_V1.2.xsd` for
fund files, `AIFMD_DATMAN_V1.2.xsd` for manager files, each including the data types file) with a small
`javax.xml.validation` program under `scratch/` on JDK 26.0.1: secure processing on, external DTD access off,
schema loading limited to local files (needed for the include), and no external access at all for the instance
files. Result: 58 checked, 0 problems. The same program also checked that each file is ASCII with LF line endings,
has the XML declaration on line 1 and the synthetic-fixture comment on line 2, keeps the FICTIONAL LEI and ISIN
labels and prefixes and the FICTIONAL names, and is at most 15,647 bytes (largest 13,607 bytes). The program was
also run on three deliberately broken copies (negative position value, three decimals in a percentage, an unknown
element), each of which it reported.

The sums, rank orders, check digits and date tests above were recomputed for every fixture by a helper under
`scratch/` that applies readings R1 to R11; its results matched every row of `expected.csv` (58 fixtures, 0
differences). The fixtures were produced from the base filings by exact text replacement, each replaced text
occurring exactly once in the base, so a diff against the base shows only the edits listed here.
