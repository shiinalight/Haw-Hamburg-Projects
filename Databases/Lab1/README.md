# Lab 1 – Getting Started with PostgreSQL and pgAdmin 4

First steps with a PostgreSQL database: connect to the server through a graphical client, create tables in the `public` schema of the `postgres` database, and check their contents with a query.

**Group 3, Team 17:** Nooshin Pourkamali, Mohamed Imran Mohamed Rizwan, Gibriel Hussein Zibo

## Results at a glance

| Task | Result |
|---|---|
| 1 | User interface used: **pgAdmin 4**, connected to a local **PostgreSQL 18** server |
| 3 | Table `country_language` (country, language spoken): 41 rows |
| 4 | Table `country` (country, population): 31 rows |

After the lab, the `public` schema contains five tables: `Lab1_task1`, `country`, `country_language`, `emp` and `users`.

---

## Task 3: the `country_language` table

```sql
SELECT * FROM public.country_language;
```

| Column | Type |
|---|---|
| `country` | `character varying(100)` |
| `language_spoken` | `character varying(100)` |

Each row pairs one country with one language spoken there, so a country with several languages appears in several rows. For example, Belgium has three rows (Dutch, French, German), Switzerland has four (German, French, Italian, Romansh) and Spain has four (Spanish, Catalan, Galician, Basque). The query returns 41 rows.

![Task 3: SELECT on country_language in pgAdmin 4](task3_country_language.png)

## Task 4: the `country` table

```sql
SELECT * FROM country;
```

| Column | Type |
|---|---|
| `country` | `text` |
| `population` | `bigint` |

One row per country with its population. `bigint` is used because populations can be larger than the range of a 32-bit `integer` (about 2.1 billion). The query returns 31 rows.

![Task 4: SELECT on country in pgAdmin 4](task4_country.png)
