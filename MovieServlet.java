import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/movies")
public class MovieServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String sql = "SELECT * FROM movies";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            response.getWriter().print("[");
            boolean first = true;

            while (rs.next()) {
                if (!first) response.getWriter().print(",");
                first = false;

                response.getWriter().print(
                    "{\"movieId\":" + rs.getInt("movie_id") +
                    ",\"movieName\":\"" +
                    rs.getString("movie_name") +
                    "\",\"price\":" +
                    rs.getDouble("price") + "}"
                );
            }

            response.getWriter().print("]");

        } catch (Exception e) {
            e.printStackTrace();

            response.setStatus(500);
            response.setContentType("text/plain");
            response.getWriter().println(e.getClass().getName());
            response.getWriter().println(e.getMessage());
        }
    }
}