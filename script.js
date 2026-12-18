
// ==========================================
// CINEBOOK - JAVASCRIPT
// ==========================================

// GLOBAL VARIABLES

var selectedMovie = "";
var ticketPrice = 0;
var selectedSeats = [];

var occupiedSeats = ["A3", "A4", "B5", "C2", "D7", "E4"];

var rows = ["A", "B", "C", "D", "E"];
var seatsPerRow = 8;


// ==========================================
// MYSQL SHOW ID MAPPING
// ==========================================

var showMapping = {

    "Interstellar": {
        "10:00 AM": 1,
        "5:00 PM": 2
    },

    "The Dark Knight": {
        "1:30 PM": 3
    },

    "Dune": {
        "8:30 PM": 4
    }

};


// ==========================================
// SELECT MOVIE
// ==========================================

function chooseMovie(name, price) {

    selectedMovie = name;
    ticketPrice = price;
    selectedSeats = [];

    document.getElementById("summaryMovie").textContent = name;

    document.getElementById("booking").scrollIntoView({
        behavior: "smooth"
    });

    createSeats();
    updateSummary();

}


// ==========================================
// CREATE SEATS
// ==========================================

function createSeats() {

    var layout = document.getElementById("seatLayout");

    layout.innerHTML = "";

    rows.forEach(function(row) {

        var rowDiv = document.createElement("div");
        rowDiv.className = "seat-row";

        var label = document.createElement("span");
        label.className = "row-label";
        label.textContent = row;

        rowDiv.appendChild(label);

        for (var i = 1; i <= seatsPerRow; i++) {

            (function(seatName) {

                var seat = document.createElement("button");

                seat.type = "button";
                seat.className = "seat";
                seat.title = "Seat " + seatName;
                seat.textContent = "";

                if (occupiedSeats.indexOf(seatName) !== -1) {

                    seat.classList.add("occupied");
                    seat.disabled = true;

                } else {

                    seat.addEventListener("click", function() {

                        toggleSeat(seatName, seat);

                    });

                }

                rowDiv.appendChild(seat);

            })(row + i);

        }

        layout.appendChild(rowDiv);

    });

}


// ==========================================
// SELECT OR DESELECT SEAT
// ==========================================

function toggleSeat(seatName, seatElement) {

    if (!selectedMovie) {

        alert("Please select a movie first.");
        return;

    }

    if (selectedSeats.indexOf(seatName) !== -1) {

        selectedSeats = selectedSeats.filter(function(seat) {

            return seat !== seatName;

        });

        seatElement.classList.remove("selected");

    } else {

        if (selectedSeats.length >= 6) {

            alert("Maximum 6 seats allowed.");
            return;

        }

        selectedSeats.push(seatName);

        seatElement.classList.add("selected");

    }

    updateSummary();

}


// ==========================================
// UPDATE BOOKING SUMMARY
// ==========================================

function updateSummary() {

    var total = selectedSeats.length * ticketPrice;

    document.getElementById("summarySeats").textContent =

        selectedSeats.length > 0
            ? selectedSeats.join(", ")
            : "None";

    document.getElementById("totalAmount").textContent = total;

    document.getElementById("summaryTheatre").textContent =

        document.getElementById("theatre").value;

    document.getElementById("summaryTime").textContent =

        document.getElementById("showtime").value;

}


// ==========================================
// THEATRE AND SHOWTIME CHANGES
// ==========================================

document.getElementById("theatre").addEventListener(
    "change",
    updateSummary
);

document.getElementById("showtime").addEventListener(
    "change",
    updateSummary
);


// ==========================================
// CONFIRM BOOKING
// ==========================================

function confirmBooking() {

    var customerName =

        document.getElementById("customerName").value.trim();

    var showtime =

        document.getElementById("showtime").value;


    // VALIDATION

    if (!customerName) {

        alert("Please enter your name.");
        return;

    }

    if (!selectedMovie) {

        alert("Please select a movie.");
        return;

    }

    if (selectedSeats.length === 0) {

        alert("Please select at least one seat.");
        return;

    }


    // GET SHOW ID

    var showId = showMapping[selectedMovie]
        ? showMapping[selectedMovie][showtime]
        : null;

    if (!showId) {

        alert("Invalid movie or showtime selected.");
        return;

    }


    // BOOKING BUTTON

    var bookingButton = document.querySelector(
        ".booking-summary .main-btn"
    );

    if (!bookingButton) {

        alert("Booking button not found.");
        return;

    }

    bookingButton.disabled = true;
    bookingButton.textContent = "Processing...";


    // PREPARE DATA

    var body = new URLSearchParams();

    body.append("customerName", customerName);
    body.append("showId", showId);
    body.append("seats", selectedSeats.join(","));


    // SEND BOOKING TO JAVA SERVLET

    fetch("/CINEBOOK/book", {

        method: "POST",

        headers: {
            "Content-Type": "application/x-www-form-urlencoded"
        },

        body: body.toString()

    })

    .then(function(response) {

        return response.text().then(function(result) {

            if (!response.ok) {

                throw new Error(result);

            }

            return result;

        });

    })

    .then(function(result) {

        alert(result);


        // MARK SELECTED SEATS AS OCCUPIED

        selectedSeats.forEach(function(seatName) {

            if (occupiedSeats.indexOf(seatName) === -1) {

                occupiedSeats.push(seatName);

            }

        });


        // RESET BOOKING DETAILS

        selectedSeats = [];
        selectedMovie = "";
        ticketPrice = 0;

        document.getElementById("customerName").value = "";

        document.getElementById("summaryMovie").textContent =
            "Not selected";


        // REFRESH SEATS AND SUMMARY

        createSeats();
        updateSummary();


        // SCROLL TO BOOKING HISTORY

        var historySection = document.getElementById("history");

        if (historySection) {

            historySection.scrollIntoView({
                behavior: "smooth"
            });

        }

    })

    .catch(function(error) {

        alert("Booking failed: " + error.message);

    })

    .then(function() {

        bookingButton.disabled = false;
        bookingButton.textContent = "Confirm Booking →";

    });

}


// ==========================================
// MOVIE SEARCH
// ==========================================

document.getElementById("movieSearch").addEventListener(

    "input",

    function() {

        var searchValue = this.value.toLowerCase();

        document.querySelectorAll(".movie-item").forEach(

            function(movie) {

                var heading = movie.querySelector("h4");

                if (!heading) {
                    return;
                }

                var movieName = heading.textContent.toLowerCase();

                movie.style.display =

                    movieName.indexOf(searchValue) !== -1
                        ? ""
                        : "none";

            }

        );

    }

);


// ==========================================
// INITIAL PAGE LOAD
// ==========================================

createSeats();
updateSummary();
