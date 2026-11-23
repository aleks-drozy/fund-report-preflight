# Source of the files in this folder

`AIFSample.xml` and `AIFMSample.xml` are the sample AIF and AIFM reports that the European Securities and Markets
Authority (ESMA) publishes with its AIFMD reporting IT technical guidance, reference 2013/1358, revision 6.

- Source: https://www.esma.europa.eu/sites/default/files/2023-06/2013-1358_aifmd_reporting_it_technical_guidance-revision6.zip
- Downloaded: 2026-11-22.
- Copied byte for byte from the archive, CRLF line endings kept. `.gitattributes` marks `samples/esma/*.xml` as
  `-text` so git never converts them. They are exempt from the fixture size and count limits.
- They are addressed to other member states (FR and GB) and use 2014 dates. This repo checks them against the
  Central Bank of Ireland's published codes and shows whatever that produces.

Source: ESMA. Reproduced with acknowledgement of the source; not endorsed by ESMA. ESMA's terms of reproduction
are on its legal notice page, https://www.esma.europa.eu/about-esma/legal-notice-and-data-protection (read
2026-11-22). See `NOTICE.md` at the repo root.
