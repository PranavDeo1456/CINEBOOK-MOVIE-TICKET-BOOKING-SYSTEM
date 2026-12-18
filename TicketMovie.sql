
CREATE DATABASE cinebook_db;

USE cinebook_db;

-- 1. MOVIES
CREATE TABLE movies (
    movie_id INT PRIMARY KEY AUTO_INCREMENT,
    movie_name VARCHAR(100) NOT NULL,
    genre VARCHAR(50),
    duration VARCHAR(30),
    price DECIMAL(10,2) NOT NULL,
    poster_url VARCHAR(500)
);

-- 2. THEATRES
CREATE TABLE theatres (
    theatre_id INT PRIMARY KEY AUTO_INCREMENT,
    theatre_name VARCHAR(100) NOT NULL,
    location VARCHAR(100)
);

-- 3. SHOWS
CREATE TABLE shows (
    show_id INT PRIMARY KEY AUTO_INCREMENT,
    movie_id INT NOT NULL,
    theatre_id INT NOT NULL,
    show_date DATE NOT NULL,
    show_time TIME NOT NULL,
    FOREIGN KEY (movie_id) REFERENCES movies(movie_id),
    FOREIGN KEY (theatre_id) REFERENCES theatres(theatre_id)
);

-- 4. BOOKINGS
CREATE TABLE bookings (
    booking_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_name VARCHAR(100) NOT NULL,
    show_id INT NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) DEFAULT 'CONFIRMED',
    FOREIGN KEY (show_id) REFERENCES shows(show_id)
);

-- 5. BOOKING SEATS
CREATE TABLE booking_seats (
    booking_seat_id INT PRIMARY KEY AUTO_INCREMENT,
    booking_id INT NOT NULL,
    seat_number VARCHAR(5) NOT NULL,
    FOREIGN KEY (booking_id) REFERENCES bookings(booking_id)
);

-- SAMPLE MOVIES
INSERT INTO movies (movie_name, genre, duration, price)
VALUES
('Interstellar', 'Sci-Fi', '2h 49m', 220),
('The Dark Knight', 'Action', '2h 32m', 200),
('Dune', 'Adventure', '2h 35m', 180);

-- SAMPLE THEATRES
INSERT INTO theatres (theatre_name, location)
VALUES
('CineMax', 'Mumbai'),
('PVR Cinemas', 'Thane'),
('INOX', 'Navi Mumbai');

-- SAMPLE SHOWS
INSERT INTO shows (movie_id, theatre_id, show_date, show_time)
VALUES
(1, 1, CURDATE(), '10:00:00'),
(1, 1, CURDATE(), '17:00:00'),
(2, 2, CURDATE(), '13:30:00'),
(3, 3, CURDATE(), '20:30:00');
show tables;
