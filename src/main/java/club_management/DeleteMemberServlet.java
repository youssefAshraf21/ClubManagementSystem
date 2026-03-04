package club_management;

import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/DeleteMemberServlet")
public class DeleteMemberServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Changed parameter to memberID to match index.jsp
        String memberIDStr = request.getParameter("id");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ClubManagementSystem", "root", "2410"
            );

            // 1. Delete their activity registrations first (Foreign Key constraint)
            PreparedStatement ps1 = con.prepareStatement("DELETE FROM MemberShip WHERE MemberID=?");
            ps1.setInt(1, Integer.parseInt(memberIDStr));
            ps1.executeUpdate();

            // 2. Delete the actual member
            PreparedStatement ps2 = con.prepareStatement("DELETE FROM Members WHERE MemberID=?");
            ps2.setInt(1, Integer.parseInt(memberIDStr));
            ps2.executeUpdate();

            con.close();
            response.sendRedirect("index.jsp");

        } catch (Exception e) {
            response.getWriter().println("Error deleting member: " + e.getMessage());
        }
    }
}