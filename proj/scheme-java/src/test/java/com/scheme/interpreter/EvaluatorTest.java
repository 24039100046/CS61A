package com.scheme.interpreter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static com.scheme.interpreter.Pair.nil;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the Eval/Apply core, special forms, and built-in procedures.
 * Covers Problems 1-16 from the CS61A Scheme project.
 */
class EvaluatorTest {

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
        Object parsed;
        try {
            parsed = Reader.schemeRead(buf);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse: " + expr, e);
        }
        return Evaluator.schemeEval(parsed, env);
    }

    // ================================================================
    // Problem 1: Frame basics
    // ================================================================

    @Test
    void testFrameDefineAndLookup() {
        Frame f = new Frame(null);
        f.define("x", 42);
        assertEquals(42, f.lookup("x"));
    }

    @Test
    void testFrameUnknownSymbol() {
        Frame f = new Frame(null);
        assertThrows(SchemeError.class, () -> f.lookup("foo"));
    }

    @Test
    void testFrameChain() {
        Frame g = new Frame(null);
        Frame c1 = new Frame(g);
        c1.define("a", 1);
        Frame c2 = new Frame(g);
        c2.define("b", 2);
        assertEquals(1, c1.lookup("a"));
        assertEquals(2, c2.lookup("b"));
    }

    // ================================================================
    // Problem 2: scheme_apply for built-in procedures
    // ================================================================

    @Test
    void testBuiltinAdd() {
        assertEquals(6L, eval("(+ 2 2 2)"));
    }

    @Test
    void testBuiltinAddEmpty() {
        assertEquals(0L, eval("(+)"));
    }

    @Test
    void testBuiltinMul() {
        assertEquals(24L, eval("(* 2 3 4)"));
    }

    @Test
    void testBuiltinSub() {
        assertEquals(-1L, eval("(- 1 2)"));
    }

    @Test
    void testEvalBuiltin() {
        assertEquals(2L, eval("(eval 2)"));
    }

    @Test
    void testApplyBuiltin() {
        assertEquals(3L, eval("(apply + (list 1 2))"));
    }

    // ================================================================
    // Problem 3: scheme_eval
    // ================================================================

    @Test
    void testSimpleEval() {
        assertEquals(4L, eval("(+ 2 2)"));
    }

    @Test
    void testNestedEval() {
        assertEquals(12L, eval("(+ (+ 2 2) (+ 1 3) (* 1 4))"));
    }

    @Test
    void testEvalOrder() {
        // print-then-return prints first arg, returns second
        // (+) prints #[+], returns #[+], then (+ 3 3) = 6
        assertEquals(6L, eval("((print-then-return + +) 3 3)"));
    }

    // ================================================================
    // Problem 4: define
    // ================================================================

    @Test
    void testDefineVariable() {
        assertEquals("x", eval("(define x 10)"));
        assertEquals(10L, eval("x"));
    }

    @Test
    void testDefineExpression() {
        assertEquals("y", eval("(define y (+ 3 4))"));
        assertEquals(7L, eval("y"));
    }

    @Test
    void testDefineRedefine() {
        eval("(define a 5)");
        eval("(define b (* a 2))");
        assertEquals(10L, eval("b"));
        eval("(define a 20)");
        assertEquals(20L, eval("a"));
        assertEquals(10L, eval("b")); // b still uses old value
    }

    // ================================================================
    // Problem 5: quote
    // ================================================================

    @Test
    void testQuote() {
        assertEquals("(+ x 2)", eval("(quote (+ x 2))").toString());
    }

    @Test
    void testQuoteShorthand() {
        assertEquals("(1 2 3)", eval("'(1 2 3)").toString());
    }

    @Test
    void testQuoteSymbol() {
        assertEquals("hello", eval("'hello"));
    }

    // ================================================================
    // Problem 6: eval_all (begin)
    // ================================================================

    @Test
    void testBegin() {
        assertEquals(3L, eval("(begin 1 2 3)"));
    }

    @Test
    void testBeginWithPrint() {
        // (begin (print 2) 3) should print 2 and return 3
        assertEquals(3L, eval("(begin (print 2) 3)"));
    }

    // ================================================================
    // Problem 7: lambda
    // ================================================================

    @Test
    void testLambdaForm() {
        Object result = eval("(lambda (x) (+ x 1))");
        assertInstanceOf(LambdaProcedure.class, result);
    }

    // ================================================================
    // Problem 8: make_child_frame
    // ================================================================

    @Test
    void testLambdaApplication() {
        assertEquals(11L, eval("((lambda (x) (+ x 1)) 10)"));
    }

    @Test
    void testLambdaMultipleArgs() {
        assertEquals(5L, eval("((lambda (x y) (+ x y)) 2 3)"));
    }

    // ================================================================
    // Problem 9: LambdaProcedure apply
    // ================================================================

    @Test
    void testClosure() {
        assertEquals(15L, eval("((lambda (x) ((lambda (y) (+ x y)) 10)) 5)"));
    }

    @Test
    void testDefineLambda() {
        eval("(define (square n) (* n n))");
        assertEquals(25L, eval("(square 5)"));
    }

    // ================================================================
    // Problem 10: define as syntactic sugar for lambda
    // ================================================================

    @Test
    void testDefineFunction() {
        eval("(define (add a b) (+ a b))");
        assertEquals(7L, eval("(add 3 4)"));
    }

    @Test
    void testDefineRecursive() {
        eval("(define (fact n) (if (<= n 1) 1 (* n (fact (- n 1)))))");
        assertEquals(120L, eval("(fact 5)"));
    }

    // ================================================================
    // Problem 11: mu (dynamic scoping)
    // ================================================================

    @Test
    void testMuForm() {
        // f doesn't shadow x, so mu sees the global x=100 (dynamic scope)
        eval("(define (f g) (g 10))");
        eval("(define x 100)");
        assertEquals(110L, eval("(f (mu (y) (+ x y)))"));
    }

    // ================================================================
    // Problem 12: and / or
    // ================================================================

    @Test
    void testAndTrue() {
        assertEquals(true, eval("(and #t #t)"));
    }

    @Test
    void testAndFalse() {
        assertEquals(false, eval("(and #f #t)"));
    }

    @Test
    void testAndShortCircuit() {
        assertEquals(false, eval("(and #f (print 1))"));
    }

    @Test
    void testAndEmpty() {
        assertEquals(true, eval("(and)"));
    }

    @Test
    void testAndLastValue() {
        assertEquals(3L, eval("(and 1 2 3)"));
    }

    @Test
    void testOrTrue() {
        assertEquals(true, eval("(or #t #f)"));
    }

    @Test
    void testOrFirstTrue() {
        assertEquals(10L, eval("(or 10 #f)"));
    }

    @Test
    void testOrShortCircuit() {
        assertEquals(2L, eval("(or #f 2 3)"));
    }

    @Test
    void testOrEmpty() {
        assertEquals(false, eval("(or)"));
    }

    @Test
    void testOrAllFalse() {
        assertEquals(false, eval("(or #f #f #f)"));
    }

    // ================================================================
    // Problem 13: cond
    // ================================================================

    @Test
    void testCondSimple() {
        assertEquals(3L, eval("(cond (#f 2) (#t 3))"));
    }

    @Test
    void testCondElse() {
        assertEquals(42L, eval("(cond (#f 1) (else 42))"));
    }

    @Test
    void testCondMultipleBody() {
        assertEquals(6L, eval("(cond (#t (+ 1 2) 6))"));
    }

    // ================================================================
    // Problem 14: let
    // ================================================================

    @Test
    void testLetSimple() {
        assertEquals(5L, eval("(let ((x 2) (y 3)) (+ x y))"));
    }

    @Test
    void testLetMultipleBody() {
        assertEquals(9L, eval("(let ((x 2) (y 3)) (print x) (* y y))"));
    }

    // ================================================================
    // Problem 15-16: quasiquote / unquote
    // ================================================================

    @Test
    void testQuasiquoteSimple() {
        assertEquals("(1 2 3)", eval("`(1 2 3)").toString());
    }

    @Test
    void testQuasiquoteUnquote() {
        eval("(define x 10)");
        assertEquals("(1 10)", eval("`(1 ,x)").toString());
    }

    @Test
    void testUnquoteOutsideQuasiquote() {
        assertThrows(SchemeError.class, () -> eval("(unquote x)"));
    }

    // ================================================================
    // Built-ins
    // ================================================================

    @Test
    void testIsNull() {
        assertEquals(true, eval("(null? nil)"));
        assertEquals(false, eval("(null? (list 1))"));
    }

    @Test
    void testConsCarCdr() {
        assertEquals(1L, eval("(car (cons 1 2))"));
        assertEquals(2L, eval("(cdr (cons 1 2))"));
    }

    @Test
    void testList() {
        assertEquals("(1 2 3)", eval("(list 1 2 3)").toString());
    }

    @Test
    void testLength() {
        assertEquals(0L, eval("(length nil)"));
        assertEquals(3L, eval("(length (list 1 2 3))"));
    }

    @Test
    void testAppend() {
        assertEquals("(1 2 3 4)", eval("(append (list 1 2) (list 3 4))").toString());
    }

    @Test
    void testMap() {
        eval("(define (add1 x) (+ x 1))");
        assertEquals("(2 3 4)", eval("(map add1 (list 1 2 3))").toString());
    }

    @Test
    void testFilter() {
        eval("(define (even x) (= (modulo x 2) 0))");
        assertEquals("(2 4)", eval("(filter even (list 1 2 3 4))").toString());
    }

    @Test
    void testReduce() {
        assertEquals(6L, eval("(reduce + (list 1 2 3))"));
    }

    @Test
    void testNumberPredicates() {
        assertEquals(true, eval("(integer? 42)"));
        assertEquals(true, eval("(even? 4)"));
        assertEquals(true, eval("(odd? 3)"));
        assertEquals(true, eval("(zero? 0)"));
        assertEquals(false, eval("(zero? 1)"));
    }

    @Test
    void testComparisons() {
        assertEquals(true, eval("(= 5 5)"));
        assertEquals(true, eval("(< 1 5)"));
        assertEquals(true, eval("(> 5 1)"));
        assertEquals(true, eval("(<= 5 5)"));
        assertEquals(true, eval("(>= 5 5)"));
    }

    @Test
    void testNot() {
        assertEquals(true, eval("(not #f)"));
        assertEquals(false, eval("(not #t)"));
        assertEquals(false, eval("(not 1)"));
    }

    @Test
    void testEqual() {
        assertEquals(true, eval("(equal? (list 1 2) (list 1 2))"));
        assertEquals(false, eval("(equal? (list 1 2) (list 1 3))"));
    }

    @Test
    void testEq() {
        assertEquals(true, eval("(eq? 'a 'a)"));
        assertEquals(false, eval("(eq? (cons 1 2) (cons 1 2))"));
    }

    // ================================================================
    // Edge cases
    // ================================================================

    @Test
    void testNonCallable() {
        assertThrows(SchemeError.class, () -> eval("(1 2)"));
    }

    @Test
    void testWrongArgCount() {
        // odd? with extra arg is silently ignored (Scheme spec)
        assertEquals(true, eval("(odd? 1 2)"));
    }

    @Test
    void testBadDefine() {
        assertThrows(SchemeError.class, () -> eval("(define 0 1)"));
    }

    @Test
    void testBadLetBinding() {
        assertThrows(SchemeError.class, () -> eval("(let ((1 2)) 1)"));
    }
}
