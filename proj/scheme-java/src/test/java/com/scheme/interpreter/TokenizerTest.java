package com.scheme.interpreter;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for Tokenizer.
 */
class TokenizerTest {

    @Test
    void testTokenizeNumbers() {
        List<Object> tokens = Tokenizer.tokenizeLine("42 3.14 -5 +10");
        assertEquals(42L, tokens.get(0));
        assertEquals(3.14, tokens.get(1));
        assertEquals(-5L, tokens.get(2));
        assertEquals(10L, tokens.get(3));
    }

    @Test
    void testTokenizeBooleans() {
        List<Object> tokens = Tokenizer.tokenizeLine("#t #f true false");
        assertEquals(true, tokens.get(0));
        assertEquals(false, tokens.get(1));
        assertEquals(true, tokens.get(2));
        assertEquals(false, tokens.get(3));
    }

    @Test
    void testTokenizeSymbols() {
        List<Object> tokens = Tokenizer.tokenizeLine("define x + hello-world");
        assertEquals("define", tokens.get(0));
        assertEquals("x", tokens.get(1));
        assertEquals("+", tokens.get(2));
        assertEquals("hello-world", tokens.get(3));
    }

    @Test
    void testTokenizeSymbolsLowerCase() {
        // Symbols should be converted to lowercase
        List<Object> tokens = Tokenizer.tokenizeLine("Hello WORLD");
        assertEquals("hello", tokens.get(0));
        assertEquals("world", tokens.get(1));
    }

    @Test
    void testTokenizeParentheses() {
        List<Object> tokens = Tokenizer.tokenizeLine("( ) [ ]");
        assertEquals("(", tokens.get(0));
        assertEquals(")", tokens.get(1));
        assertEquals("(", tokens.get(2)); // [ -> (
        assertEquals(")", tokens.get(3)); // ] -> )
    }

    @Test
    void testTokenizeQuote() {
        List<Object> tokens = Tokenizer.tokenizeLine("' ` , ,@");
        assertEquals("'", tokens.get(0));
        assertEquals("`", tokens.get(1));
        assertEquals(",", tokens.get(2));
        assertEquals(",@", tokens.get(3));
    }

    @Test
    void testTokenizeStrings() {
        List<Object> tokens = Tokenizer.tokenizeLine("\"hello\" \"world\"");
        assertEquals("\"hello\"", tokens.get(0));
        assertEquals("\"world\"", tokens.get(1));
    }

    @Test
    void testTokenizeNil() {
        List<Object> tokens = Tokenizer.tokenizeLine("nil");
        assertEquals("nil", tokens.get(0));
    }

    @Test
    void testTokenizeComments() {
        List<Object> tokens = Tokenizer.tokenizeLine("(+ 1 2) ; this is a comment");
        assertEquals(5, tokens.size()); // (, +, 1, 2, )
    }

    @Test
    void testTokenizeExpression() {
        List<Object> tokens = Tokenizer.tokenizeLine("(+ 1 (* 2 3))");
        assertEquals(9, tokens.size());
        assertEquals("(", tokens.get(0));
        assertEquals("+", tokens.get(1));
        assertEquals(1L, tokens.get(2));
    }
}
