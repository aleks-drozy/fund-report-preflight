# Notice

The code in this repository is under the MIT licence in `LICENSE`. Some files come from, or are drawn from,
published material that has its own terms. This file lists them.

## ESMA material

- `schema/esma-v1.2/*.xsd`: the AIFMD reporting XML schema, version 1.2, published by the European Securities and
  Markets Authority (ESMA) in its AIFMD reporting IT technical guidance, reference 2013/1358, revision 6.
  Copied byte for byte. See `schema/esma-v1.2/SOURCE.md`.
- `samples/esma/*.xml`: ESMA's sample AIF and AIFM reports from the same guidance. Copied byte for byte. See
  `samples/esma/SOURCE.md`.

Source: ESMA, https://www.esma.europa.eu/sites/default/files/2023-06/2013-1358_aifmd_reporting_it_technical_guidance-revision6.zip
(downloaded 2026-11-22). Reproduced with acknowledgement of the source; not endorsed by ESMA. ESMA's terms are on
its legal notice page, https://www.esma.europa.eu/about-esma/legal-notice-and-data-protection (read 2026-11-22).
No ESMA logo is used anywhere in this repository.

`catalogue/fields.csv` holds field IDs, field names and XSD element paths taken from ESMA's field guide (the
technical guidance spreadsheet) and the XSD above, rearranged into a table. It is transformed material, so it
carries the disclaimer that ESMA's legal notice asks for:

'This document has been drafted using material downloaded from ESMA's website.'
'ESMA does not endorse this publication and in no way is liable for copyright or other intellectual property
rights infringements nor for any damages caused to third parties through this publication.'

## Central Bank of Ireland codes

`catalogue/codes.csv` cites the Central Bank of Ireland's published list of AIFMD reporting error codes (CAF codes
for fund files, CAM codes for manager files), as read on 2026-11-22 from
https://www.centralbank.ie/docs/default-source/regulation/industry-market-sectors/funds-service-providers/aifm/reporting-requirements/aifmd-reporting---list-of-caf-and-cam-errors.xlsx?sfvrsn=59d89d1d_1

Codes, field IDs and severities are cited by number as facts. Every rule is restated in this repository's own
words. No message or control text from that list is copied here, and the list itself is not committed.

This repository is not affiliated with ESMA or the Central Bank of Ireland, and it is not a compliance tool.
