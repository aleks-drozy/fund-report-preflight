package preflight.xml;

/** An input file the tool will not read, with a plain message such as "refused: DOCTYPE not allowed". */
public final class RefusedInputException extends Exception {

    private static final long serialVersionUID = 1L;

    public RefusedInputException(String message) {
        super(message);
    }
}
