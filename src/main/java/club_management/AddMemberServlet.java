package club_management;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/AddMemberServlet")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024, // 1MB
    maxFileSize = 1024 * 1024 * 5,   // 5MB
    maxRequestSize = 1024 * 1024 * 10 // 10MB
)
public class AddMemberServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("admin") == null) {
            response.sendRedirect("AdminLogin.jsp");
            return;
        }

        String nationalID = request.getParameter("nationalID");
        String memberName = request.getParameter("memberName");
        String phone = request.getParameter("phone");
        String email = request.getParameter("email");
        String address = request.getParameter("address");
        String dob = request.getParameter("dob");
        String selectedSkills = request.getParameter("selectedSkills");

        request.setAttribute("oldNid", nationalID);
        request.setAttribute("oldName", memberName);
        request.setAttribute("oldPhone", phone);
        request.setAttribute("oldEmail", email);
        request.setAttribute("oldAddress", address);
        request.setAttribute("oldDob", dob);

        boolean hasError = false;

        if (nationalID == null || !nationalID.matches("\\d{14}")) {
            request.setAttribute("errNid", "National ID must be 14 digits");
            hasError = true;
        }

        if (memberName == null || !memberName.matches("[a-zA-Z ]+")) {
            request.setAttribute("errName", "Invalid name (letters and spaces only)");
            hasError = true;
        }

        String emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        if (email == null || !email.matches(emailRegex)) {
            request.setAttribute("errEmail", "Invalid email format");
            hasError = true;
        }

        if (phone == null || !phone.matches("\\d{11}")) {
            request.setAttribute("errPhone", "Phone must be 11 digits");
            hasError = true;
        }

        if (dob == null || dob.isEmpty()) {
            request.setAttribute("errAge", "Please enter date of birth");
            hasError = true;
        }

        Part filePart = request.getPart("photo");
        InputStream photoInputStream = null;
        
        if (filePart == null || filePart.getSize() == 0) {
            request.setAttribute("errPhoto", "Please upload a photo");
            hasError = true;
        } else {
            photoInputStream = filePart.getInputStream();
        }

        if (hasError) {
            request.getRequestDispatcher("index.jsp").forward(request, response);
            return;
        }

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/ClubManagementSystem",
                    "root",
                    "2410"
            );
            //dublicated national id 
            PreparedStatement chk = con.prepareStatement(
                    "SELECT COUNT(*) FROM Members WHERE NationalID = ?"
            );
            chk.setString(1, nationalID);
            rs = chk.executeQuery();
            rs.next();

            if (rs.getInt(1) > 0) {
                request.setAttribute("errNid", "National ID already exists");
                rs.close();
                chk.close();
                con.close();
                request.getRequestDispatcher("index.jsp").forward(request, response);
                return;
            }

            rs.close();
            chk.close();

            String sql = "INSERT INTO Members (NationalID, MemberName, Phone, Email, Address, DateOfBirth, ProfilePhoto) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?)";
            
            ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, nationalID);
            ps.setString(2, memberName);
            ps.setString(3, phone);
            ps.setString(4, email);
            ps.setString(5, address);
            ps.setString(6, dob);
            
            if (photoInputStream != null) {
                ps.setBinaryStream(7, photoInputStream, filePart.getSize());
            } else {
                ps.setNull(7, java.sql.Types.BLOB);
            }
            
            ps.executeUpdate();
            
            rs = ps.getGeneratedKeys();
            int memberID = 0;
            if (rs.next()) {
                memberID = rs.getInt(1);
            }
            rs.close();
            ps.close();

            if (selectedSkills != null && !selectedSkills.isEmpty()) {
                String[] skillIDs = selectedSkills.split(",");
                
                PreparedStatement skillPs = con.prepareStatement(
                    "INSERT INTO MemberSkills (MemberID, SkillID) VALUES (?, ?)"
                );
                
                for (String skillID : skillIDs) {
                    if (!skillID.trim().isEmpty()) {
                        skillPs.setInt(1, memberID);
                        skillPs.setInt(2, Integer.parseInt(skillID.trim()));
                        skillPs.executeUpdate();
                    }
                }
                skillPs.close();
            }

            con.close();
            
            if (photoInputStream != null) {
                photoInputStream.close();
            }

            response.sendRedirect("index.jsp?success=Member added successfully");

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("errGeneral", "Database error: " + e.getMessage());
            request.getRequestDispatcher("index.jsp").forward(request, response);
        }
    }
}