package club_management;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/UpdateMemberLimitServlet")
public class UpdateMemberLimitServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int mID = Integer.parseInt(request.getParameter("memberID"));
        int newLimit = Integer.parseInt(request.getParameter("newLimit"));

        try {
            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/ClubManagementSystem", "root", "2410");
            PreparedStatement ps = con.prepareStatement("UPDATE Members SET MaxActivityLimit = ? WHERE MemberID = ?");
            ps.setInt(1, newLimit);
            ps.setInt(2, mID);
            ps.executeUpdate();
            con.close();
        } catch (Exception e) { e.printStackTrace(); }
        
        response.sendRedirect("MemberProfile.jsp?id=" + mID);
    }
}