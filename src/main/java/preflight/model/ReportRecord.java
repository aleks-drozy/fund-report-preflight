package preflight.model;

import org.w3c.dom.Element;

/** One AIFRecordInfo or AIFMRecordInfo element, numbered from 1 in file order, with its fund or manager name. */
public record ReportRecord(int index, String name, Element element) {
}
