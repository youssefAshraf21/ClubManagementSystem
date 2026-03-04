package club_management;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.time.LocalDate;
import java.time.Period;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/AddMemberToActivityServlet")
public class AddMemberToActivityServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json"); // return JSON
        PrintWriter out = response.getWriter();

        String nationalID = request.getParameter("nationalID");
        String memberName = request.getParameter("memberName");
        String phone = request.getParameter("phone");
        String email = request.getParameter("email");
        String address = request.getParameter("address");
        String dob = request.getParameter("dob");
        String activityIDStr = request.getParameter("activityID");

        if (nationalID != null) nationalID = nationalID.trim();
        if (memberName != null) memberName = memberName.trim();
        if (phone != null) phone = phone.trim();
        if (email != null) email = email.trim();
        if (address != null) address = address.trim();
        if (dob != null) dob = dob.trim();
        if (activityIDStr != null) activityIDStr = activityIDStr.trim();

        // ------------------ FIELD VALIDATION ------------------
        if (nationalID == null || !nationalID.matches("\\d{14}")) {
            out.print("{\"success\":false, \"error\":\"National ID must be exactly 14 digits\"}");
            return;
        }

        if (memberName == null || !memberName.matches("[a-zA-Z ]+")) {
            out.print("{\"success\":false, \"error\":\"Member Name must contain only letters and spaces\"}");
            return;
        }
        if (email == null || !email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            out.print("{\"success\":false, \"error\":\"Invalid email format\"}");
            return;
        }
        if (phone == null || !phone.matches("\\d{11}")) {
            out.print("{\"success\":false, \"error\":\"Phone must be 11 digits\"}");
            return;
        }
        if (dob == null || dob.isEmpty()) {
            out.print("{\"success\":false, \"error\":\"Date of Birth is required\"}");
            return;
        }
        if (activityIDStr == null || activityIDStr.isEmpty()) {
            out.print("{\"success\":false, \"error\":\"Activity must be selected\"}");
            return;
        }

        try {
            int activityID = Integer.parseInt(activityIDStr);

            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/ClubManagementSystem", "root", "2410");

            // ------------------ AGE VALIDATION ------------------
            LocalDate birthDate = LocalDate.parse(dob);
            int age = Period.between(birthDate, LocalDate.now()).getYears();

            PreparedStatement actStmt = con.prepareStatement(
                    "SELECT MinAge, MaxAge FROM Activities WHERE ActivityID=?"
            );
            actStmt.setInt(1, activityID);
            ResultSet actRs = actStmt.executeQuery();
            if (!actRs.next()) {
                actRs.close();
                actStmt.close();
                con.close();
                out.print("{\"success\":false, \"error\":\"Selected activity not found\"}");
                return;
            }
            int minAge = actRs.getInt("MinAge");
            int maxAge = actRs.getInt("MaxAge");
            actRs.close();
            actStmt.close();

            if (age < minAge || age > maxAge) {
                con.close();
                out.print("{\"success\":false, \"error\":\"Age must be between " + minAge + " and " + maxAge + "\"}");
                return;
            }

            // ------------------ MEMBER CHECK ------------------
            int memberID = 0;
            PreparedStatement chkMember = con.prepareStatement(
                    "SELECT MemberID FROM Members WHERE NationalID=?"
            );
            chkMember.setString(1, nationalID);
            ResultSet rsMember = chkMember.executeQuery();
            if (rsMember.next()) memberID = rsMember.getInt("MemberID");
            rsMember.close();
            chkMember.close();

            // ------------------ MAX 3 ACTIVITIES CHECK ------------------
            if (memberID != 0) {
                PreparedStatement chkCount = con.prepareStatement(
                        "SELECT COUNT(*) FROM MemberShip WHERE MemberID=?"
                );
                chkCount.setInt(1, memberID);
                ResultSet rsCount = chkCount.executeQuery();
                rsCount.next();
                if (rsCount.getInt(1) >= 3) {
                    rsCount.close();
                    chkCount.close();
                    con.close();
                    out.print("{\"success\":false, \"error\":\"Member cannot register in more than 3 activities\"}");
                    return;
                }
                rsCount.close();
                chkCount.close();

                // ------------------ DUPLICATE MEMBERSHIP CHECK ------------------
                PreparedStatement chkDup = con.prepareStatement(
                        "SELECT COUNT(*) FROM MemberShip WHERE MemberID=? AND ActivityID=?"
                );
                chkDup.setInt(1, memberID);
                chkDup.setInt(2, activityID);
                ResultSet rsDup = chkDup.executeQuery();
                rsDup.next();
                if (rsDup.getInt(1) > 0) {
                    rsDup.close();
                    chkDup.close();
                    con.close();
                    out.print("{\"success\":false, \"error\":\"Member is already registered in this activity\"}");
                    return;
                }
                rsDup.close();
                chkDup.close();
            }

            // ------------------ INSERT NEW MEMBER ------------------
            if (memberID == 0) {
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO Members (NationalID, MemberName, Phone, Email, Address, DateOfBirth) VALUES (?,?,?,?,?,?)",
                        Statement.RETURN_GENERATED_KEYS
                );
                ps.setString(1, nationalID);
                ps.setString(2, memberName);
                ps.setString(3, phone);
                ps.setString(4, email);
                ps.setString(5, address);
                ps.setString(6, dob);
                ps.executeUpdate();
                ResultSet rsNew = ps.getGeneratedKeys();
                rsNew.next();
                memberID = rsNew.getInt(1);
                rsNew.close();
                ps.close();
            }

            // ------------------ ADD MEMBER TO ACTIVITY ------------------
            PreparedStatement psMS = con.prepareStatement(
                    "INSERT INTO MemberShip (MemberID, ActivityID, MembershipDate) VALUES (?,?,CURDATE())"
            );
            psMS.setInt(1, memberID);
            psMS.setInt(2, activityID);
            psMS.executeUpdate();
            psMS.close();
            con.close();

            // ------------------ SUCCESS RESPONSE ------------------
            out.print("{\"success\":true, \"newMemberName\":\"" + memberName + "\"}");

        } catch (Exception e) {
            e.printStackTrace();
            out.print("{\"success\":false, \"error\":\"Error occurred: " + e.getMessage().replace("\"","\\\"") + "\"}");
        }
    }
}
