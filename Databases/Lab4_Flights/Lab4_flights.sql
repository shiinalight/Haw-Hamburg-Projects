-- DB Lab 4: flights, routes and airports
-- Tables: airports(airport_code, name, country, continent)
--         routes(route_id, airport_start, airport_destination, route_distance)
--         flights(year, month, route, nb_flights, carrier_type, nb_seats,
--                 total_nb_passengers, total_cargo_and_mail_in_kg)

-- 1. Primary keys
ALTER TABLE airports
ADD PRIMARY KEY (airport_code);

ALTER TABLE routes
ADD PRIMARY KEY (route_id);

-- 2. flights has duplicate (year, month, route, carrier_type) rows,
--    so they are summed into a new table that can take a unique composite key
CREATE TABLE flights_unique AS
SELECT
    year,
    month,
    route,
    carrier_type,
    SUM(nb_flights) AS nb_flights,
    SUM(total_nb_passengers) AS total_nb_passengers,
    SUM(total_cargo_and_mail_in_kg) AS total_cargo_and_mail_in_kg
FROM flights
GROUP BY year, month, route, carrier_type;

ALTER TABLE flights_unique
ADD CONSTRAINT flights_unique_key
UNIQUE (year, month, route, carrier_type);

-- 3. Foreign keys
ALTER TABLE routes
ADD CONSTRAINT fk_routes_start
FOREIGN KEY (airport_start) REFERENCES airports(airport_code);

ALTER TABLE routes
ADD CONSTRAINT fk_routes_destination
FOREIGN KEY (airport_destination) REFERENCES airports(airport_code);

ALTER TABLE flights
ADD CONSTRAINT fk_flights_route
FOREIGN KEY (route) REFERENCES routes(route_id);

-- 4. Shortest route starting at HAM

-- 4a. with =
SELECT *
FROM routes
WHERE airport_start = 'HAM'
  AND route_distance = (
      SELECT MIN(route_distance)
      FROM routes
      WHERE airport_start = 'HAM'
  );

-- 4b. with NOT EXISTS
SELECT *
FROM routes r1
WHERE airport_start = 'HAM'
  AND NOT EXISTS (
      SELECT 1
      FROM routes r2
      WHERE r2.airport_start = 'HAM'
        AND r2.route_distance < r1.route_distance
  );

-- 4c. with JOIN
SELECT r.*
FROM routes r
JOIN (
    SELECT MIN(route_distance) AS min_distance
    FROM routes
    WHERE airport_start = 'HAM'
) m ON r.route_distance = m.min_distance
WHERE r.airport_start = 'HAM';

-- 5. Destinations served by only one departure airport

-- 5a. with GROUP BY
SELECT airport_destination
FROM routes
GROUP BY airport_destination
HAVING COUNT(DISTINCT airport_start) = 1;

-- 5b. with NOT EXISTS
SELECT DISTINCT r1.airport_destination
FROM routes r1
WHERE NOT EXISTS (
    SELECT 1
    FROM routes r2
    WHERE r2.airport_destination = r1.airport_destination
      AND r2.airport_start <> r1.airport_start
);

-- 6. Total passengers flying to Asia in March 2024

-- 6a. with IN
SELECT SUM(total_nb_passengers) AS total_passengers
FROM flights
WHERE year = 2024
  AND month = 3
  AND route IN (
      SELECT route_id
      FROM routes
      WHERE airport_destination IN (
          SELECT airport_code
          FROM airports
          WHERE continent = 'Asien'
      )
  );

-- 6b. with JOIN
SELECT SUM(f.total_nb_passengers) AS total_passengers
FROM flights f
JOIN routes r   ON f.route = r.route_id
JOIN airports a ON r.airport_destination = a.airport_code
WHERE f.year = 2024
  AND f.month = 3
  AND a.continent = 'Asien';

-- 7. Destinations chosen by fewer than 1000 passengers per year
SELECT
    f.year,
    r.airport_destination,
    SUM(f.total_nb_passengers) AS passengers
FROM flights f
JOIN routes r ON f.route = r.route_id
GROUP BY f.year, r.airport_destination
HAVING SUM(f.total_nb_passengers) < 1000;

-- 8. Percentage of seats occupied from Hamburg to Brussels, per month of 2024
SELECT
    f.month,
    ROUND(SUM(f.total_nb_passengers) * 100.0
          / SUM(f.nb_seats * f.nb_flights), 2) AS occupancy_percentage
FROM flights f
JOIN routes r ON f.route = r.route_id
WHERE f.year = 2024
  AND r.airport_start = 'HAM'
  AND r.airport_destination = 'BRU'
GROUP BY f.month
ORDER BY f.month;

-- 9. View
CREATE VIEW route_statistics AS
SELECT
    a1.name      AS start_airport_name,
    a1.country   AS start_country,
    a2.name      AS destination_airport_name,
    a2.country   AS destination_country,
    a2.continent AS destination_continent,
    r.route_id,
    f.year,
    f.month,
    f.nb_flights,
    f.total_nb_passengers,
    ROUND(f.total_nb_passengers * 100.0
          / (f.nb_seats * f.nb_flights), 2) AS occupancy_percentage
FROM flights f
JOIN routes r    ON f.route = r.route_id
JOIN airports a1 ON r.airport_start = a1.airport_code
JOIN airports a2 ON r.airport_destination = a2.airport_code;

-- 10. Exercises 6, 7 and 8 again, using the view

-- 10.6
SELECT SUM(total_nb_passengers) AS total_passengers
FROM route_statistics
WHERE year = 2024
  AND month = 3
  AND destination_continent = 'Asien';

-- 10.7
SELECT
    year,
    destination_airport_name,
    SUM(total_nb_passengers) AS passengers
FROM route_statistics
GROUP BY year, destination_airport_name
HAVING SUM(total_nb_passengers) < 1000;

-- 10.8
SELECT
    month,
    occupancy_percentage
FROM route_statistics
WHERE year = 2024
  AND start_airport_name = 'Hamburg'
  AND destination_airport_name = 'Brüssel'
ORDER BY month;
