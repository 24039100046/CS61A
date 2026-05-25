CREATE TABLE pizzas AS
SELECT
  'Artichoke' AS name,
  12 AS OPEN,
  15 AS CLOSE
UNION
SELECT
  'La Val''s',
  11,
  22
UNION
SELECT
  'Sliver',
  11,
  20
UNION
SELECT
  'Cheeseboard',
  16,
  23
UNION
SELECT
  'Emilia''s',
  13,
  18;

CREATE TABLE meals AS
SELECT
  'breakfast' AS meal,
  11 AS time
UNION
SELECT
  'lunch',
  13
UNION
SELECT
  'dinner',
  19
UNION
SELECT
  'snack',
  22;

CREATE TABLE early AS
SELECT
  name
FROM
  pizzas
WHERE
  OPEN < 13
ORDER BY
  name DESC;

CREATE TABLE study AS
SELECT
  name,
  MAX(14 - OPEN, 0) AS duration
FROM
  pizzas
ORDER BY
  duration DESC;

CREATE TABLE snack AS
SELECT
  name || ' closes at ' || CLOSE AS status
FROM
  pizzas,
  meals
WHERE
  meal = 'snack'
  AND CLOSE >= time;

CREATE TABLE double AS
SELECT
  a.meal AS first,
  b.meal AS SECOND,
  name
FROM
  meals AS a,
  meals AS b,
  pizzas
WHERE
  b.time - a.time > 6
  AND OPEN <= a.time
  AND CLOSE >= b.time;
