package com.scheme.interpreter;

import static com.scheme.interpreter.Pair.nil;

/**
 * A procedure defined by a lambda expression or define form.
 * Captures the defining environment to implement lexical scoping (closures).
 */
public class LambdaProcedure extends Procedure {

    public final Object formals;  // Scheme list of symbols
    public final Object body;     // Scheme list of expressions
    public final Frame env;       // Environment at definition time

    public LambdaProcedure(Object formals, Object body, Frame env) {
        if (!(env instanceof Frame)) {
            throw new IllegalArgumentException("env must be of type Frame");
        }
        SchemeUtils.validateType(formals, SchemeUtils::isSchemeList, 0, "LambdaProcedure");
        SchemeUtils.validateType(body, SchemeUtils::isSchemeList, 1, "LambdaProcedure");
        this.formals = formals;
        this.body = body;
        this.env = env;
    }

    @Override
    public String toString() {
        return new Pair("lambda", new Pair(formals, body)).toString();
    }

    /**
     * Debug representation.
     */
    public String toDebugString() {
        return "LambdaProcedure(" + repr(formals) + ", " + repr(body) + ", " + env + ")";
    }

    private static String repr(Object o) {
        if (o == nil) return "nil";
        if (o instanceof Pair p) return p.toDebugString();
        return String.valueOf(o);
    }
}
