package tinycalc.ast;

import java.util.List;

/**
 * AST node definitions for TinyCalc.
 *
 * Node hierarchy:
 *
 *  Node (abstract)
 *  ├── Statement (abstract)
 *  │   ├── AssignStmt       x := expr ;
 *  │   ├── PrintStmt        print expr ;
 *  │   └── ReadStmt         read x ;
 *  └── Expression (abstract)
 *      ├── IntLiteral       42
 *      ├── Identifier       x
 *      ├── UnaryExpr        - expr
 *      └── BinaryExpr       expr op expr
 */
public abstract class Node {

    /** Line in the source where this node begins. */
    public int line;
    /** Column in the source where this node begins. */
    public int column;

    /** Accept a visitor (Visitor pattern). */
    public abstract <T> T accept(ASTVisitor<T> visitor);

    // ==============================================================
    // Statement nodes
    // ==============================================================

    public static abstract class Statement extends Node {}

    /** x := expr ; */
    public static class AssignStmt extends Statement {
        public final String name;
        public final Expression value;

        public AssignStmt(String name, Expression value, int line, int col) {
            this.name  = name;
            this.value = value;
            this.line  = line;
            this.column = col;
        }

        @Override public <T> T accept(ASTVisitor<T> v) { return v.visitAssign(this); }
    }

    /** print expr ; */
    public static class PrintStmt extends Statement {
        public final Expression expr;

        public PrintStmt(Expression expr, int line, int col) {
            this.expr   = expr;
            this.line   = line;
            this.column = col;
        }

        @Override public <T> T accept(ASTVisitor<T> v) { return v.visitPrint(this); }
    }

    /** read x ; */
    public static class ReadStmt extends Statement {
        public final String name;

        public ReadStmt(String name, int line, int col) {
            this.name   = name;
            this.line   = line;
            this.column = col;
        }

        @Override public <T> T accept(ASTVisitor<T> v) { return v.visitRead(this); }
    }

    // ==============================================================
    // Expression nodes
    // ==============================================================

    public static abstract class Expression extends Node {}

    /** Integer literal: 42 */
    public static class IntLiteral extends Expression {
        public final int value;

        public IntLiteral(int value, int line, int col) {
            this.value  = value;
            this.line   = line;
            this.column = col;
        }

        @Override public <T> T accept(ASTVisitor<T> v) { return v.visitIntLiteral(this); }
    }

    /** Variable reference: x */
    public static class Identifier extends Expression {
        public final String name;

        public Identifier(String name, int line, int col) {
            this.name   = name;
            this.line   = line;
            this.column = col;
        }

        @Override public <T> T accept(ASTVisitor<T> v) { return v.visitIdentifier(this); }
    }

    /** Unary minus: -expr */
    public static class UnaryExpr extends Expression {
        public final char operator;   // always '-'
        public final Expression operand;

        public UnaryExpr(char operator, Expression operand, int line, int col) {
            this.operator = operator;
            this.operand  = operand;
            this.line     = line;
            this.column   = col;
        }

        @Override public <T> T accept(ASTVisitor<T> v) { return v.visitUnary(this); }
    }

    /** Binary expression: left op right */
    public static class BinaryExpr extends Expression {
        public final char operator;   // '+', '-', '*', '/'
        public final Expression left;
        public final Expression right;

        public BinaryExpr(char operator, Expression left, Expression right, int line, int col) {
            this.operator = operator;
            this.left     = left;
            this.right    = right;
            this.line     = line;
            this.column   = col;
        }

        @Override public <T> T accept(ASTVisitor<T> v) { return v.visitBinary(this); }
    }

    // ==============================================================
    // Program root
    // ==============================================================

    /** The top-level program is a list of statements. */
    public static class Program extends Node {
        public final List<Statement> statements;

        public Program(List<Statement> statements) {
            this.statements = statements;
            this.line   = 1;
            this.column = 1;
        }

        @Override public <T> T accept(ASTVisitor<T> v) { return v.visitProgram(this); }
    }
}
