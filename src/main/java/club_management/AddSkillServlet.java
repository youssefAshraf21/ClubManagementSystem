package club_management;

import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/AddSkillServlet")
public class AddSkillServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Phase 2 Requirement: All input fields should be validated
        String skillName = request.getParameter("skillName");

        if (skillName == null || skillName.trim().isEmpty()) {
            response.sendRedirect("ManageSkills.jsp?error=Empty skill name");
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ClubManagementSystem", "root", "2410"
            );

            // Phase 2 Requirement: DB actions should be done only through Stored procedures
            CallableStatement cs = con.prepareCall("{call sp_AddSkill(?)}");
            cs.setString(1, skillName);
            cs.execute();

            cs.close();
            con.close();

            response.sendRedirect("SkillsManagement.jsp");

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("ManageSkills.jsp?error=" + e.getMessage());
        }
    }
}