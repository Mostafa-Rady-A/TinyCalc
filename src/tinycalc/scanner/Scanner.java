package tinycalc.scanner;

import java.util.ArrayList;
import java.util.List;

/**
 * Handwritten scanner for TinyCalc.
 *
 * Token specification:
 *   INTEGER    ::= [0-9]+
 *   IDENTIFIER ::= [a-zA-Z_][a-zA-Z0-9_]*
 *   KEYWORD    ::= 'print' | 'read'
 *   ASSIGN     ::= ':='
 *   PLUS       ::= '+'
 *   MINUS      ::= '-'
 *   STAR       ::= '*'
 *   SLASH      ::= '/'
 *   LPAREN     ::= '('
 *   RPAREN     ::= ')'
 *   SEMICOLON  ::= ';'
 *   COMMENT    ::= '//' … end-of-line  (skipped)
 *   WHITESPACE ::= [ \t\r\n]+          (skipped)
 */
public class Scanner {

    private final String source;
    private int pos    = 0;
    private int line   = 1;
    private int column = 1;

    private final List<Token> tokens = new ArrayList<>();
    private final List<String> errors = new ArrayList<>();

    public Scanner(String source) {
        this.source = source;
    }

    // ---------------------------------------------------------------
    // Public API
    // ---------------------------------------------------------------

    public List<Token> tokenize() {
        while (!isAtEnd()) {
            skipWhitespaceAndComments();
            if (isAtEnd()) break;
            scanToken();
        }
        tokens.add(new Token(TokenType.EOF, "", line, column));
        return tokens;
    }

    public List<String> getErrors() {
        return errors;
    }

    // ---------------------------------------------------------------
    // Core scanning
    // ---------------------------------------------------------------

    private void scanToken() {
        int startLine = line;
        int startCol  = column;
        char c = advance();

        switch (c) {
            case '+': addToken(TokenType.PLUS,      "+", startLine, startCol); break;
            case '-': addToken(TokenType.MINUS,     "-", startLine, startCol); break;
            case '*': addToken(TokenType.STAR,      "*", startLine, startCol); break;
            case '/': addToken(TokenType.SLASH,     "/", startLine, startCol); break;
            case '(': addToken(TokenType.LPAREN,    "(", startLine, startCol); break;
            case ')': addToken(TokenType.RPAREN,    ")", startLine, startCol); break;
            case ';': addToken(TokenType.SEMICOLON, ";", startLine, startCol); break;

            case ':':
                if (!isAtEnd() && peek() == '=') {
                    advance(); // consume '='
                    addToken(TokenType.ASSIGN, ":=", startLine, startCol);
                } else {
                    errors.add(String.format("Unexpected character ':' at line %d, col %d (did you mean ':='?)",
                            startLine, startCol));
                    addToken(TokenType.UNKNOWN, ":", startLine, startCol);
                }
                break;

            default:
                if (Character.isDigit(c)) {
                    scanInteger(c, startLine, startCol);
                } else if (Character.isLetter(c) || c == '_') {
                    scanIdentifierOrKeyword(c, startLine, startCol);
                } else {
                    errors.add(String.format("Unknown character '%c' at line %d, col %d",
                            c, startLine, startCol));
                    addToken(TokenType.UNKNOWN, String.valueOf(c), startLine, startCol);
                }
        }
    }

    // ---------------------------------------------------------------
    // Multi-character tokens
    // ---------------------------------------------------------------

    private void scanInteger(char first, int startLine, int startCol) {
        StringBuilder sb = new StringBuilder();
        sb.append(first);
        while (!isAtEnd() && Character.isDigit(peek())) {
            sb.append(advance());
        }
        addToken(TokenType.INTEGER, sb.toString(), startLine, startCol);
    }

    private void scanIdentifierOrKeyword(char first, int startLine, int startCol) {
        StringBuilder sb = new StringBuilder();
        sb.append(first);
        while (!isAtEnd() && (Character.isLetterOrDigit(peek()) || peek() == '_')) {
            sb.append(advance());
        }
        String word = sb.toString();
        TokenType type;
        switch (word) {
            case "print": type = TokenType.PRINT; break;
            case "read":  type = TokenType.READ;  break;
            default:      type = TokenType.IDENTIFIER;
        }
        addToken(type, word, startLine, startCol);
    }

    // ---------------------------------------------------------------
    // Skip helpers
    // ---------------------------------------------------------------

    private void skipWhitespaceAndComments() {
        while (!isAtEnd()) {
            char c = peek();
            if (c == ' ' || c == '\t' || c == '\r') {
                advance();
            } else if (c == '\n') {
                advance();
                line++;
                column = 1;
            } else if (c == '/' && peekNext() == '/') {
                // Single-line comment — skip to end of line
                while (!isAtEnd() && peek() != '\n') advance();
            } else {
                break;
            }
        }
    }

    // ---------------------------------------------------------------
    // Primitives
    // ---------------------------------------------------------------

    private char advance() {
        char c = source.charAt(pos++);
        column++;
        return c;
    }

    private char peek() {
        return source.charAt(pos);
    }

    private char peekNext() {
        if (pos + 1 >= source.length()) return '\0';
        return source.charAt(pos + 1);
    }

    private boolean isAtEnd() {
        return pos >= source.length();
    }

    private void addToken(TokenType type, String lexeme, int line, int col) {
        tokens.add(new Token(type, lexeme, line, col));
    }
}
