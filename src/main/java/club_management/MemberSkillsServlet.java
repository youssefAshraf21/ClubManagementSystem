package club_management;

import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/MemberSkillsServlet")
public class MemberSkillsServlet extends HttpServlet {

    private static final String URL = "jdbc:mysql://localhost:3306/ClubManagementSystem";
    private static final String USER = "root";
    private static final String PASS = "2410";

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String memberIDStr = request.getParameter("memberID");
        String skillIDStr = request.getParameter("skills");

        if (memberIDStr == null || skillIDStr == null || memberIDStr.isEmpty() || skillIDStr.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/MemberProfile.jsp?id=" + memberIDStr + "&error=Invalid parameters");
            return;
        }

        Connection con = null;
        CallableStatement cs = null;

        try {
            int memberID = Integer.parseInt(memberIDStr);
            int skillID = Integer.parseInt(skillIDStr);

            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(URL, USER, PASS);
            
            // Check if skill already assigned
            PreparedStatement checkStmt = con.prepareStatement(
                "SELECT COUNT(*) FROM MemberSkills WHERE MemberID = ? AND SkillID = ?"
            );
            checkStmt.setInt(1, memberID);
            checkStmt.setInt(2, skillID);
            ResultSet rs = checkStmt.executeQuery();
            rs.next();
            
            if (rs.getInt(1) == 0) {
                // Use stored procedure to assign skill
                cs = con.prepareCall("{CALL AssignSkillToMember(?, ?)}");
                cs.setInt(1, memberID);
                cs.setInt(2, skillID);
                cs.execute();
            }
            
            rs.close();
            checkStmt.close();
            
            response.sendRedirect(request.getContextPath() + "/MemberProfile.jsp?id=" + memberID + "&success=Skill added");

        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/MemberProfile.jsp?id=" + memberIDStr + "&error=Invalid ID format");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/MemberProfile.jsp?id=" + memberIDStr + "&error=" + e.getMessage());
        } finally {
            try {
                if (cs != null) cs.close();
                if (con != null) con.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}