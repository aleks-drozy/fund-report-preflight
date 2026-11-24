package preflight.xml;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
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
    /** The parser's and validator's messages are in English whatever the default locale (plan ground rule 29). */
    static final String LOCALE = "http://apache.org/xml/properties/locale";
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
        return parse(read(file), file);
    }

    /**
     * The file's bytes, read once, so the rules and the schema check see the same content. A folder, or a file that
     * cannot be read, is refused; the caller puts the file's name in front of the message.
     */
    public static byte[] read(Path file) throws RefusedInputException {
        if (Files.isDirectory(file)) {
            throw new RefusedInputException("refused: not a file");
        }
        try {
            return Files.readAllBytes(file);
        } catch (IOException e) {
            throw new RefusedInputException("refused: cannot read the file (" + e.getClass().getSimpleName() + ")");
        }
    }

    /** Parses bytes read from the file. Only XML 1.0 is read: XML 1.1 lets control characters in as references. */
    public static Document parse(byte[] bytes, Path file) throws RefusedInputException {
        try {
            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            f.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            f.setFeature(DISALLOW_DOCTYPE, true);
            f.setFeature(EXTERNAL_GENERAL, false);
            f.setFeature(EXTERNAL_PARAMETER, false);
            f.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            f.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            f.setAttribute(LOCALE, Locale.ROOT);
            f.setXIncludeAware(false);
            f.setExpandEntityReferences(false);
            f.setNamespaceAware(true);
            DocumentBuilder builder = f.newDocumentBuilder();
            builder.setErrorHandler(STRICT);
            builder.setEntityResolver(SecureXml::refuseEntity);
            Document document = builder.parse(new ByteArrayInputStream(bytes), file.toUri().toString());
            if (!document.getXmlVersion().equals("1.0")) {
                throw new RefusedInputException("refused: XML version " + printable(document.getXmlVersion())
                        + " is not read; ESMA's files are XML 1.0");
            }
            return document;
        } catch (SAXParseException e) {
            throw refusal(e);
        } catch (SAXException | ParserConfigurationException | IOException e) {
            throw new RefusedInputException(printable("refused: " + e.getMessage()));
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
        reader.setProperty(LOCALE, Locale.ROOT);
        reader.setEntityResolver(SecureXml::refuseEntity);
        return reader;
    }

    /**
     * The refusal for a fatal parse error: the disallowed DOCTYPE gets the fixed message, anything else its position.
     * The test is on the start of the English message, so an element named DOCTYPE is not taken for a DOCTYPE.
     */
    static RefusedInputException refusal(SAXParseException e) {
        String message = printable(String.valueOf(e.getMessage()));
        if (message.startsWith("DOCTYPE is disallowed")) {
            return new RefusedInputException(DOCTYPE_REFUSED);
        }
        return new RefusedInputException("refused: not well-formed XML at line " + e.getLineNumber()
                + ", column " + e.getColumnNumber() + ": " + message);
    }

    /**
     * Text from an input file as it may be printed: every character outside printable ASCII (space to tilde) becomes
     * a question mark, so a value can add no line, control code or other character to the output.
     */
    public static String printable(String text) {
        return text.replaceAll("[^\\x20-\\x7E]", "?");
    }

    private static InputSource refuseEntity(String publicId, String systemId) throws SAXException {
        // the catch that turns this into a RefusedInputException adds "refused: " once
        throw new SAXException("external entity " + systemId);
    }
}
