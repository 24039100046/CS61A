package com.scheme.interpreter;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * An environment frame that binds Scheme symbols to Scheme values.
 * Frames form a chain via the parent pointer, enabling lexical scoping.
 */
public class Frame {

    private final Map<String, Object> bindings;
    public final Frame parent;

    public Frame(Frame parent) {
        this.bindings = new HashMap<>();
        this.parent = parent;
    }

    /**
     * Define SYMBOL to have VALUE in this frame.
     */
    public void define(String symbol, Object value) {
        bindings.put(symbol, value);
    }

    /**
     * Return the value bound to SYMBOL. Errors if SYMBOL is not found.
     * Walks up the parent chain.
     */
    public Object lookup(String symbol) {
        if (bindings.containsKey(symbol)) {
            return bindings.get(symbol);
        } else if (parent != null) {
            return parent.lookup(symbol);
        }
        throw new SchemeError("unknown identifier: " + symbol);
    }

    /**
     * Return a new child frame whose parent is SELF, binding FORMALS to VALS.
     * Both FORMALS and VALS are Scheme lists (Pairs).
     */
    public Frame makeChildFrame(Object formals, Object vals) {
        int formalLen = SchemeUtils.listLength(formals);
        int valsLen = SchemeUtils.listLength(vals);
        if (formalLen != valsLen) {
            throw new SchemeError("Incorrect number of arguments to function call");
        }

        Frame child = new Frame(this);
        while (formals instanceof Pair f && vals instanceof Pair v) {
            child.define((String) f.first, v.first);
            formals = f.rest;
            vals = v.rest;
        }
        return child;
    }

    @Override
    public String toString() {
        if (parent == null) {
            return "<Global Frame>";
        }
        Map<String, String> sorted = new TreeMap<>();
        for (Map.Entry<String, Object> e : bindings.entrySet()) {
            sorted.put(e.getKey(), SchemeUtils.replStr(e.getValue()));
        }
        StringBuilder sb = new StringBuilder("<{");
        boolean first = true;
        for (Map.Entry<String, String> e : sorted.entrySet()) {
            if (!first) sb.append(", ");
            sb.append(e.getKey()).append(": ").append(e.getValue());
            first = false;
        }
        sb.append("} -> ").append(parent.toString()).append(">");
        return sb.toString();
    }
}
