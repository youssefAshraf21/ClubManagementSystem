package club_management;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/UpdateActivityServlet")
public class UpdateActivityServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        int activityID = Integer.parseInt(request.getParameter("activityID"));
        String activityName = request.getParameter("activityName");
        String description = request.getParameter("description");
        int minAge = Integer.parseInt(request.getParameter("minAge"));
        int maxAge = Integer.parseInt(request.getParameter("maxAge"));

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ClubManagementSystem",
                "root",
                ""
            );

            String checkSQL =
                "SELECT COUNT(*) FROM membership m " +
                "JOIN members mb ON m.MemberID = mb.MemberID " +
                "WHERE m.ActivityID = ? AND " +
                "(TIMESTAMPDIFF(YEAR, mb.DateOfBirth, CURDATE()) < ? " +
                "OR TIMESTAMPDIFF(YEAR, mb.DateOfBirth, CURDATE()) > ?)";

            PreparedStatement checkStmt = con.prepareStatement(checkSQL);
            checkStmt.setInt(1, activityID);
            checkStmt.setInt(2, minAge);
            checkStmt.setInt(3, maxAge);

            ResultSet rs = checkStmt.executeQuery();
            rs.next();

            if (rs.getInt(1) > 0) {
                response.getWriter().println(
                    "<script>alert('Cannot update activity: Some members age do not match the new age range');" +
                    "window.location='ActivitiesDescription.jsp';</script>"
                );
                return;
            }

            String updateSQL =
                "UPDATE activities SET ActivityName=?, Description=?, MinAge=?, MaxAge=? " +
                "WHERE ActivityID=?";

            PreparedStatement updateStmt = con.prepareStatement(updateSQL);
            updateStmt.setString(1, activityName);
            updateStmt.setString(2, description);
            updateStmt.setInt(3, minAge);
            updateStmt.setInt(4, maxAge);
            updateStmt.setInt(5, activityID);

            updateStmt.executeUpdate();

            response.getWriter().println(
                "<script>alert('Activity updated successfully');" +
                "window.location='ActivitiesDescription.jsp';</script>"
            );

            con.close();

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println(
                "<script>alert('Error occurred');window.location='ActivitiesDescription.jsp';</script>"
            );
        }
    }
}

