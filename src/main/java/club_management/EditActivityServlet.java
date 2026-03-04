package club_management;

import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/EditActivityServlet")
public class EditActivityServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int activityID = Integer.parseInt(request.getParameter("activityID"));
        String activityName = request.getParameter("activityName");
        String activityDisc = request.getParameter("activityDisc");
        int minAge = Integer.parseInt(request.getParameter("minAge"));
        int maxAge = Integer.parseInt(request.getParameter("maxAge"));

        boolean hasError = false;
        HttpSession session = request.getSession();

        if (activityName == null || activityName.trim().isEmpty()) {
            session.setAttribute("errActivityName", "Activity name is required");
            hasError = true;
        }

        if (activityDisc == null || activityDisc.trim().isEmpty()) {
            session.setAttribute("errActivityDisc", "Description is required");
            hasError = true;
        }

        if (minAge < 0 || maxAge < 0 || minAge > maxAge) {
            session.setAttribute("errAge", "Min age must be <= Max age and positive");
            hasError = true;
        }

        if (hasError) {
            response.sendRedirect("Activities.jsp");
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ClubManagementSystem", "root", "2410"
            );

            PreparedStatement ps = con.prepareStatement(
                "UPDATE Activities SET ActivityName=?, ActivityDisc=?, MinAge=?, MaxAge=? WHERE ActivityID=?"
            );
            ps.setString(1, activityName);
            ps.setString(2, activityDisc);
            ps.setInt(3, minAge);
            ps.setInt(4, maxAge);
            ps.setInt(5, activityID);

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
