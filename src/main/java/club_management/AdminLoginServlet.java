package club_management;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;

@WebServlet("/AdminLoginServlet")
public class AdminLoginServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        try {
            // Updated path to match Wadmin.cfg
            String configPath = getServletContext().getRealPath("/WEB-INF/admin.cfg");
            File configFile = new File(configPath);
            
            if (!configFile.exists()) {
                throw new FileNotFoundException("Configuration file missing at: " + configPath);
            }

            // Read lines: Line 0 = username, Line 1 = hashed password
            java.util.List<String> lines = Files.readAllLines(configFile.toPath());
            String storedUser = lines.get(0).trim();
            String storedHash = lines.get(1).trim();

            if (storedUser.equals(username) && hashPassword(password).equals(storedHash)) {
                request.getSession().setAttribute("admin", true);
                response.sendRedirect("index.jsp");
            } else {
                request.setAttribute("error", "Invalid username or password");
                request.getRequestDispatcher("AdminLogin.jsp").forward(request, response);
            }
        } catch (Exception e) {
            request.setAttribute("error", "System Error: " + e.getMessage());
            request.getRequestDispatcher("AdminLogin.jsp").forward(request, response);
        }
    }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { return ""; }
    }
}