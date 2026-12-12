-- Roadmap 3.5: hedef sema. Mevcut H2 icin gecis betigi degildir.

CREATE TABLE VEHICLE (
    id VARCHAR(50) PRIMARY KEY,
    license_plate VARCHAR(20) NOT NULL UNIQUE,
    vehicle_type VARCHAR(30) NOT NULL,
    daily_rate DECIMAL(12,2) NOT NULL CHECK (daily_rate >= 0),
    status VARCHAR(20) NOT NULL
        CHECK (status IN ('AVAILABLE', 'RENTED', 'MAINTENANCE'))
);

CREATE TABLE CUSTOMER (
    id VARCHAR(50) PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(254) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    driver_license_no VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE RESERVATION (
    id VARCHAR(50) PRIMARY KEY,
    vehicle_id VARCHAR(50) NOT NULL REFERENCES VEHICLE(id),
    customer_id VARCHAR(50) NOT NULL REFERENCES CUSTOMER(id),
    pickup_date DATE NOT NULL,
    return_date DATE NOT NULL,
    total_price DECIMAL(12,2) NOT NULL CHECK (total_price >= 0),
    status VARCHAR(20) NOT NULL
        CHECK (status IN ('PENDING', 'CONFIRMED', 'ACTIVE', 'COMPLETED', 'CANCELLED')),
    CHECK (return_date > pickup_date)
);

CREATE TABLE PAYMENT (
    id VARCHAR(50) PRIMARY KEY,
    reservation_id VARCHAR(50) NOT NULL UNIQUE REFERENCES RESERVATION(id),
    amount DECIMAL(12,2) NOT NULL CHECK (amount >= 0),
    paid_at TIMESTAMP NOT NULL
);

CREATE TABLE ADDITIONAL_SERVICE (
    id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE RESERVATION_ADDITIONAL_SERVICE (
    reservation_id VARCHAR(50) NOT NULL REFERENCES RESERVATION(id),
    additional_service_id VARCHAR(50) NOT NULL REFERENCES ADDITIONAL_SERVICE(id),
    charged_amount DECIMAL(12,2) NOT NULL CHECK (charged_amount >= 0),
    PRIMARY KEY (reservation_id, additional_service_id)
);

-- Tarih CHECK'i yalnizca tek kaydi dogrular; rezervasyonlar arasi
-- cakisma kontrolu servis katmaninin sorumlulugundadir.