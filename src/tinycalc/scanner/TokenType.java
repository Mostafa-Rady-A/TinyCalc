package tinycalc.scanner;

public enum TokenType {
    // Literals
    INTEGER,        // e.g. 42

    // Identifiers
    IDENTIFIER,     // e.g. x, myVar

    // Operators
    PLUS,           // +
    MINUS,          // -
    STAR,           // *
    SLASH,          // /
    ASSIGN,         // :=

    // Delimiters
    LPAREN,         // (
    RPAREN,         // )
    SEMICOLON,      // ;

    // Keywords
    PRINT,          // print
    READ,           // read

    // Special
    EOF,
    UNKNOWN
}
