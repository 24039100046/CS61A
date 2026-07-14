package com.scheme.interpreter;

import java.util.function.Predicate;

import static com.scheme.interpreter.Pair.nil;

/**
 * Type checking and utility functions for the Scheme interpreter.
 */
public class SchemeUtils {

    // --- Type predicates ---

    public static boolean isSchemeProcedure(Object x) {
        return x instanceof Procedure;
    }

    /**
     * Return whether x is a well-formed list (no cycles assumed).
     */
    public static boolean isSchemeList(Object x) {
        while (x != nil) {
            if (!(x instanceof Pair p)) return false;
            x = p.rest;
        }
        return true;
    }

    public static boolean isSchemeBoolean(Object x) {
        return x instanceof Boolean;
    }

    public static boolean isSchemeNumber(Object x) {
        return x instanceof Number && !(x instanceof Boolean);
    }

    public static boolean isSchemeTrue(Object val) {
        return val instanceof Boolean ? (Boolean) val : true;
    }

    public static boolean isSchemeFalse(Object val) {
        return val instanceof Boolean && !(Boolean) val;
    }

    public static boolean isSchemeString(Object x) {
        return x instanceof String s && s.startsWith("\"");
    }

    public static boolean isSchemeSymbol(Object x) {
        return x instanceof String s && !s.startsWith("\"");
    }

    public static boolean isSchemeNull(Object x) {
        return x == nil || (x != null && x.getClass().getSimpleName().equals("1"));
    }

    /**
     * Returns true if x is nil (the empty list singleton).
     */
    public static boolean isNil(Object x) {
        return x == nil;
    }

    public static boolean isSchemeAtom(Object x) {
        return isSchemeBoolean(x) || isSchemeNumber(x) || isSchemeSymbol(x)
                || isNil(x) || isSchemeString(x);
    }

    public static boolean isSelfEvaluating(Object expr) {
        return (isSchemeAtom(expr) && !isSchemeSymbol(expr)) || expr == null;
    }

    // --- Argument validation ---

    public static Object validateType(Object val, Predicate<Object> predicate, int k, String name) {
        if (!predicate.test(val)) {
            String typeName;
            if (isSchemeSymbol(val)) {
                typeName = "symbol";
            } else if (val == nil) {
                typeName = "nil";
            } else if (val instanceof Pair) {
                typeName = "Pair";
            } else {
                typeName = val == null ? "null" : val.getClass().getSimpleName().toLowerCase();
            }
            throw new SchemeError("argument " + k + " of " + name + " has wrong type (" + typeName + ")");
        }
        return val;
    }

    public static void validateProcedure(Object procedure) {
        if (!isSchemeProcedure(procedure)) {
            String typeName = procedure == null ? "null" : procedure.getClass().getSimpleName().toLowerCase();
            throw new SchemeError(typeName + " is not callable: " + replStr(procedure));
        }
    }

    public static void validateForm(Object expr, int min) {
        validateForm(expr, min, Integer.MAX_VALUE);
    }

    public static void validateForm(Object expr, int min, int max) {
        if (!isSchemeList(expr)) {
            throw new SchemeError("badly formed expression: " + replStr(expr));
        }
        int length = listLength(expr);
        if (length < min) {
            throw new SchemeError("too few operands in form");
        } else if (length > max) {
            throw new SchemeError("too many operands in form");
        }
    }

    public static void validateFormals(Object formals) {
        java.util.Set<String> symbols = new java.util.HashSet<>();
        while (formals instanceof Pair f) {
            Object sym = f.first;
            if (!isSchemeSymbol(sym)) {
                throw new SchemeError("non-symbol: " + sym);
            }
            String symStr = (String) sym;
            if (symbols.contains(symStr)) {
                throw new SchemeError("duplicate symbol: " + symStr);
            }
            symbols.add(symStr);
            formals = f.rest;
        }
        if (formals != nil) {
            throw new SchemeError("non-symbol: " + formals);
        }
    }

    // --- List utilities ---

    public static int listLength(Object expr) {
        if (expr == nil) return 0;
        if (expr instanceof Pair p) {
            try {
                return p.length();
            } catch (SchemeError e) {
                throw new SchemeError("badly formed expression: " + replStr(expr));
            }
        }
        throw new SchemeError("badly formed expression: " + replStr(expr));
    }

    /**
     * Convert a Scheme list to a Java List.
     */
    public static java.util.List<Object> pairToList(Object expr) {
        java.util.List<Object> result = new java.util.ArrayList<>();
        while (expr instanceof Pair p) {
            result.add(p.first);
            expr = p.rest;
        }
        return result;
    }

    // --- String representation ---

    /**
     * Scheme-style string representation of a value.
     */
    public static String replStr(Object val) {
        if (val instanceof Boolean b) {
            return b ? "#t" : "#f";
        }
        if (val == null) {
            return "undefined";
        }
        if (val instanceof String s && !s.isEmpty() && s.charAt(0) == '"') {
            // Properly escape the inner string content
            String inner = s.substring(1, s.length() - 1);
            return "\"" + escapeString(inner) + "\"";
        }
        if (val instanceof Double d) {
            if (d == d.longValue()) return String.valueOf(d.longValue());
            return String.valueOf(d);
        }
        return val.toString();
    }

    private static String escapeString(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '\\' -> sb.append("\\\\");
                case '"' -> sb.append("\\\"");
                case '\n' -> sb.append("\\n");
                case '\t' -> sb.append("\\t");
                case '\r' -> sb.append("\\r");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * Python repr()-like representation for debug.
     */
    public static String reprObj(Object val) {
        if (val instanceof String s) return "\"" + s + "\"";
        if (val instanceof Boolean b) return b ? "True" : "False";
        if (val == nil) return "nil";
        return String.valueOf(val);
    }
}
