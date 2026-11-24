package preflight.xml;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.sax.SAXSource;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import org.w3c.dom.ls.DOMImplementationLS;
import org.w3c.dom.ls.LSInput;
import org.w3c.dom.ls.LSResourceResolver;
import org.xml.sax.ErrorHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import preflight.model.FileKind;

/**
 * The ESMA XSD v1.2 schemas, compiled once. Includes resolve only to files in the schema folder; any other system
 * id is refused. The schema hint inside an input file is never followed.
 */
public final class SchemaSet {

    private final Path dir;
    private final Map<FileKind, Schema> schemas;

    private SchemaSet(Path dir, Map<FileKind, Schema> schemas) {
        this.dir = dir;
        this.schemas = schemas;
    }

    /** Compiles the AIF and AIFM schemas from the folder, for example schema/esma-v1.2. */
    public static SchemaSet load(Path schemaDir) {
        Path dir = schemaDir.toAbsolutePath().normalize();
        Map<FileKind, Schema> schemas = new EnumMap<>(FileKind.class);
        for (FileKind kind : FileKind.values()) {
            schemas.put(kind, compile(dir.resolve(kind.schemaFile()), dir));
        }
        return new SchemaSet(dir, schemas);
    }

    /** Compiles one XSD whose includes may resolve only to files directly inside the allowed folder. */
    public static Schema compile(Path xsd, Path allowedDir) {
        try {
            SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            factory.setProperty(SecureXml.LOCALE, Locale.ROOT);
            factory.setResourceResolver(new LocalOnlyResolver(allowedDir.toAbsolutePath().normalize()));
            byte[] bytes = Files.readAllBytes(xsd);
            return factory.newSchema(new StreamSource(new ByteArrayInputStream(bytes), xsd.toUri().toString()));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (SAXException e) {
            throw new IllegalStateException("schema " + xsd.getFileName() + " did not compile: " + e.getMessage(), e);
        }
    }

    /** Validates one file against the schema for its kind. An empty list means no schema errors. */
    public List<SchemaError> validate(Path file, FileKind kind) throws RefusedInputException {
        return validate(SecureXml.read(file), file, kind);
    }

    /** Validates bytes read from the file; line and column numbers are those of the file. */
    public List<SchemaError> validate(byte[] bytes, Path file, FileKind kind) throws RefusedInputException {
        List<SchemaError> errors = new ArrayList<>();
        try {
            Validator validator = schemas.get(kind).newValidator();
            validator.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            validator.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            validator.setProperty(SecureXml.LOCALE, Locale.ROOT);
            validator.setResourceResolver(new LocalOnlyResolver(dir));
            validator.setErrorHandler(collector(errors));
            InputSource input = new InputSource(new ByteArrayInputStream(bytes));
            input.setSystemId(file.toUri().toString());
            validator.validate(new SAXSource(SecureXml.saxReader(), input));
        } catch (SAXParseException e) {
            throw SecureXml.refusal(e);
        } catch (SAXException | ParserConfigurationException | IOException e) {
            throw new RefusedInputException(SecureXml.printable("refused: " + e.getMessage()));
        }
        return errors;
    }

    private static ErrorHandler collector(List<SchemaError> errors) {
        return new ErrorHandler() {
            @Override
            public void warning(SAXParseException e) {
                // the ESMA schemas raise no warnings that matter here
            }

            @Override
            public void error(SAXParseException e) {
                // the message quotes values from the file, so it is made printable like any other input text
                String message = SecureXml.printable(e.getMessage());
                errors.add(new SchemaError(e.getLineNumber(), e.getColumnNumber(), message));
            }

            @Override
            public void fatalError(SAXParseException e) throws SAXException {
                throw e;
            }
        };
    }

    /** Resolves a schema include to a file directly inside one folder and throws for any other system id. */
    static final class LocalOnlyResolver implements LSResourceResolver {
        private final Path dir;

        LocalOnlyResolver(Path dir) {
            this.dir = dir;
        }

        @Override
        public LSInput resolveResource(String type, String namespace, String publicId, String systemId,
                String baseUri) {
            Path file = localFile(systemId);
            try {
                LSInput input = lsImplementation().createLSInput();
                input.setByteStream(new ByteArrayInputStream(Files.readAllBytes(file)));
                input.setSystemId(file.toUri().toString());
                input.setPublicId(publicId);
                return input;
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        private Path localFile(String systemId) {
            Path file = null;
            if (systemId != null && systemId.startsWith("file:")) {
                file = Path.of(URI.create(systemId));
            } else if (systemId != null && !systemId.contains(":")) {
                file = dir.resolve(systemId);
            }
            if (file == null || !dir.equals(file.toAbsolutePath().normalize().getParent())
                    || !Files.isRegularFile(file)) {
                throw new IllegalArgumentException("refused: schema include outside " + dir.getFileName()
                        + ": " + systemId);
            }
            return file;
        }

        private static DOMImplementationLS lsImplementation() {
            try {
                return (DOMImplementationLS) DocumentBuilderFactory.newInstance().newDocumentBuilder()
                        .getDOMImplementation();
            } catch (ParserConfigurationException e) {
                throw new IllegalStateException(e);
            }
        }
    }
}
