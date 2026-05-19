package tinycalc.parser;

import tinycalc.ast.Node;
import tinycalc.scanner.Token;
import tinycalc.scanner.TokenType;

import java.util.ArrayList;
import java.util.List;

/**
 * Handwritten recursive-descent parser for TinyCalc.
 *
 * Grammar (EBNF):
 *
 *   program     ::= statement* EOF
 *
 *   statement   ::= assignStmt
 *                 | printStmt
 *                 | readStmt
 *
 *   assignStmt  ::= IDENTIFIER ':=' expression ';'
 *   printStmt   ::= 'print' expression ';'
 *   readStmt    ::= 'read'  IDENTIFIER  ';'
 *
 *   expression  ::= term ( ('+' | '-') term )*
 *   term        ::= unary ( ('*' | '/') unary )*
 *   unary       ::= '-' unary
 *                 | primary
 *   primary     ::= INTEGER
 *                 | IDENTIFIER
 *                 | '(' expression ')'
 *
 * Operator precedence (lowest → highest):
 *   +  -    (left-associative)
 *   *  /    (left-associative)
 *   unary - (right-associative)
 */
public class Parser {

    private final List<Token> tokens;
    private int pos = 0;

    // Collect errors instead of crashing on the first one (error recovery)
    private final List<String> errors = new ArrayList<>();

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    // ---------------------------------------------------------------
    // Public API
    // ---------------------------------------------------------------

    public Node.Program parse() {
        List<Node.Statement> stmts = new ArrayList<>();
        while (!isAtEnd()) {
            try {
                stmts.add(statement());
            } catch (ParseException e) {
                errors.add(e.getMessage());
                synchronize(); // skip to next semicolon and keep parsing
            }
        }
        return new Node.Program(stmts);
    }

    public List<String> getErrors() {
        return errors;
    }

    // ---------------------------------------------------------------
    // Statement rules
    // ---------------------------------------------------------------

    private Node.Statement statement() {
        if (check(TokenType.PRINT)) return printStmt();
        if (check(TokenType.READ))  return readStmt();
        if (check(TokenType.IDENTIFIER)) return assignStmt();

        Token t = peek();
        throw new ParseException(
                "Expected a statement (assignment, print, or read) but found '" + t.lexeme + "'",
                t.line, t.column);
    }

    /** assignStmt ::= IDENTIFIER ':=' expression ';' */
    private Node.Statement assignStmt() {
        Token name = consume(TokenType.IDENTIFIER, "Expected variable name");
        consume(TokenType.ASSIGN, "Expected ':=' after variable name '" + name.lexeme + "'");
        Node.Expression value = expression();
        consume(TokenType.SEMICOLON, "Expected ';' after assignment");
        return new Node.AssignStmt(name.lexeme, value, name.line, name.column);
    }

    /** printStmt ::= 'print' expression ';' */
    private Node.Statement printStmt() {
        Token kw = consume(TokenType.PRINT, "Expected 'print'");
        Node.Expression expr = expression();
        consume(TokenType.SEMICOLON, "Expected ';' after print statement");
        return new Node.PrintStmt(expr, kw.line, kw.column);
    }

    /** readStmt ::= 'read' IDENTIFIER ';' */
    private Node.Statement readStmt() {
        Token kw = consume(TokenType.READ, "Expected 'read'");
        Token name = consume(TokenType.IDENTIFIER, "Expected variable name after 'read'");
        consume(TokenType.SEMICOLON, "Expected ';' after read statement");
        return new Node.ReadStmt(name.lexeme, kw.line, kw.column);
    }

    // ---------------------------------------------------------------
    // Expression rules
    // ---------------------------------------------------------------

    /** expression ::= term ( ('+' | '-') term )* */
    private Node.Expression expression() {
        Node.Expression left = term();
        while (check(TokenType.PLUS) || check(TokenType.MINUS)) {
            Token op = advance();
            Node.Expression right = term();
            left = new Node.BinaryExpr(op.lexeme.charAt(0), left, right, op.line, op.column);
        }
        return left;
    }

    /** term ::= unary ( ('*' | '/') unary )* */
    private Node.Expression term() {
        Node.Expression left = unary();
        while (check(TokenType.STAR) || check(TokenType.SLASH)) {
            Token op = advance();
            Node.Expression right = unary();
            left = new Node.BinaryExpr(op.lexeme.charAt(0), left, right, op.line, op.column);
        }
        return left;
    }

    /** unary ::= '-' unary | primary */
    private Node.Expression unary() {
        if (check(TokenType.MINUS)) {
            Token op = advance();
            Node.Expression operand = unary();
            return new Node.UnaryExpr('-', operand, op.line, op.column);
        }
        return primary();
    }

    /** primary ::= INTEGER | IDENTIFIER | '(' expression ')' */
    private Node.Expression primary() {
        if (check(TokenType.INTEGER)) {
            Token t = advance();
            return new Node.IntLiteral(Integer.parseInt(t.lexeme), t.line, t.column);
        }

        if (check(TokenType.IDENTIFIER)) {
            Token t = advance();
            return new Node.Identifier(t.lexeme, t.line, t.column);
        }

        if (check(TokenType.LPAREN)) {
            advance(); // consume '('
            Node.Expression inner = expression();
            consume(TokenType.RPAREN, "Expected ')' after expression");
            return inner;
        }

        Token t = peek();
        throw new ParseException(
                "Expected an expression (number, variable, or '(') but found '" + t.lexeme + "'",
                t.line, t.column);
    }

    // ---------------------------------------------------------------
    // Error recovery — skip tokens until after next ';'
    // ---------------------------------------------------------------

    private void synchronize() {
        while (!isAtEnd()) {
            if (peek().type == TokenType.SEMICOLON) {
                advance(); // consume the ';'
                return;
            }
            // Also stop before the next statement-starting keyword
            TokenType next = peek().type;
            if (next == TokenType.PRINT || next == TokenType.READ
                    || next == TokenType.IDENTIFIER) {
                return;
            }
            advance();
        }
    }

    // ---------------------------------------------------------------
    // Token-stream helpers
    // ---------------------------------------------------------------

    private Token consume(TokenType expected, String errorMsg) {
        if (check(expected)) return advance();
        Token t = peek();
        throw new ParseException(errorMsg + " (found '" + t.lexeme + "')", t.line, t.column);
    }

    private boolean check(TokenType type) {
        return !isAtEnd() && peek().type == type;
    }

    private Token advance() {
        return tokens.get(pos++);
    }

    private Token peek() {
        return tokens.get(pos);
    }

    private boolean isAtEnd() {
        return peek().type == TokenType.EOF;
    }
}
