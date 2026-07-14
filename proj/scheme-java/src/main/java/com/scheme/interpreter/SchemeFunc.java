package com.scheme.interpreter;

/**
 * A Scheme procedure implemented as a Java functional interface.
 * Supports variadic argument lists.
 */
@FunctionalInterface
public interface SchemeFunc {
    Object apply(Object... args);
}
