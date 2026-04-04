-- ============================================
-- UNIFIED BOOKING SYSTEM - BUS SCHEMAS
-- ============================================
-- Database: Oracle 21c XE (FREEPDB1)
-- Run CommonSchemas.sql FIRST
-- ============================================

-- Drop existing tables if exist (in reverse dependency order)
DROP TABLE bus_seat_booking CASCADE CONSTRAINTS;
DROP TABLE bus_passenger CASCADE CONSTRAINTS;
DROP TABLE bus_schedule CASCADE CONSTRAINTS;
DROP TABLE buses CASCADE CONSTRAINTS;

-- ============================================
-- BUSES TABLE
-- ============================================
CREATE TABLE buses (
    bus_id NUMBER PRIMARY KEY,
    bus_number VARCHAR2(20) UNIQUE NOT NULL,
    bus_type VARCHAR2(30) DEFAULT 'Standard',
    from_address VARCHAR2(100) NOT NULL,
    to_address VARCHAR2(100) NOT NULL,
    total_seats NUMBER DEFAULT 32
);
SELECT * FROM buses;
-- Sample bus data (14 buses)
INSERT INTO buses VALUES (1, 'MH-12-AB-1234', 'Volvo A/C Sleeper', 'Mumbai', 'Pune', 32);
INSERT INTO buses VALUES (2, 'KA-01-XY-5678', 'Mercedes Seater', 'Bangalore', 'Mysore', 40);
INSERT INTO buses VALUES (3, 'TN-09-CD-9012', 'Volvo Multi-Axle', 'Chennai', 'Coimbatore', 45);
INSERT INTO buses VALUES (4, 'DL-1C-EF-3456', 'Scania Multi-Axle', 'Delhi', 'Jaipur', 48);
INSERT INTO buses VALUES (5, 'WB-06-GH-7890', 'Ashok Leyland Sleeper', 'Kolkata', 'Siliguri', 35);
INSERT INTO buses VALUES (6, 'TS-08-IJ-2345', 'Volvo B9R A/C', 'Hyderabad', 'Vijayawada', 42);
INSERT INTO buses VALUES (7, 'MH-14-KL-6789', 'Tata Starbus', 'Mumbai', 'Goa', 38);
INSERT INTO buses VALUES (8, 'KA-03-MN-0123', 'Volvo 9600', 'Bangalore', 'Chennai', 44);
INSERT INTO buses VALUES (9, 'RJ-14-OP-4567', 'Mercedes Multi-Axle', 'Jaipur', 'Udaipur', 40);
INSERT INTO buses VALUES (10, 'UP-16-QR-8901', 'Scania Metrolink', 'Lucknow', 'Varanasi', 36);
INSERT INTO buses VALUES (11, 'GJ-01-ST-2345', 'Volvo Sleeper Coach', 'Ahmedabad', 'Surat', 33);
INSERT INTO buses VALUES (12, 'HR-26-UV-6789', 'Tata Multiaxle', 'Chandigarh', 'Manali', 39);
INSERT INTO buses VALUES (13, 'PB-02-WX-0123', 'Ashok Leyland Viking', 'Amritsar', 'Delhi', 37);
INSERT INTO buses VALUES (14, 'MP-09-YZ-4567', 'Volvo B11R', 'Bhopal', 'Indore', 41);

-- ============================================
-- BUS SCHEDULE TABLE
-- ============================================
CREATE TABLE bus_schedule (
    schedule_id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    bus_id NUMBER NOT NULL,
    journey_date DATE NOT NULL,
    departure_time VARCHAR2(10),
    arrival_time VARCHAR2(10),
    base_price NUMBER(10,2),
    schedule_status VARCHAR2(20) DEFAULT 'ACTIVE',
    FOREIGN KEY (bus_id) REFERENCES buses(bus_id)
);
SELECT * FROM bus_schedule;
-- Sample schedule data (with prices)
INSERT INTO bus_schedule (bus_id, journey_date, departure_time, arrival_time, base_price) 
VALUES (1, TO_DATE('15-MAR-2026', 'DD-MON-YYYY'), '06:00', '09:30', 800.00);

INSERT INTO bus_schedule (bus_id, journey_date, departure_time, arrival_time, base_price) 
VALUES (2, TO_DATE('16-MAR-2026', 'DD-MON-YYYY'), '08:00', '11:30', 650.00);

INSERT INTO bus_schedule (bus_id, journey_date, departure_time, arrival_time, base_price) 
VALUES (3, TO_DATE('17-MAR-2026', 'DD-MON-YYYY'), '10:00', '16:00', 950.00);

INSERT INTO bus_schedule (bus_id, journey_date, departure_time, arrival_time, base_price) 
VALUES (4, TO_DATE('18-MAR-2026', 'DD-MON-YYYY'), '07:00', '12:30', 750.00);

INSERT INTO bus_schedule (bus_id, journey_date, departure_time, arrival_time, base_price) 
VALUES (5, TO_DATE('19-MAR-2026', 'DD-MON-YYYY'), '22:00', '08:00', 1200.00);

-- ============================================
-- BUS PASSENGER TABLE
-- ============================================
CREATE TABLE bus_passenger (
    passenger_id NUMBER PRIMARY KEY,
    name VARCHAR2(50) NOT NULL,
    age NUMBER NOT NULL,
    gender VARCHAR2(10) NOT NULL
);

SELECT * FROM bus_passenger;
-- ============================================
-- BUS SEAT BOOKING TABLE
-- ============================================
-- Each bus has 32-48 seats (varies by bus type)
-- Seats are numbered: 1, 2, 3, ..., total_seats
-- ============================================
CREATE TABLE bus_seat_booking (
    schedule_id NUMBER NOT NULL,
    seat_no NUMBER NOT NULL,
    passenger_id NUMBER NOT NULL,
    user_name VARCHAR2(50) NOT NULL,
    ticket_price NUMBER(10,2),
    booking_date DATE DEFAULT SYSDATE,
    PRIMARY KEY (schedule_id, seat_no),
    FOREIGN KEY (schedule_id) REFERENCES bus_schedule(schedule_id),
    FOREIGN KEY (passenger_id) REFERENCES bus_passenger(passenger_id)
);
SELECT * FROM bus_seat_booking;
COMMIT;

-- Verify creation
SELECT 'Buses' AS Table_Name, COUNT(*) AS Row_Count FROM buses
UNION ALL
SELECT 'Bus Schedules', COUNT(*) FROM bus_schedule
UNION ALL
SELECT 'Bus Passengers', COUNT(*) FROM bus_passenger
UNION ALL
SELECT 'Bus Seat Bookings', COUNT(*) FROM bus_seat_booking;

-- End of BusSchemas.sql
