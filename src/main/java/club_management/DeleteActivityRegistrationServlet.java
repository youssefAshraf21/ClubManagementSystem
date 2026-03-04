package club_management;

import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/DeleteActivityRegistrationServlet")
public class DeleteActivityRegistrationServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String membershipID = request.getParameter("id");
        String memberID = request.getParameter("memberID");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ClubManagementSystem", "root", "2410"
            );

            PreparedStatement ps = con.prepareStatement("DELETE FROM MemberShip WHERE MemberShipID = ?");
            ps.setInt(1, Integer.parseInt(membershipID));
            ps.executeUpdate();

            con.close();
            
            response.sendRedirect("MemberProfile.jsp?id=" + memberID);

        } catch (Exception e) {
            response.getWriter().println("Error removing activity: " + e.getMessage());
        }
    }
}
