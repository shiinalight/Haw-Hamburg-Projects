# Lab 4 – Flights: Keys, Subqueries, Aggregation and Views

Monthly flight statistics for 2024: which routes exist, how many flights and passengers each route had, and how full the planes were. The lab adds keys to the raw tables, then answers questions with subqueries, joins, `GROUP BY`/`HAVING` and a view.

**Script:** [`Lab4_flights.sql`](Lab4_flights.sql) runs every task in order.

## The data

| Table | Columns | Rows |
|---|---|---|
| `airports` | `airport_code`, `name`, `country`, `continent` | 514 |
| `routes` | `route_id`, `airport_start`, `airport_destination`, `route_distance` (km) | 4,467 |
| `flights` | `year`, `month`, `route`, `nb_flights`, `carrier_type`, `nb_seats` (per flight), `total_nb_passengers`, `total_cargo_and_mail_in_kg` | 93,260 |

Continents are stored in German (`Europa`, `Asien`, `Afrika`, `Amerika`), and so are the airport names (`Brüssel`).

## Results at a glance

| Task | Result |
|---|---|
| 1 | Primary keys on `airports(airport_code)` and `routes(route_id)` |
| 2 | `flights` has 93,260 rows but only 91,775 distinct `(year, month, route, carrier_type)` combinations, so the duplicates are summed into `flights_unique`, which gets the unique composite key |
| 3 | Foreign keys `routes → airports` (start and destination) and `flights → routes`; every existing row satisfies them |
| 4 | Shortest route from Hamburg: **HAM → BRE (Bremen), 103 km**, the same with `=`, `NOT EXISTS` and `JOIN` |
| 5 | **171** destinations are reached from only one departure airport, the same with `GROUP BY` and `NOT EXISTS` |
| 6 | **707,116** passengers flew to Asia in March 2024, the same with `IN` and `JOIN` |
| 7 | **97** destinations had fewer than 1,000 passengers in the year |
| 8 | Hamburg → Brussels seat occupancy ranges from **51.56 %** (April) to **76.53 %** (September) |
| 9 | View `route_statistics`: route, airports, countries, continent, flights, passengers and occupancy per row |
| 10 | Tasks 6–8 rewritten with the view |

---

## 1–3. Keys

```sql
ALTER TABLE airports ADD PRIMARY KEY (airport_code);
ALTER TABLE routes   ADD PRIMARY KEY (route_id);
```

A key on `(year, month, route, carrier_type)` cannot be added to `flights` directly, because some combinations appear more than once. Grouping by those four columns and summing the counts gives one row per combination:

```sql
CREATE TABLE flights_unique AS
SELECT year, month, route, carrier_type,
       SUM(nb_flights)                 AS nb_flights,
       SUM(total_nb_passengers)        AS total_nb_passengers,
       SUM(total_cargo_and_mail_in_kg) AS total_cargo_and_mail_in_kg
FROM flights
GROUP BY year, month, route, carrier_type;

ALTER TABLE flights_unique
ADD CONSTRAINT flights_unique_key UNIQUE (year, month, route, carrier_type);
```

The foreign keys connect the three tables: a route starts and ends at known airports, and every flight row belongs to a known route.

## 4. Shortest route starting at HAM

Three equivalent ways: compare with the minimum (`=`), keep a route only if no shorter one exists (`NOT EXISTS`), or join with the minimum.

```sql
SELECT *
FROM routes
WHERE airport_start = 'HAM'
  AND route_distance = (SELECT MIN(route_distance) FROM routes WHERE airport_start = 'HAM');
```

| route_id | airport_start | airport_destination | route_distance |
|---|---|---|---|
| HAM_BRE | HAM | BRE | 103 |

## 5. Destinations served by only one departure airport

```sql
SELECT airport_destination
FROM routes
GROUP BY airport_destination
HAVING COUNT(DISTINCT airport_start) = 1;
```

The `NOT EXISTS` version keeps a destination if no route with a different start airport leads to it. Both return 171 destinations.

## 6. Passengers to Asia in March 2024

```sql
SELECT SUM(f.total_nb_passengers) AS total_passengers
FROM flights f
JOIN routes r   ON f.route = r.route_id
JOIN airports a ON r.airport_destination = a.airport_code
WHERE f.year = 2024 AND f.month = 3 AND a.continent = 'Asien';
```

Result: **707,116**. The nested `IN` version gives the same number.

## 7. Destinations with fewer than 1,000 passengers per year

```sql
SELECT f.year, r.airport_destination, SUM(f.total_nb_passengers) AS passengers
FROM flights f
JOIN routes r ON f.route = r.route_id
GROUP BY f.year, r.airport_destination
HAVING SUM(f.total_nb_passengers) < 1000;
```

`HAVING` filters after grouping, so the condition applies to the yearly sum, not to single rows. Result: 97 destinations.

## 8. Seat occupancy Hamburg → Brussels, per month of 2024

Occupancy is passengers divided by available seats, where available seats = seats per flight × number of flights. Both are summed over all aircraft types in a month before dividing:

```sql
SELECT f.month,
       ROUND(SUM(f.total_nb_passengers) * 100.0 / SUM(f.nb_seats * f.nb_flights), 2) AS occupancy_percentage
FROM flights f
JOIN routes r ON f.route = r.route_id
WHERE f.year = 2024 AND r.airport_start = 'HAM' AND r.airport_destination = 'BRU'
GROUP BY f.month
ORDER BY f.month;
```

| Month | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 | 11 | 12 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Occupancy (%) | 53.64 | 59.86 | 75.78 | 51.56 | 67.19 | 64.83 | 68.23 | 65.14 | 76.53 | 72.64 | 65.94 | 67.84 |

`* 100.0` makes the division decimal. Dividing two integers in PostgreSQL drops the decimal part, so passengers / seats alone would always give 0.

## 9–10. View `route_statistics`

The view joins `flights`, `routes` and `airports` (twice: once for the start, once for the destination), so later queries need no joins. The full definition and the three rewritten queries are in [`Lab4_flights.sql`](Lab4_flights.sql).

### Notes from checking the view queries against the data

Task 10.6 gives the same 707,116 as task 6. Tasks 10.7 and 10.8 do not quite match their originals:

- **10.7** groups by `destination_airport_name`. Two airports share the name *Basel-Mulhouse* (`BSL` and `MLH`), so they are merged and the query returns 96 destinations instead of 97.
- **10.8** reads `occupancy_percentage` row by row. A month with several aircraft types has several rows, so the query returns 30 rows instead of 12, and the values are not the weighted monthly figures from task 8.

Both are fixed by adding the airport codes and `nb_seats` to the view, grouping by code, and summing before dividing:

```sql
-- extra columns in the view
a1.airport_code AS start_airport_code,
a2.airport_code AS destination_airport_code,
f.nb_seats,

-- 10.8 with the extended view: matches task 8 exactly
SELECT month,
       ROUND(SUM(total_nb_passengers) * 100.0 / SUM(nb_seats * nb_flights), 2) AS occupancy_percentage
FROM route_statistics
WHERE year = 2024 AND start_airport_code = 'HAM' AND destination_airport_code = 'BRU'
GROUP BY month
ORDER BY month;
```
