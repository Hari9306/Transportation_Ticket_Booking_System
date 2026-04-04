-- ============================================
-- UNIFIED BOOKING SYSTEM - AIRLINE SCHEMAS
-- ============================================
-- Database: Oracle 21c XE (FREEPDB1)
-- Run CommonSchemas.sql FIRST
-- ============================================

-- Drop existing tables if exist (in reverse dependency order)
DROP TABLE airline_passenger CASCADE CONSTRAINTS;
DROP TABLE airline_booking CASCADE CONSTRAINTS;
DROP TABLE airline_seat CASCADE CONSTRAINTS;
DROP TABLE aircraft CASCADE CONSTRAINTS;
DROP TABLE flight_schedule CASCADE CONSTRAINTS;
DROP TABLE flight CASCADE CONSTRAINTS;

-- ============================================
-- FLIGHT TABLE
-- ============================================
CREATE TABLE flight (
    flight_id INT PRIMARY KEY,
    flight_number VARCHAR(10) UNIQUE NOT NULL,
    airline_name VARCHAR(100),
    source_airport VARCHAR(50) NOT NULL,
    destination_airport VARCHAR(50) NOT NULL
);
SELECT * FROM flight;
-- Sample flight data (10 flights)
INSERT INTO flight VALUES (11, 'AI101', 'Air India', 'Delhi', 'Mumbai');
INSERT INTO flight VALUES (12, '6E202', 'IndiGo', 'Mumbai', 'Bangalore');
INSERT INTO flight VALUES (13, 'AI103', 'Air India', 'Hyderabad', 'Delhi');
INSERT INTO flight VALUES (14, '6E204', 'IndiGo', 'Delhi', 'Kolkata');
INSERT INTO flight VALUES (15, 'SG301', 'SpiceJet', 'Bangalore', 'Hyderabad');
INSERT INTO flight VALUES (16, 'AI105', 'Air India', 'Chennai', 'Mumbai');
INSERT INTO flight VALUES (17, '6E206', 'IndiGo', 'Kolkata', 'Chennai');
INSERT INTO flight VALUES (18, 'SG303', 'SpiceJet', 'Mumbai', 'Delhi');
INSERT INTO flight VALUES (19, 'AI107', 'Air India', 'Delhi', 'Bangalore');
INSERT INTO flight VALUES (20, '6E208', 'IndiGo', 'Hyderabad', 'Mumbai');

-- ============================================
-- FLIGHT SCHEDULE TABLE
-- ============================================
CREATE TABLE flight_schedule (
    schedule_id INT PRIMARY KEY,
    flight_id INT NOT NULL,
    journey_date DATE NOT NULL,
    departure_time VARCHAR(10),
    arrival_time VARCHAR(10),
    available_seats INT,
    first_class_price NUMBER(10,2),
    business_class_price NUMBER(10,2),
    economy_class_price NUMBER(10,2),
    schedule_status VARCHAR(20) DEFAULT 'ACTIVE',
    FOREIGN KEY (flight_id) REFERENCES flight(flight_id)
);
SELECT * FROM flight_schedule;
-- Sample schedule data (with prices)
INSERT INTO flight_schedule VALUES (101, 11, TO_DATE('15-MAR-2026', 'DD-MON-YYYY'), '08:00', '10:30', 60, 10000.00, 6000.00, 3000.00, 'ACTIVE');
INSERT INTO flight_schedule VALUES (102, 12, TO_DATE('16-MAR-2026', 'DD-MON-YYYY'), '14:00', '16:30', 60, 12000.00, 7000.00, 3500.00, 'ACTIVE');
INSERT INTO flight_schedule VALUES (103, 13, TO_DATE('17-MAR-2026', 'DD-MON-YYYY'), '06:00', '08:30', 60, 9500.00, 5500.00, 2800.00, 'ACTIVE');
INSERT INTO flight_schedule VALUES (104, 14, TO_DATE('18-MAR-2026', 'DD-MON-YYYY'), '12:00', '14:30', 60, 11000.00, 6500.00, 3200.00, 'ACTIVE');
INSERT INTO flight_schedule VALUES (105, 15, TO_DATE('19-MAR-2026', 'DD-MON-YYYY'), '16:00', '17:30', 60, 8000.00, 5000.00, 2500.00, 'ACTIVE');

-- ============================================
-- AIRCRAFT TABLE
-- ============================================
CREATE TABLE aircraft (
    aircraft_id INT PRIMARY KEY,
    schedule_id INT NOT NULL,
    cabin_class VARCHAR(20),
    total_seats INT,
    FOREIGN KEY (schedule_id) REFERENCES flight_schedule(schedule_id)
);
SELECT * FROM aircraft;
-- ============================================
-- AIRLINE SEAT TABLE
-- ============================================
-- Seat Layout (60 seats per aircraft):
-- First Class: A1-A3, B1-B3 (6 seats)
-- Business Class: C1-C6, D1-D6, E1-E6 (18 seats)
-- Economy Class: F1-F6, G1-G6, H1-H6, I1-I6, J1-J6, K1-K6 (36 seats)
-- ============================================
CREATE TABLE airline_seat (
    seat_id INT PRIMARY KEY,
    aircraft_id INT NOT NULL,
    seat_number VARCHAR(10) NOT NULL,
    seat_status VARCHAR(20) DEFAULT 'AVAILABLE',
    FOREIGN KEY (aircraft_id) REFERENCES aircraft(aircraft_id)
);
SELECT * FROM airline_seat;
-- ============================================
-- AIRLINE BOOKING TABLE
-- ============================================
CREATE TABLE airline_booking (
    booking_id INT PRIMARY KEY,
    user_id INT NOT NULL,
    schedule_id INT NOT NULL,
    booking_date DATE DEFAULT SYSDATE,
    booking_status VARCHAR(20),
    ticket_price NUMBER(10,2),
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (schedule_id) REFERENCES flight_schedule(schedule_id)
);
SELECT * FROM airline_booking;
-- ============================================
-- AIRLINE PASSENGER TABLE
-- ============================================
CREATE TABLE airline_passenger (
    passenger_id INT PRIMARY KEY,
    booking_id INT NOT NULL,
    seat_id INT NOT NULL,
    passenger_name VARCHAR(100) NOT NULL,
    age INT,
    gender VARCHAR(10),
    proof_type VARCHAR(50),
    proof_number VARCHAR(50),
    FOREIGN KEY (booking_id) REFERENCES airline_booking(booking_id),
    FOREIGN KEY (seat_id) REFERENCES airline_seat(seat_id)
);
SELECT * FROM airline_passenger;
COMMIT;

-- Verify creation
SELECT 'Flights' AS Table_Name, COUNT(*) AS Row_Count FROM flight
UNION ALL
SELECT 'Flight Schedules', COUNT(*) FROM flight_schedule
UNION ALL
SELECT 'Aircraft', COUNT(*) FROM aircraft
UNION ALL
SELECT 'Airline Seats', COUNT(*) FROM airline_seat
UNION ALL
SELECT 'Airline Bookings', COUNT(*) FROM airline_booking
UNION ALL
SELECT 'Airline Passengers', COUNT(*) FROM airline_passenger;

-- End of AirlineSchemas.sql
