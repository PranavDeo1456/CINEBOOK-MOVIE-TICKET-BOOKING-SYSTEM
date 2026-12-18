
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/history")
public class HistoryServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        response.setContentType("application/json");

        String name = request.getParameter("customerName");

        String sql = "SELECT b.booking_id, b.customer_name, " +
                "m.movie_name, b.total_amount, b.status " +
                "FROM bookings b " +
                "JOIN shows s ON b.show_id = s.show_id " +
                "JOIN movies m ON s.movie_id = m.movie_id " +
                "WHERE b.customer_name = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);

            try (ResultSet rs = ps.executeQuery()) {

                response.getWriter().print("[");

                boolean first = true;

                while (rs.next()) {

                    if (!first) {
                        response.getWriter().print(",");
                    }

                    first = false;

                    response.getWriter().print(
                        "{\"bookingId\":" + rs.getInt("booking_id") +
                        ",\"movie\":\"" +
                        rs.getString("movie_name").replace("\"", "\\\"") +
                        "\",\"amount\":" +
                        rs.getDouble("total_amount") +
                        ",\"status\":\"" +
                        rs.getString("status") + "\"}"
                    );
                }

                response.getWriter().print("]");
            }

        } catch (Exception e) {
            response.setStatus(500);
            response.getWriter().print(
                "{\"error\":\"Unable to fetch history\"}");
            e.printStackTrace();
        }
    }
}
