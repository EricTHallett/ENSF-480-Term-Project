PRAGMA foreign_keys = ON;

CREATE TABLE User (
    email TEXT PRIMARY KEY,
    role TEXT NOT NULL,
    first_name TEXT NOT NULL,
    last_name TEXT NOT NULL,
    is_active INTEGER NOT NULL DEFAULT 1,
    promotion_sent_on TEXT
);

--CREATE TABLE Customer (
--    user_email TEXT PRIMARY KEY REFERENCES User(email),
--    promotion_sent_on TEXT
--);

--CREATE TABLE FlightAgent (
--    user_email TEXT PRIMARY KEY REFERENCES User(email)
--);
--
--CREATE TABLE SystemAdministrator (
--    user_email TEXT PRIMARY KEY REFERENCES User(email)
--);

CREATE TABLE Aircraft (
    id INTEGER PRIMARY KEY,
    aircraft_model TEXT NOT NULL,
    seats INTEGER NOT NULL,
    is_active INTEGER NOT NULL DEFAULT 1
);

CREATE TABLE Flight (
    id INTEGER PRIMARY KEY,
    airline_code TEXT,
    aircraft_id INTEGER REFERENCES Aircraft(id),
    departure_time TEXT NOT NULL,
    arrival_time TEXT NOT NULL,
    total_seats INTEGER,
    available_seats INTEGER NOT NULL,
    price_cents INTEGER NOT NULL,
    origin TEXT NOT NULL,
    destination TEXT NOT NULL, 
    status TEXT NOT NULL,
    UNIQUE(aircraft_id, departure_time)
);

CREATE TABLE Reservation (
    passenger_email TEXT NOT NULL,
    flight_id INTEGER NOT NULL,
    num_seats INTEGER NOT NULL,
    price_cents INTEGER NOT NULL,
    status TEXT NOT NULL,
    payment_strategy TEXT,
    PRIMARY KEY (passenger_email, flight_id),
    FOREIGN KEY (passenger_email) REFERENCES User(email),
    FOREIGN KEY (flight_id) REFERENCES Flight(id)
);

CREATE TABLE Payment (
    id INTEGER PRIMARY KEY,
    passenger_email TEXT NOT NULL,
    flight_id INTEGER NOT NULL,
    amount_cents INTEGER NOT NULL,
    method TEXT NOT NULL,
    status TEXT NOT NULL,
    created_at TEXT NOT NULL,
    FOREIGN KEY (passenger_email, flight_id) REFERENCES Reservation(passenger_email, flight_id)
);


INSERT INTO User (email, role, first_name, last_name, is_active, promotion_sent_on) VALUES
    ("john.doe@email.com", "CUSTOMER", "John", "Doe", 1, "2026-10-30"),
    ("jane.doe@email.com", "FLIGHT_AGENT", "Jane", "Doe", 1, "2026-11-26"),
    ("tim.ronald@email.com", "SYSTEM_ADMINISTRATOR", "Tim", "Ronald", 1, "2026-11-26"),
    ("eric.hallett@email.com", "CUSTOMER", "Eric", "Hallett", 1, NULL),
    ("jacob.plourde@email.com", "CUSTOMER", "Jacob", "Plourde", 1, NULL),
    ("fadi.salman@email.com", "CUSTOMER", "Fadi", "Salman", 1, NULL),
    ("henrique.aguiar@email.com", "FLIGHT_AGENT", "Henrique", "Sacht Aguiar", 1, NULL),
    ("dave.burgoin@email.com", "SYSTEM_ADMINISTRATOR", "Dave", "Burgoin", 1, NULL),
    ("alex.smith@email.com", "CUSTOMER", "Alex", "Smith", 0, NULL)
;

INSERT INTO Aircraft (id, aircraft_model, seats, is_active) VALUES
    (1, "Max 747", 327, 1),
    (2, "Boeing 737", 160, 1),
    (3, "Dash 8", 78, 1),
    (4, "Cessna Caravan", 9, 1),
    (5, "CRJ200", 50, 0)
;

INSERT INTO Flight (id, airline_code, aircraft_id, departure_time, arrival_time, total_seats, available_seats, price_cents, origin, destination, status) VALUES
    (1, "ACA", 1, "2027-03-01T12:00:00", "2027-03-01T13:30:00", 327, 326, 10000, "Calgary", "Vancouver", "SCHEDULED"),
    (2, "WJA", 1, "2027-03-02T08:00:00", "2027-03-02T11:45:00", 327, 324, 25000, "Calgary", "Toronto", "SCHEDULED"),
    (3, "ACA", 1, "2027-03-03T15:00:00", "2027-03-03T16:00:00", 327, 12, 8000, "Edmonton", "Calgary", "SCHEDULED"),
    (4, "WJA", 1, "2027-03-04T09:00:00", "2027-03-04T10:00:00", 327, 327, 9000, "Calgary", "Vancouver", "REMOVED"),
    (5, "ACA", 1, "2027-03-05T12:00:00", "2027-03-05T13:30:00", 327, 327, 11000, "Calgary", "Vancouver", "SCHEDULED"),
    (6, "WJA", 4, "2027-03-06T07:00:00", "2027-03-06T08:15:00", 9, 0, 18000, "Calgary", "Kelowna", "FULL"),
    (7, "WJA", 4, "2027-03-06T17:00:00", "2027-03-06T18:15:00", 9, 2, 16000, "Calgary", "Kelowna", "SCHEDULED"),
    (8, "POE", 3, "2027-03-01T18:00:00", "2027-03-01T19:30:00", 78, 78, 9500, "Calgary", "Vancouver", "SCHEDULED"),
    (9, "ACA", 2, "2027-03-08T14:00:00", "2027-03-08T16:30:00", 160, 158, 12000, "Vancouver", "Calgary", "SCHEDULED"),
    (10, "WJA", 2, "2027-03-09T10:00:00", "2027-03-09T12:30:00", 160, 160, 23000, "Toronto", "Calgary", "SCHEDULED"),
    (11, "ACA", 2, "2026-10-15T09:00:00", "2026-10-15T10:30:00", 160, 159, 10500, "Calgary", "Vancouver", "DEPARTED"),
    (12, "POE", 3, "2026-11-10T07:00:00", "2026-11-10T08:00:00", 78, 76, 7000, "Edmonton", "Calgary", "DEPARTED")
;

INSERT INTO Reservation (passenger_email, flight_id, num_seats, price_cents, status, payment_strategy) VALUES
    ("john.doe@email.com", 1, 1, 10000, "RESERVED", "DEBIT"),
    ("john.doe@email.com", 7, 3, 48000, "RESERVED", "CREDIT"),
    ("eric.hallett@email.com", 7, 4, 64000, "RESERVED", "CREDIT"),
    ("eric.hallett@email.com", 9, 2, 24000, "RESERVED", "CRYPTO"),
    ("eric.hallett@email.com", 11, 1, 10500, "FULFILLED", "DEBIT"),
    ("jacob.plourde@email.com", 2, 2, 50000, "RESERVED", "PAYPAL"),
    ("jacob.plourde@email.com", 5, 2, 22000, "CANCELLED", "DEBIT"),
    ("jacob.plourde@email.com", 6, 5, 90000, "RESERVED", "DEBIT"),
    ("fadi.salman@email.com", 2, 1, 25000, "RESERVED", "CREDIT"),
    ("fadi.salman@email.com", 6, 4, 72000, "RESERVED", "CREDIT"),
    ("fadi.salman@email.com", 12, 2, 14000, "FULFILLED", "PAYPAL")
;

INSERT INTO Payment (passenger_email, flight_id, amount_cents, method, status, created_at) VALUES
    ("eric.hallett@email.com", 11, 10500, "DEBIT", "PAID", "2026-09-20T14:05:00"),
    ("fadi.salman@email.com", 12, 14000, "PAYPAL", "PAID", "2026-10-25T09:30:00"),
    ("jacob.plourde@email.com", 5, 22000, "DEBIT", "PAID", "2026-11-02T11:15:00"),
    ("jacob.plourde@email.com", 5, 22000, "DEBIT", "REFUNDED", "2026-11-05T16:40:00"),
    ("jacob.plourde@email.com", 2, 50000, "PAYPAL", "PAID", "2026-11-12T08:20:00"),
    ("fadi.salman@email.com", 2, 75000, "CREDIT", "PAID", "2026-11-14T13:00:00"),
    ("fadi.salman@email.com", 2, 50000, "CREDIT", "REFUNDED", "2026-11-18T10:10:00"),
    ("jacob.plourde@email.com", 6, 90000, "DEBIT", "PAID", "2026-11-20T17:25:00"),
    ("fadi.salman@email.com", 6, 72000, "CREDIT", "PAID", "2026-11-22T12:45:00"),
    ("eric.hallett@email.com", 7, 64000, "CREDIT", "PAID", "2026-11-24T19:00:00"),
    ("eric.hallett@email.com", 9, 24000, "CRYPTO", "PAID", "2026-11-25T21:35:00"),
    ("john.doe@email.com", 7, 48000, "CREDIT", "PAID", "2026-11-27T15:50:00"),
    ("john.doe@email.com", 1, 10000, "DEBIT", "PAID", "2026-11-28T10:00:00")
;