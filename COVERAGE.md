# Coverage

FUND REPORT PRE-FLIGHT | AIFMD Annex IV XML, ESMA XSD v1.2 | offline, submits nothing | not affiliated with ESMA or the Central Bank of Ireland, not a compliance tool

21 of 183 published codes checked in full, 0 in part, 0 enforced by the ESMA schema (each shown by a fixture), 162 not checked (34 of them need reference data held by the regulator)

| Code | File kind | Field IDs | Severity | Status | Reason | Summary |
|---|---|---|---|---|---|---|
| CAF-002 | AIF | 5 | Warning | NOT CHECKED | NOT_BUILT | The blocks reported match the AIF content type (the Article 24(2) and 24(4) blocks where the type calls for them). |
| CAF-003 | AIF | 6 | Content error | IMPLEMENTED |  | Start date is the first day of a quarter for Q1 to Q4 (any quarter) or of a half-year for H1 and H2 (either half) or 1 January for Y1; and it falls in the reporting year. For X1 and X2 only the year is checked. |
| CAF-004 | AIF | 7 | Content error | IMPLEMENTED |  | End date falls in the reporting year; is later than the start date (an equal date is a finding); and is not after the last day of the period the type names (31 March for Q1; 30 June for Q2 and H1; 30 September for Q3; 31 December for Q4 and H2 and Y1). For X1 and X2 only the year and the order are checked. |
| CAF-005 | AIF | 8 | Warning | NOT CHECKED | REFERENCE_DATA | Filings for the same AIF and calendar year do not cover overlapping periods. Needs the other filings of the AIF. |
| CAF-006 | AIF | 12 | Content error | NOT CHECKED | NOT_BUILT | The quarter of a change in reporting obligation is given when a changed frequency or contents code is given. |
| CAF-007 | AIF | 16 | Content error | NOT CHECKED | REFERENCE_DATA | The ESMA register lists the AIFM national code under the reporting member state. |
| CAF-008 | AIF | 17 | Content error | NOT CHECKED | REFERENCE_DATA | The AIF national code is listed in the AIF reference table the regulator holds. |
| CAF-009 | AIF | 19 | Content error | NOT CHECKED | REFERENCE_DATA | When the EEA flag is true the AIF domicile is an EEA or EU country. Needs the list of EEA countries. |
| CAF-010 | AIF | 21 | Content error | NOT CHECKED | REFERENCE_DATA | The AIF domicile is a code in the reference table of countries. |
| CAF-011 | AIF | 22 | Warning | NOT CHECKED | NOT_BUILT | The AIF inception date is earlier than the reporting period start date. |
| CAF-012 | AIF | 23 | Content error | NOT CHECKED | NOT_BUILT | When the no reporting flag is true the complete description block is left out. |
| CAF-013 | AIF | 24 | Content error | IMPLEMENTED |  | The AIF LEI (field 24) has two check digits that are right under ISO 7064 MOD 97-10. MOD 97-10 is inferred: the published control names only ISO 7064. Assumption: an LEI with any lower-case letter is reported (the schema allows lower case). |
| CAF-014 | AIF | 25 | Content error | IMPLEMENTED |  | The AIF ISIN (field 25) has a last digit that is right under the modulus 10 double-add-double method. The country prefix is not checked. |
| CAF-015 | AIF | 31 | Content error | NOT CHECKED | REFERENCE_DATA | The member state of an old AIF national identifier is an EEA country in the reference table of countries. |
| CAF-016 | AIF | 34 | Content error | NOT CHECKED | NOT_BUILT | A share class national code is given only when the AIF has share classes. |
| CAF-017 | AIF | 35 | Content error | IMPLEMENTED |  | Each share class ISIN (field 35) has a last digit that is right under the modulus 10 double-add-double method. The country prefix is not checked. |
| CAF-018 | AIF | 35 | Content error | NOT CHECKED | NOT_BUILT | A share class ISIN is given only when the AIF has share classes. |
| CAF-019 | AIF | 36 | Content error | NOT CHECKED | NOT_BUILT | A share class SEDOL code is given only when the AIF has share classes. |
| CAF-020 | AIF | 37 | Content error | NOT CHECKED | NOT_BUILT | A share class CUSIP code is given only when the AIF has share classes. |
| CAF-021 | AIF | 38 | Content error | NOT CHECKED | NOT_BUILT | A share class Bloomberg code is given only when the AIF has share classes. |
| CAF-022 | AIF | 39 | Content error | NOT CHECKED | NOT_BUILT | A share class Reuters code is given only when the AIF has share classes. |
| CAF-023 | AIF | 40 | Content error | NOT CHECKED | NOT_BUILT | A share class name is given when the AIF has share classes and left out otherwise. |
| CAF-024 | AIF | 42 | Content error | NOT CHECKED | NOT_BUILT | A master AIF name is given only for a feeder AIF. |
| CAF-025 | AIF | 43 | Content error | NOT CHECKED | REFERENCE_DATA | The member state of the master AIF is an EEA country in the reference table of countries. |
| CAF-026 | AIF | 43 | Content error | NOT CHECKED | NOT_BUILT | The member state of the master AIF is given only for a feeder AIF. |
| CAF-027 | AIF | 44 | Content error | NOT CHECKED | NOT_BUILT | The national code of the master AIF is given only for a feeder AIF. |
| CAF-028 | AIF | 46 | Content error | IMPLEMENTED |  | Each prime broker LEI (field 46) has two check digits that are right under ISO 7064 MOD 97-10. MOD 97-10 is inferred: the published control names only ISO 7064. Assumption: an LEI with any lower-case letter is reported (the schema allows lower case). |
| CAF-029 | AIF | 49 | Content error | NOT CHECKED | REFERENCE_DATA | The AIF base currency is a code in the reference table of currencies. |
| CAF-030 | AIF | 50 | Content error | NOT CHECKED | NOT_BUILT | The base currency to EUR rate is given when the base currency is not EUR and left out otherwise. |
| CAF-031 | AIF | 51 | Content error | NOT CHECKED | NOT_BUILT | The base currency to EUR rate type is given when the base currency is not EUR and left out otherwise. |
| CAF-032 | AIF | 52 | Content error | NOT CHECKED | NOT_BUILT | The rate description is given when the rate type is OTH and left out otherwise. |
| CAF-033 | AIF | 54 | Content error | NOT CHECKED | REFERENCE_DATA | The first funding source country is a code in the reference table of countries. |
| CAF-034 | AIF | 55 | Content error | NOT CHECKED | REFERENCE_DATA | The second funding source country is a code in the reference table of countries. |
| CAF-035 | AIF | 56 | Content error | NOT CHECKED | REFERENCE_DATA | The third funding source country is a code in the reference table of countries. |
| CAF-036 | AIF | 58 | Content error | NOT CHECKED | NOT_BUILT | The strategy block reported matches the predominant AIF type. |
| CAF-037 | AIF | 58 | Content error | NOT CHECKED | NOT_BUILT | Only one strategy block is reported unless the predominant type is NONE; and a multi-strategy code comes with at least two other strategy codes. |
| CAF-038 | AIF | 59 | Content error | NOT CHECKED | NOT_BUILT | A multi-strategy code is marked as the primary strategy. |
| CAF-039 | AIF | 60 | Content error | IMPLEMENTED |  | The investment strategy NAV percentages (field 60 in every strategy block) add up to 100. Assumption: exact at the reported precision because the code's published control states no tolerance. A missing field counts as 0 and a group with none of its fields reported is not checked. |
| CAF-040 | AIF | 60 | Content error | NOT CHECKED | NOT_BUILT | A multi-strategy code carries no NAV percentage. |
| CAF-041 | AIF | 61 | Content error | NOT CHECKED | NOT_BUILT | A description is given for each other-strategy code. |
| CAF-042 | AIF | 66 | Content error | NOT CHECKED | NOT_BUILT | Each main instrument has an instrument code type unless its sub-asset type is NTA_NTA_NOTA (then it is left out). |
| CAF-043 | AIF | 67 | Content error | NOT CHECKED | NOT_BUILT | Each main instrument has a name unless its sub-asset type is NTA_NTA_NOTA (then it is left out). |
| CAF-044 | AIF | 68 | Content error | IMPLEMENTED |  | Each main instrument ISIN (field 68) has a last digit that is right under the modulus 10 double-add-double method. The country prefix is not checked. |
| CAF-045 | AIF | 68 | Content error | NOT CHECKED | NOT_BUILT | A main instrument ISIN is given when the instrument code type is ISIN and left out otherwise. |
| CAF-046 | AIF | 69 | Content error | NOT CHECKED | REFERENCE_DATA | The AII exchange code is a MIC in the reference table of markets. |
| CAF-047 | AIF | 69 | Content error | NOT CHECKED | NOT_BUILT | The AII exchange code is given when the instrument code type is AII and left out otherwise. |
| CAF-048 | AIF | 70 | Content error | NOT CHECKED | NOT_BUILT | The AII exchange product code is given when the instrument code type is AII and left out otherwise. |
| CAF-049 | AIF | 71 | Content error | NOT CHECKED | NOT_BUILT | The AII derivative type is given when the instrument code type is AII and left out otherwise. |
| CAF-050 | AIF | 72 | Content error | NOT CHECKED | NOT_BUILT | The AII put or call identifier is given when the instrument code type is AII and left out otherwise. |
| CAF-051 | AIF | 73 | Content error | NOT CHECKED | NOT_BUILT | The AII expiry date is given when the instrument code type is AII and left out otherwise. |
| CAF-052 | AIF | 74 | Content error | NOT CHECKED | NOT_BUILT | The AII strike price is given when the instrument code type is AII and left out otherwise. |
| CAF-053 | AIF | 75 | Content error | NOT CHECKED | NOT_BUILT | Each main instrument has a position type unless its sub-asset type is NTA_NTA_NOTA (then it is left out). |
| CAF-054 | AIF | 76 | Content error | NOT CHECKED | NOT_BUILT | Each main instrument has a position value unless its sub-asset type is NTA_NTA_NOTA (then it is left out). |
| CAF-055 | AIF | 76 | Content error | NOT CHECKED | NOT_BUILT | The position value of the five main instruments (field 76) does not increase as the rank number increases (rank 1 is at least rank 2 and so on) within the same block. Equal values are allowed. Items without a value are skipped. |
| CAF-056 | AIF | 77 | Content error | NOT CHECKED | NOT_BUILT | A short position hedging percentage is given only for a short position. |
| CAF-057 | AIF | 78, 79, 80, 81, 82, 83, 84, 85 | Content error | IMPLEMENTED |  | The regional NAV percentages (fields 78 to 85) add up to 100. Assumption: exact at the reported precision because the code's published control states no tolerance. A missing field counts as 0 and a group with none of its fields reported is not checked. |
| CAF-058 | AIF | 86, 87, 88, 89, 90, 91, 92, 93 | Content error | IMPLEMENTED |  | The regional AuM percentages (fields 86 to 93) add up to 100. Assumption: exact at the reported precision because the code's published control states no tolerance. A missing field counts as 0 and a group with none of its fields reported is not checked. |
| CAF-059 | AIF | 96 | Content error | NOT CHECKED | NOT_BUILT | Each principal exposure has a sub-asset type unless its macro asset type is NTA (then it is left out). |
| CAF-060 | AIF | 97 | Content error | NOT CHECKED | NOT_BUILT | Each principal exposure has a position type unless its macro asset type is NTA (then it is left out). |
| CAF-061 | AIF | 98 | Content error | NOT CHECKED | NOT_BUILT | Each principal exposure has an aggregated value unless its macro asset type is NTA (then it is left out). |
| CAF-062 | AIF | 98 | Content error | NOT CHECKED | NOT_BUILT | The aggregated values of the ten principal exposures do not increase as the rank number increases. |
| CAF-063 | AIF | 99 | Content error | NOT CHECKED | NOT_BUILT | Each principal exposure has an aggregated value percentage unless its macro asset type is NTA (then it is left out). |
| CAF-064 | AIF | 101 | Content error | NOT CHECKED | NOT_BUILT | A principal exposure counterparty LEI is given only with a counterparty name. |
| CAF-065 | AIF | 101 | Content error | IMPLEMENTED |  | Each principal exposure counterparty LEI (field 101) has two check digits that are right under ISO 7064 MOD 97-10. MOD 97-10 is inferred: the published control names only ISO 7064. Assumption: an LEI with any lower-case letter is reported (the schema allows lower case). |
| CAF-066 | AIF | 102 | Content error | NOT CHECKED | NOT_BUILT | A principal exposure counterparty BIC is given only with a counterparty name. |
| CAF-067 | AIF | 105 | Content error | NOT CHECKED | NOT_BUILT | Each portfolio concentration has a position type unless its asset type is NTA_NTA (then it is left out). |
| CAF-068 | AIF | 106 | Content error | NOT CHECKED | NOT_BUILT | Each portfolio concentration has a market code type unless its asset type is NTA_NTA (then it is left out). |
| CAF-069 | AIF | 107 | Content error | NOT CHECKED | REFERENCE_DATA | The portfolio concentration market code is a MIC in the reference table of markets. |
| CAF-070 | AIF | 107 | Content error | NOT CHECKED | NOT_BUILT | The portfolio concentration market code is given when the market code type is MIC and left out otherwise. |
| CAF-071 | AIF | 108 | Content error | NOT CHECKED | NOT_BUILT | Each portfolio concentration has an aggregated value unless its asset type is NTA_NTA (then it is left out). |
| CAF-072 | AIF | 108 | Content error | NOT CHECKED | NOT_BUILT | The aggregated value of the five portfolio concentrations (field 108) does not increase as the rank number increases (rank 1 is at least rank 2 and so on) within the same block. Equal values are allowed. Items without a value are skipped. |
| CAF-073 | AIF | 109 | Content error | NOT CHECKED | NOT_BUILT | Each portfolio concentration has an aggregated value percentage unless its asset type is NTA_NTA (then it is left out). |
| CAF-074 | AIF | 110 | Content error | NOT CHECKED | NOT_BUILT | A portfolio concentration counterparty name is given only when the market is OTC. |
| CAF-075 | AIF | 111 | Content error | NOT CHECKED | NOT_BUILT | A portfolio concentration counterparty LEI is given only with a counterparty name. |
| CAF-076 | AIF | 111 | Content error | NOT CHECKED | NOT_BUILT | The portfolio concentration counterparty LEI (field 111) has two check digits that are right under ISO 7064. |
| CAF-077 | AIF | 112 | Content error | NOT CHECKED | NOT_BUILT | A portfolio concentration counterparty BIC is given only with a counterparty name. |
| CAF-078 | AIF | 112 | Content error | NOT CHECKED | NOT_BUILT | A portfolio concentration counterparty BIC is given only when the market is OTC. |
| CAF-079 | AIF | 113 | Content error | NOT CHECKED | NOT_BUILT | A position size type is given for a private equity AIF and left out otherwise. |
| CAF-080 | AIF | 116 | Content error | NOT CHECKED | REFERENCE_DATA | The principal market MIC is in the reference table of markets. |
| CAF-081 | AIF | 116 | Content error | NOT CHECKED | NOT_BUILT | The principal market MIC is given when the market code type is MIC and left out otherwise. |
| CAF-082 | AIF | 117 | Content error | NOT CHECKED | NOT_BUILT | The principal market aggregated value is given unless the market code type is NOT (then it is left out). |
| CAF-083 | AIF | 117 | Content error | NOT CHECKED | NOT_BUILT | The aggregated value of the three principal markets (field 117) does not increase as the rank number increases (rank 1 is at least rank 2 and so on) within the same block. Equal values are allowed. Items without a value are skipped. |
| CAF-084 | AIF | 119, 120 | Content error | IMPLEMENTED |  | The professional and retail investor percentages (fields 119 and 120) add up to 0 or to 100. Assumption: exact at the reported precision because the code's published control states no tolerance. A missing field counts as 0 and a group with none of its fields reported is not checked. |
| CAF-085 | AIF | 122 | Content error | NOT CHECKED | NOT_BUILT | A gross value of an individual exposure is given only for the FX and interest rate sub-asset types the control names. |
| CAF-086 | AIF | 123 | Content error | NOT CHECKED | NOT_BUILT | A long value of an individual exposure is left out for the FX and interest rate sub-asset types the control names. |
| CAF-087 | AIF | 124 | Content error | NOT CHECKED | NOT_BUILT | A short value of an individual exposure is left out for the FX and interest rate sub-asset types the control names. |
| CAF-088 | AIF | 127 | Content error | NOT CHECKED | NOT_BUILT | A notional value of turnover is given only for the derivative sub-asset types the control lists. |
| CAF-089 | AIF | 128 | Content error | NOT CHECKED | REFERENCE_DATA | The currency of an exposure is a code in the reference table of currencies. |
| CAF-090 | AIF | 129 | Content error | NOT CHECKED | NOT_BUILT | A currency long position value is given only with the currency of the exposure. |
| CAF-091 | AIF | 130 | Content error | NOT CHECKED | NOT_BUILT | A currency short position value is given only with the currency of the exposure. |
| CAF-092 | AIF | 131 | Warning | NOT CHECKED | NOT_BUILT | A dominant influence company name is given for a private equity AIF and left out otherwise. |
| CAF-093 | AIF | 132 | Content error | NOT CHECKED | NOT_BUILT | The dominant influence company LEI (field 132) has two check digits that are right under ISO 7064. |
| CAF-094 | AIF | 132 | Warning | NOT CHECKED | NOT_BUILT | A dominant influence company LEI is given only for a private equity AIF. |
| CAF-095 | AIF | 133 | Content error | NOT CHECKED | NOT_BUILT | A dominant influence company BIC is given only for a private equity AIF. |
| CAF-096 | AIF | 134 | Warning | NOT CHECKED | NOT_BUILT | A transaction type is given for a private equity AIF and left out otherwise. |
| CAF-097 | AIF | 135 | Content error | NOT CHECKED | NOT_BUILT | A description is given when the transaction type is OTHR. |
| CAF-098 | AIF | 136 | Warning | NOT CHECKED | NOT_BUILT | A voting rights percentage is given for a private equity AIF and left out otherwise. |
| CAF-099 | AIF | 139 | Content error | NOT CHECKED | NOT_BUILT | A risk measure value is given for the NET_DV01 and NET_CS01 types and left out for the others. |
| CAF-100 | AIF | 140 | Content error | NOT CHECKED | NOT_BUILT | The under 5 years bucket value is given for the NET_DV01 and NET_CS01 types and left out otherwise. |
| CAF-101 | AIF | 141 | Content error | NOT CHECKED | NOT_BUILT | The 5 to 15 years bucket value is given for the NET_DV01 and NET_CS01 types and left out otherwise. |
| CAF-102 | AIF | 142 | Content error | NOT CHECKED | NOT_BUILT | The over 15 years bucket value is given for the NET_DV01 and NET_CS01 types and left out otherwise. |
| CAF-103 | AIF | 143 | Content error | NOT CHECKED | NOT_BUILT | The Vega exposure value at current market levels is given only for the VEGA_EXPO type. |
| CAF-104 | AIF | 144 | Content error | NOT CHECKED | NOT_BUILT | The Vega exposure value at market levels 10 percent lower is given only for the VEGA_EXPO type. |
| CAF-105 | AIF | 145 | Content error | NOT CHECKED | NOT_BUILT | The Vega exposure value at market levels 10 percent higher is given only for the VEGA_EXPO type. |
| CAF-106 | AIF | 302 | Content error | NOT CHECKED | NOT_BUILT | A VaR value is given for the VAR type and left out otherwise. |
| CAF-107 | AIF | 146 | Content error | NOT CHECKED | NOT_BUILT | A VaR calculation method is given for the VAR type and left out otherwise. |
| CAF-108 | AIF | 147 | Content error | NOT CHECKED | NOT_BUILT | A risk measure description is given when the risk measure value is 0. |
| CAF-109 | AIF | 148, 149 | Content error | IMPLEMENTED |  | The regulated exchange and OTC percentages for securities (fields 148 and 149) add up to 100. Assumption: exact at the reported precision because the code's published control states no tolerance. A missing field counts as 0 and a group with none of its fields reported is not checked. |
| CAF-111 | AIF | 150, 151 | Content error | IMPLEMENTED |  | The regulated exchange and OTC percentages for derivatives (fields 150 and 151) add up to 100. Assumption: exact at the reported precision because the code's published control states no tolerance. A missing field counts as 0 and a group with none of its fields reported is not checked. |
| CAF-113 | AIF | 162 | Content error | NOT CHECKED | NOT_BUILT | In each rank of the counterparties the AIF is most exposed to the name is given when the exposure flag is true and left out otherwise. |
| CAF-114 | AIF | 163 | Content error | NOT CHECKED | NOT_BUILT | The LEI of each counterparty the AIF is most exposed to (field 163) has two check digits that are right under ISO 7064. |
| CAF-115 | AIF | 163 | Content error | NOT CHECKED | NOT_BUILT | In each rank of the counterparties the AIF is most exposed to the LEI is left out when the exposure flag is false. |
| CAF-116 | AIF | 164 | Content error | NOT CHECKED | NOT_BUILT | In each rank of the counterparties the AIF is most exposed to the BIC is left out when the exposure flag is false. |
| CAF-117 | AIF | 165 | Content error | NOT CHECKED | NOT_BUILT | In each rank of the counterparties the AIF is most exposed to the NAV percentage is given when the exposure flag is true and left out otherwise. |
| CAF-118 | AIF | 165 | Content error | NOT CHECKED | NOT_BUILT | The NAV percentage of the counterparties the AIF has the greatest exposure to (field 165) does not increase as the rank number increases (rank 1 is at least rank 2 and so on) within the same block. Equal values are allowed. Items without a value are skipped. |
| CAF-119 | AIF | 168 | Content error | NOT CHECKED | NOT_BUILT | In each rank of the counterparties most exposed to the AIF the name is given when the exposure flag is true and left out otherwise. |
| CAF-120 | AIF | 169 | Content error | NOT CHECKED | NOT_BUILT | The LEI of each counterparty most exposed to the AIF (field 169) has two check digits that are right under ISO 7064. |
| CAF-121 | AIF | 169 | Content error | NOT CHECKED | NOT_BUILT | In each rank of the counterparties most exposed to the AIF the LEI is left out when the exposure flag is false. |
| CAF-122 | AIF | 170 | Content error | NOT CHECKED | NOT_BUILT | In each rank of the counterparties most exposed to the AIF the BIC is left out when the exposure flag is false. |
| CAF-123 | AIF | 171 | Content error | NOT CHECKED | NOT_BUILT | In each rank of the counterparties most exposed to the AIF the NAV percentage is given when the exposure flag is true and left out otherwise. |
| CAF-124 | AIF | 171 | Content error | NOT CHECKED | NOT_BUILT | The NAV percentage of the counterparties with the greatest exposure to the AIF (field 171) does not increase as the rank number increases (rank 1 is at least rank 2 and so on) within the same block. Equal values are allowed. Items without a value are skipped. |
| CAF-125 | AIF | 173 | Content error | NOT CHECKED | NOT_BUILT | When the direct clearing flag is true at least the first CCP rank is reported. |
| CAF-126 | AIF | 175 | Content error | NOT CHECKED | NOT_BUILT | The CCP LEI (field 175) has two check digits that are right under ISO 7064. |
| CAF-127 | AIF | 175 | Content error | NOT CHECKED | NOT_BUILT | The CCP ranks follow the reported values (rank 1 at least rank 2 and so on). |
| CAF-128 | AIF | 178, 179, 180, 181, 182, 183, 184 | Content error | IMPLEMENTED |  | The portfolio liquidity percentages (fields 178 to 184) add up to 100. Assumption: exact at the reported precision because the code's published control states no tolerance. A missing field counts as 0 and a group with none of its fields reported is not checked. |
| CAF-129 | AIF | 186, 187, 188, 189, 190, 191, 192 | Content error | IMPLEMENTED |  | The investor liquidity percentages (fields 186 to 192) add up to 100. Assumption: exact at the reported precision because the code's published control states no tolerance. A missing field counts as 0 and a group with none of its fields reported is not checked. |
| CAF-130 | AIF | 194 | Content error | NOT CHECKED | NOT_BUILT | An investor redemption frequency is given only when investors have withdrawal or redemption rights. |
| CAF-131 | AIF | 195 | Content error | NOT CHECKED | NOT_BUILT | An investor redemption notice period is given only when investors have withdrawal or redemption rights. |
| CAF-132 | AIF | 196 | Content error | NOT CHECKED | NOT_BUILT | An investor redemption lock-up period is given only when investors have withdrawal or redemption rights. |
| CAF-133 | AIF | 211, 212, 213, 214, 215, 216, 217 | Warning | IMPLEMENTED |  | The financing liquidity percentages (fields 211 to 217) add up to 100. Assumption: exact at the reported precision because this code's published control asks for 100 with no band (CAF-204 on the same fields accepts 99 to 101). A missing field counts as 0 and a group with none of its fields reported is not checked. |
| CAF-134 | AIF | 219, 220, 221, 222, 223, 224, 225, 226, 227, 228, 229, 230 | Content error | NOT CHECKED | REFERENCE_DATA | Each monthly gross return (fields 219 to 230) is reported once per calendar year and only for months the period type covers. Needs the other filings of the AIF. |
| CAF-135 | AIF | 231, 232, 233, 234, 235, 236, 237, 238, 239, 240, 241, 242 | Content error | NOT CHECKED | REFERENCE_DATA | Each monthly net return (fields 231 to 242) is reported once per calendar year and only for months the period type covers. Needs the other filings of the AIF. |
| CAF-136 | AIF | 243, 244, 245, 246, 247, 248, 249, 250, 251, 252, 253, 254 | Content error | NOT CHECKED | REFERENCE_DATA | Each monthly NAV change (fields 243 to 254) is reported once per calendar year and only for months the period type covers. Needs the other filings of the AIF. |
| CAF-137 | AIF | 255, 256, 257, 258, 259, 260, 261, 262, 263, 264, 265, 266 | Content error | NOT CHECKED | REFERENCE_DATA | Each monthly number of subscriptions (fields 255 to 266) is reported once per calendar year and only for months the period type covers. Needs the other filings of the AIF. |
| CAF-138 | AIF | 267, 268, 269, 270, 271, 272, 273, 274, 275, 276, 277, 278 | Content error | NOT CHECKED | REFERENCE_DATA | Each monthly number of redemptions (fields 267 to 278) is reported once per calendar year and only for months the period type covers. Needs the other filings of the AIF. |
| CAF-139 | AIF | 282 | Content error | NOT CHECKED | NOT_BUILT | A rehypothecated percentage is given only when the rehypothecation flag is true. |
| CAF-140 | AIF | 291 | Content error | NOT CHECKED | NOT_BUILT | The controlled structure LEI (field 291) has two check digits that are right under ISO 7064. |
| CAF-141 | AIF | 298 | Content error | NOT CHECKED | NOT_BUILT | In each rank of the largest sources of borrowing the name is given when the borrowing source flag is true and left out otherwise. |
| CAF-142 | AIF | 299 | Content error | NOT CHECKED | NOT_BUILT | The LEI of each largest source of borrowing (field 299) has two check digits that are right under ISO 7064. |
| CAF-143 | AIF | 299 | Content error | NOT CHECKED | NOT_BUILT | In each rank of the largest sources of borrowing the LEI is left out when the borrowing source flag is false. |
| CAF-144 | AIF | 300 | Content error | NOT CHECKED | NOT_BUILT | In each rank of the largest sources of borrowing the BIC is left out when the borrowing source flag is false. |
| CAF-145 | AIF | 301 | Content error | NOT CHECKED | NOT_BUILT | In each rank of the largest sources of borrowing the received leverage amount is given when the flag is true and left out otherwise. |
| CAF-146 | AIF | 301 | Content error | NOT CHECKED | NOT_BUILT | The received leverage amounts do not increase as the rank number increases. |
| CAF-201 | AIF | 20 | Content error | NOT CHECKED | REFERENCE_DATA | For AIF reporting codes 2 to 34 the ESMA register lists the AIFM as a head office. |
| CAF-202 | AIF | 20 | Content error | NOT CHECKED | REFERENCE_DATA | For AIF reporting codes 2 to 34 the AIF national code is listed in the ESMA register. |
| CAF-203 | AIF | 20 | Content error | NOT CHECKED | REFERENCE_DATA | The AIF domicile is a code in the reference table of countries. |
| CAF-204 | AIF | 211, 212, 213, 214, 215, 216, 217 | None | IMPLEMENTED |  | The financing liquidity percentages (fields 211 to 217) add up to between 99 and 101 inclusive (the published tolerance). A missing field counts as 0 and a group with none of its fields reported is not checked. |
| CAF-205 | AIF | 20 | Content error | NOT CHECKED | REFERENCE_DATA | The AIF reporting code is consistent with the AIFM reporting code. Needs the filing of the manager. |
| CAF-206 | AIF | 185 | Content error | NOT CHECKED | NOT_BUILT | The unencumbered cash amount is given for the AIF reporting codes the control lists unless the no reporting flag is true. |
| CAF-207 | AIF | 193 | Content error | NOT CHECKED | NOT_BUILT | The withdrawal and redemption rights flag is given for the AIF reporting codes the control lists unless the no reporting flag is true. |
| CAF-208 | AIF | 283 | Content error | NOT CHECKED | NOT_BUILT | The unsecured borrowing amount is given for the AIF reporting codes the control lists unless the no reporting flag is true. |
| CAF-209 | AIF | 284 | Content error | NOT CHECKED | NOT_BUILT | The prime broker secured borrowing amount is given for the AIF reporting codes the control lists unless the no reporting flag is true. |
| CAF-210 | AIF | 285 | Content error | NOT CHECKED | NOT_BUILT | The reverse repo secured borrowing amount is given for the AIF reporting codes the control lists unless the no reporting flag is true. |
| CAF-211 | AIF | 286 | Content error | NOT CHECKED | NOT_BUILT | The other secured borrowing amount is given for the AIF reporting codes the control lists unless the no reporting flag is true. |
| CAF-212 | AIF | 289 | Content error | NOT CHECKED | NOT_BUILT | The short position borrowed securities value is given for the AIF reporting codes the control lists unless the no reporting flag is true. |
| CAF-213 | AIF | 122 | Content error | NOT CHECKED | NOT_BUILT | A gross value of an individual exposure is given when a matching FX or interest rate principal exposure has a positive percentage. |
| CAF-214 | AIF | 123 | Content error | NOT CHECKED | NOT_BUILT | A long value of an individual exposure is given when a matching long principal exposure has a positive percentage. |
| CAF-215 | AIF | 124 | Content error | NOT CHECKED | NOT_BUILT | A short value of an individual exposure is given when a matching short principal exposure has a positive percentage. |
| CAF-216 | AIF | 139 | Content error | NOT CHECKED | NOT_BUILT | A risk measure value is given for the NET_EQTY_DELTA type for the AIF reporting codes the control lists. |
| CAF-217 | AIF | 20 | Content error | NOT CHECKED | NOT_BUILT | The under 5 years bucket value is given for the NET_DV01 and NET_CS01 types for the AIF reporting codes the control lists. |
| CAF-218 | AIF | 20 | Content error | NOT CHECKED | NOT_BUILT | The 5 to 15 years bucket value is given for the NET_DV01 and NET_CS01 types for the AIF reporting codes the control lists. |
| CAF-219 | AIF | 20 | Content error | NOT CHECKED | NOT_BUILT | The over 15 years bucket value is given for the NET_DV01 and NET_CS01 types for the AIF reporting codes the control lists. |
| CAM-002 | AIFM | 6 | None | IMPLEMENTED |  | Start date is the first day of a quarter for Q1 to Q4 (any quarter) or of a half-year for H1 and H2 (either half) or 1 January for Y1; and it falls in the reporting year. For X1 and X2 only the year is checked. |
| CAM-003 | AIFM | 7 | Content error | IMPLEMENTED |  | End date falls in the reporting year; is later than the start date (an equal date is a finding); and is not after the last day of the period the type names (31 March for Q1; 30 June for Q2 and H1; 30 September for Q3; 31 December for Q4 and H2 and Y1). For X1 and X2 only the year and the order are checked. |
| CAM-004 | AIFM | 12 | Content error | NOT CHECKED | NOT_BUILT | The quarter of a change in reporting obligation is given when a changed frequency or contents code is given. |
| CAM-005 | AIFM | 17 | Content error | NOT CHECKED | REFERENCE_DATA | The AIFM jurisdiction is a code in the reference table of countries. |
| CAM-006 | AIFM | 18 | Content error | NOT CHECKED | REFERENCE_DATA | The ESMA register lists the AIFM national code under the reporting member state. |
| CAM-007 | AIFM | 22 | Content error | IMPLEMENTED |  | The manager LEI (field 22) has two check digits that are right under ISO 7064 MOD 97-10. MOD 97-10 is inferred: the published control names only ISO 7064. Assumption: an LEI with any lower-case letter is reported (the schema allows lower case). |
| CAM-008 | AIFM | 24 | Content error | NOT CHECKED | REFERENCE_DATA | The member state of an old AIFM national identifier is a code in the reference table of countries. |
| CAM-009 | AIFM | 25 | Content error | NOT CHECKED | NOT_BUILT | An old AIFM national code is given when its member state is given. |
| CAM-010 | AIFM | 28 | Content error | NOT CHECKED | REFERENCE_DATA | The principal market MIC is given when the market code type is MIC and is in the reference table of markets. |
| CAM-011 | AIFM | 29 | Content error | NOT CHECKED | NOT_BUILT | The principal market aggregated value is given unless the market code type is NOT. |
| CAM-012 | AIFM | 29 | Content error | NOT CHECKED | NOT_BUILT | The principal market aggregated values do not increase as the rank number increases. |
| CAM-013 | AIFM | 32 | Content error | NOT CHECKED | NOT_BUILT | A principal instrument aggregated value is given unless its sub-asset type is NTA_NTA_NOTA. |
| CAM-014 | AIFM | 32 | Content error | NOT CHECKED | NOT_BUILT | The principal instrument aggregated values do not increase as the rank number increases. |
| CAM-016 | AIFM | none published | Notification | NOT CHECKED | NOT_BUILT | The total AuM in base currency equals the total AuM in EUR converted at the reported base currency to EUR rate. No field ID is published. |
| CAM-017 | AIFM | 35 | Content error | NOT CHECKED | REFERENCE_DATA | The AIFM base currency is a code in the reference table of currencies. |
| CAM-020 | AIFM | 38 | Content error | NOT CHECKED | NOT_BUILT | The rate description is given when the rate type is OTH and left out otherwise. |
| CAM-021 | AIFM | 16 | Content error | NOT CHECKED | REFERENCE_DATA | For AIFM reporting codes 2 to 5 the AIFM is listed as authorised in the ESMA register. |
| CAM-022 | AIFM | 16 | Content error | NOT CHECKED | REFERENCE_DATA | For AIFM reporting codes 2 to 5 the AIFM is not listed in the ESMA register as a branch. |
| CAM-023 | AIFM | 16 | Content error | NOT CHECKED | REFERENCE_DATA | For AIFM reporting codes 2 to 5 the authorisation dates of the AIFM in the ESMA register cover the reporting period. |
| CAM-024 | AIFM | 18 | Notification | NOT CHECKED | REFERENCE_DATA | The authorisation period of the AIFM in the ESMA register does not conflict with the reporting period. |
| CAM-025 | AIFM | 16 | None | NOT CHECKED | REFERENCE_DATA | The AIFM reporting code is consistent with the AIF reporting codes. Needs the filings of the AIFs. |
