package com.scheme.interpreter;

import static com.scheme.interpreter.Pair.nil;

/**
 * A procedure defined by a mu expression, which has dynamic scope.
 * Unlike LambdaProcedure, MuProcedure uses the caller's environment when applied.
 */
public class MuProcedure extends Procedure {

    public final Object formals;  // Scheme list of symbols
    public final Object body;     // Scheme list of expressions

    public MuProcedure(Object formals, Object body) {
        this.formals = formals;
        this.body = body;
    }

    @Override
    public String toString() {
        return new Pair("mu", new Pair(formals, body)).toString();
    }

    /**
     * Debug representation.
     */
    public String toDebugString() {
        return "MuProcedure(" + repr(formals) + ", " + repr(body) + ")";
    }

    private static String repr(Object o) {
        if (o == nil) return "nil";
        if (o instanceof Pair p) return p.toDebugString();
        return String.valueOf(o);
    }
}
