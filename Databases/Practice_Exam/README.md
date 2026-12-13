# Practice Exam – Answers

Team answers to the *Databases* practice exam (summer 2026), covering database terms, true/false questions, normalization, SQL queries and an ER/relational model for a hospital.

**Group 3, Team 17:** Nooshin Pourkamali, Imran Mohamed Rizwan, Gibriel Hussein Zibo

| Task | Topic | Points |
|---|---|---|
| [A](#task-a--explain-database-terms) | Explain database terms | |
| [B](#task-b--true-or-false) | True or false | 2 per answer |
| [C](#task-c--normalization-and-sql-constraints) | Functional dependencies, anomalies, 3NF, `CREATE TABLE` | 34 |
| [D](#task-d--query-writing) | Joins, aggregation, customers without orders | 22 |
| [E](#task-e--hospital-management-system) | ER model, relational model, DDL, query | 44 |

---

## Task A – Explain database terms

**Indexing.** An index is an extra data structure (usually a B-tree or hash structure) that the DBMS keeps alongside a table so it can locate rows without scanning every row. It speeds up lookups and range queries a lot, but it costs extra storage and slows down writes, because every `INSERT`/`UPDATE`/`DELETE` has to update the index too.
*Example:* an index on `email` in a `users` table, so login lookups by email don't require a full table scan.

**Concurrency.** Multiple transactions run against the database at the same time. The DBMS has to make sure they don't interfere with each other in a way that breaks correctness; this is handled through isolation levels and locking/MVCC.
*Example:* two bank transfers hitting the same account balance at the same time; without concurrency control, one update could overwrite the other (lost update).

**Join.** A join combines rows from two or more tables based on a matching condition, usually a foreign key relationship. An inner join only returns rows where the condition matches in both tables.
*Example:* `orders JOIN customers ON orders.customer_id = customers.customer_id` attaches each order to the customer who placed it.

**Aggregation.** Aggregation reduces many rows to a single summary value per group, using `COUNT`, `SUM`, `AVG`, `MIN` or `MAX`, typically with `GROUP BY`.
*Example:* `SUM(quantity * unit_price)` grouped by `customer_id` gives the total spend per customer.

**Denormalization.** Deliberately introducing redundancy into a schema to make reads faster or queries simpler, at the cost of extra storage and more complex updates.
*Example:* storing a precomputed `order_total` on the `orders` table instead of recalculating it from `order_items` every time.

## Task B – True or false

| Statement | Answer | Why |
|---|---|---|
| A table can have multiple primary keys. | **False** | Exactly one PK per table (it can be composite, but it is still one key). |
| Denormalization always improves query performance. | **False** | It can speed up reads but can slow down writes and risks inconsistency. |
| Indexing always reduces the storage space required for a database. | **False** | Indexes are additional structures, so they increase storage. |
| A database in 3NF is automatically in 2NF. | **True** | 3NF is built on top of 2NF, so satisfying 3NF implies 2NF. |
| Concurrent transactions can never cause data inconsistency if they only perform read operations. | **False** | Reads can still see inconsistent results (e.g. non-repeatable reads), depending on the isolation level. |
| A candidate key can contain NULL values. | **False** | Candidate keys must uniquely identify rows, so NULLs are not allowed. |
| The `UNION` operation in SQL automatically removes duplicate rows. | **True** | `UNION` removes duplicates; `UNION ALL` keeps them. |
| A foreign key value may be NULL unless the column is declared `NOT NULL`. | **True** | Foreign keys are nullable by default; NULL means "no reference". |

## Task C – Normalization and SQL constraints

### 1. Functional dependencies (6 P.)

In the `ticket_sales` table:

```text
customer_id             -> customer_name, customer_email
event_id                -> event_title, event_date, venue_id
venue_id                -> venue_name, venue_city
(event_id, ticket_type) -> ticket_price
sale_id                 -> sale_date, customer_id, payment_method
```

### 2. Anomalies and redundancies (6 P.)

1. **Update anomaly:** `customer_name` and `customer_email` are repeated on every row of the same customer. If a customer changes their email, every sale row for that customer has to be updated, or the data becomes inconsistent.
2. **Deletion anomaly:** if the last sale for an event is deleted, the venue's name and city are lost with it, even though that information belongs to the venue, not the sale.

### 3. 3NF decomposition (14 P.)

Every non-key attribute depends only on its own table's primary key:

```text
Customer(customer_id PK, customer_name, customer_email)
Venue(venue_id PK, venue_name, venue_city)
Event(event_id PK, event_title, event_date, venue_id FK -> Venue)
Sale(sale_id PK, sale_date, customer_id FK -> Customer, payment_method)
SaleLine(sale_id PK FK -> Sale, event_id PK FK -> Event, ticket_type PK, ticket_price, quantity)
```

This removes the transitive dependency of the venue details on `event_id`, and the partial dependency of `ticket_price` on `(event_id, ticket_type)` inside the original sale row.

### 4. `CREATE TABLE` statements (8 P.)

```sql
CREATE TABLE Customer (
    customer_id    INT PRIMARY KEY,
    customer_name  VARCHAR(100) NOT NULL,
    customer_email VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE Event (
    event_id    INT PRIMARY KEY,
    event_title VARCHAR(150) NOT NULL,
    event_date  DATE NOT NULL,
    venue_id    INT NOT NULL,
    FOREIGN KEY (venue_id) REFERENCES Venue(venue_id)
);
```

## Task D – Query writing

### 1. Customers with at least one shipped order (6 P.)

```sql
SELECT DISTINCT c.name, c.email
FROM Customer c
JOIN OrderHeader oh ON oh.customer_id = c.customer_id
WHERE oh.status = 'shipped';
```

`DISTINCT` is needed because a customer can have several shipped orders and should appear only once.

### 2. Total revenue per product category (8 P.)

```sql
SELECT p.category, SUM(oi.quantity * oi.unit_price) AS revenue
FROM Product p
JOIN OrderItem oi ON oi.product_id = p.product_id
GROUP BY p.category;
```

### 3. Customers who never placed an order (8 P.)

```sql
SELECT c.*
FROM Customer c
LEFT JOIN OrderHeader oh ON oh.customer_id = c.customer_id
WHERE oh.order_id IS NULL;
```

The `LEFT JOIN` keeps all customers, even without a matching order; `oh.order_id IS NULL` keeps only those with no match. `NOT EXISTS` works the same way.

## Task E – Hospital management system

### 1. ER model (12 P.)

Entities: Department, Doctor, Patient, Admission, Treatment.

| Relationship | Cardinality | Meaning |
|---|---|---|
| Department – Doctor | 1:N | Each doctor works for exactly one department; a department employs many doctors. |
| Patient – Admission | 1:N | A patient can have many admissions over time; each admission belongs to one patient. |
| Doctor – Admission (attending) | 1:N | Each admission has exactly one attending doctor; a doctor can attend many admissions. |
| Admission – Treatment | 1:N | An admission can have many treatments; each treatment belongs to one admission. |
| Doctor – Treatment (performing) | 1:N | Each treatment is performed by exactly one doctor; a doctor can perform many treatments. |

Attributes: Department (name, unique), Doctor (name, license_no), Patient (name, date_of_birth, insurance_no: unique but optional), Admission (admission_date, discharge_date: optional), Treatment (timestamp, treatment_type, notes).

### 2. Relational model (14 P.)

```text
Department(department_id PK, name)
Doctor(doctor_id PK, department_id FK, name, license_no)
Patient(patient_id PK, name, date_of_birth, insurance_no)
Admission(admission_id PK, patient_id FK, attending_doctor_id FK, admission_date, discharge_date)
Treatment(treatment_id PK, admission_id FK, doctor_id FK, treatment_time, treatment_type, notes)
```

`Department.name` and `Doctor.license_no` are `UNIQUE`; `Patient.insurance_no` is `UNIQUE` but nullable, since it can be missing. No details are duplicated: everything is referenced through foreign keys.

### 3. PostgreSQL DDL for Admission and Treatment (10 P.)

```sql
CREATE TABLE Admission (
    admission_id        SERIAL PRIMARY KEY,
    patient_id          INT NOT NULL REFERENCES Patient(patient_id),
    attending_doctor_id INT NOT NULL REFERENCES Doctor(doctor_id),
    admission_date      DATE NOT NULL,
    discharge_date      DATE,
    CONSTRAINT chk_discharge_after_admission
        CHECK (discharge_date IS NULL OR discharge_date >= admission_date)
);

CREATE TABLE Treatment (
    treatment_id   SERIAL PRIMARY KEY,
    admission_id   INT NOT NULL REFERENCES Admission(admission_id),
    doctor_id      INT NOT NULL REFERENCES Doctor(doctor_id),
    treatment_time TIMESTAMP NOT NULL,
    treatment_type VARCHAR(100) NOT NULL,
    notes          TEXT
);
```

`discharge_date` is nullable because a patient might still be admitted; the `CHECK` constraint blocks a discharge date before the admission date.

### 4. Currently admitted patients (8 P.)

```sql
SELECT p.name   AS patient_name,
       d.name   AS doctor_name,
       dep.name AS department_name
FROM Admission a
JOIN Patient p      ON p.patient_id = a.patient_id
JOIN Doctor d       ON d.doctor_id = a.attending_doctor_id
JOIN Department dep ON dep.department_id = d.department_id
WHERE a.discharge_date IS NULL;
```

A NULL `discharge_date` is what marks a patient as currently admitted.
