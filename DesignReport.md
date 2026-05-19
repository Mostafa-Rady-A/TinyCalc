# TinyCalc Script Language — Design Report

## 1. Project Overview

TinyCalc is a compiler front-end for a small arithmetic scripting language. It implements
the full pipeline from raw source text to an Abstract Syntax Tree (AST): scanning,
parsing, AST construction, and syntax-error reporting. No code generation or evaluation
is performed — this is purely a front-end.

The implementation is in Java using a handwritten scanner and a handwritten
recursive-descent parser. No parser generators (ANTLR, JavaCC, etc.) were used.

---

## 2. Token Specification

| Token       | Pattern / Description                         | Example       |
|-------------|-----------------------------------------------|---------------|
| INTEGER     | One or more decimal digits `[0-9]+`           | `42`, `0`     |
| IDENTIFIER  | Letter/underscore then letters/digits/underscore | `x`, `result` |
| PRINT       | Keyword `print`                               | `print`       |
| READ        | Keyword `read`                                | `read`        |
| ASSIGN      | Two-character sequence `:=`                   | `:=`          |
| PLUS        | `+`                                           | `+`           |
| MINUS       | `-`                                           | `-`           |
| STAR        | `*`                                           | `*`           |
| SLASH       | `/`                                           | `/`           |
| LPAREN      | `(`                                           | `(`           |
| RPAREN      | `)`                                           | `)`           |
| SEMICOLON   | `;`                                           | `;`           |
| EOF         | End of input (synthetic)                      | —             |

**Ignored:** whitespace (`' '`, `'\t'`, `'\r'`, `'\n'`), single-line comments (`// …`).

Keywords (`print`, `read`) are recognized during identifier scanning: the scanner reads
an identifier and then checks whether the lexeme matches a keyword.

---

## 3. Grammar (EBNF)

```
program     ::= statement* EOF

statement   ::= assignStmt
              | printStmt
              | readStmt

assignStmt  ::= IDENTIFIER ':=' expression ';'
printStmt   ::= 'print' expression ';'
readStmt    ::= 'read'  IDENTIFIER  ';'

expression  ::= term ( ('+' | '-') term )*
term        ::= unary ( ('*' | '/') unary )*
unary       ::= '-' unary
              | primary
primary     ::= INTEGER
              | IDENTIFIER
              | '(' expression ')'
```

**Operator precedence** (lowest to highest):

| Level | Operators | Associativity |
|-------|-----------|---------------|
| 1     | `+`  `-`  | Left          |
| 2     | `*`  `/`  | Left          |
| 3     | unary `-` | Right         |

Precedence is encoded structurally in the grammar: `expression` calls `term`, which calls
`unary`, which calls `primary`. Higher-precedence operators appear deeper in the call chain,
so they bind more tightly.

---

## 4. AST Structure

The AST is a tree of `Node` subclasses defined in `tinycalc/ast/Node.java`.

### Node types

```
Node (abstract)
├── Program                 — root; holds a List<Statement>
├── Statement (abstract)
│   ├── AssignStmt          — fields: name (String), value (Expression)
│   ├── PrintStmt           — fields: expr (Expression)
│   └── ReadStmt            — fields: name (String)
└── Expression (abstract)
    ├── IntLiteral          — fields: value (int)
    ├── Identifier          — fields: name (String)
    ├── UnaryExpr           — fields: operator (char), operand (Expression)
    └── BinaryExpr          — fields: operator (char), left (Expression), right (Expression)
```

Every node stores `line` and `column` for error reporting.

### Example — `b := a * (2 + 3);`

```
AssignStmt [b] (line 1)
└── BinaryExpr [*] (line 1)
    ├── Identifier [a]
    └── BinaryExpr [+] (line 1)
        ├── IntLiteral [2]
        └── IntLiteral [3]
```

The AST uses the **Visitor pattern** (`ASTVisitor<T>` interface) so new passes (e.g., a
type-checker or code generator) can be added without modifying the node classes.
`ASTPrinter` is a concrete visitor that pretty-prints the tree.

---

## 5. Error Handling

### Scanner errors
Reported immediately when an unrecognised character is encountered, e.g.:

```
[SCANNER] Unknown character '@' at line 2, col 9
[SCANNER] Unexpected character ':' at line 3, col 5 (did you mean ':='?)
```

The scanner does not stop — it emits an `UNKNOWN` token and continues so as many errors
as possible are reported in one pass.

### Parser errors
All errors include the line and column of the offending token:

```
[PARSER] Syntax error at line 2, col 3: Expected ':=' after variable name 'x' (found '=')
[PARSER] Syntax error at line 2, col 13: Expected ')' after expression (found ';')
```

**Error recovery** is implemented via *synchronisation*: on a parse error the parser
discards tokens until it finds a `;` (or the start of the next statement), then continues
parsing. This allows multiple errors to be reported in one run.

---

## 6. Optional Extensions Implemented

| Extension      | Description                                              |
|----------------|----------------------------------------------------------|
| Unary minus    | `-expr` parsed in the `unary` rule; produces `UnaryExpr` |
| `read` stmt    | `read x;` parses to `ReadStmt`                           |
| Comments       | `// …` skipped by the scanner                            |
| AST pretty-printer | `ASTPrinter` visitor renders the tree with `├──`/`└──` |
| Error recovery | Parser synchronises after errors to report multiple issues |

---

## 7. File Structure

```
TinyCalc/
├── src/tinycalc/
│   ├── Main.java                   Entry point
│   ├── scanner/
│   │   ├── TokenType.java          Enum of all token types
│   │   ├── Token.java              Token value object
│   │   └── Scanner.java            Handwritten scanner
│   ├── parser/
│   │   ├── ParseException.java     Syntax error exception
│   │   └── Parser.java             Recursive-descent parser
│   └── ast/
│       ├── Node.java               All AST node classes
│       ├── ASTVisitor.java         Visitor interface
│       └── ASTPrinter.java         Pretty-printing visitor
├── tests/
│   ├── valid_01_spec_sample.tc     Sample from project spec
│   ├── valid_02_precedence.tc      Operator precedence tests
│   ├── valid_03_unary_minus.tc     Unary minus tests
│   ├── valid_04_read_print.tc      Read/print tests
│   ├── invalid_01_missing_semicolon.tc
│   ├── invalid_02_wrong_assign.tc
│   ├── invalid_03_unmatched_paren.tc
│   └── invalid_04_unknown_char.tc
└── DesignReport.md                 This document
```

---

## 8. How to Build and Run

```bash
# Compile
mkdir -p out
find src -name "*.java" | xargs javac -d out

# Run built-in demo
java -cp out tinycalc.Main

# Run a source file
java -cp out tinycalc.Main tests/valid_01_spec_sample.tc
```

---

## 9. Design Decisions

**Why recursive descent?**  
Recursive descent maps one-to-one with the grammar rules, making it easy to read,
debug, and extend. Each grammar rule is a method; the call stack mirrors the parse tree.

**Why the Visitor pattern for the AST?**  
It separates tree traversal from node data. Adding a new pass (semantic analysis,
evaluation, code generation) requires only a new class implementing `ASTVisitor<T>`,
with no changes to the node classes themselves.

**Why error recovery?**  
A compiler that stops at the first error frustrates users. Panic-mode synchronisation
at `;` boundaries lets the parser report several errors per run, which is useful for
debugging test programs.
