; (define (over-or-under num1 num2) 
;   (if (< num1 num2) 
;       -1 
;       (if (= num1 num2) 
;           0 
;           (if (> num1 num2) 
;               1))))

(define (over-or-under num1 num2) 
  (cond ((< num1 num2) -1)
        ((= num1 num2) 0)
        ((> num1 num2) 1)))

; (define (make-adder num) (lambda (inc) (+ num inc)))

(define (make-adder num)
  (define (helper inc) (+ num inc))
  helper)

; (define (composed f g) (lambda (x) (f (g x))))

(define (composed f g)
  (define (helper x) (f (g x)))
  helper)

(define (repeat f n) 
  (define (helper x)
    (cond ((= n 0) x)
          ((= n 1) (f x))
          (else ((repeat f (- n 1)) (f x)))))
  helper)

(define (max a b)
  (if (> a b)
      a
      b))

(define (min a b)
  (if (> a b)
      b
      a))

(define (gcd a b) 
  (cond ((zero? a) b)
        ((zero? b) a)
        (else (gcd (min a b) (modulo (max a b) (min a b))))))
