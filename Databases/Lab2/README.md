# Lab 2 – Joins and Set Operations

SQL queries that combine tables: `JOIN`, the set operators `UNION`, `INTERSECT` and `EXCEPT`, `LIKE` and `ORDER BY`. The data is a small recipe database and a country database with languages and cities. The lab also starts on Entity-Relationship modelling with a requirements brainstorm.

**Script:** [`Lab2_queries.sql`](Lab2_queries.sql) has every query below.

## The data

| Table | Columns | Rows |
|---|---|---|
| `recipes` | `recipe_id`, `recipe_name`, `difficulty`, `date_created`, `cuisine_type` | 5 |
| `ingredient2recipe` | `recipe_id`, `ingredient_name`, `amount` | 21 |
| `country` | `country`, `population`, `continent` | 238 |
| `country_language` | `country`, `language` (one row per official language) | 338 |
| `country_city` | `country`, `city`, `population` | 834 |

---

## Preparation

### Task 2: SQL queries

All countries in alphabetical order (238 rows):

```sql
SELECT country
FROM country
ORDER BY country;
```

All countries where French is an official language, with their number of inhabitants:

```sql
SELECT c.country, c.population
FROM country c
JOIN country_language cl ON cl.country = c.country
WHERE cl.language = 'French'
ORDER BY c.country;
```

17 countries, from Belgium (11.9 million) to the Democratic Republic of the Congo (112.8 million).

### Task 3: Questions for the customer RippleEffect

RippleEffect is a non-profit that organises swimming competitions, and needs an app and website for them. Three questions for the first requirements session:

1. **Who takes part, and what do you need to know about them?** Only individual swimmers, or also clubs and relay teams? Which personal data must be stored (age group, gender category, club, licence number), and which must not be stored at all?
2. **How is a competition structured?** Does one event have several races (distance, stroke, age group), heats and finals? Is one competition always at one pool on one day, or can it run over several days or venues?
3. **Which results and history should the system keep?** Only final times and rankings, or also split times, disqualifications and personal bests across competitions? Who enters the results, and who can see them on the website?

---

## In-class exercises

### Recipes

| | Query | Result |
|---|---|---|
| 2a | Names of all recipes | 5 recipes |
| 2b | Easy recipes with cuisine type | Greek Salad (Mediterranean), Chocolate Chip Cookies (American) |
| 2c | Ingredients of Spaghetti Carbonara | Spaghetti 200 g, Eggs 2, Parmesan cheese 50 g, Bacon 100 g |
| 2d | Ingredients of all easy recipes | 9 rows (4 for the cookies, 5 for the salad) |
| 2e | Recipes without onions | Chocolate Chip Cookies, Sushi Rolls, Spaghetti Carbonara |

2e is a set difference: all recipes `EXCEPT` the ones that have an onion row.

```sql
SELECT recipe_name FROM recipes
EXCEPT
SELECT r.recipe_name
FROM recipes r
JOIN ingredient2recipe i ON i.recipe_id = r.recipe_id
WHERE i.ingredient_name = 'Onion';
```

A filter `WHERE ingredient_name <> 'Onion'` would not work: it only removes the onion rows, so Greek Salad would still appear through its other ingredients.

### Countries

**4a. Missing data.** 40 countries are in `country` but have no row in `country_language`, for example the United Kingdom, Czechia and Myanmar:

```sql
SELECT country FROM country
EXCEPT
SELECT country FROM country_language;
```

**4b. Improving data quality.** Add the missing rows, for example:

```sql
INSERT INTO country_language (country, language) VALUES ('United Kingdom', 'English');
```

Other quality problems are visible in the data: languages are stored in different forms (`Spanish`, `Castilian (Spanish)`, `None (Spanish has de facto status)`), so a query for `'Spanish'` misses some of them, and Hong Kong and Singapore have a city population larger than the country population.

**5. Queries**

| | Question | Result |
|---|---|---|
| 5a | Countries under 20 million with Spanish as an official language, with `INTERSECT` and with a join | 11 countries, the same with both: Costa Rica, Cuba, Dominican Republic, Ecuador, El Salvador, Equatorial Guinea, Guatemala, Honduras, Nicaragua, Panama, Paraguay |
| 5b | Spanish as the only official language | 15 countries, e.g. Chile, Colombia, Spain, Venezuela |
| 5c | Bobo as an official language or in a city name | Burkina Faso, Mali |
| 5d | A city over 5 million and English as an official language, with `INTERSECT` and with a join | Cameroon, Kenya, Nigeria, Singapore |
| 5e | Over 200 million inhabitants or a city over 20 million | 11 countries, e.g. China, India, Japan, Egypt |
| 5f | More than 20 % of the inhabitants live in the biggest city | 46 countries, from Norway (Oslo, 20.1 %) to Puerto Rico (San Juan, 76.3 %) |

**5b** uses `EXCEPT` to remove every country that also has another language:

```sql
SELECT country FROM country_language WHERE language = 'Spanish'
EXCEPT
SELECT country FROM country_language WHERE language <> 'Spanish';
```

**5f** compares each country's biggest city with its population. The correlated subquery finds the biggest city of the current country:

```sql
SELECT c.country, cc.city,
       ROUND(cc.population * 100.0 / c.population, 1) AS percent_in_city
FROM country c
JOIN country_city cc ON cc.country = c.country
WHERE cc.population = (SELECT MAX(population) FROM country_city WHERE country = c.country)
  AND cc.population > 0.2 * c.population
ORDER BY percent_in_city DESC;
```

Hong Kong (104 %) and Singapore (101 %) are also returned, but only because of the data problem in 4b.
