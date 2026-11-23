# Source of the files in this folder

`AIFMD_DATAIF_V1.2.xsd`, `AIFMD_DATMAN_V1.2.xsd` and `AIFMD_REPORTING_DataTypes_V1.2.xsd` are the AIFMD reporting
XML schema, version 1.2, published by the European Securities and Markets Authority (ESMA) inside its AIFMD
reporting IT technical guidance, reference 2013/1358, revision 6.

- Source: https://www.esma.europa.eu/sites/default/files/2023-06/2013-1358_aifmd_reporting_it_technical_guidance-revision6.zip
- Downloaded: 2026-11-22.
- Copied byte for byte from the archive, CRLF line endings kept. `.gitattributes` marks `*.xsd` as `-text` so git
  never converts them. They are exempt from the ASCII source test because their documentation holds non-ASCII
  characters.

Source: ESMA. Reproduced with acknowledgement of the source; not endorsed by ESMA. ESMA's terms of reproduction
are on its legal notice page, https://www.esma.europa.eu/about-esma/legal-notice-and-data-protection (read
2026-11-22). See `NOTICE.md` at the repo root.
