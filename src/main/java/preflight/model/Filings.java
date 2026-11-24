package preflight.model;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.w3c.dom.Element;
import preflight.xml.RefusedInputException;
import preflight.xml.SchemaError;
import preflight.xml.SchemaSet;
import preflight.xml.SecureXml;

/** Reads one Annex IV file: parse it safely, find its kind and member state, validate it, then list its records. */
public final class Filings {

    private Filings() {
    }

    /**
     * The file's schema errors, or its filing when there are none. A DOCTYPE or an unknown root is refused. The file
     * is read once, so the rules run on the content that was validated. Text taken from the file (the root name, the
     * member state, the record names) is made printable, so it cannot add a line or a control code to a report.
     */
    public static FilingResult read(Path file, SchemaSet schemas) throws RefusedInputException {
        byte[] bytes = SecureXml.read(file);
        Element root = SecureXml.parse(bytes, file).getDocumentElement();
        String rootName = SecureXml.printable(root.getLocalName());
        FileKind kind = FileKind.ofRoot(rootName).orElseThrow(() -> new RefusedInputException(
                "refused: root element " + rootName + " is neither AIFReportingInfo nor AIFMReportingInfo"));
        String memberState = SecureXml.printable(root.getAttribute("ReportingMemberState"));
        List<SchemaError> errors = schemas.validate(bytes, file, kind);
        if (!errors.isEmpty()) {
            return new FilingResult(kind, memberState, List.copyOf(errors), Optional.empty());
        }
        // Cancellation records are not report records, so only AIFRecordInfo or AIFMRecordInfo is read. The name
        // is the record's own AIFName or AIFMName (the XSD requires it), never one nested deeper such as a feeder's.
        String nameElement = kind == FileKind.AIF ? "AIFName" : "AIFMName";
        List<ReportRecord> records = new ArrayList<>();
        for (Element element : ElementPaths.children(root, kind.recordElement())) {
            String name = ElementPaths.children(element, nameElement).get(0).getTextContent().strip();
            records.add(new ReportRecord(records.size() + 1, SecureXml.printable(name), element));
        }
        Filing filing = new Filing(file, kind, memberState, List.copyOf(records));
        return new FilingResult(kind, memberState, List.of(), Optional.of(filing));
    }
}
