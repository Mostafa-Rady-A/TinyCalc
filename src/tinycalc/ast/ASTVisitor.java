package tinycalc.ast;

/**
 * Visitor interface for AST traversal.
 * Implement this to walk the tree for pretty-printing, evaluation, etc.
 */
public interface ASTVisitor<T> {
    T visitProgram(Node.Program node);
    T visitAssign(Node.AssignStmt node);
    T visitPrint(Node.PrintStmt node);
    T visitRead(Node.ReadStmt node);
    T visitBinary(Node.BinaryExpr node);
    T visitUnary(Node.UnaryExpr node);
    T visitIntLiteral(Node.IntLiteral node);
    T visitIdentifier(Node.Identifier node);
}
