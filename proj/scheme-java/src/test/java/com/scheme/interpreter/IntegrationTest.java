package com.scheme.interpreter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static com.scheme.interpreter.Pair.nil;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests covering complex Scheme scenarios and programs.
 * Includes tests adapted from tests.scm.
 */
class IntegrationTest {

    private Frame env;

    @BeforeEach
    void setUp() {
        env = SchemeMain.createGlobalFrame();
    }

    private Object eval(String expr) {
        List<Object> tokens = Tokenizer.tokenizeLine(expr);
        List<List<Object>> wrapper = new ArrayList<>();
        wrapper.add(tokens);
        Buffer buf = new Buffer(wrapper.iterator(), false);
        Object parsed = Reader.schemeRead(buf);
        return Evaluator.schemeEval(parsed, env);
    }

    // ================================================================
    // Complex expressions
    // ================================================================

    @Test
    void testComplexArithmetic() {
        assertEquals(60L, eval("(+ 1 2 3 4 5 6 7 8 9 10 (* 1 5))"));
    }

    @Test
    void testDeepNesting() {
        assertEquals(10L, eval("(+ (+ (+ (+ 1 2) 3) 3) 1)"));
    }

    @Test
    void testDiv() {
        assertEquals(5L, eval("(/ 10 2)"));
        assertEquals(0.5, eval("(/ 2)"));
    }

    @Test
    void testReciprocal() {
        assertEquals(0.25, ((Number) eval("(/ 4)")).doubleValue(), 0.001);
    }

    // ================================================================
    // Recursion
    // ================================================================

    @Test
    void testSimpleRecursion() {
        eval("(define (sum-to n) (if (= n 0) 0 (+ n (sum-to (- n 1)))))");
        assertEquals(55L, eval("(sum-to 10)"));
    }

    @Test
    void testFactorial() {
        eval("(define (fact n) (if (<= n 1) 1 (* n (fact (- n 1)))))");
        assertEquals(120L, eval("(fact 5)"));
        assertEquals(1L, eval("(fact 0)"));
    }

    @Test
    void testFibonacci() {
        eval("(define (fib n) (if (<= n 1) n (+ (fib (- n 1)) (fib (- n 2)))))");
        assertEquals(0L, eval("(fib 0)"));
        assertEquals(1L, eval("(fib 1)"));
        assertEquals(8L, eval("(fib 6)"));
    }

    // ================================================================
    // Higher-order functions
    // ================================================================

    @Test
    void testMapWithLambda() {
        assertEquals("(2 3 4)", eval("(map (lambda (x) (+ x 1)) (list 1 2 3))").toString());
    }

    @Test
    void testFilterWithLambda() {
        assertEquals("(2 4)", eval("(filter (lambda (x) (= (modulo x 2) 0)) (list 1 2 3 4))").toString());
    }

    @Test
    void testReduceWithLambda() {
        assertEquals(10L, eval("(reduce (lambda (x y) (+ x y)) (list 1 2 3 4))"));
    }

    // ================================================================
    // Closures
    // ================================================================

    @Test
    void testClosureCapture() {
        eval("(define (make-adder n) (lambda (x) (+ x n)))");
        eval("(define add5 (make-adder 5))");
        assertEquals(15L, eval("(add5 10)"));
    }

    @Test
    void testReturningFunction() {
        eval("(define (compose f g) (lambda (x) (f (g x))))");
        eval("(define (add1 x) (+ x 1))");
        eval("(define (mul2 x) (* x 2))");
        eval("(define add1-mul2 (compose add1 mul2))");
        assertEquals(11L, eval("(add1-mul2 5)"));
    }

    // ================================================================
    // Lists and pairs
    // ================================================================

    @Test
    void testNestedLists() {
        assertEquals("((1 2) (3 4))", eval("(list (list 1 2) (list 3 4))").toString());
    }

    @Test
    void testSetCar() {
        eval("(define p (cons 1 2))");
        eval("(set-car! p 10)");
        assertEquals(10L, eval("(car p)"));
    }

    @Test
    void testSetCarSymbol() {
        eval("(define p (cons 1 2))");
        eval("(set-car! p 'hello)");
        assertEquals("hello", eval("(car p)"));
    }

    @Test
    void testSetCdr() {
        eval("(define p (cons 1 2))");
        eval("(set-cdr! p 20)");
        assertEquals(20L, eval("(cdr p)"));
    }

    // ================================================================
    // Dynamic scope (mu)
    // ================================================================

    @Test
    void testMuVsLambda() {
        // lambda uses definition env (lexical scope)
        eval("(define x 10)");
        eval("(define f (lambda (y) (+ x y)))");
        // Create a new env where x is 100
        eval("(define (call-with-x proc) (let ((x 100)) (proc 5)))");
        assertEquals(15L, eval("(call-with-x f)")); // lexical: x = 10

        // mu uses call env (dynamic scope)
        eval("(define g (mu (y) (+ x y)))");
        assertEquals(105L, eval("(call-with-x g)")); // dynamic: x = 100
    }

    // ================================================================
    // cond form edge cases
    // ================================================================

    @Test
    void testCondOnlyTest() {
        assertEquals(42L, eval("(cond (#t 42))"));
    }

    @Test
    void testCondMultipleClauses() {
        assertEquals(1L, eval("(cond ((< 2 1) 0) ((> 5 4) 1) (else 2))"));
    }

    // ================================================================
    // let form
    // ================================================================

    @Test
    void testLetShadowing() {
        eval("(define x 100)");
        assertEquals(5L, eval("(let ((x 2) (y 3)) (+ x y))"));
    }

    @Test
    void testLetNested() {
        assertEquals(30L, eval("(let ((x 10)) (let ((y 20)) (+ x y)))"));
    }

    // ================================================================
    // if form edge cases
    // ================================================================

    @Test
    void testIfWithoutAlternative() {
        assertEquals(null, eval("(if #f 1)"));
    }

    @Test
    void testIfReturnsCorrectBranch() {
        assertEquals(42L, eval("(if #t 42 99)"));
        assertEquals(99L, eval("(if #f 42 99)"));
    }

    @Test
    void testNonBooleanTruthiness() {
        // Only #f is false in Scheme
        assertEquals(42L, eval("(if 0 42 99)"));
        assertEquals(42L, eval("(if nil 42 99)"));
        assertEquals("hello", eval("(if \"hello\" 'hello 'goodbye)"));
    }

    // ================================================================
    // String operations
    // ================================================================

    @Test
    void testStringPredicate() {
        assertEquals(true, eval("(string? \"hello\")"));
        assertEquals(false, eval("(string? 'hello)"));
    }

    @Test
    void testSymbolPredicate() {
        assertEquals(true, eval("(symbol? 'hello)"));
        assertEquals(false, eval("(symbol? 42)"));
    }

    // ================================================================
    // Math functions
    // ================================================================

    @Test
    void testSqrt() {
        assertEquals(3.0, ((Number) eval("(sqrt 9)")).doubleValue(), 0.001);
    }

    @Test
    void testAbs() {
        assertEquals(5L, eval("(abs -5)"));
    }

    @Test
    void testExpt() {
        assertEquals(8.0, eval("(expt 2 3)"));
    }

    @Test
    void testTrig() {
        assertEquals(0.0, ((Number) eval("(sin 0)")).doubleValue(), 0.001);
        assertEquals(1.0, ((Number) eval("(cos 0)")).doubleValue(), 0.001);
    }
}
