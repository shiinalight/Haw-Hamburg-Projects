# Lab 3 – From ER Model to Relational Model to SQL

A fitness-studio database taken through the design steps: an Entity-Relationship Model (given) is mapped to a Relational Model, the relations are created in SQL, and two aggregation queries are written against them.

**Script:** [`Lab3_fitness_studio.sql`](Lab3_fitness_studio.sql) creates all seven tables and runs both queries. It was tested in PostgreSQL with sample data.

## The ER model

| Element | In the ERM | Mapping rule |
|---|---|---|
| `studio` | key `name`, composite attribute `address` (street, nr, zip code, country) | Composite attribute → one column per part |
| `trainer` | key `trainer_ID`, composite `name`, **multivalued** `sport_license` | Multivalued attribute → its own table |
| `member` | key `member_ID`, composite `name`, `date_of_birth`, **derived** `age` | Derived attribute → not stored, calculated when needed |
| `Member card` | key `card_ID` | |
| `employs` | studio N : M trainer, total participation on both sides | N:M → its own table with both keys |
| `has_member` | studio 1 : N member, every member belongs to a studio | 1:N → foreign key on the N side |
| `trains` | trainer N : N member, attribute `nb_sessions` | N:M → its own table, the attribute goes with it |
| `has` | member 1 : 1 member card, every card belongs to a member | 1:1 → foreign key on the total side, made `UNIQUE` |

## Task 2: Relational model

| Relation | Attributes | Primary key | Foreign keys |
|---|---|---|---|
| `studio` | name, street, nr, zip_code, country | name | |
| `trainer` | trainer_id, first_name, last_name | trainer_id | |
| `trainer_license` | trainer_id, sport_license | (trainer_id, sport_license) | trainer_id → trainer |
| `member` | member_id, first_name, last_name, date_of_birth, studio_name | member_id | studio_name → studio (NOT NULL) |
| `member_card` | card_id, member_id | card_id | member_id → member (UNIQUE, NOT NULL) |
| `employs` | studio_name, trainer_id | (studio_name, trainer_id) | studio_name → studio, trainer_id → trainer |
| `trains` | trainer_id, member_id, nb_sessions | (trainer_id, member_id) | trainer_id → trainer, member_id → member |

The same model as a diagram:

```mermaid
erDiagram
    studio ||--o{ member : has_member
    studio ||--|{ employs : ""
    trainer ||--|{ employs : ""
    trainer ||--o{ trainer_license : ""
    trainer ||--o{ trains : ""
    member ||--o{ trains : ""
    member ||--o| member_card : has

    studio {
        varchar name PK
        varchar street
        varchar nr
        varchar zip_code
        varchar country
    }
    trainer {
        int trainer_id PK
        varchar first_name
        varchar last_name
    }
    trainer_license {
        int trainer_id PK, FK
        varchar sport_license PK
    }
    member {
        int member_id PK
        varchar first_name
        varchar last_name
        date date_of_birth
        varchar studio_name FK
    }
    member_card {
        int card_id PK
        int member_id FK "UNIQUE"
    }
    employs {
        varchar studio_name PK, FK
        int trainer_id PK, FK
    }
    trains {
        int trainer_id PK, FK
        int member_id PK, FK
        int nb_sessions
    }
```

Two details of the ERM cannot be enforced by table definitions alone: that every studio employs at least one trainer, and that every trainer works in at least one studio (the total participation in `employs`). They would need a check in the application or a trigger.

## Task 3: SQL

Two of the seven tables; the rest are in the script.

```sql
CREATE TABLE studio (
    name     VARCHAR(100) PRIMARY KEY,
    street   VARCHAR(100) NOT NULL,
    nr       VARCHAR(10)  NOT NULL,
    zip_code VARCHAR(10)  NOT NULL,
    country  VARCHAR(60)  NOT NULL
);

CREATE TABLE member (
    member_id     INT PRIMARY KEY,
    first_name    VARCHAR(60) NOT NULL,
    last_name     VARCHAR(60) NOT NULL,
    date_of_birth DATE NOT NULL,
    studio_name   VARCHAR(100) NOT NULL REFERENCES studio(name)
);
```

`studio_name` is `NOT NULL` because every member must belong to a studio. `nr` and `zip_code` are text, not numbers: house numbers like *12a* and zip codes with leading zeros must be kept as written.

## Task 4: Aggregation

**Studios with their address and number of members:**

```sql
SELECT s.name, s.street, s.nr, s.zip_code, s.country,
       COUNT(m.member_id) AS nb_members
FROM studio s
LEFT JOIN member m ON m.studio_name = s.name
GROUP BY s.name, s.street, s.nr, s.zip_code, s.country
ORDER BY s.name;
```

The `LEFT JOIN` keeps studios without members, and `COUNT(m.member_id)` counts them as 0. `COUNT(*)` would count 1 for them, because the joined row itself exists.

**Trainer with the maximal number of sport licences:**

```sql
SELECT t.trainer_id, t.first_name, t.last_name,
       COUNT(*) AS nb_licenses
FROM trainer t
JOIN trainer_license tl ON tl.trainer_id = t.trainer_id
GROUP BY t.trainer_id, t.first_name, t.last_name
HAVING COUNT(*) = (
    SELECT MAX(cnt)
    FROM (SELECT COUNT(*) AS cnt FROM trainer_license GROUP BY trainer_id) AS per_trainer
);
```

The subquery finds the highest licence count; `HAVING` keeps every trainer who reaches it. If two trainers tie, both are returned, which `ORDER BY ... LIMIT 1` would not do.
