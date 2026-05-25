(define (square-expr term)
  `(* ,term ,term))

`(+ ,(square-expr `a) ,(square-expr `b))

(define-macro (check expr)
              `(if ,expr
                   'passed
                   (list 'failed: ',expr)))

(define x 2)

(check (< x 0))

; `(map (lambda (,sym) ,expr) ,vals)

(define-macro (for sym
                vals
                expr)
              `(map (lambda (,sym) ,expr) ,vals))

(define fact
  (lambda (n)
    (if (zero? n)
        1
        (* n (fact (- n 1))))))

(define-macro (trace expr)
              (define operator (car expr))
              `(begin
                 (define original ,operator)
                 (define ,operator
                   (lambda (n)
                     (print (list ',operator n))
                     (original n)))
                 (define result ,expr)
                 (define .operator original)
                 result))

(trace (fact 5))

; 宏的独特能力，就是它能让你完全控制操作数是否被求值、什么时候被求值、被求值多少次。