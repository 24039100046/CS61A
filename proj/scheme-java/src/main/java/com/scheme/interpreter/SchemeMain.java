package com.scheme.interpreter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import static com.scheme.interpreter.Pair.nil;

/**
 * Main entry point for the Scheme interpreter.
 * Provides REPL, file loading, and command-line interface.
 */
public class SchemeMain {

    private static final String PROMPT = "scm> ";

    /**
     * Create the global environment frame with all built-in procedures.
     */
    public static Frame createGlobalFrame() {
        Frame env = new Frame(null);
        env.define("eval",
                new BuiltinProcedure(args -> {
                    Object expr = args[0];
                    Frame e = (Frame) args[args.length - 1];
                    return Evaluator.schemeEval(expr, e);
                }, true, "eval"));
        env.define("apply",
                new BuiltinProcedure(args -> {
                    Procedure proc = (Procedure) args[0];
                    Object argList = args[1];
                    Frame e = (Frame) args[args.length - 1];
                    return Evaluator.completeApply(proc, argList, e);
                }, true, "apply"));
        env.define("undefined", null);
        addBuiltins(env);
        return env;
    }

    /**
     * Add all built-in procedures to the given frame.
     */
    private static void addBuiltins(Frame frame) {
        for (Builtins.BuiltinEntry entry : Builtins.BUILTINS) {
            frame.define(entry.name(),
                    new BuiltinProcedure(entry.func(), entry.needEnv(), entry.procName()));
        }
    }

    /**
     * Evaluate all expressions in a Buffer.
     */
    public static void evalBuffer(Buffer buffer, Frame env, boolean quiet, boolean reportErrors) {
        while (buffer.moreOnLine()) {
            Object expression;
            try {
                expression = Reader.schemeRead(buffer);
            } catch (SchemeError e) {
                if (reportErrors) throw e;
                System.err.println("Error: " + e.getMessage());
                // Skip to end of current expression
                while (buffer.moreOnLine()) buffer.popFirst();
                return;
            }

            try {
                Object result = Evaluator.schemeEval(expression, env);
                if (!quiet && result != null) {
                    System.out.println(SchemeUtils.replStr(result));
                }
            } catch (SchemeError e) {
                if (reportErrors) throw e;
                System.err.println("Error: " + e.getMessage());
            }
        }
    }

    /**
     * Tokenize and flatten all lines from a file into a single token list,
     * then create a Buffer from it so multi-line expressions are parsed correctly.
     */
    public static Buffer bufferFromLines(List<String> rawLines) {
        List<List<Object>> tokenizedLines = new ArrayList<>();
        for (String line : rawLines) {
            List<Object> tokens = Tokenizer.tokenizeLine(line);
            if (!tokens.isEmpty()) {
                tokenizedLines.add(tokens);
            }
        }
        // Flatten all tokens into one "line" so Reader can handle multi-line expressions
        List<Object> allTokens = new ArrayList<>();
        for (List<Object> lineTokens : tokenizedLines) {
            allTokens.addAll(lineTokens);
        }
        List<List<Object>> wrapper = new ArrayList<>();
        wrapper.add(allTokens);
        return new Buffer(wrapper.iterator(), false);
    }

    /**
     * Load and evaluate a .scm file.
     */
    public static void readEvalPrintLoop(String filename, Frame env, boolean quiet, boolean reportErrors) {
        Path path = resolveFile(filename);
        try {
            List<String> lines = Files.readAllLines(path);
            Buffer buffer = bufferFromLines(lines);
            evalBuffer(buffer, env, quiet, reportErrors);
        } catch (IOException e) {
            throw new SchemeError("Could not open file: " + filename);
        }
    }

    /**
     * Resolve a filename, trying with and without .scm extension.
     */
    public static Path resolveFile(String filename) {
        Path p = Paths.get(filename);
        if (Files.exists(p)) return p;

        Path withExt = Paths.get(filename + ".scm");
        if (Files.exists(withExt)) return withExt;

        throw new SchemeError("File not found: " + filename);
    }

    /**
     * Interactive REPL entry point.
     */
    public static void runRepl() {
        Frame env = createGlobalFrame();
        Scanner scanner = new Scanner(System.in);

        System.out.println("CS61A Scheme Interpreter (Java)");
        System.out.println("Press Ctrl+Z then Enter (Windows) to exit.\n");

        while (true) {
            try {
                System.out.print(PROMPT);
                System.out.flush();
                if (!scanner.hasNextLine()) break;
                String line = scanner.nextLine();

                if (line.isBlank()) continue;

                // Collect complete expression (handle multi-line)
                StringBuilder fullExpr = new StringBuilder(line);
                int balance = 0;
                for (char c : line.toCharArray()) {
                    if (c == '(') balance++;
                    else if (c == ')') balance--;
                }

                while (balance > 0 && scanner.hasNextLine()) {
                    System.out.print(".... ");
                    System.out.flush();
                    String nextLine = scanner.nextLine();
                    fullExpr.append("\n").append(nextLine);
                    for (char c : nextLine.toCharArray()) {
                        if (c == '(') balance++;
                        else if (c == ')') balance--;
                    }
                }

                // Tokenize and create buffer
                String expr = fullExpr.toString();
                List<String> rawLines = List.of(expr.split("\n"));
                Buffer buffer = bufferFromLines(rawLines);
                evalBuffer(buffer, env, false, false);

            } catch (SchemeError e) {
                System.err.println("Error: " + e.getMessage());
            } catch (java.io.UncheckedIOException e) {
                System.out.println();
                break;
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }
        }
        System.out.println();
    }

    /**
     * Run a Scheme file.
     */
    public static void runFile(String filename) {
        Frame env = createGlobalFrame();
        readEvalPrintLoop(filename, env, false, true);
    }

    /**
     * Command-line entry point.
     * Usage: java SchemeMain [file.scm]
     */
    public static void main(String[] args) {
        if (args.length == 0) {
            runRepl();
        } else {
            for (String arg : args) {
                runFile(arg);
            }
        }
    }
}
