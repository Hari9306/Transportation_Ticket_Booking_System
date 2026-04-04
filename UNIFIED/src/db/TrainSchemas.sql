-- ============================================
-- UNIFIED BOOKING SYSTEM - TRAIN SCHEMAS
-- ============================================
-- Database: Oracle 21c XE (FREEPDB1)
-- Run CommonSchemas.sql FIRST
-- ============================================

-- Drop existing tables if exist (in reverse dependency order)
DROP TABLE train_passenger CASCADE CONSTRAINTS;
DROP TABLE train_booking CASCADE CONSTRAINTS;
DROP TABLE train_seat CASCADE CONSTRAINTS;
DROP TABLE coach CASCADE CONSTRAINTS;
DROP TABLE train_schedule CASCADE CONSTRAINTS;
DROP TABLE train CASCADE CONSTRAINTS;

-- ============================================
-- TRAIN TABLE
-- ============================================
CREATE TABLE train ( 
    train_id NUMBER PRIMARY KEY, 
    train_number VARCHAR2(10) UNIQUE NOT NULL, 
    train_name VARCHAR2(100), 
    source_station VARCHAR2(50) NOT NULL, 
    destination_station VARCHAR2(50) NOT NULL,
    ac_coaches NUMBER DEFAULT 0,
    sl_coaches NUMBER DEFAULT 0,
    gn_coaches NUMBER DEFAULT 0 
);

SELECT * FROM train;
-- Sample train data (20 trains)
INSERT INTO train VALUES (1, '12301', 'Rajdhani Express', 'New Delhi', 'Mumbai', 3, 2, 1);
INSERT INTO train VALUES (2, '12302', 'Shatabdi Express', 'Chennai', 'Bangalore', 4, 1, 1);
INSERT INTO train VALUES (3, '12303', 'Duronto Express', 'Kolkata', 'New Delhi', 3, 3, 2);
INSERT INTO train VALUES (4, '12304', 'Garib Rath', 'Mumbai', 'Hyderabad', 2, 3, 1);
INSERT INTO train VALUES (5, '12305', 'Humsafar Express', 'Bangalore', 'Chennai', 3, 2, 1);
INSERT INTO train VALUES (6, '12306', 'Sampark Kranti', 'Hyderabad', 'Kolkata', 2, 2, 2);
INSERT INTO train VALUES (7, '12307', 'Jan Shatabdi', 'New Delhi', 'Chandigarh', 3, 1, 1);
INSERT INTO train VALUES (8, '12308', 'Tejas Express', 'Mumbai', 'Goa', 4, 0, 0);
INSERT INTO train VALUES (9, '12309', 'Double Decker', 'Bangalore', 'Mumbai', 3, 2, 1);
INSERT INTO train VALUES (10, '12310', 'Vande Bharat', 'New Delhi', 'Varanasi', 4, 0, 0);
INSERT INTO train VALUES (11, '13101', 'Express Train', 'Chennai', 'Hyderabad', 2, 2, 2);
INSERT INTO train VALUES (12, '13102', 'Mail Express', 'Kolkata', 'Mumbai', 2, 3, 2);
INSERT INTO train VALUES (13, '13103', 'Passenger Train', 'New Delhi', 'Jaipur', 1, 2, 3);
INSERT INTO train VALUES (14, '13104', 'Fast Passenger', 'Bangalore', 'Hyderabad', 2, 2, 1);
INSERT INTO train VALUES (15, '13105', 'Intercity Express', 'Mumbai', 'Pune', 3, 1, 1);
INSERT INTO train VALUES (16, '13106', 'Superfast Express', 'Chennai', 'Coimbatore', 2, 2, 1);
INSERT INTO train VALUES (17, '13107', 'Local Express', 'Hyderabad', 'Vijayawada', 1, 2, 2);
INSERT INTO train VALUES (18, '13108', 'Night Express', 'Kolkata', 'Patna', 2, 2, 2);
INSERT INTO train VALUES (19, '13109', 'Day Express', 'New Delhi', 'Lucknow', 2, 2, 1);
INSERT INTO train VALUES (20, '13110', 'Regional Express', 'Bangalore', 'Mysore', 2, 1, 2);

-- ============================================
-- TRAIN SCHEDULE TABLE
-- ============================================
CREATE TABLE train_schedule ( 
    schedule_id NUMBER PRIMARY KEY, 
    train_id NUMBER NOT NULL, 
    journey_date DATE NOT NULL, 
    departure_time VARCHAR2(10), 
    arrival_time VARCHAR2(10), 
    available_seats NUMBER,
    ac_coaches NUMBER DEFAULT 0,
    ac_seats NUMBER DEFAULT 0,
    ac_price NUMBER(10,2),
    gn_coaches NUMBER DEFAULT 0,
    gn_seats NUMBER DEFAULT 0,
    gn_price NUMBER(10,2),
    sl_coaches NUMBER DEFAULT 0,
    sl_seats NUMBER DEFAULT 0,
    sl_price NUMBER(10,2),
    schedule_status VARCHAR2(20) DEFAULT 'ACTIVE',
    FOREIGN KEY (train_id) REFERENCES train(train_id) 
);
SELECT * FROM train_schedule;

-- Sample schedule data (with prices)
INSERT INTO train_schedule VALUES (201, 1, TO_DATE('15-MAR-2026', 'DD-MON-YYYY'), '06:00', '14:00', 144, 3, 60, 2000.00, 1, 24, 400.00, 2, 60, 800.00, 'ACTIVE');
INSERT INTO train_schedule VALUES (202, 2, TO_DATE('16-MAR-2026', 'DD-MON-YYYY'), '08:00', '12:00', 120, 4, 80, 1800.00, 1, 20, 350.00, 1, 20, 700.00, 'ACTIVE');
INSERT INTO train_schedule VALUES (203, 3, TO_DATE('17-MAR-2026', 'DD-MON-YYYY'), '10:00', '18:00', 168, 3, 60, 2200.00, 2, 48, 450.00, 3, 60, 900.00, 'ACTIVE');
INSERT INTO train_schedule VALUES (204, 4, TO_DATE('18-MAR-2026', 'DD-MON-YYYY'), '07:00', '13:00', 128, 2, 40, 1500.00, 1, 24, 300.00, 3, 64, 600.00, 'ACTIVE');
INSERT INTO train_schedule VALUES (205, 5, TO_DATE('19-MAR-2026', 'DD-MON-YYYY'), '14:00', '18:00', 144, 3, 60, 1200.00, 1, 24, 250.00, 2, 60, 500.00, 'ACTIVE');

-- ============================================
-- COACH TABLE
-- ============================================
-- Each coach has 20 seats
-- Coach types: AC, SL (Sleeper), GN (General)
-- ============================================
CREATE TABLE coach ( 
    coach_id NUMBER PRIMARY KEY, 
    schedule_id NUMBER NOT NULL, 
    coach_type VARCHAR2(20),
    total_seats NUMBER DEFAULT 20, 
    FOREIGN KEY (schedule_id) REFERENCES train_schedule(schedule_id) 
);
SELECT * FROM coach;
-- ============================================
-- TRAIN SEAT TABLE
-- ============================================
CREATE TABLE train_seat ( 
    seat_id NUMBER PRIMARY KEY, 
    coach_id NUMBER NOT NULL, 
    seat_number VARCHAR2(10) NOT NULL,
    seat_status VARCHAR2(20) DEFAULT 'AVAILABLE',
    FOREIGN KEY (coach_id) REFERENCES coach(coach_id),
    UNIQUE(coach_id, seat_number)
);
SELECT * FROM train_seat;
-- ============================================
-- TRAIN BOOKING TABLE
-- ============================================
CREATE TABLE train_booking (
    booking_id NUMBER PRIMARY KEY,
    user_name VARCHAR2(50),
    schedule_id NUMBER NOT NULL,
    booking_date DATE DEFAULT SYSDATE,
    booking_status VARCHAR2(20),
    ticket_price NUMBER(10,2),
    FOREIGN KEY (schedule_id) REFERENCES train_schedule(schedule_id)
);
SELECT * FROM train_booking;
-- ============================================
-- TRAIN PASSENGER TABLE
-- ============================================
CREATE TABLE train_passenger (
    passenger_id NUMBER PRIMARY KEY,
    booking_id NUMBER NOT NULL,
    seat_id NUMBER NOT NULL,
    passenger_name VARCHAR2(100) NOT NULL,
    age NUMBER,
    gender VARCHAR2(10),
    FOREIGN KEY (booking_id) REFERENCES train_booking(booking_id),
    FOREIGN KEY (seat_id) REFERENCES train_seat(seat_id)
);
SELECT * FROM train_passenger;
COMMIT;

-- Verify creation
SELECT 'Trains' AS Table_Name, COUNT(*) AS Row_Count FROM train
UNION ALL
SELECT 'Train Schedules', COUNT(*) FROM train_schedule
UNION ALL
SELECT 'Coaches', COUNT(*) FROM coach
UNION ALL
SELECT 'Train Seats', COUNT(*) FROM train_seat
UNION ALL
SELECT 'Train Bookings', COUNT(*) FROM train_booking
UNION ALL
SELECT 'Train Passengers', COUNT(*) FROM train_passenger;

-- End of TrainSchemas.sql
