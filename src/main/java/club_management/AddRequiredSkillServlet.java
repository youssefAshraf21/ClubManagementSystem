package club_management;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/AddRequiredSkillServlet")
public class AddRequiredSkillServlet extends HttpServlet {
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        
        String activityIDStr = request.getParameter("activityID");
        String skillIDStr = request.getParameter("skillID");
        
        if (activityIDStr == null || skillIDStr == null || activityIDStr.isEmpty() || skillIDStr.isEmpty()) {
            out.print("{\"success\":false,\"error\":\"Missing parameters\"}");
            return;
        }
        
        Connection con = null;
        PreparedStatement ps = null;
        
        try {
            int activityID = Integer.parseInt(activityIDStr);
            int skillID = Integer.parseInt(skillIDStr);
            
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ClubManagementSystem", "root", "2410"
            );
            
            // Check if already exists
            PreparedStatement checkStmt = con.prepareStatement(
                "SELECT COUNT(*) FROM ActivitySkills WHERE ActivityID = ? AND SkillID = ?"
            );
            checkStmt.setInt(1, activityID);
            checkStmt.setInt(2, skillID);
            ResultSet rs = checkStmt.executeQuery();
            rs.next();
            
            if (rs.getInt(1) > 0) {
                out.print("{\"success\":false,\"error\":\"Skill already required for this activity\"}");
                rs.close();
                checkStmt.close();
                con.close();
                return;
            }
            rs.close();
            checkStmt.close();
            
            // Add the required skill
            ps = con.prepareStatement(
                "INSERT INTO ActivitySkills (ActivityID, SkillID) VALUES (?, ?)"
            );
            ps.setInt(1, activityID);
            ps.setInt(2, skillID);
            ps.executeUpdate();
            
            out.print("{\"success\":true}");
            
        } catch (NumberFormatException e) {
            out.print("{\"success\":false,\"error\":\"Invalid ID format\"}");
        } catch (Exception e) {
            e.printStackTrace();
            out.print("{\"success\":false,\"error\":\"" + e.getMessage().replace("\"", "\\\"") + "\"}");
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