# CINEBOOK-MOVIE-TICKET-BOOKING-SYSTEM# CINEBOOK – Movie Ticket Booking System

CINEBOOK is a Java-based Movie Ticket Booking Management System developed using Java, HTML, CSS, JavaScript and MySQL.

The application allows users to view available movies, book movie tickets and check their booking history. It uses Java Servlets to handle backend operations and MySQL to store booking information.

## Technologies Used

- **Frontend:** HTML, CSS, JavaScript
- **Backend:** Java, Java Servlets
- **Database:** MySQL
- **Server:** Apache Tomcat 10.1
- **Build Tool:** Maven
- **IDE:** Eclipse

## Features

- Display available movies.
- View movie details and show timings.
- Select movie seats.
- Book movie tickets.
- Calculate total ticket price.
- Store booking information in MySQL.
- View previous booking history.

## Project Structure

```text
CINEBOOK/
│
├── src/
│   └── main/
│       ├── java/
│       │   ├── BookingServlet.java
│       │   ├── CinebookTest.java
│       │   ├── DBConnection.java
│       │   ├── HistoryServlet.java
│       │   └── MovieServlet.java
│       │
│       ├── resources/
│       └── webapp/
│           ├── index.html
│           ├── script.js
│           └── style.css
│
├── TicketMovie.sql
├── pom.xml
└── README.md
```

## Database Setup

1. Open MySQL Workbench.
2. Create a database named `cinebook_db`.
3. Import or execute the SQL file `TicketMovie.sql`.
4. Update the database username and password in `DBConnection.java` according to your MySQL configuration.

## How to Run

1. Clone or download this repository.
2. Import the project into Eclipse as an Existing Maven Project.
3. Configure JDK 21.
4. Configure Apache Tomcat 10.1.
5. Make sure MySQL is running.
6. Execute the database SQL file.
7. Update database credentials.
8. Build the project using Maven.
9. Run the project on Apache Tomcat.
10. Open the application in your browser.

## Requirements

- Java JDK 21
- Eclipse IDE
- Apache Tomcat 10.1
- MySQL Server
- MySQL Workbench
- Maven

## Author

**Pranav Deo**

Computer Engineering Student

## Project

CINEBOOK – Movie Ticket Booking Management System
