package com.scheme.interpreter;

import static com.scheme.interpreter.Pair.nil;

/**
 * Recursive-descent parser that converts tokens from a Buffer into
 * Scheme Pair-based AST structures.
 */
public class Reader {

    /**
     * Read a single Scheme expression from the buffer.
     * Returns the parsed value (Pair, Number, Boolean, String symbol, etc.).
     */
    public static Object schemeRead(Buffer src) {
        Object val = src.popFirst();
        if (val == null) {
            throw new SchemeError("unexpected end of input");
        }

        if ("nil".equals(val)) {
            return nil;
        } else if ("(".equals(val)) {
            return readTail(src);
        } else if ("'".equals(val)) {
            return new Pair("quote", new Pair(schemeRead(src), nil));
        } else if ("`".equals(val)) {
            return new Pair("quasiquote", new Pair(schemeRead(src), nil));
        } else if (",".equals(val)) {
            return new Pair("unquote", new Pair(schemeRead(src), nil));
        } else if (",@".equals(val)) {
            return new Pair("unquote-splicing", new Pair(schemeRead(src), nil));
        } else if (".".equals(val)) {
            throw new SchemeError("unexpected token: .");
        } else if (val instanceof String s && s.startsWith("\"")) {
            return val;
        } else {
            return val; // numbers, booleans, symbols already typed by Tokenizer
        }
    }

    /**
     * Read the rest of a list after the opening '('.
     * Returns a proper Scheme list (Pair chain ending with nil)
     * or an improper list (Pair chain ending with a non-nil value).
     */
    private static Object readTail(Buffer src) {
        Object val = src.popFirst();
        if (val == null) {
            throw new SchemeError("unexpected end of input");
        }
        if (")".equals(val)) {
            return nil;
        }

        // Check for dotted pair notation
        if (".".equals(val)) {
            // (. expr) -> improper list
            Object expr = schemeRead(src);
            Object close = src.popFirst();
            if (!")".equals(close)) {
                throw new SchemeError("expected ) after dotted expression, got " + close);
            }
            return expr;
        }

        // Put back the token by creating a new buffer that starts with it
        // This is a simplified approach: we re-parse the current token
        Object first = readFirst(val, src);
        Object rest = readTail(src);
        return new Pair(first, rest);
    }

    /**
     * Parse the first element of a list, given the first token already popped.
     */
    private static Object readFirst(Object token, Buffer src) {
        if ("nil".equals(token)) {
            return nil;
        } else if ("(".equals(token)) {
            return readTail(src);
        } else if ("'".equals(token)) {
            return new Pair("quote", new Pair(schemeRead(src), nil));
        } else if ("`".equals(token)) {
            return new Pair("quasiquote", new Pair(schemeRead(src), nil));
        } else if (",".equals(token)) {
            return new Pair("unquote", new Pair(schemeRead(src), nil));
        } else if (",@".equals(token)) {
            return new Pair("unquote-splicing", new Pair(schemeRead(src), nil));
        } else {
            return token;
        }
    }
}
