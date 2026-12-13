-- DB Lab 3: fitness studios, trainers and members
-- Task 3: tables for the relational model (all relations, in dependency order)

CREATE TABLE studio (
    name     VARCHAR(100) PRIMARY KEY,
    street   VARCHAR(100) NOT NULL,
    nr       VARCHAR(10)  NOT NULL,
    zip_code VARCHAR(10)  NOT NULL,
    country  VARCHAR(60)  NOT NULL
);

CREATE TABLE trainer (
    trainer_id INT PRIMARY KEY,
    first_name VARCHAR(60) NOT NULL,
    last_name  VARCHAR(60) NOT NULL
);

-- multivalued attribute sport_license: one row per licence
CREATE TABLE trainer_license (
    trainer_id    INT REFERENCES trainer(trainer_id),
    sport_license VARCHAR(60),
    PRIMARY KEY (trainer_id, sport_license)
);

-- has_member (1:N): the studio goes into member; NOT NULL because every member belongs to a studio
-- age is derived from date_of_birth and is not stored
CREATE TABLE member (
    member_id     INT PRIMARY KEY,
    first_name    VARCHAR(60) NOT NULL,
    last_name     VARCHAR(60) NOT NULL,
    date_of_birth DATE NOT NULL,
    studio_name   VARCHAR(100) NOT NULL REFERENCES studio(name)
);

-- has (1:1): every card belongs to exactly one member, and a member has at most one card
CREATE TABLE member_card (
    card_id   INT PRIMARY KEY,
    member_id INT NOT NULL UNIQUE REFERENCES member(member_id)
);

-- employs (N:M): own table, key from both sides
CREATE TABLE employs (
    studio_name VARCHAR(100) REFERENCES studio(name),
    trainer_id  INT REFERENCES trainer(trainer_id),
    PRIMARY KEY (studio_name, trainer_id)
);

-- trains (N:M) with relationship attribute nb_sessions
CREATE TABLE trains (
    trainer_id  INT REFERENCES trainer(trainer_id),
    member_id   INT REFERENCES member(member_id),
    nb_sessions INT NOT NULL CHECK (nb_sessions >= 0),
    PRIMARY KEY (trainer_id, member_id)
);

-- Task 4a: all studio names with their address and the number of members
SELECT s.name, s.street, s.nr, s.zip_code, s.country,
       COUNT(m.member_id) AS nb_members
FROM studio s
LEFT JOIN member m ON m.studio_name = s.name
GROUP BY s.name, s.street, s.nr, s.zip_code, s.country
ORDER BY s.name;

-- Task 4b: the trainer(s) with the maximal number of sport licences
SELECT t.trainer_id, t.first_name, t.last_name,
       COUNT(*) AS nb_licenses
FROM trainer t
JOIN trainer_license tl ON tl.trainer_id = t.trainer_id
GROUP BY t.trainer_id, t.first_name, t.last_name
HAVING COUNT(*) = (
    SELECT MAX(cnt)
    FROM (SELECT COUNT(*) AS cnt FROM trainer_license GROUP BY trainer_id) AS per_trainer
);
