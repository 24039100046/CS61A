package com.scheme.interpreter;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static com.scheme.interpreter.Pair.nil;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for Reader (parser) and Frame.
 */
class ReaderTest {

    private Buffer bufferFromLine(String line) {
        List<Object> tokens = Tokenizer.tokenizeLine(line);
        List<List<Object>> wrapper = new ArrayList<>();
        wrapper.add(tokens);
        return new Buffer(wrapper.iterator(), false);
    }

    private Object readLine(String line) {
        return Reader.schemeRead(bufferFromLine(line));
    }

    @Test
    void testReadNumber() {
        assertEquals(42L, readLine("42"));
    }

    @Test
    void testReadBoolean() {
        assertEquals(true, readLine("#t"));
        assertEquals(false, readLine("#f"));
    }

    @Test
    void testReadSymbol() {
        assertEquals("hello", readLine("hello"));
    }

    @Test
    void testReadNil() {
        assertSame(nil, readLine("nil"));
    }

    @Test
    void testReadList() {
        Object expr = readLine("(+ 2 2)");
        assertInstanceOf(Pair.class, expr);
        Pair p = (Pair) expr;
        assertEquals("+", p.first);
        assertEquals(2L, ((Pair) p.rest).first);
        assertEquals(2L, ((Pair) ((Pair) p.rest).rest).first);
        assertEquals(nil, ((Pair) ((Pair) p.rest).rest).rest);
    }

    @Test
    void testReadQuote() {
        Object expr = readLine("'(1 2 3)");
        assertInstanceOf(Pair.class, expr);
        Pair p = (Pair) expr;
        assertEquals("quote", p.first);
    }

    @Test
    void testReadNestedList() {
        Object expr = readLine("(+ (* 2 3) 4)");
        assertEquals("(+ (* 2 3) 4)", expr.toString());
    }

    @Test
    void testFrameDefineLookup() {
        Frame global = new Frame(null);
        global.define("x", 42);
        assertEquals(42, global.lookup("x"));
    }

    @Test
    void testFrameUnknownIdentifier() {
        Frame global = new Frame(null);
        assertThrows(SchemeError.class, () -> global.lookup("x"));
    }

    @Test
    void testFrameParentChain() {
        Frame global = new Frame(null);
        global.define("x", 10);
        Frame child = new Frame(global);
        child.define("y", 20);
        assertEquals(10, child.lookup("x"));
        assertEquals(20, child.lookup("y"));
    }

    @Test
    void testFrameShadowing() {
        Frame global = new Frame(null);
        global.define("x", 10);
        Frame child = new Frame(global);
        child.define("x", 99);
        assertEquals(99, child.lookup("x"));
        assertEquals(10, global.lookup("x"));
    }
}
