package com.scheme.interpreter;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Tokenizer for Scheme source code.
 * Converts lines of Scheme source into lists of tokens.
 */
public class Tokenizer {

    private static final Set<Character> NUMERAL_STARTS = Set.of(
            '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', '+', '-', '.'
    );

    private static final Set<Character> SYMBOL_CHARS = initSymbolChars();

    private static Set<Character> initSymbolChars() {
        Set<Character> s = new java.util.HashSet<>();
        s.addAll(NUMERAL_STARTS);
        String extra = "!$%&*/:<=>?@^_~abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
        for (char c : extra.toCharArray()) s.add(c);
        return s;
    }

    private static final Set<Character> STRING_DELIMS = Set.of('"');
    private static final Set<Character> WHITESPACE = Set.of(' ', '\t', '\n', '\r');
    private static final Set<Character> SINGLE_CHAR_TOKENS = Set.of('(', ')', '[', ']', '\'', '`');
    private static final Set<Character> TOKEN_END = initTokenEnd();

    private static Set<Character> initTokenEnd() {
        Set<Character> s = new java.util.HashSet<>();
        s.addAll(WHITESPACE);
        s.addAll(SINGLE_CHAR_TOKENS);
        s.addAll(STRING_DELIMS);
        s.add(',');
        return s;
    }

    public static final Set<Character> DELIMITERS = initDelimiters();

    private static Set<Character> initDelimiters() {
        Set<Character> s = new java.util.HashSet<>(SINGLE_CHAR_TOKENS);
        s.add('.');
        s.add(',');
        return s;
    }

    private static final int MAX_TOKEN_LENGTH = 50;

    /**
     * Tokenize a single line of Scheme source into a list of tokens.
     * Tokens can be: Integer, Double, Boolean, String, or delimiter String.
     */
    public static List<Object> tokenizeLine(String line) {
        List<Object> result = new ArrayList<>();
        int i = 0;
        while (i < line.length()) {
            Object[] tokenResult = nextCandidateToken(line, i);
            String text = (String) tokenResult[0];
            i = (int) tokenResult[1];

            if (text == null) break;

            if (DELIMITERS.contains(text.charAt(0)) && text.length() == 1) {
                result.add(text);
            } else if ("#t".equals(text) || "true".equalsIgnoreCase(text)) {
                result.add(true);
            } else if ("#f".equals(text) || "false".equalsIgnoreCase(text)) {
                result.add(false);
            } else if (",@".equals(text)) {
                result.add(text);
            } else if ("nil".equals(text)) {
                result.add(text);
            } else if (SYMBOL_CHARS.contains(text.charAt(0))) {
                boolean isNumber = false;
                if (NUMERAL_STARTS.contains(text.charAt(0))) {
                    try {
                        result.add(Long.parseLong(text));
                        isNumber = true;
                    } catch (NumberFormatException e1) {
                        try {
                            result.add(Double.parseDouble(text));
                            isNumber = true;
                        } catch (NumberFormatException e2) {
                            // not a number
                        }
                    }
                }
                if (!isNumber) {
                    if (isValidSymbol(text)) {
                        result.add(text.toLowerCase());
                    } else {
                        throw new SchemeError("invalid numeral or symbol: " + text);
                    }
                }
            } else if (STRING_DELIMS.contains(text.charAt(0))) {
                result.add(text);
            } else {
                StringBuilder err = new StringBuilder();
                err.append("warning: invalid token: ").append(text).append("\n");
                err.append("    ").append(line).append("\n");
                err.append("    ");
                for (int j = 0; j < i - text.length(); j++) err.append(" ");
                err.append("^");
                throw new SchemeError(err.toString());
            }
        }
        return result;
    }

    /**
     * Returns {token, nextPosition} for the token starting at position k in line.
     */
    private static Object[] nextCandidateToken(String line, int k) {
        while (k < line.length()) {
            char c = line.charAt(k);
            if (c == ';') {
                return new Object[]{null, line.length()};
            } else if (WHITESPACE.contains(c)) {
                k++;
            } else if (SINGLE_CHAR_TOKENS.contains(c)) {
                // Normalize brackets to parentheses
                if (c == ']') return new Object[]{")", k + 1};
                if (c == '[') return new Object[]{"(", k + 1};
                return new Object[]{String.valueOf(c), k + 1};
            } else if (c == '#') {
                // Boolean values #t and #f
                int end = Math.min(k + 2, line.length());
                return new Object[]{line.substring(k, end), end};
            } else if (c == ',') {
                // Unquote; check for @
                if (k + 1 < line.length() && line.charAt(k + 1) == '@') {
                    return new Object[]{",@", k + 2};
                }
                return new Object[]{String.valueOf(c), k + 1};
            } else if (STRING_DELIMS.contains(c)) {
                // String literals
                if (k + 1 < line.length() && line.charAt(k + 1) == c) {
                    return new Object[]{String.valueOf(c) + c, k + 2};
                }
                StringBuilder s = new StringBuilder();
                k++;
                while (k < line.length()) {
                    char ch = line.charAt(k);
                    if (ch == '"') {
                        checkTokenLength(s.length() + 2);
                        return new Object[]{"\"" + s + "\"", k + 1};
                    } else if (ch == '\\') {
                        if (k + 1 == line.length()) {
                            throw new SchemeError("String ended abruptly");
                        }
                        char next = line.charAt(k + 1);
                        if (next == 'n') {
                            s.append('\n');
                        } else {
                            s.append(next);
                        }
                        k += 2;
                    } else {
                        s.append(ch);
                        k++;
                    }
                }
                throw new SchemeError("String ended abruptly");
            } else {
                int j = k;
                while (j < line.length() && !TOKEN_END.contains(line.charAt(j))) {
                    j++;
                }
                String token = line.substring(k, j);
                checkTokenLength(token.length());
                return new Object[]{token, j};
            }
        }
        return new Object[]{null, line.length()};
    }

    private static void checkTokenLength(int length) {
        if (length > MAX_TOKEN_LENGTH) {
            System.err.println("Warning: Token exceeded the maximum token length " + MAX_TOKEN_LENGTH);
        }
    }

    private static boolean isValidSymbol(String s) {
        if (s.isEmpty()) return false;
        for (char c : s.toCharArray()) {
            if (!SYMBOL_CHARS.contains(c)) return false;
        }
        return true;
    }
}
