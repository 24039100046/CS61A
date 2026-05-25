CREATE TABLE parents AS
SELECT
  'abraham' AS parent,
  'barack' AS child
UNION
SELECT
  'abraham',
  'clinton'
UNION
SELECT
  'delano',
  'herbert'
UNION
SELECT
  'fillmore',
  'abraham'
UNION
SELECT
  'fillmore',
  'delano'
UNION
SELECT
  'fillmore',
  'grover'
UNION
SELECT
  'eisenhower',
  'fillmore';

CREATE TABLE dogs AS
SELECT
  'abraham' AS name,
  'long' AS fur,
  26 AS height
UNION
SELECT
  'barack',
  'short',
  52
UNION
SELECT
  'clinton',
  'long',
  47
UNION
SELECT
  'delano',
  'long',
  46
UNION
SELECT
  'eisenhower',
  'short',
  35
UNION
SELECT
  'fillmore',
  'curly',
  32
UNION
SELECT
  'grover',
  'short',
  28
UNION
SELECT
  'herbert',
  'curly',
  31;

CREATE TABLE sizes AS
SELECT
  'toy' AS size,
  24 AS min,
  28 AS max
UNION
SELECT
  'mini',
  28,
  35
UNION
SELECT
  'medium',
  35,
  45
UNION
SELECT
  'standard',
  45,
  60;

-- All dogs with parents ordered by decreasing height of their parent
CREATE TABLE by_parent_height AS
SELECT
  child
FROM
  parents,
  dogs
WHERE
  parent = name
ORDER BY
  - height;

-- The size of each dog
CREATE TABLE size_of_dogs AS
SELECT
  name,
  size
FROM
  dogs,
  sizes
WHERE
  height <= max
  AND height > min;

-- Filling out this helper table is optional
CREATE TABLE siblings AS
SELECT
  a.parent,
  a.child AS name_a,
  b.child AS name_b
FROM
  parents AS a,
  parents AS b
WHERE
  a.parent = b.parent
  AND a.child < b.child;

CREATE TABLE same_size AS
SELECT
  a.size,
  a.name AS name_a,
  b.name AS name_b
FROM
  size_of_dogs AS a,
  size_of_dogs AS b
WHERE
  a.size = b.size
  AND a.name < b.name;

-- Sentences about siblings that are the same size
CREATE TABLE sentences AS
SELECT
  'The two siblings, ' || siblings.name_a || ' and ' || siblings.name_b || ', have the same size: ' || same_size.size
FROM
  siblings,
  same_size
WHERE
  siblings.name_a = same_size.name_a
  AND siblings.name_b = same_size.name_b;

-- Height range for each fur type where all of the heights differ by no more than 30% from the average height
CREATE TABLE low_variance AS
SELECT
  fur,
  max(height) - min(height)
FROM
  dogs
GROUP BY
  fur
HAVING
  min(height) >= avg(height) * 0.7
  AND max(height) <= avg(height) * 1.3;
