package club_management;

import java.io.IOException;
import java.io.OutputStream;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/MemberPhotoServlet")
public class MemberPhotoServlet extends HttpServlet {
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String memberId = request.getParameter("id");
        
        if (memberId == null || memberId.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ClubManagementSystem", "root", "2410"
            );
            
            ps = con.prepareStatement("SELECT ProfilePhoto FROM Members WHERE MemberID = ?");
            ps.setInt(1, Integer.parseInt(memberId));
            rs = ps.executeQuery();
            
            if (rs.next()) {
                Blob photoBlob = rs.getBlob("ProfilePhoto");
                if (photoBlob != null) {
                    byte[] photoData = photoBlob.getBytes(1, (int) photoBlob.length());
                    
                    response.setContentType("image/jpeg"); // or image/png based on your needs
                    response.setContentLength(photoData.length);
                    
                    OutputStream out = response.getOutputStream();
                    out.write(photoData);
                    out.close();
                } else {
                    // No photo, send default or 404
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                }
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
                if (con != null) con.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}