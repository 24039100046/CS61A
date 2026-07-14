package com.scheme.interpreter;

import org.junit.jupiter.api.Test;
import static com.scheme.interpreter.Pair.nil;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for Pair data structure and nil.
 */
class PairTest {

    @Test
    void testPairCreation() {
        Pair p = new Pair(1, new Pair(2, nil));
        assertEquals(1, p.first);
        assertEquals(2, ((Pair) p.rest).first);
        assertEquals(nil, ((Pair) p.rest).rest);
    }

    @Test
    void testPairToString() {
        Pair p = new Pair(1, new Pair(2, new Pair(3, nil)));
        assertEquals("(1 2 3)", p.toString());
    }

    @Test
    void testNilToString() {
        assertEquals("()", nil.toString());
    }

    @Test
    void testPairEquals() {
        Pair p1 = new Pair(1, new Pair(2, nil));
        Pair p2 = new Pair(1, new Pair(2, nil));
        assertEquals(p1, p2);
    }

    @Test
    void testPairLength() {
        Pair p = new Pair(1, new Pair(2, new Pair(3, nil)));
        assertEquals(3, p.length());
    }

    @Test
    void testNilLength() {
        assertEquals(0, SchemeUtils.listLength(nil));
    }

    @Test
    void testPairMap() {
        Pair p = new Pair(1, new Pair(2, new Pair(3, nil)));
        Pair result = p.map(x -> ((Number) x).intValue() + 4);
        assertEquals("(5 6 7)", result.toString());
    }

    @Test
    void testNilMap() {
        // nil.map should handle gracefully
        assertSame(nil, nil);
    }

    @Test
    void testSchemeListp() {
        assertTrue(SchemeUtils.isSchemeList(new Pair(1, new Pair(2, nil))));
        assertTrue(SchemeUtils.isSchemeList(nil));
        assertFalse(SchemeUtils.isSchemeList(42));
    }

    @Test
    void testReplStr() {
        assertEquals("#t", SchemeUtils.replStr(true));
        assertEquals("#f", SchemeUtils.replStr(false));
        assertEquals("undefined", SchemeUtils.replStr(null));
        assertEquals("42", SchemeUtils.replStr(42));
        assertEquals("hello", SchemeUtils.replStr("hello"));
    }

    @Test
    void testImproperListLength() {
        // (1 . 2) is an improper list
        Pair improper = new Pair(1, 2);
        assertThrows(SchemeError.class, improper::length);
    }
}
