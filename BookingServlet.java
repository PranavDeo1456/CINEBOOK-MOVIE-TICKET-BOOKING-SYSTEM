
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;	
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/book")
public class BookingServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
    // Handle GET request
    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        response.setContentType("text/plain");
        response.getWriter().println(
            "Booking Servlet is working! Please submit booking using POST."
        );
    }

    // Handle POST request
    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        response.setContentType("text/plain");

        String name = request.getParameter("customerName");
        String showIdValue = request.getParameter("showId");
        String seats = request.getParameter("seats");

        // Validate input
        if (name == null || name.trim().isEmpty()
                || showIdValue == null
                || seats == null || seats.trim().isEmpty()) {

            response.setStatus(400);
            response.getWriter().println("Please enter all booking details.");
            return;
        }

        int showId;

        try {
            showId = Integer.parseInt(showIdValue);
        } catch (NumberFormatException e) {
            response.setStatus(400);
            response.getWriter().println("Invalid Show ID.");
            return;
        }

        String[] seatList = seats.split(",");

        for (String seat : seatList) {
            if (seat.trim().isEmpty()) {
                response.setStatus(400);
                response.getWriter().println("Invalid seat details.");
                return;
            }
        }

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                response.sendError(500, "Database connection failed");
                return;
            }

            con.setAutoCommit(false);

            try {

                // Check show and get movie price
                String checkSql =
                    "SELECT price FROM movies m JOIN shows s " +
                    "ON m.movie_id = s.movie_id WHERE s.show_id = ?";

                double price;

                try (PreparedStatement check =
                        con.prepareStatement(checkSql)) {

                    check.setInt(1, showId);

                    try (ResultSet rs = check.executeQuery()) {

                        if (!rs.next()) {
                            throw new Exception("Invalid show ID.");
                        }

                        price = rs.getDouble("price");
                    }
                }

                // Calculate total amount
                double total = price * seatList.length;

                // Insert booking
                String sql = "INSERT INTO bookings " +
                    "(customer_name, show_id, total_amount) " +
                    "VALUES (?, ?, ?)";

                int bookingId;

                try (PreparedStatement ps =
                        con.prepareStatement(sql,
                        PreparedStatement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, name.trim());
                    ps.setInt(2, showId);
                    ps.setDouble(3, total);

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new Exception("Booking ID not generated.");
                        }

                        bookingId = keys.getInt(1);
                    }
                }

                // Insert booked seats
                String seatSql =
                    "INSERT INTO booking_seats " +
                    "(booking_id, seat_number) VALUES (?, ?)";

                try (PreparedStatement ps =
                        con.prepareStatement(seatSql)) {

                    for (String seat : seatList) {

                        ps.setInt(1, bookingId);
                        ps.setString(2, seat.trim());

                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                // Save transaction
                con.commit();

                response.getWriter().println(
                    "Booking successful!\n" +
                    "Booking ID: " + bookingId + "\n" +
                    "Customer: " + name + "\n" +
                    "Total Amount: Rs. " + total
                );

            } catch (Exception e) {

                con.rollback();
                throw e;
            }

        } catch (Exception e) {

            response.setStatus(500);

            response.getWriter().println(
                "Booking failed: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }
}
