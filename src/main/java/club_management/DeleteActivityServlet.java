package club_management;

import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/DeleteActivityServlet")
public class DeleteActivityServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idStr = request.getParameter("id");
        if (idStr == null || idStr.isEmpty()) {
            response.sendRedirect("Activities.jsp");
            return;
        }

        int activityID = Integer.parseInt(idStr);

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ClubManagementSystem", "root", "2410"
            );

            PreparedStatement ps = con.prepareStatement(
                "DELETE FROM Activities WHERE ActivityID=?"
            );
            ps.setInt(1, activityID);
            ps.executeUpdate();

            ps.close();
            con.close();

            response.sendRedirect("ActivitiesDescription.jsp");

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("Error: " + e.getMessage());
        }
    }
}

