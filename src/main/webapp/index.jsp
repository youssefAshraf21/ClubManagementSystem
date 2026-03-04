<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.sql.*" %>
<%
    if (session.getAttribute("admin") == null) {
        response.sendRedirect("AdminLogin.jsp");
        return;
    }
    
    String url = "jdbc:mysql://localhost:3306/ClubManagementSystem";
    String user = "root";
    String pass = "2410";
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Club Management - Admin Dashboard</title>

<style>
    body { font-family: Arial, sans-serif; margin: 20px; background-color: #f4f7f6; }
    
    .nav-bar { background: #333; padding: 15px; margin-bottom: 25px; border-radius: 4px; display: flex; align-items: center; }
    .nav-bar a { color: white; margin-right: 20px; text-decoration: none; font-weight: bold; }
    .nav-bar a:hover { color: #4CAF50; }
    .logout-btn { margin-left: auto; color: #ff6666 !important; }
    
    table { border-collapse: collapse; width: 100%; background: white; margin-bottom: 30px; }
    th, td { padding: 12px; border: 1px solid #ccc; text-align: center; }
    th { background-color: #eee; }
    input:disabled { background: transparent; border: none; text-align: center; }
    
    .form-box { background: white; padding: 20px; border: 1px solid #ccc; max-width: 500px; margin: auto; }
    .form-group { margin-bottom: 15px; display: flex; flex-direction: column; }
    .form-group label { font-weight: bold; margin-bottom: 5px; }
    .form-group input, .form-group select { padding: 8px; border: 1px solid #ddd; border-radius: 4px; }
    .form-group select[multiple] { height: 100px; }
    
    .error-text { color: red; font-size: 0.75em; display: block; }
    .member-link { color: blue; text-decoration: underline; font-weight: bold; cursor: pointer; }
    button { cursor: pointer; padding: 5px 10px; }
    
    .skills-container { margin-top: 10px; }
    .skill-tag {
        display: inline-block;
        background: #e7f3ff;
        padding: 5px 10px;
        margin: 2px;
        border-radius: 15px;
        font-size: 0.85em;
        border: 1px solid #b8daff;
    }
    .skill-tag .remove {
        margin-left: 5px;
        color: #dc3545;
        cursor: pointer;
        font-weight: bold;
    }
    .skill-tag .remove:hover { color: #bd2130; }
</style>

<script>
function enableEdit(id) {
    document.getElementById("nid_" + id).disabled = false;
    document.getElementById("email_" + id).disabled = false;
    document.getElementById("phone_" + id).disabled = false;
    document.getElementById("editBtn_" + id).style.display = "none";
    document.getElementById("updateBtn_" + id).style.display = "inline";
}

function updateMember(id) {
    document.getElementById("err_nid_" + id).innerHTML = "";
    document.getElementById("err_email_" + id).innerHTML = "";
    document.getElementById("err_phone_" + id).innerHTML = "";

    let nidVal = document.getElementById("nid_" + id).value;
    let emailVal = document.getElementById("email_" + id).value;
    let phoneVal = document.getElementById("phone_" + id).value;
    let nameVal = document.getElementById("name_" + id).value;

    if (nidVal.length !== 14 || isNaN(nidVal)) {
        document.getElementById("err_nid_" + id).innerHTML = "Must be 14 digits";
        return;
    }
    
    if (phoneVal.length !== 11 || isNaN(phoneVal)) {
        document.getElementById("err_phone_" + id).innerHTML = "Must be 11 digits";
        return;
    }
    
    if (!emailVal.includes('@') || !emailVal.includes('.')) {
        document.getElementById("err_email_" + id).innerHTML = "Invalid email";
        return;
    }

    let xhr = new XMLHttpRequest();
    xhr.open("POST", "<%=request.getContextPath()%>/UpdateMemberAjax", true);
    xhr.setRequestHeader("Content-Type", "application/x-www-form-urlencoded");
    
    xhr.onload = function() {
        if (this.status === 200) {
            if (this.responseText.trim() === "success") {
                alert("Member updated successfully!");
                location.reload();
            } else {
                alert("Error: " + this.responseText);
            }
        } else {
            alert("Server error: " + this.status);
        }
    };
    
    xhr.onerror = function() {
        alert("Network error - check if server is running");
    };
    
    xhr.send("memberID=" + id + 
             "&nationalID=" + encodeURIComponent(nidVal) + 
             "&memberName=" + encodeURIComponent(nameVal) +
             "&email=" + encodeURIComponent(emailVal) + 
             "&phone=" + encodeURIComponent(phoneVal));
}

// Simple skills handling
function updateSelectedSkills() {
    var select = document.getElementById('skillSelect');
    var hiddenInput = document.getElementById('selectedSkillsInput');
    if (!select || !hiddenInput) return;
    
    var selected = [];
    for (var i = 0; i < select.options.length; i++) {
        if (select.options[i].selected) {
            selected.push(select.options[i].value);
        }
    }
    hiddenInput.value = selected.join(',');
}

// Add this to confirm JavaScript is working
document.addEventListener('DOMContentLoaded', function() {
    console.log("Page loaded - JavaScript is working");
});
</script>
</head>

<body>

<div class="nav-bar">
    <a href="index.jsp">Members List</a>
    <a href="ActivitiesDescription.jsp">Activities</a>
    <a href="SkillsManagement.jsp">Manage Skills</a>
    <a href="LogoutServlet" class="logout-btn">Logout</a>
</div>

<h2>Club Management Dashboard</h2>

<table>
<tr>
    <!-- Comment out Photo column for now -->
    <!-- <th>Photo</th> -->
    <th>ID</th>
    <th>National ID</th>
    <th>Member Name</th>
    <th>Email</th>
    <th>Phone</th>
    <th>Age</th>
    <th>Skills</th>
    <th>Edit</th>
    <th>Delete</th>
</tr>

<%
try {
    Class.forName("com.mysql.cj.jdbc.Driver");
    Connection con = DriverManager.getConnection(url, user, pass);
    
    String q = "SELECT m.MemberID, m.NationalID, m.MemberName, m.Email, m.Phone, " +
               "TIMESTAMPDIFF(YEAR, m.DateOfBirth, CURDATE()) AS Age, " +
               "GROUP_CONCAT(s.SkillName SEPARATOR ', ') AS MemberSkills " +
               "FROM Members m " +
               "LEFT JOIN MemberSkills ms ON m.MemberID = ms.MemberID " +
               "LEFT JOIN Skills s ON ms.SkillID = s.SkillID " +
               "GROUP BY m.MemberID, m.NationalID, m.MemberName, m.Email, m.Phone, m.DateOfBirth " +
               "ORDER BY m.MemberID";
    
    Statement st = con.createStatement();
    ResultSet rs = st.executeQuery(q);

    while(rs.next()) {
        int id = rs.getInt("MemberID");
        String skills = rs.getString("MemberSkills");
        if (skills == null) skills = "";
%>
<tr>
    <!-- Comment out photo cell -->
    <!-- <td>
        <img src="MemberPhotoServlet?id=<%= id %>" 
             alt="Profile" 
             style="width: 50px; height: 50px; border-radius: 50%; object-fit: cover;">
    </td> -->
    <td><%= id %></td>
    <td>
        <input id="nid_<%=id%>" value="<%=rs.getString("NationalID")%>" disabled>
        <span id="err_nid_<%=id%>" class="error-text"></span>
    </td>
    <td>
        <a href="MemberProfile.jsp?id=<%=id%>" class="member-link"><%=rs.getString("MemberName")%></a>
        <input type="hidden" id="name_<%=id%>" value="<%=rs.getString("MemberName")%>">
        <span id="err_name_<%=id%>" class="error-text"></span>
    </td>
    <td>
        <input id="email_<%=id%>" value="<%=rs.getString("Email")%>" disabled>
        <span id="err_email_<%=id%>" class="error-text"></span>
    </td>
    <td>
        <input id="phone_<%=id%>" value="<%=rs.getString("Phone")%>" disabled>
        <span id="err_phone_<%=id%>" class="error-text"></span>
    </td>
    <td><%= rs.getInt("Age") %></td>
    <td style="max-width: 200px;">
        <%= skills %>
    </td>
    <td>
        <button id="editBtn_<%=id%>" onclick="enableEdit(<%=id%>)">Edit</button>
        <button id="updateBtn_<%=id%>" onclick="updateMember(<%=id%>)" style="display:none; background:#4CAF50; color:white;">Update</button>
    </td>
    <td>
        <a href="DeleteMemberServlet?id=<%= id %>" onclick="return confirm('Delete this member?');" style="color:red;">Delete</a>
    </td>
</tr>
<%
    }
    con.close();
} catch(Exception e) { 
    out.println("<tr><td colspan='10' style='color:red;'>Error: " + e.getMessage() + "</td></tr>"); 
}
%>
</table>

<!-- Rest of your form remains the same -->
<hr>
<div class="form-box">
    <h3>Add New Member</h3>
    
    <% if(request.getAttribute("errGeneral") != null) { %>
        <p style="color:red;"><%= request.getAttribute("errGeneral") %></p>
    <% } %>

    <form action="<%=request.getContextPath()%>/AddMemberServlet" method="post" enctype="multipart/form-data">
        <!-- ... rest of your form ... -->
        <div class="form-group">
            <label>National ID:</label>
            <input name="nationalID" maxlength="14" required value="<%= request.getAttribute("oldNid") != null ? request.getAttribute("oldNid") : "" %>">
            <span class="error-text"><%= request.getAttribute("errNid") != null ? request.getAttribute("errNid") : "" %></span>
        </div>

        <div class="form-group">
            <label>Full Name:</label>
            <input name="memberName" required value="<%= request.getAttribute("oldName") != null ? request.getAttribute("oldName") : "" %>">
            <span class="error-text"><%= request.getAttribute("errName") != null ? request.getAttribute("errName") : "" %></span>
        </div>

        <div class="form-group">
            <label>Phone:</label>
            <input name="phone" maxlength="11" required value="<%= request.getAttribute("oldPhone") != null ? request.getAttribute("oldPhone") : "" %>">
            <span class="error-text"><%= request.getAttribute("errPhone") != null ? request.getAttribute("errPhone") : "" %></span>
        </div>

        <div class="form-group">
            <label>Email:</label>
            <input name="email" type="email" required value="<%= request.getAttribute("oldEmail") != null ? request.getAttribute("oldEmail") : "" %>">
            <span class="error-text"><%= request.getAttribute("errEmail") != null ? request.getAttribute("errEmail") : "" %></span>
        </div>

        <div class="form-group">
            <label>Address:</label>
            <input name="address" value="<%= request.getAttribute("oldAddress") != null ? request.getAttribute("oldAddress") : "" %>">
        </div>

        <div class="form-group">
            <label>Date of Birth:</label>
            <input name="dob" type="date" required value="<%= request.getAttribute("oldDob") != null ? request.getAttribute("oldDob") : "" %>">
            <span class="error-text"><%= request.getAttribute("errAge") != null ? request.getAttribute("errAge") : "" %></span>
        </div>

        <div class="form-group">
            <label>Skills (Select multiple):</label>
            <select name="skills" id="skillSelect" multiple onchange="updateSelectedSkills()">
                <%
                Connection skillCon = null;
                try {
                    Class.forName("com.mysql.cj.jdbc.Driver");
                    skillCon = DriverManager.getConnection(url, user, pass);
                    Statement skillStmt = skillCon.createStatement();
                    ResultSet skillRs = skillStmt.executeQuery("SELECT SkillID, SkillName FROM Skills ORDER BY SkillName");
                    
                    while(skillRs.next()) {
                %>
                <option value="<%= skillRs.getInt("SkillID") %>"><%= skillRs.getString("SkillName") %></option>
                <%
                    }
                    skillRs.close();
                    skillStmt.close();
                } catch(Exception e) {
                    out.println("<option value=''>Error loading skills</option>");
                } finally {
                    if(skillCon != null) skillCon.close();
                }
                %>
            </select>
            <small style="color:#666; margin-top:5px;">Hold Ctrl/Cmd to select multiple skills</small>
            <input type="hidden" name="selectedSkills" id="selectedSkillsInput" value="">
            <div id="selectedSkills" class="skills-container"></div>
        </div>

        <div class="form-group">
            <label>Profile Photo:</label>
            <input type="file" name="photo" accept="image/*" required>
            <span class="error-text"><%= request.getAttribute("errPhoto") != null ? request.getAttribute("errPhoto") : "" %></span>
        </div>

        <button type="submit" style="background:#4CAF50; color:white; border:none; padding:12px; border-radius:4px; width:100%;">Register Member Record</button>
    </form>
</div>

</body>
</html>