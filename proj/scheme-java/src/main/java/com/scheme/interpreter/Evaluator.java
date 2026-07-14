package com.scheme.interpreter;

import java.util.ArrayList;
import java.util.List;

import static com.scheme.interpreter.Pair.nil;
import static com.scheme.interpreter.SchemeUtils.*;
import static com.scheme.interpreter.SpecialForms.SPECIAL_FORMS;

/**
 * Core Eval/Apply loop for the Scheme interpreter.
 */
public class Evaluator {

    /**
     * Evaluate Scheme expression EXPR in Frame ENV.
     */
    public static Object schemeEval(Object expr, Frame env) {
        // Evaluate atoms
        if (isSchemeSymbol(expr)) {
            return env.lookup((String) expr);
        } else if (isSelfEvaluating(expr)) {
            return expr;
        }

        // All non-atomic expressions are lists (combinations)
        if (!isSchemeList(expr)) {
            throw new SchemeError("malformed list: " + replStr(expr));
        }

        Pair pair = (Pair) expr;
        Object first = pair.first;
        Object rest = pair.rest;

        // Check for special forms
        if (isSchemeSymbol(first) && SPECIAL_FORMS.containsKey((String) first)) {
            return SPECIAL_FORMS.get((String) first).apply(rest, env);
        }

        // Regular procedure call
        Object procVal = schemeEval(pair.first, env);
        if (!(procVal instanceof Procedure)) {
            throw new SchemeError(SchemeUtils.replStr(procVal) + " is not callable");
        }
        Procedure procedure = (Procedure) procVal;
        if (isNil(rest)) {
            return schemeApply(procedure, nil, env);
        }
        Pair args = ((Pair) rest).map(operand -> schemeEval(operand, env));
        return schemeApply(procedure, args, env);
    }

    /**
     * Apply Scheme PROCEDURE to argument values ARGS (a Scheme list) in Frame ENV.
     */
    public static Object schemeApply(Procedure procedure, Object args, Frame env) {
        validateProcedure(procedure);

        if (procedure instanceof BuiltinProcedure bp) {
            // Convert Pair args to Java array
            List<Object> pyArgs = new ArrayList<>();
            while (args instanceof Pair p) {
                pyArgs.add(p.first);
                args = p.rest;
            }
            if (bp.needEnv) {
                pyArgs.add(env);
            }
            try {
                return bp.pyFunc.apply(pyArgs.toArray());
            } catch (SchemeError e) {
                throw e;
            } catch (Exception e) {
                throw new SchemeError("incorrect number of arguments: " + bp);
            }
        } else if (procedure instanceof LambdaProcedure lp) {
            Frame childEnv = lp.env.makeChildFrame(lp.formals, args);
            return evalAll(lp.body, childEnv);
        } else if (procedure instanceof MuProcedure mp) {
            // Dynamic scoping: use current env, not definition env
            Frame childEnv = env.makeChildFrame(mp.formals, args);
            return evalAll(mp.body, childEnv);
        } else {
            throw new SchemeError("Unexpected procedure: " + procedure);
        }
    }

    /**
     * Evaluate each expression in the Scheme list EXPRESSIONS in Frame ENV,
     * returning the value of the last expression.
     */
    public static Object evalAll(Object expressions, Frame env) {
        if (isNil(expressions)) {
            return null;
        }

        Pair p = (Pair) expressions;
        if (isNil(p.rest)) {
            return schemeEval(p.first, env);
        } else {
            schemeEval(p.first, env);
            return evalAll(p.rest, env);
        }
    }

    /**
     * Apply procedure to args in env; ensure the result is not an Unevaluated.
     * Used by map/filter/reduce for re-entrant evaluation.
     */
    public static Object completeApply(Procedure procedure, Object args, Frame env) {
        validateProcedure(procedure);
        Object val = schemeApply(procedure, args, env);
        if (val instanceof Unevaluated ue) {
            return schemeEval(ue.expr, ue.env);
        }
        return val;
    }

    /**
     * Wrapper for unevaluated expressions (tail call optimization placeholder).
     */
    public static class Unevaluated {
        public final Object expr;
        public final Frame env;

        public Unevaluated(Object expr, Frame env) {
            this.expr = expr;
            this.env = env;
        }
    }
}
