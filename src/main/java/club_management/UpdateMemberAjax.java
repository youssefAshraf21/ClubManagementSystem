package club_management;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/UpdateMemberAjax")
public class UpdateMemberAjax extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain");
        PrintWriter out = response.getWriter();

        String memberID = request.getParameter("memberID");
        String nationalID = request.getParameter("nationalID");
        String memberName = request.getParameter("memberName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");

 
     if (!nationalID.matches("\\d+")) { 
         out.print("nid_not_number"); 
         return; 
     } else if (nationalID.length() != 14) { 
         out.print("nid_length"); 
         return; 
     }

     if (!memberName.matches("[a-zA-Z\\s]+")) { 
         out.print("name_invalid"); 
         return; 
     }

     if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) { 
         out.print("email_invalid"); 
         return; 
     }

     if (!phone.matches("\\d+")) { 
         out.print("phone_not_number"); 
         return; 
     } else if (phone.length() != 11) { 
         out.print("phone_length"); 
         return; 
     }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ClubManagementSystem", "root", "2410"
            );

            String sql = "UPDATE Members SET NationalID=?, MemberName=?, Email=?, Phone=? WHERE MemberID=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, nationalID);
            ps.setString(2, memberName);
            ps.setString(3, email);
            ps.setString(4, phone);
            ps.setInt(5, Integer.parseInt(memberID));

            ps.executeUpdate();
            con.close();

            out.print("success");

        } catch (Exception e) {
            out.print("DB_Error: " + e.getMessage());
        }
    }
}