package preflight.xml;

import java.io.IOException;
import java.nio.file.Path;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;
import org.w3c.dom.Document;
import org.xml.sax.ErrorHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.XMLReader;

/**
 * Parses input files with DOCTYPEs refused, external entities off and no XInclude. Nothing an input file names
 * is ever fetched.
 */
public final class SecureXml {

    static final String DOCTYPE_REFUSED = "refused: DOCTYPE not allowed";
    private static final String DISALLOW_DOCTYPE = "http://apache.org/xml/features/disallow-doctype-decl";
    private static final String EXTERNAL_GENERAL = "http://xml.org/sax/features/external-general-entities";
    private static final String EXTERNAL_PARAMETER = "http://xml.org/sax/features/external-parameter-entities";

    private static final ErrorHandler STRICT = new ErrorHandler() {
        @Override
        public void warning(SAXParseException e) {
            // warnings do not stop a parse
        }

        @Override
        public void error(SAXParseException e) throws SAXException {
            throw e;
        }

        @Override
        public void fatalError(SAXParseException e) throws SAXException {
            throw e;
        }
    };

    private SecureXml() {
    }

    /** Parses one file into a namespace-aware DOM, or refuses it with a plain message. */
    public static Document parse(Path file) throws RefusedInputException {
        try {
            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            f.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            f.setFeature(DISALLOW_DOCTYPE, true);
            f.setFeature(EXTERNAL_GENERAL, false);
            f.setFeature(EXTERNAL_PARAMETER, false);
            f.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            f.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            f.setXIncludeAware(false);
            f.setExpandEntityReferences(false);
            f.setNamespaceAware(true);
            DocumentBuilder builder = f.newDocumentBuilder();
            builder.setErrorHandler(STRICT);
            builder.setEntityResolver(SecureXml::refuseEntity);
            return builder.parse(file.toFile());
        } catch (SAXParseException e) {
            throw refusal(e);
        } catch (SAXException | ParserConfigurationException e) {
            throw new RefusedInputException("refused: " + e.getMessage());
        } catch (IOException e) {
            throw new RefusedInputException("refused: cannot read " + file + ": " + e.getMessage());
        }
    }

    /** A SAX reader with the same protections, so schema validation can report lines and columns. */
    static XMLReader saxReader() throws SAXException, ParserConfigurationException {
        SAXParserFactory f = SAXParserFactory.newInstance();
        f.setNamespaceAware(true);
        f.setXIncludeAware(false);
        f.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        f.setFeature(DISALLOW_DOCTYPE, true);
        f.setFeature(EXTERNAL_GENERAL, false);
        f.setFeature(EXTERNAL_PARAMETER, false);
        XMLReader reader = f.newSAXParser().getXMLReader();
        reader.setEntityResolver(SecureXml::refuseEntity);
        return reader;
    }

    /** The refusal for a fatal parse error: a DOCTYPE gets the fixed message, anything else its position. */
    static RefusedInputException refusal(SAXParseException e) {
        String message = String.valueOf(e.getMessage());
        if (message.contains("DOCTYPE")) {
            return new RefusedInputException(DOCTYPE_REFUSED);
        }
        return new RefusedInputException("refused: not well-formed XML at line " + e.getLineNumber()
                + ", column " + e.getColumnNumber() + ": " + message);
    }

    private static InputSource refuseEntity(String publicId, String systemId) throws SAXException {
        throw new SAXException("refused: external entity " + systemId);
    }
}
