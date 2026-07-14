package com.scheme.interpreter;

import java.util.Objects;
import java.util.function.Function;

/**
 * A Scheme pair (cons cell). Immutable by design.
 * The empty list is represented by the singleton {@link #nil}.
 */
public class Pair {

    public Object first;
    public Object rest;

    public Pair(Object first, Object rest) {
        this.first = first;
        this.rest = rest;
    }

    /**
     * The unique empty list instance. In Scheme, nil is the only nil value.
     * We check for nil using reference equality (== nil).
     */
    public static final Object nil = new Object() {
        @Override
        public String toString() {
            return "()";
        }
    };

    /**
     * Return a Scheme list after mapping fn to each element.
     */
    public Pair map(Function<Object, Object> fn) {
        Object mapped = fn.apply(this.first);
        if (this.rest == nil) {
            return new Pair(mapped, nil);
        } else if (this.rest instanceof Pair) {
            return new Pair(mapped, ((Pair) this.rest).map(fn));
        } else {
            throw new SchemeError("ill-formed list (cdr is a promise)");
        }
    }

    /**
     * Return a Scheme list after flatmapping fn to each element.
     */
    public Pair flatmap(Function<Object, Object> fn) {
        Object mapped = fn.apply(this.first);
        if (this.rest == nil) {
            return (Pair) mapped;
        } else if (this.rest instanceof Pair) {
            return Builtins.schemeAppend((Pair) mapped, ((Pair) this.rest).flatmap(fn));
        } else {
            throw new SchemeError("ill-formed list (cdr is a promise)");
        }
    }

    /**
     * Length of a proper list. Throws on improper list.
     */
    public int length() {
        int n = 1;
        Object rest = this.rest;
        while (rest instanceof Pair) {
            n++;
            rest = ((Pair) rest).rest;
        }
        if (rest != nil) {
            throw new SchemeError("length attempted on improper list");
        }
        return n;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Pair p)) return false;
        return Objects.equals(this.first, p.first) && Objects.equals(this.rest, p.rest);
    }

    @Override
    public int hashCode() {
        return Objects.hash(first, rest);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("(");
        sb.append(SchemeUtils.replStr(this.first));
        Object rest = this.rest;
        while (rest instanceof Pair p) {
            sb.append(" ").append(SchemeUtils.replStr(p.first));
            rest = p.rest;
        }
        if (rest != nil) {
            sb.append(" . ").append(SchemeUtils.replStr(rest));
        }
        sb.append(")");
        return sb.toString();
    }

    /**
     * Debug representation like Pair(1, Pair(2, nil))
     */
    public String toDebugString() {
        return "Pair(" + SchemeUtils.reprObj(this.first) + ", " + SchemeUtils.reprObj(this.rest) + ")";
    }
}
