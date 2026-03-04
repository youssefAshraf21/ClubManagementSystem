package club_management;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/GetActivityMembersServlet")
public class GetActivityMembersServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        String actIDStr = request.getParameter("activityID");
        if (actIDStr == null || actIDStr.isEmpty()) {
            out.print("{\"success\":false,\"error\":\"Activity ID missing\"}");
            return;
        }

        try {
            int activityID = Integer.parseInt(actIDStr);

            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ClubManagementSystem", "root", "2410"
            );

            // Get members currently in this activity
            PreparedStatement psIn = con.prepareStatement(
                "SELECT m.MemberID, m.MemberName " +
                "FROM Members m " +
                "JOIN MemberShip ms ON m.MemberID = ms.MemberID " +
                "WHERE ms.ActivityID = ?"
            );
            psIn.setInt(1, activityID);
            ResultSet rsIn = psIn.executeQuery();

            StringBuilder sb = new StringBuilder();
            sb.append("{\"success\":true,\"membersIn\":[");

            boolean first = true;
            while(rsIn.next()) {
                if(!first) sb.append(",");
                sb.append("{\"memberID\":").append(rsIn.getInt("MemberID"))
                  .append(",\"memberName\":\"").append(rsIn.getString("MemberName")).append("\"}");
                first = false;
            }
            sb.append("],\"membersOut\":[");

            // Get activity details (age limits, required skills)
            PreparedStatement psActivity = con.prepareStatement(
                "SELECT MinAge, MaxAge FROM Activities WHERE ActivityID = ?"
            );
            psActivity.setInt(1, activityID);
            ResultSet rsActivity = psActivity.executeQuery();
            
            int minAge = 0, maxAge = 100;
            if (rsActivity.next()) {
                minAge = rsActivity.getInt("MinAge");
                maxAge = rsActivity.getInt("MaxAge");
            }
            rsActivity.close();
            psActivity.close();

            // Get required skills for this activity
            PreparedStatement psRequired = con.prepareStatement(
                "SELECT SkillID FROM ActivitySkills WHERE ActivityID = ?"
            );
            psRequired.setInt(1, activityID);
            ResultSet rsRequired = psRequired.executeQuery();
            
            StringBuilder requiredSkills = new StringBuilder();
            while(rsRequired.next()) {
                if(requiredSkills.length() > 0) requiredSkills.append(",");
                requiredSkills.append(rsRequired.getInt("SkillID"));
            }
            rsRequired.close();
            psRequired.close();

            // Complex query to find eligible members
            String queryOut;
            
            if (requiredSkills.length() > 0) {
                // Activity HAS required skills - members must have ALL of them
                queryOut = 
                    "SELECT DISTINCT m.MemberID, m.MemberName " +
                    "FROM Members m " +
                    "WHERE m.MemberID NOT IN (SELECT MemberID FROM MemberShip WHERE ActivityID = " + activityID + ") " +
                    "AND TIMESTAMPDIFF(YEAR, m.DateOfBirth, CURDATE()) BETWEEN " + minAge + " AND " + maxAge + " " +
                    "AND (" +
                    "    SELECT COUNT(DISTINCT as2.SkillID) " +
                    "    FROM ActivitySkills as2 " +
                    "    WHERE as2.ActivityID = " + activityID + " " +
                    "    AND as2.SkillID IN (" +
                    "        SELECT ms.SkillID FROM MemberSkills ms WHERE ms.MemberID = m.MemberID" +
                    "    )" +
                    ") = (SELECT COUNT(*) FROM ActivitySkills WHERE ActivityID = " + activityID + ")" +
                    "AND (" +
                    "    SELECT COUNT(ms2.MemberShipID) FROM MemberShip ms2 WHERE ms2.MemberID = m.MemberID" +
                    ") < IFNULL(m.MaxActivityLimit, 3)";
            } else {
                // Activity has NO required skills - check age and limit only
                queryOut = 
                    "SELECT m.MemberID, m.MemberName " +
                    "FROM Members m " +
                    "WHERE m.MemberID NOT IN (SELECT MemberID FROM MemberShip WHERE ActivityID = " + activityID + ") " +
                    "AND TIMESTAMPDIFF(YEAR, m.DateOfBirth, CURDATE()) BETWEEN " + minAge + " AND " + maxAge + " " +
                    "AND (" +
                    "    SELECT COUNT(ms2.MemberShipID) FROM MemberShip ms2 WHERE ms2.MemberID = m.MemberID" +
                    ") < IFNULL(m.MaxActivityLimit, 3)";
            }
            
            Statement stOut = con.createStatement();
            ResultSet rsOut = stOut.executeQuery(queryOut);

            first = true;
            while(rsOut.next()) {
                if(!first) sb.append(",");
                sb.append("{\"memberID\":").append(rsOut.getInt("MemberID"))
                  .append(",\"memberName\":\"").append(rsOut.getString("MemberName")).append("\"}");
                first = false;
            }
            sb.append("]}");

            rsIn.close();
            psIn.close();
            rsOut.close();
            stOut.close();
            con.close();

            out.print(sb.toString());

        } catch (Exception e) {
            e.printStackTrace();
            out.print("{\"success\":false,\"error\":\"" + e.getMessage().replace("\"","\\\"") + "\"}");
        }
    }
}