-- DB Lab 2: joins and set operations
-- Tables: recipes(recipe_id, recipe_name, difficulty, date_created, cuisine_type)
--         ingredient2recipe(recipe_id, ingredient_name, amount)
--         country(country, population, continent)
--         country_language(country, language)
--         country_city(country, city, population)

-- ===== Preparation, task 2 =====

-- All countries in alphabetical order
SELECT country
FROM country
ORDER BY country;

-- All countries where French is an official language, with their inhabitants
SELECT c.country, c.population
FROM country c
JOIN country_language cl ON cl.country = c.country
WHERE cl.language = 'French'
ORDER BY c.country;

-- ===== In-class exercises: recipes =====

-- 2a. Names of all recipes
SELECT recipe_name
FROM recipes;

-- 2b. Name and cuisine type of all easy recipes
SELECT recipe_name, cuisine_type
FROM recipes
WHERE difficulty = 'Easy';

-- 2c. Ingredients and amounts for Spaghetti Carbonara
SELECT i.ingredient_name, i.amount
FROM recipes r
JOIN ingredient2recipe i ON i.recipe_id = r.recipe_id
WHERE r.recipe_name = 'Spaghetti Carbonara';

-- 2d. Ingredients and amounts for all easy recipes
SELECT r.recipe_name, i.ingredient_name, i.amount
FROM recipes r
JOIN ingredient2recipe i ON i.recipe_id = r.recipe_id
WHERE r.difficulty = 'Easy'
ORDER BY r.recipe_name;

-- 2e. Recipes without onions (set operator)
SELECT recipe_name FROM recipes
EXCEPT
SELECT r.recipe_name
FROM recipes r
JOIN ingredient2recipe i ON i.recipe_id = r.recipe_id
WHERE i.ingredient_name = 'Onion';

-- ===== In-class exercises: countries =====

-- 4a. Countries in country that are missing in country_language
SELECT country FROM country
EXCEPT
SELECT country FROM country_language
ORDER BY country;

-- 4b. Improve data quality: add the missing language row, e.g.
-- INSERT INTO country_language (country, language) VALUES ('<country>', '<language>');

-- 5a. Small countries (population < 20 million) with Spanish as an official language
-- i. set operator
SELECT country FROM country WHERE population < 20000000
INTERSECT
SELECT country FROM country_language WHERE language = 'Spanish'
ORDER BY country;

-- ii. join
SELECT c.country
FROM country c
LEFT JOIN country_language cl ON cl.country = c.country
WHERE c.population < 20000000
  AND cl.language = 'Spanish'
ORDER BY c.country;

-- 5b. Countries with Spanish as their only official language
SELECT country FROM country_language WHERE language = 'Spanish'
EXCEPT
SELECT country FROM country_language WHERE language <> 'Spanish'
ORDER BY country;

-- 5c. Countries with Bobo as an official language or Bobo in a city's name
SELECT country FROM country_language WHERE language LIKE '%Bobo%'
UNION
SELECT country FROM country_city WHERE city LIKE '%Bobo%';

-- 5d. Countries with a city of more than 5 million and English as an official language
-- i. set operator
SELECT country FROM country_city WHERE population > 5000000
INTERSECT
SELECT country FROM country_language WHERE language = 'English'
ORDER BY country;

-- ii. inner join
SELECT DISTINCT cc.country
FROM country_city cc
JOIN country_language cl ON cl.country = cc.country
WHERE cc.population > 5000000
  AND cl.language = 'English'
ORDER BY cc.country;

-- 5e. Countries with more than 200 million inhabitants or a city of more than 20 million
SELECT country FROM country WHERE population > 200000000
UNION
SELECT country FROM country_city WHERE population > 20000000
ORDER BY country;

-- 5f. Countries where more than 20 % of the inhabitants live in the biggest city
SELECT c.country, cc.city, c.population, cc.population AS city_population,
       ROUND(cc.population * 100.0 / c.population, 1) AS percent_in_city
FROM country c
JOIN country_city cc ON cc.country = c.country
WHERE cc.population = (SELECT MAX(population) FROM country_city WHERE country = c.country)
  AND cc.population > 0.2 * c.population
ORDER BY percent_in_city DESC;
