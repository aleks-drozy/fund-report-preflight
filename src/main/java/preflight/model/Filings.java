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

    /** The file's schema errors, or its filing when there are none. A DOCTYPE or an unknown root is refused. */
    public static FilingResult read(Path file, SchemaSet schemas) throws RefusedInputException {
        Element root = SecureXml.parse(file).getDocumentElement();
        String rootName = root.getLocalName();
        FileKind kind = FileKind.ofRoot(rootName).orElseThrow(() -> new RefusedInputException(
                "refused: root element " + rootName + " is neither AIFReportingInfo nor AIFMReportingInfo"));
        String memberState = root.getAttribute("ReportingMemberState");
        List<SchemaError> errors = schemas.validate(file, kind);
        if (!errors.isEmpty()) {
            return new FilingResult(kind, memberState, List.copyOf(errors), Optional.empty());
        }
        // Cancellation records are not report records, so only AIFRecordInfo or AIFMRecordInfo is read. The name
        // is the record's own AIFName or AIFMName (the XSD requires it), never one nested deeper such as a feeder's.
        String nameElement = kind == FileKind.AIF ? "AIFName" : "AIFMName";
        List<ReportRecord> records = new ArrayList<>();
        for (Element element : ElementPaths.children(root, kind.recordElement())) {
            String name = ElementPaths.children(element, nameElement).get(0).getTextContent().strip();
            records.add(new ReportRecord(records.size() + 1, name, element));
        }
        Filing filing = new Filing(file, kind, memberState, List.copyOf(records));
        return new FilingResult(kind, memberState, List.of(), Optional.of(filing));
    }
}
