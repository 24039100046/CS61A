package com.scheme.interpreter;

import static com.scheme.interpreter.Pair.nil;

/**
 * A Scheme procedure defined as a Java function.
 */
public class BuiltinProcedure extends Procedure {

    public final SchemeFunc pyFunc;
    public final boolean needEnv;
    public final String name;

    public BuiltinProcedure(SchemeFunc pyFunc, boolean needEnv, String name) {
        this.pyFunc = pyFunc;
        this.needEnv = needEnv;
        this.name = name;
    }

    public BuiltinProcedure(SchemeFunc pyFunc, String name) {
        this(pyFunc, false, name);
    }

    @Override
    public String toString() {
        return "#[" + name + "]";
    }
}
