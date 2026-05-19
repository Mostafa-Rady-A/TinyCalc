package tinycalc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import tinycalc.ast.ASTPrinter;
import tinycalc.ast.Node;
import tinycalc.parser.Parser;
import tinycalc.scanner.Scanner;
import tinycalc.scanner.Token;

/**
 * TinyCalc compiler front-end entry point.
 *
 * Usage:
 *   java tinycalc.Main <source-file>
 *   java tinycalc.Main           (reads from stdin interactively)
 */
public class Main {

    public static void main(String[] args) throws IOException {
        String source;

        if (args.length >= 1) {
            source = new String(Files.readAllBytes(Paths.get(args[0])));
            System.out.println("=== TinyCalc Front-End ===");
            System.out.println("Source file : " + args[0]);
        } else {
            // Inline demo: run the sample program from the project spec
            source =
                "// Sample program from the project specification\n" +
                "x := 10;\n" +
                "y := x + 5;\n" +
                "print y;\n" +
                "read n;\n" +
                "result := (n + 3) * 2;\n" +
                "print result;\n" +
                "a := 4;\n" +
                "b := a * (2 + 3);\n" +
                "print b;\n";



            System.out.println("=== TinyCalc Front-End (built-in demo) ===");
            System.out.println("Source:");
            System.out.println("-------");
            System.out.println(source);
        }

        run(source);
    }

    public static void run(String source) {
        // ── Phase 1: Scanning ──────────────────────────────────────
        Scanner scanner = new Scanner(source);
        List<Token> tokens = scanner.tokenize();

        System.out.println("=== Tokens ===");
        for (Token t : tokens) {
            System.out.println("  " + t);
        }

        if (!scanner.getErrors().isEmpty()) {
            System.out.println("\n=== Scanner Errors ===");
            for (String e : scanner.getErrors()) {
                System.err.println("  [SCANNER] " + e);
            }
        }

        // ── Phase 2: Parsing ───────────────────────────────────────
        Parser parser = new Parser(tokens);
        Node.Program program = parser.parse();

        if (!parser.getErrors().isEmpty()) {
            System.out.println("\n=== Parser Errors ===");
            for (String e : parser.getErrors()) {
                System.err.println("  [PARSER] " + e);
            }
            System.out.println("\nParsing completed with errors — partial AST may follow.");
        }

        // ── Phase 3: AST pretty-print ──────────────────────────────
        System.out.println("\n=== Abstract Syntax Tree ===");
        ASTPrinter printer = new ASTPrinter();
        System.out.println(printer.print(program));

        // Summary
        boolean success = scanner.getErrors().isEmpty() && parser.getErrors().isEmpty();
        System.out.println("\n=== Result ===");
        System.out.println(success
                ? "Compilation front-end: SUCCESS (no errors)"
                : "Compilation front-end: FAILED (see errors above)");
    }
}
