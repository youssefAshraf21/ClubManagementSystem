<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.sql.*" %>
<%
    // Phase 2: Secure access
    if (session.getAttribute("admin") == null) {
        response.sendRedirect("AdminLogin.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Skills Management</title>
<style>
    body { font-family: Arial; margin: 20px; }
    table { border-collapse: collapse; width: 50%; margin-top: 20px; }
    th, td { border: 1px solid #ccc; padding: 10px; text-align: left; }
    .btn-back { margin-bottom: 20px; padding: 8px; cursor: pointer; }
</style>
</head>
<body>

<button class="btn-back" onclick="window.location.href='index.jsp'">← Back to Dashboard</button>

<h2>Manage Skills (Phase 2)</h2>

<form action="AddSkillServlet" method="post">
    <label>New Skill Name:</label>
    <input type="text" name="skillName" required>
    <button type="submit" style="background: #28a745; color: white; border: none; padding: 5px 15px; border-radius: 3px;">Add Skill</button>
</form>

<table>
    <tr>
        <th>Skill ID</th>
        <th>Skill Name</th>
    </tr>
    <%
    try {
        Class.forName("com.mysql.cj.jdbc.Driver");
        Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/ClubManagementSystem", "root", "2410");
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM Skills");
        while(rs.next()) {
    %>
    <tr>
        <td><%= rs.getInt("SkillID") %></td>
        <td><%= rs.getString("SkillName") %></td>
    </tr>
    <%
        }
        con.close();
    } catch(Exception e) { out.println(e.getMessage()); }
    %>
</table>

</body>
</html>