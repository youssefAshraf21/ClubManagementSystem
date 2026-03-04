package club_management;

import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/RemoveMemberPhotoServlet")
public class RemoveMemberPhotoServlet extends HttpServlet {
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("admin") == null) {
            response.sendRedirect("AdminLogin.jsp");
            return;
        }
        
        String memberID = request.getParameter("memberID");
        
        if (memberID == null || memberID.isEmpty()) {
            response.sendRedirect("MemberProfile.jsp?id=" + memberID + "&error=Invalid member ID");
            return;
        }
        
        Connection con = null;
        PreparedStatement ps = null;
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ClubManagementSystem", "root", "2410"
            );
            
            String sql = "UPDATE Members SET ProfilePhoto = NULL WHERE MemberID = ?";
            ps = con.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(memberID));
            
            int rowsUpdated = ps.executeUpdate();
            
            if (rowsUpdated > 0) {
                response.sendRedirect("MemberProfile.jsp?id=" + memberID + "&success=Photo removed successfully");
            } else {
                response.sendRedirect("MemberProfile.jsp?id=" + memberID + "&error=Failed to remove photo");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("MemberProfile.jsp?id=" + memberID + "&error=" + e.getMessage());
        } finally {
            try {
                if (ps != null) ps.close();
                if (con != null) con.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}