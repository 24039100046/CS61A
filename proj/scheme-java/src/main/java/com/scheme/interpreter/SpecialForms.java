package com.scheme.interpreter;

import java.util.HashMap;
import java.util.Map;

import static com.scheme.interpreter.Pair.nil;
import static com.scheme.interpreter.SchemeUtils.*;

/**
 * Implementation of all 12 Scheme special forms.
 * Each method takes the cdr of a special form (expressions after the keyword)
 * and the current environment, and returns the evaluated result.
 */
public class SpecialForms {

    /**
     * Define form: (define name expr) or (define (name params...) body...)
     */
    public static Object doDefineForm(Object expressions, Frame env) {
        validateForm(expressions, 2);
        Object signature = ((Pair) expressions).first;

        if (isSchemeSymbol(signature)) {
            // (define name expr)
            validateForm(expressions, 2, 2);
            Object expr = ((Pair) ((Pair) expressions).rest).first;
            Object value = Evaluator.schemeEval(expr, env);
            env.define((String) signature, value);
            return signature;
        } else if (signature instanceof Pair sigPair && isSchemeSymbol(sigPair.first)) {
            // (define (name params...) body...)
            Object formals = sigPair.rest;
            validateFormals(formals);
            Object body = ((Pair) expressions).rest;
            String name = (String) sigPair.first;
            LambdaProcedure proc = new LambdaProcedure(formals, body, env);
            env.define(name, proc);
            return name;
        } else {
            Object bad = signature instanceof Pair ? ((Pair) signature).first : signature;
            throw new SchemeError("non-symbol: " + bad);
        }
    }

    /**
     * Quote form: (quote expr) or 'expr
     */
    public static Object doQuoteForm(Object expressions, Frame env) {
        validateForm(expressions, 1, 1);
        return ((Pair) expressions).first;
    }

    /**
     * Begin form: (begin expr1 expr2 ...)
     */
    public static Object doBeginForm(Object expressions, Frame env) {
        validateForm(expressions, 1);
        return Evaluator.evalAll(expressions, env);
    }

    /**
     * Lambda form: (lambda (params...) body...)
     */
    public static Object doLambdaForm(Object expressions, Frame env) {
        validateForm(expressions, 2);
        Object formals = ((Pair) expressions).first;
        validateFormals(formals);
        Object body = ((Pair) expressions).rest;
        return new LambdaProcedure(formals, body, env);
    }

    /**
     * If form: (if test consequent [alternative])
     */
    public static Object doIfForm(Object expressions, Frame env) {
        validateForm(expressions, 2, 3);
        Pair exprs = (Pair) expressions;
        if (isSchemeTrue(Evaluator.schemeEval(exprs.first, env))) {
            return Evaluator.schemeEval(((Pair) exprs.rest).first, env);
        } else if (listLength(expressions) == 3) {
            return Evaluator.schemeEval(((Pair) ((Pair) exprs.rest).rest).first, env);
        }
        return null; // undefined
    }

    /**
     * And form (short-circuit): (and expr1 expr2 ...)
     */
    public static Object doAndForm(Object expressions, Frame env) {
        if (isNil(expressions)) return true;

        Object expr = expressions;
        Object result = true;
        while (expr instanceof Pair p) {
            Object value = Evaluator.schemeEval(p.first, env);
            if (isSchemeFalse(value)) return value;
            expr = p.rest;
            result = value;
        }
        return result;
    }

    /**
     * Or form (short-circuit): (or expr1 expr2 ...)
     */
    public static Object doOrForm(Object expressions, Frame env) {
        if (isNil(expressions)) return false;

        Object expr = expressions;
        Object result = false;
        while (expr instanceof Pair p) {
            Object value = Evaluator.schemeEval(p.first, env);
            if (isSchemeTrue(value)) return value;
            expr = p.rest;
            result = value;
        }
        return result;
    }

    /**
     * Cond form: (cond (test1 result1...) (test2 result2...) ... (else result...))
     */
    public static Object doCondForm(Object expressions, Frame env) {
        while (expressions instanceof Pair p) {
            Object clause = p.first;
            validateForm(clause, 1);
            Pair clausePair = (Pair) clause;

            Object test;
            if ("else".equals(clausePair.first)) {
                test = true;
                if (!isNil(p.rest)) {
                    throw new SchemeError("else must be last");
                }
            } else {
                test = Evaluator.schemeEval(clausePair.first, env);
            }

            if (isSchemeTrue(test)) {
                if (isNil(clausePair.rest)) {
                    return test;
                }
                return Evaluator.evalAll(clausePair.rest, env);
            }
            expressions = p.rest;
        }
        return null; // undefined
    }

    /**
     * Let form: (let ((var1 val1) (var2 val2) ...) body...)
     */
    public static Object doLetForm(Object expressions, Frame env) {
        validateForm(expressions, 2);
        Pair exprs = (Pair) expressions;
        Frame letEnv = makeLetFrame(exprs.first, env);
        return Evaluator.evalAll(exprs.rest, letEnv);
    }

    /**
     * Create a child frame with bindings from a let form's binding list.
     */
    private static Frame makeLetFrame(Object bindings, Frame env) {
        if (!isSchemeList(bindings)) {
            throw new SchemeError("bad bindings list in let form");
        }

        Object names = nil;
        Object vals = nil;

        while (bindings instanceof Pair p) {
            Object binding = p.first;
            validateForm(binding, 2, 2);
            Pair bindingPair = (Pair) binding;

            if (!isSchemeSymbol(bindingPair.first)) {
                throw new SchemeError("non-symbol: " + bindingPair.first);
            }
            String name = (String) bindingPair.first;
            Object value = Evaluator.schemeEval(((Pair) bindingPair.rest).first, env);

            names = new Pair(name, names);
            vals = new Pair(value, vals);

            bindings = p.rest;
        }

        validateFormals(names);
        return env.makeChildFrame(names, vals);
    }

    /**
     * Quasiquote form: (quasiquote expr) or `expr
     */
    public static Object doQuasiquoteForm(Object expressions, Frame env) {
        validateForm(expressions, 1, 1);
        return quasiquoteItem(((Pair) expressions).first, env, 1);
    }

    private static Object quasiquoteItem(Object val, Frame env, int level) {
        if (!(val instanceof Pair p)) {
            return val;
        }

        int newLevel = level;

        if ("unquote".equals(p.first)) {
            newLevel--;
            if (newLevel == 0) {
                Object rest = p.rest;
                validateForm(rest, 1, 1);
                return Evaluator.schemeEval(((Pair) rest).first, env);
            }
        } else if ("quasiquote".equals(p.first)) {
            newLevel++;
        }

        final int lambdaLevel = newLevel;
        return p.map(elem -> quasiquoteItem(elem, env, lambdaLevel));
    }

    /**
     * Unquote form - only valid inside quasiquote.
     */
    public static Object doUnquote(Object expressions, Frame env) {
        throw new SchemeError("unquote outside of quasiquote");
    }

    /**
     * Mu form: (mu (params...) body...) - dynamic scoping
     */
    public static Object doMuForm(Object expressions, Frame env) {
        validateForm(expressions, 2);
        Pair exprs = (Pair) expressions;
        Object formals = exprs.first;
        validateFormals(formals);
        Object body = exprs.rest;
        return new MuProcedure(formals, body);
    }

    // --- Special forms dispatch table ---

    @FunctionalInterface
    public interface SpecialFormFunc {
        Object apply(Object expressions, Frame env);
    }

    public static final Map<String, SpecialFormFunc> SPECIAL_FORMS = new HashMap<>();

    static {
        SPECIAL_FORMS.put("and", SpecialForms::doAndForm);
        SPECIAL_FORMS.put("begin", SpecialForms::doBeginForm);
        SPECIAL_FORMS.put("cond", SpecialForms::doCondForm);
        SPECIAL_FORMS.put("define", SpecialForms::doDefineForm);
        SPECIAL_FORMS.put("if", SpecialForms::doIfForm);
        SPECIAL_FORMS.put("lambda", SpecialForms::doLambdaForm);
        SPECIAL_FORMS.put("let", SpecialForms::doLetForm);
        SPECIAL_FORMS.put("or", SpecialForms::doOrForm);
        SPECIAL_FORMS.put("quote", SpecialForms::doQuoteForm);
        SPECIAL_FORMS.put("quasiquote", SpecialForms::doQuasiquoteForm);
        SPECIAL_FORMS.put("unquote", SpecialForms::doUnquote);
        SPECIAL_FORMS.put("mu", SpecialForms::doMuForm);
    }
}
