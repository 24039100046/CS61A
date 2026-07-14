package com.scheme.interpreter;

import java.util.ArrayList;
import java.util.List;

import static com.scheme.interpreter.Pair.nil;
import static com.scheme.interpreter.SchemeUtils.*;

/**
 * Built-in procedures for the Scheme interpreter.
 * Excludes Turtle graphics. Provides ~70+ built-in procedures.
 */
public class Builtins {

    /**
     * List of (name, pyFunc, procName, needEnv) entries.
     */
    public static final List<BuiltinEntry> BUILTINS = new ArrayList<>();

    /**
     * Register a built-in procedure.
     */
    private static void builtin(String name, SchemeFunc func, String procName, boolean needEnv) {
        BUILTINS.add(new BuiltinEntry(name, func, procName, needEnv));
    }

    private static void builtin(String name, SchemeFunc func, boolean needEnv) {
        builtin(name, func, name, needEnv);
    }

    private static void builtin(String name, SchemeFunc func) {
        builtin(name, func, name, false);
    }

    private static void builtin(String name, String alias, SchemeFunc func) {
        builtin(name, func, name, false);
        builtin(alias, func, name, false);
    }

    public record BuiltinEntry(String name, SchemeFunc func, String procName, boolean needEnv) {}

    static {
        // --- Type predicates ---
        builtin("procedure?", Builtins::isProcedure);
        builtin("list?", Builtins::isList);
        builtin("atom?", Builtins::isAtom);
        builtin("boolean?", Builtins::isBoolean);
        builtin("number?", Builtins::isNumber);
        builtin("symbol?", Builtins::isSymbol);
        builtin("string?", Builtins::isString);
        builtin("null?", Builtins::isNull);

        // --- Boolean ---
        builtin("not", Builtins::schemeNot);

        // --- Equality ---
        builtin("equal?", Builtins::schemeEqualp);
        builtin("eq?", Builtins::schemeEqp);

        // --- Pairs ---
        builtin("pair?", Builtins::schemePairp);
        builtin("cons", Builtins::schemeCons);
        builtin("car", Builtins::schemeCar);
        builtin("cdr", Builtins::schemeCdr);
        builtin("set-car!", Builtins::schemeSetCar);
        builtin("set-cdr!", Builtins::schemeSetCdr);
        builtin("length", Builtins::schemeLength);

        // --- Lists ---
        builtin("list", Builtins::schemeList);
        builtin("append", Builtins::schemeAppendList);

        // --- Arithmetic ---
        builtin("+", Builtins::schemeAdd);
        builtin("-", Builtins::schemeSub);
        builtin("*", Builtins::schemeMul);
        builtin("/", Builtins::schemeDiv);
        builtin("expt", Builtins::schemeExpt);
        builtin("abs", Builtins::schemeAbs);
        builtin("quotient", Builtins::schemeQuotient);
        builtin("modulo", Builtins::schemeModulo);
        builtin("remainder", Builtins::schemeRemainder);

        // --- Number functions from java.lang.Math ---
        String[] mathFuncs = {
                "acos", "asin", "atan", "ceil", "cos", "cosh", "floor",
                "log", "log10", "sin", "sinh", "sqrt", "tan", "tanh",
                "degrees", "radians", "trunc", "atan2", "copysign",
                "acosh", "asinh", "atanh", "log1p"
        };
        for (String name : mathFuncs) {
            builtin(name, makeMathFunc(name));
        }
        builtin("log2", args -> {
            checkNums(args);
            return Math.log((double) ((Number) args[0]).doubleValue()) / Math.log(2);
        });

        // --- Number predicates ---
        builtin("integer?", Builtins::schemeIntegerp);
        builtin("even?", Builtins::schemeEvenp);
        builtin("odd?", Builtins::schemeOddp);
        builtin("zero?", Builtins::schemeZerop);

        // --- Comparisons ---
        builtin("=", Builtins::schemeNumEq);
        builtin("<", Builtins::schemeNumLt);
        builtin(">", Builtins::schemeNumGt);
        builtin("<=", Builtins::schemeNumLe);
        builtin(">=", Builtins::schemeNumGe);

        // --- I/O ---
        builtin("display", Builtins::schemeDisplay);
        builtin("print", Builtins::schemePrint);
        builtin("displayln", Builtins::schemeDisplayln);
        builtin("newline", Builtins::schemeNewline);
        builtin("error", Builtins::schemeError);
        builtin("exit", Builtins::schemeExit);
        builtin("print-then-return", Builtins::schemePrintReturn);

        // --- Higher-order functions ---
        builtin("map", Builtins::schemeMap, true);
        builtin("filter", Builtins::schemeFilter, true);
        builtin("reduce", Builtins::schemeReduce, true);

        // --- Load ---
        builtin("load", Builtins::schemeLoad, true);
    }

    // ================================================================
    // Type predicates
    // ================================================================

    private static Object isProcedure(Object... args) {
        return isSchemeProcedure(args[0]);
    }

    private static Object isList(Object... args) {
        return isSchemeList(args[0]);
    }

    private static Object isAtom(Object... args) {
        return isSchemeAtom(args[0]);
    }

    private static Object isBoolean(Object... args) {
        return args[0] instanceof Boolean;
    }

    private static Object isNumber(Object... args) {
        return isSchemeNumber(args[0]);
    }

    private static Object isSymbol(Object... args) {
        return isSchemeSymbol(args[0]);
    }

    private static Object isString(Object... args) {
        return isSchemeString(args[0]);
    }

    private static Object isNull(Object... args) {
        return args[0] == nil;
    }

    // ================================================================
    // Boolean
    // ================================================================

    private static Object schemeNot(Object... args) {
        return !isSchemeTrue(args[0]);
    }

    // ================================================================
    // Equality
    // ================================================================

    private static Object schemeEqualp(Object... args) {
        Object x = args[0], y = args[1];
        if (x instanceof Pair && y instanceof Pair) {
            Pair px = (Pair) x, py = (Pair) y;
            return (Boolean) schemeEqualp(px.first, py.first) && (Boolean) schemeEqualp(px.rest, py.rest);
        } else if (isSchemeNumber(x) && isSchemeNumber(y)) {
            return ((Number) x).doubleValue() == ((Number) y).doubleValue();
        } else {
            return x.getClass() == y.getClass() && x.equals(y);
        }
    }

    private static Object schemeEqp(Object... args) {
        Object x = args[0], y = args[1];
        if (isSchemeNumber(x) && isSchemeNumber(y)) {
            return ((Number) x).doubleValue() == ((Number) y).doubleValue();
        } else if (isSchemeSymbol(x) && isSchemeSymbol(y)) {
            return x.equals(y);
        } else {
            return x == y;
        }
    }

    // ================================================================
    // Pairs
    // ================================================================

    private static Object schemePairp(Object... args) {
        return args[0] instanceof Pair;
    }

    private static Object schemeCons(Object... args) {
        return new Pair(args[0], args[1]);
    }

    private static Object schemeCar(Object... args) {
        validateType(args[0], x -> x instanceof Pair, 0, "car");
        return ((Pair) args[0]).first;
    }

    private static Object schemeCdr(Object... args) {
        validateType(args[0], x -> x instanceof Pair, 0, "cdr");
        return ((Pair) args[0]).rest;
    }

    private static Object schemeSetCar(Object... args) {
        validateType(args[0], x -> x instanceof Pair, 0, "set-car!");
        ((Pair) args[0]).first = args[1];
        return null;
    }

    private static Object schemeSetCdr(Object... args) {
        validateType(args[0], x -> x instanceof Pair, 0, "set-cdr!");
        ((Pair) args[0]).rest = args[1];
        return null;
    }

    private static Object schemeLength(Object... args) {
        validateType(args[0], SchemeUtils::isSchemeList, 0, "length");
        if (args[0] == nil) return 0L;
        return (long) ((Pair) args[0]).length();
    }

    // ================================================================
    // Lists
    // ================================================================

    private static Object schemeList(Object... args) {
        Object result = nil;
        for (int i = args.length - 1; i >= 0; i--) {
            result = new Pair(args[i], result);
        }
        return result;
    }

    public static Pair schemeAppend(Pair first, Object second) {
        return (Pair) schemeAppendList(first, second);
    }

    private static Object schemeAppendList(Object... vals) {
        if (vals.length == 0) return nil;

        Object result = vals[vals.length - 1];
        for (int i = vals.length - 2; i >= 0; i--) {
            Object v = vals[i];
            if (v == nil) continue;
            validateType(v, x -> x instanceof Pair, i, "append");
            Pair vPair = (Pair) v;

            Pair r = new Pair(vPair.first, result);
            Pair p = r;
            v = vPair.rest;
            while (v instanceof Pair vp) {
                p.rest = new Pair(vp.first, result);
                p = (Pair) p.rest;
                v = vp.rest;
            }
            result = r;
        }
        return result;
    }

    // ================================================================
    // Arithmetic
    // ================================================================

    private static void checkNums(Object... vals) {
        for (int i = 0; i < vals.length; i++) {
            if (!isSchemeNumber(vals[i])) {
                throw new SchemeError("operand " + i + " (" + vals[i] + ") is not a number");
            }
        }
    }

    private static double toDouble(Object v) {
        return ((Number) v).doubleValue();
    }

    private static Number ensureInt(double x) {
        if (x == (long) x) return (long) x;
        return x;
    }

    private static Object schemeAdd(Object... args) {
        checkNums(args);
        double sum = 0;
        for (Object v : args) sum += toDouble(v);
        return ensureInt(sum);
    }

    private static Object schemeSub(Object... args) {
        checkNums(args);
        if (args.length == 1) return ensureInt(-toDouble(args[0]));
        double result = toDouble(args[0]);
        for (int i = 1; i < args.length; i++) result -= toDouble(args[i]);
        return ensureInt(result);
    }

    private static Object schemeMul(Object... args) {
        checkNums(args);
        double prod = 1;
        for (Object v : args) prod *= toDouble(v);
        return ensureInt(prod);
    }

    private static Object schemeDiv(Object... args) {
        checkNums(args);
        if (args.length == 1) {
            double denom = toDouble(args[0]);
            if (denom == 0) throw new SchemeError("division by zero");
            return ensureInt(1.0 / denom);
        }
        double result = toDouble(args[0]);
        for (int i = 1; i < args.length; i++) {
            double d = toDouble(args[i]);
            if (d == 0) throw new SchemeError("division by zero");
            result /= d;
        }
        return ensureInt(result);
    }

    private static Object schemeExpt(Object... args) {
        checkNums(args);
        return Math.pow(toDouble(args[0]), toDouble(args[1]));
    }

    private static Object schemeAbs(Object... args) {
        checkNums(args);
        double v = toDouble(args[0]);
        return ensureInt(Math.abs(v));
    }

    private static Object schemeQuotient(Object... args) {
        checkNums(args);
        long a = ((Number) args[0]).longValue();
        long b = ((Number) args[1]).longValue();
        if (b == 0) throw new SchemeError("division by zero");
        return -(-a / b);
    }

    private static Object schemeModulo(Object... args) {
        checkNums(args);
        long a = ((Number) args[0]).longValue();
        long b = ((Number) args[1]).longValue();
        if (b == 0) throw new SchemeError("division by zero");
        long result = a % b;
        return result < 0 ? result + Math.abs(b) : result;
    }

    private static Object schemeRemainder(Object... args) {
        checkNums(args);
        long a = ((Number) args[0]).longValue();
        long b = ((Number) args[1]).longValue();
        if (b == 0) throw new SchemeError("division by zero");
        long result = a % b;
        while (result < 0 && a > 0 || result > 0 && a < 0) {
            result -= b;
        }
        return result;
    }

    // ================================================================
    // Math functions
    // ================================================================

    private static SchemeFunc makeMathFunc(String name) {
        return switch (name) {
            case "acos" -> args -> { checkNums(args); return Math.acos(toDouble(args[0])); };
            case "asin" -> args -> { checkNums(args); return Math.asin(toDouble(args[0])); };
            case "atan" -> args -> { checkNums(args); return Math.atan(toDouble(args[0])); };
            case "ceil" -> args -> { checkNums(args); return (long) Math.ceil(toDouble(args[0])); };
            case "cos" -> args -> { checkNums(args); return Math.cos(toDouble(args[0])); };
            case "cosh" -> args -> { checkNums(args); return Math.cosh(toDouble(args[0])); };
            case "floor" -> args -> { checkNums(args); return (long) Math.floor(toDouble(args[0])); };
            case "log" -> args -> { checkNums(args); return Math.log(toDouble(args[0])); };
            case "log10" -> args -> { checkNums(args); return Math.log10(toDouble(args[0])); };
            case "sin" -> args -> { checkNums(args); return Math.sin(toDouble(args[0])); };
            case "sinh" -> args -> { checkNums(args); return Math.sinh(toDouble(args[0])); };
            case "sqrt" -> args -> { checkNums(args); return Math.sqrt(toDouble(args[0])); };
            case "tan" -> args -> { checkNums(args); return Math.tan(toDouble(args[0])); };
            case "tanh" -> args -> { checkNums(args); return Math.tanh(toDouble(args[0])); };
            case "degrees" -> args -> { checkNums(args); return Math.toDegrees(toDouble(args[0])); };
            case "radians" -> args -> { checkNums(args); return Math.toRadians(toDouble(args[0])); };
            case "trunc" -> args -> { checkNums(args); return (long) toDouble(args[0]); };
            case "atan2" -> args -> { checkNums(args); return Math.atan2(toDouble(args[0]), toDouble(args[1])); };
            case "copysign" -> args -> { checkNums(args); return Math.copySign(toDouble(args[0]), toDouble(args[1])); };
            case "acosh" -> args -> { checkNums(args); double x = toDouble(args[0]); return Math.log(x + Math.sqrt(x * x - 1)); };
            case "asinh" -> args -> { checkNums(args); double x = toDouble(args[0]); return Math.log(x + Math.sqrt(x * x + 1)); };
            case "atanh" -> args -> { checkNums(args); double x = toDouble(args[0]); return 0.5 * Math.log((1 + x) / (1 - x)); };
            case "log1p" -> args -> { checkNums(args); return Math.log1p(toDouble(args[0])); };
            default -> throw new SchemeError("unknown math function: " + name);
        };
    }

    // ================================================================
    // Number predicates
    // ================================================================

    private static Object schemeIntegerp(Object... args) {
        if (!isSchemeNumber(args[0])) return false;
        double x = toDouble(args[0]);
        return x == (long) x;
    }

    private static Object schemeEvenp(Object... args) {
        checkNums(args);
        return ((Number) args[0]).longValue() % 2 == 0;
    }

    private static Object schemeOddp(Object... args) {
        checkNums(args);
        return ((Number) args[0]).longValue() % 2 != 0;
    }

    private static Object schemeZerop(Object... args) {
        checkNums(args);
        return toDouble(args[0]) == 0;
    }

    // ================================================================
    // Comparisons
    // ================================================================

    private static Object schemeNumEq(Object... args) {
        checkNums(args);
        return toDouble(args[0]) == toDouble(args[1]);
    }

    private static Object schemeNumLt(Object... args) {
        checkNums(args);
        return toDouble(args[0]) < toDouble(args[1]);
    }

    private static Object schemeNumGt(Object... args) {
        checkNums(args);
        return toDouble(args[0]) > toDouble(args[1]);
    }

    private static Object schemeNumLe(Object... args) {
        checkNums(args);
        return toDouble(args[0]) <= toDouble(args[1]);
    }

    private static Object schemeNumGe(Object... args) {
        checkNums(args);
        return toDouble(args[0]) >= toDouble(args[1]);
    }

    // ================================================================
    // I/O
    // ================================================================

    private static Object schemeDisplay(Object... args) {
        for (Object val : args) {
            if (isSchemeString(val)) {
                String s = (String) val;
                System.out.print(s.substring(1, s.length() - 1));
            } else {
                System.out.print(replStr(val));
            }
        }
        return null;
    }

    private static Object schemePrint(Object... args) {
        for (int i = 0; i < args.length; i++) {
            System.out.print(replStr(args[i]));
            if (i < args.length - 1) System.out.print(" ");
        }
        System.out.println();
        return null;
    }

    private static Object schemeDisplayln(Object... args) {
        schemeDisplay(args);
        schemeNewline();
        return null;
    }

    private static Object schemeNewline(Object... args) {
        System.out.println();
        System.out.flush();
        return null;
    }

    private static Object schemeError(Object... args) {
        String msg = args.length == 0 || args[0] == null ? "" : replStr(args[0]);
        throw new SchemeError(msg);
    }

    private static Object schemeExit(Object... args) {
        throw new java.io.UncheckedIOException(new java.io.EOFException("exit"));
    }

    private static Object schemePrintReturn(Object... args) {
        System.out.println(replStr(args[0]));
        return args[1];
    }

    // ================================================================
    // Higher-order functions
    // ================================================================

    private static Object schemeMap(Object... args) {
        // args: fn, list, env
        Object fn = args[0], s = args[1];
        Frame env = (Frame) args[args.length - 1];
        validateType(fn, SchemeUtils::isSchemeProcedure, 0, "map");
        validateType(s, SchemeUtils::isSchemeList, 1, "map");
        return ((Pair) s).map(x -> Evaluator.completeApply((Procedure) fn, new Pair(x, nil), env));
    }

    private static Object schemeFilter(Object... args) {
        Object fn = args[0], s = args[1];
        Frame env = (Frame) args[args.length - 1];
        validateType(fn, SchemeUtils::isSchemeProcedure, 0, "filter");
        validateType(s, SchemeUtils::isSchemeList, 1, "filter");

        Pair head = null, current = null;
        while (s instanceof Pair p) {
            Object item = p.first;
            s = p.rest;
            Object keep = Evaluator.completeApply((Procedure) fn, new Pair(item, nil), env);
            if (isSchemeTrue(keep)) {
                if (head == null) {
                    head = new Pair(item, nil);
                    current = head;
                } else {
                    current.rest = new Pair(item, nil);
                    current = (Pair) current.rest;
                }
            }
        }
        return head == null ? nil : head;
    }

    private static Object schemeReduce(Object... args) {
        Object fn = args[0], s = args[1];
        Frame env = (Frame) args[args.length - 1];
        validateType(fn, SchemeUtils::isSchemeProcedure, 0, "reduce");
        validateType(s, x -> x != nil, 1, "reduce");
        validateType(s, SchemeUtils::isSchemeList, 1, "reduce");

        Pair sp = (Pair) s;
        Object value = sp.first;
        s = sp.rest;
        while (s instanceof Pair p) {
            value = Evaluator.completeApply((Procedure) fn,
                    new Pair(value, new Pair(p.first, nil)), env);
            s = p.rest;
        }
        return value;
    }

    // ================================================================
    // Load
    // ================================================================

    private static Object schemeLoad(Object... args) {
        // args: filename, [quiet], env
        if (args.length < 2 || args.length > 3) {
            throw new SchemeError("\"load\" given incorrect number of arguments: " + (args.length - 1));
        }
        Object sym = args[0];
        boolean quiet = args.length > 2 ? (Boolean) args[1] : true;
        Frame env = (Frame) args[args.length - 1];

        if (isSchemeString(sym)) {
            sym = ((String) sym).substring(1, ((String) sym).length() - 1);
        }
        validateType(sym, SchemeUtils::isSchemeSymbol, 0, "load");

        String filename = (String) sym;
        SchemeMain.readEvalPrintLoop(filename, env, quiet, true);
        return null;
    }
}
