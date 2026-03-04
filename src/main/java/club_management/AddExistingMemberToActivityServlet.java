package club_management;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/AddExistingMemberToActivityServlet")
public class AddExistingMemberToActivityServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        String memberIDStr = request.getParameter("memberID");
        String activityIDStr = request.getParameter("activityID");

        if (memberIDStr == null || activityIDStr == null || memberIDStr.isEmpty() || activityIDStr.isEmpty()) {
            out.print("{\"success\":false,\"error\":\"Missing parameters\"}");
            return;
        }

        Connection con = null;

        try {
            int memberID = Integer.parseInt(memberIDStr);
            int activityID = Integer.parseInt(activityIDStr);

            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ClubManagementSystem", "root", "2410"
            );

            // Check if already registered
            PreparedStatement checkDup = con.prepareStatement(
                "SELECT COUNT(*) FROM MemberShip WHERE MemberID = ? AND ActivityID = ?"
            );
            checkDup.setInt(1, memberID);
            checkDup.setInt(2, activityID);
            ResultSet rsDup = checkDup.executeQuery();
            rsDup.next();
            
            if (rsDup.getInt(1) > 0) {
                out.print("{\"success\":false,\"error\":\"Member already registered in this activity\"}");
                rsDup.close();
                checkDup.close();
                con.close();
                return;
            }
            rsDup.close();
            checkDup.close();

            // Check member's age against activity requirements
            PreparedStatement ageCheck = con.prepareStatement(
                "SELECT TIMESTAMPDIFF(YEAR, m.DateOfBirth, CURDATE()) as Age, " +
                "a.MinAge, a.MaxAge " +
                "FROM Members m, Activities a " +
                "WHERE m.MemberID = ? AND a.ActivityID = ?"
            );
            ageCheck.setInt(1, memberID);
            ageCheck.setInt(2, activityID);
            ResultSet rsAge = ageCheck.executeQuery();
            
            if (rsAge.next()) {
                int age = rsAge.getInt("Age");
                int minAge = rsAge.getInt("MinAge");
                int maxAge = rsAge.getInt("MaxAge");
                
                if (age < minAge || age > maxAge) {
                    out.print("{\"success\":false,\"error\":\"Age must be between " + minAge + " and " + maxAge + "\"}");
                    rsAge.close();
                    ageCheck.close();
                    con.close();
                    return;
                }
            }
            rsAge.close();
            ageCheck.close();

            // Check if member has required skills
            PreparedStatement skillCheck = con.prepareStatement(
                "SELECT COUNT(*) as required_count, " +
                "(SELECT COUNT(*) FROM MemberSkills WHERE MemberID = ? AND SkillID IN " +
                "(SELECT SkillID FROM ActivitySkills WHERE ActivityID = ?)) as member_skills " +
                "FROM ActivitySkills WHERE ActivityID = ?"
            );
            skillCheck.setInt(1, memberID);
            skillCheck.setInt(2, activityID);
            skillCheck.setInt(3, activityID);
            ResultSet rsSkills = skillCheck.executeQuery();
            
            if (rsSkills.next()) {
                int requiredCount = rsSkills.getInt("required_count");
                int memberSkills = rsSkills.getInt("member_skills");
                
                if (requiredCount > 0 && memberSkills < requiredCount) {
                    out.print("{\"success\":false,\"error\":\"Member does not have all required skills for this activity\"}");
                    rsSkills.close();
                    skillCheck.close();
                    con.close();
                    return;
                }
            }
            rsSkills.close();
            skillCheck.close();

            // Check activity limit
            PreparedStatement limitCheck = con.prepareStatement(
                "SELECT COUNT(ms.MemberShipID) as current_count, IFNULL(m.MaxActivityLimit, 3) as max_limit " +
                "FROM Members m " +
                "LEFT JOIN MemberShip ms ON m.MemberID = ms.MemberID " +
                "WHERE m.MemberID = ? " +
                "GROUP BY m.MemberID"
            );
            limitCheck.setInt(1, memberID);
            ResultSet rsLimit = limitCheck.executeQuery();
            
            if (rsLimit.next()) {
                int currentCount = rsLimit.getInt("current_count");
                int maxLimit = rsLimit.getInt("max_limit");
                
                if (currentCount >= maxLimit) {
                    out.print("{\"success\":false,\"error\":\"Maximum activity limit (" + maxLimit + ") reached\"}");
                    rsLimit.close();
                    limitCheck.close();
                    con.close();
                    return;
                }
            }
            rsLimit.close();
            limitCheck.close();

            // Enroll member
            PreparedStatement insertStmt = con.prepareStatement(
                "INSERT INTO MemberShip (MemberID, ActivityID, MembershipDate) VALUES (?, ?, CURDATE())"
            );
            insertStmt.setInt(1, memberID);
            insertStmt.setInt(2, activityID);
            insertStmt.executeUpdate();
            insertStmt.close();

            out.print("{\"success\":true}");

        } catch (NumberFormatException e) {
            out.print("{\"success\":false,\"error\":\"Invalid ID format\"}");
        } catch (Exception e) {
            e.printStackTrace();
            out.print("{\"success\":false,\"error\":\"" + e.getMessage().replace("\"", "\\\"") + "\"}");
        } finally {
            try {
                if (con != null) con.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}