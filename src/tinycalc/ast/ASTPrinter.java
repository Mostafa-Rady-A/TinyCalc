package tinycalc.ast;

/**
 * Pretty-prints the AST as an indented tree.
 *
 * Example output for  x := 10 + 2;
 *
 *   AssignStmt [x] (line 1)
 *   └── BinaryExpr [+] (line 1)
 *       ├── IntLiteral [10]
 *       └── IntLiteral [2]
 */
public class ASTPrinter implements ASTVisitor<String> {

    public String print(Node node) {
        return node.accept(this);
    }

    @Override
    public String visitProgram(Node.Program node) {
        StringBuilder sb = new StringBuilder();
        sb.append("Program\n");
        for (int i = 0; i < node.statements.size(); i++) {
            boolean last = (i == node.statements.size() - 1);
            String child = node.statements.get(i).accept(this);
            sb.append(indent(child, last));
        }
        return sb.toString().stripTrailing();
    }

    @Override
    public String visitAssign(Node.AssignStmt node) {
        String child = node.value.accept(this);
        return String.format("AssignStmt [%s] (line %d)\n%s",
                node.name, node.line, indent(child, true));
    }

    @Override
    public String visitPrint(Node.PrintStmt node) {
        String child = node.expr.accept(this);
        return String.format("PrintStmt (line %d)\n%s",
                node.line, indent(child, true));
    }

    @Override
    public String visitRead(Node.ReadStmt node) {
        return String.format("ReadStmt [%s] (line %d)", node.name, node.line);
    }

    @Override
    public String visitBinary(Node.BinaryExpr node) {
        String left  = node.left.accept(this);
        String right = node.right.accept(this);
        return String.format("BinaryExpr [%c] (line %d)\n%s%s",
                node.operator, node.line,
                indent(left,  false),
                indent(right, true));
    }

    @Override
    public String visitUnary(Node.UnaryExpr node) {
        String operand = node.operand.accept(this);
        return String.format("UnaryExpr [%c] (line %d)\n%s",
                node.operator, node.line, indent(operand, true));
    }

    @Override
    public String visitIntLiteral(Node.IntLiteral node) {
        return String.format("IntLiteral [%d]", node.value);
    }

    @Override
    public String visitIdentifier(Node.Identifier node) {
        return String.format("Identifier [%s]", node.name);
    }

    // ---------------------------------------------------------------
    // Indentation helpers
    // ---------------------------------------------------------------

    /**
     * Prepends tree-drawing characters to every line of {@code text}.
     * {@code last} controls whether this is the final sibling (└──) or not (├──).
     */
    private String indent(String text, boolean last) {
        String[] lines = text.split("\n", -1);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lines.length; i++) {
            if (i == 0) {
                sb.append(last ? "└── " : "├── ").append(lines[i]).append("\n");
            } else {
                sb.append(last ? "    " : "│   ").append(lines[i]).append("\n");
            }
        }
        return sb.toString();
    }
}
