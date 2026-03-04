package club_management;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/UpdateMemberPhotoServlet")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024, // 1MB
    maxFileSize = 1024 * 1024 * 5,   // 5MB
    maxRequestSize = 1024 * 1024 * 10 // 10MB
)
public class UpdateMemberPhotoServlet extends HttpServlet {
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("admin") == null) {
            response.sendRedirect("AdminLogin.jsp");
            return;
        }
        
        String memberID = request.getParameter("memberID");
        Part filePart = request.getPart("photo");
        
        if (memberID == null || memberID.isEmpty()) {
            response.sendRedirect("MemberProfile.jsp?id=" + memberID + "&error=Invalid member ID");
            return;
        }
        
        if (filePart == null || filePart.getSize() == 0) {
            response.sendRedirect("MemberProfile.jsp?id=" + memberID + "&error=Please select a photo");
            return;
        }
        
        Connection con = null;
        PreparedStatement ps = null;
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ClubManagementSystem", "root", "2410"
            );
            
            InputStream photoInputStream = filePart.getInputStream();
            
            String sql = "UPDATE Members SET ProfilePhoto = ? WHERE MemberID = ?";
            ps = con.prepareStatement(sql);
            ps.setBinaryStream(1, photoInputStream, filePart.getSize());
            ps.setInt(2, Integer.parseInt(memberID));
            
            int rowsUpdated = ps.executeUpdate();
            
            if (rowsUpdated > 0) {
                response.sendRedirect("MemberProfile.jsp?id=" + memberID + "&success=Photo updated successfully");
            } else {
                response.sendRedirect("MemberProfile.jsp?id=" + memberID + "&error=Failed to update photo");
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