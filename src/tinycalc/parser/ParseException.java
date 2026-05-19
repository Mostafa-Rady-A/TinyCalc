package tinycalc.parser;

/**
 * Thrown when the parser encounters a syntax error.
 */
public class ParseException extends RuntimeException {
    public final int line;
    public final int column;

    public ParseException(String message, int line, int column) {
        super(String.format("Syntax error at line %d, col %d: %s", line, column, message));
        this.line   = line;
        this.column = column;
    }
}
