(define (ascending? s)
  (cond
    [(zero? (length s)) #t]
    [(= 1 (length s)) #t]
    [(= 2 (length s)) (if (<= (car s) (car (cdr s))) #t #f)]
    [else (and (if (<= (car s) (car (cdr s))) #t #f) (ascending? (cdr s)))]))

(define (my-filter pred s)
  (if (null? s)
      s
      (if (pred (car s))
          (cons (car s) (my-filter pred (cdr s)))
          (my-filter pred (cdr s)))))

(define (interleave lst1 lst2)
  (cond
    [(= (length lst1) 0) lst2]
    [(= (length lst2) 0) lst1]
    [else (append (list (car lst1) (car lst2)) (interleave (cdr lst1) (cdr lst2)))]))

(define (no-repeats s)
  (define (in a s)
    (if (null? s)
        #f
        (if (= a (car s))
            #t
            (in a (cdr s)))))
  (define (remove a s)
    (if (= a (car s))
        (cdr s)
        (cons (car s) (remove a (cdr s)))))
  (cond
    [(null? s) s]
    [(null? (cdr s)) s]
    [else
     (if (in (car s) (no-repeats (cdr s)))
         (cons (car s) (remove (car s) (no-repeats (cdr s))))
         (cons (car s) (no-repeats (cdr s))))]))
