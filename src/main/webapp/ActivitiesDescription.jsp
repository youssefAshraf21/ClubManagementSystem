<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.sql.*" %>
<%@ page import="java.util.*" %>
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
<title>Activities Description List</title>

<style>
    body { font-family: Arial, sans-serif; margin: 20px; background-color: #f4f7f6; }
    table { border-collapse: collapse; width: 100%; margin-bottom: 30px; background: white; }
    th, td { border: 1px solid #ccc; padding: 10px; text-align: center; }
    th { background-color: #f2f2f2; }
    .btn-back { margin-bottom: 20px; padding: 10px; cursor: pointer; background: #333; color: white; border: none; border-radius: 4px; }
    .btn-save { background-color: #28a745; color: white; padding: 5px 10px; border: none; border-radius: 3px; cursor: pointer; }
    .btn-delete { color: #dc3545; text-decoration: none; font-weight: bold; }
    .error-text { color: red; font-size: 0.85em; display:block; margin-top:5px; }
    .member-row { background-color: #f9f9f9; }
    .inline-form input, .inline-form select { margin: 2px 5px; padding: 4px; }
    .inline-form button { padding: 4px 8px; background-color: #007bff; color: white; border:none; border-radius:3px; cursor:pointer; }
    .skills-badge { 
        display: inline-block; 
        background: #e7f3ff; 
        padding: 3px 8px; 
        margin: 2px;
        border-radius: 12px;
        font-size: 0.85em;
        border: 1px solid #b8daff;
    }
    .add-skill-form { margin-top: 10px; padding: 10px; background: #f8f9fa; border-radius: 4px; }
</style>
</head>
<body>

<button class="btn-back" onclick="window.location.href='index.jsp'">← Back to Management</button>
<h2>Activities Description List</h2>

<table>
<tr>
    <th>Activity ID</th>
    <th>Activity Name</th>
    <th>Description</th>
    <th>Required Skills</th>
    <th>Min Age</th>
    <th>Max Age</th>
    <th>Total Members</th>
    <th>Actions</th>
</tr>

<%
Connection con = null;
try {
    Class.forName("com.mysql.cj.jdbc.Driver");
    con = DriverManager.getConnection("jdbc:mysql://localhost:3306/ClubManagementSystem", "root", "2410");
    
    // Get all activities with their required skills
    String sql = "SELECT a.ActivityID, a.ActivityName, a.ActivityDisc, a.MinAge, a.MaxAge, " +
                 "(SELECT COUNT(*) FROM MemberShip ms WHERE ms.ActivityID = a.ActivityID) AS totalMembers " +
                 "FROM Activities a";
    
    Statement st = con.createStatement();
    ResultSet rs = st.executeQuery(sql);

    while(rs.next()){
        int activityId = rs.getInt("ActivityID");
        
        // Get required skills for this activity
        PreparedStatement skillStmt = con.prepareStatement(
            "SELECT s.SkillID, s.SkillName FROM ActivitySkills a " +
            "JOIN Skills s ON a.SkillID = s.SkillID WHERE a.ActivityID = ?"
        );
        skillStmt.setInt(1, activityId);
        ResultSet skillRs = skillStmt.executeQuery();
        
        StringBuilder skillsHtml = new StringBuilder();
        while(skillRs.next()) {
            skillsHtml.append("<span class='skills-badge'>")
                     .append(skillRs.getString("SkillName"))
                     .append("</span> ");
        }
        skillRs.close();
        skillStmt.close();
%>
<tr>
<form action="EditActivityServlet" method="post">
    <td>
        <%= activityId %>
        <input type="hidden" name="activityID" value="<%= activityId %>">
    </td>
    <td>
        <input type="text" name="activityName" value="<%= rs.getString("ActivityName") %>" required>
    </td>
    <td>
        <input type="text" name="activityDisc" value="<%= rs.getString("ActivityDisc") %>" required style="width:90%">
    </td>
    <td>
        <%= skillsHtml.length() > 0 ? skillsHtml.toString() : "<span style='color:#999;'>No skills required</span>" %>
        <br>
        <a href="#" onclick="showAddSkillForm(<%= activityId %>)" style="font-size:0.85em;">+ Add Required Skill</a>
        <div id="skillForm_<%= activityId %>" style="display:none;" class="add-skill-form">
            <select id="skillSelect_<%= activityId %>">
                <option value="">-- Select Skill --</option>
                <%
                    // Get all skills not already required for this activity
                    PreparedStatement allSkills = con.prepareStatement(
                        "SELECT SkillID, SkillName FROM Skills WHERE SkillID NOT IN " +
                        "(SELECT SkillID FROM ActivitySkills WHERE ActivityID = ?)"
                    );
                    allSkills.setInt(1, activityId);
                    ResultSet allSkillsRs = allSkills.executeQuery();
                    while(allSkillsRs.next()) {
                %>
                <option value="<%= allSkillsRs.getInt("SkillID") %>"><%= allSkillsRs.getString("SkillName") %></option>
                <%
                    }
                    allSkillsRs.close();
                    allSkills.close();
                %>
            </select>
            <button type="button" onclick="addRequiredSkill(<%= activityId %>)" class="btn-save">Add</button>
            <button type="button" onclick="hideAddSkillForm(<%= activityId %>)">Cancel</button>
        </div>
    </td>
    <td>
        <input type="number" name="minAge" value="<%= rs.getInt("MinAge") %>" required style="width:60px">
    </td>
    <td>
        <input type="number" name="maxAge" value="<%= rs.getInt("MaxAge") %>" required style="width:60px">
    </td>
    <td><%= rs.getInt("totalMembers") %></td>
    <td>
        <button type="submit" class="btn-save">Save</button>
        |
        <a class="btn-delete" href="DeleteActivityServlet?id=<%= activityId %>" onclick="return confirm('Are you sure?')">Delete</a>
    </td>
</form>
</tr>
<%
    }
    rs.close();
    st.close();
} catch(Exception e){
    out.println("<p class='error-text'>Error: " + e.getMessage() + "</p>");
} finally {
    if(con != null) con.close();
}
%>
</table>

<hr>
<h3>Activities & Members</h3>
<table border="1" style="border-collapse: collapse; width: 100%;">
<tr>
    <th>Activity Name</th>
    <th>Required Skills</th>
    <th>Total Members</th>
</tr>

<%
try {
    Connection conA = DriverManager.getConnection("jdbc:mysql://localhost:3306/ClubManagementSystem", "root", "2410");
    
    String sqlA = "SELECT a.ActivityID, a.ActivityName, " +
                  "COUNT(ms.MemberID) AS totalMembers " +
                  "FROM Activities a " +
                  "LEFT JOIN MemberShip ms ON a.ActivityID = ms.ActivityID " +
                  "GROUP BY a.ActivityID, a.ActivityName";
    
    Statement stA = conA.createStatement();
    ResultSet rsA = stA.executeQuery(sqlA);

    while(rsA.next()) {
        int actId = rsA.getInt("ActivityID");
        
        // Get required skills for this activity
        PreparedStatement skillStmt = conA.prepareStatement(
            "SELECT s.SkillName FROM ActivitySkills a " +
            "JOIN Skills s ON a.SkillID = s.SkillID WHERE a.ActivityID = ?"
        );
        skillStmt.setInt(1, actId);
        ResultSet skillRs = skillStmt.executeQuery();
        
        StringBuilder skillsList = new StringBuilder();
        while(skillRs.next()) {
            if(skillsList.length() > 0) skillsList.append(", ");
            skillsList.append(skillRs.getString("SkillName"));
        }
        skillRs.close();
        skillStmt.close();
%>
<tr class="activity-row" data-activity-id="<%= actId %>" onclick="toggleMembers(this)">
    <td style="cursor:pointer; color:blue; text-decoration:underline;">
        <%= rsA.getString("ActivityName") %>
    </td>
    <td>
        <% if(skillsList.length() > 0) { %>
            <%= skillsList.toString() %>
        <% } else { %>
            <span style="color:#999;">No skills required</span>
        <% } %>
    </td>
    <td><%= rsA.getInt("totalMembers") %></td>
</tr>
<tr class="member-row" style="display:none;" id="members-<%= actId %>">
    <td colspan="3" style="text-align:left;">
        <div id="members-content-<%= actId %>">Loading members...</div>
    </td>
</tr>
<%
    }
    rsA.close();
    stA.close();
    conA.close();
} catch(Exception e) {
    out.println("<p class='error-text'>Error: " + e.getMessage() + "</p>");
}
%>
</table>

<script>
function toggleMembers(row) {
    var activityId = row.getAttribute('data-activity-id');
    var memberRow = document.getElementById('members-' + activityId);
    
    if (memberRow.style.display === 'none') {
        memberRow.style.display = 'table-row';
        loadMembers(activityId);
    } else {
        memberRow.style.display = 'none';
    }
}

function loadMembers(activityId) {
    var contentDiv = document.getElementById('members-content-' + activityId);
    contentDiv.innerHTML = 'Loading members...';
    
    fetch('GetActivityMembersServlet?activityID=' + activityId)
        .then(function(res) { return res.json(); })
        .then(function(data) {
            if (!data.success) {
                contentDiv.innerHTML = '<span class="error-text">' + data.error + '</span>';
                return;
            }

            var html = '<h4>Current Members:</h4>';
            if (data.membersIn && data.membersIn.length > 0) {
                html += '<ul>';
                for (var i = 0; i < data.membersIn.length; i++) {
                    html += '<li>' + data.membersIn[i].memberName + '</li>';
                }
                html += '</ul>';
            } else {
                html += '<i>No members currently in this activity.</i>';
            }

            html += '<hr><h4>Add Existing Member:</h4>';

            if (data.membersOut && data.membersOut.length > 0) {
                html += '<form class="inline-form add-existing-form" onsubmit="return addMemberToActivity(event, ' + activityId + ')">' +
                        '<input type="hidden" name="activityID" value="' + activityId + '">' +
                        '<select name="memberID" required style="padding:5px;">' +
                        '<option value="">-- Select Member --</option>';
                
                for (var j = 0; j < data.membersOut.length; j++) {
                    var m = data.membersOut[j];
                    html += '<option value="' + m.memberID + '">' + m.memberName + '</option>';
                }

                html += '</select>' +
                        ' <button type="submit" style="padding:5px 10px; cursor:pointer;">Add Member</button>' +
                        '<span class="error-msg" style="color:red; margin-left:10px;"></span>' +
                        '</form>';
            } else {
                html += "<i>No eligible members available.</i>";
            }

            contentDiv.innerHTML = html;
        })
        .catch(function(err) {
            contentDiv.innerHTML = 'Error loading data.';
            console.error(err);
        });
}

function addMemberToActivity(event, activityId) {
    event.preventDefault();
    var form = event.target;
    var memberId = form.querySelector('select[name="memberID"]').value;
    var errorSpan = form.querySelector('.error-msg');
    
    if (!memberId) {
        errorSpan.textContent = 'Please select a member';
        return false;
    }
    
    var params = new URLSearchParams();
    params.append('memberID', memberId);
    params.append('activityID', activityId);

    fetch('AddExistingMemberToActivityServlet', {
        method: 'POST',
        body: params,
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
    })
    .then(function(res) { return res.json(); })
    .then(function(result) {
        if (result.success) {
            location.reload(); 
        } else {
            errorSpan.textContent = result.error;
        }
    })
    .catch(function() {
        errorSpan.textContent = 'Connection error.';
    });
    
    return false;
}

function showAddSkillForm(activityId) {
    document.getElementById('skillForm_' + activityId).style.display = 'block';
}

function hideAddSkillForm(activityId) {
    document.getElementById('skillForm_' + activityId).style.display = 'none';
}

function addRequiredSkill(activityId) {
    var select = document.getElementById('skillSelect_' + activityId);
    var skillId = select.value;
    
    if (!skillId) {
        alert('Please select a skill');
        return;
    }
    
    var params = new URLSearchParams();
    params.append('activityID', activityId);
    params.append('skillID', skillId);
    
    fetch('AddRequiredSkillServlet', {
        method: 'POST',
        body: params,
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
    })
    .then(function(res) { return res.json(); })
    .then(function(result) {
        if (result.success) {
            location.reload();
        } else {
            alert('Error: ' + result.error);
        }
    })
    .catch(function(err) {
        alert('Connection error');
        console.error(err);
    });
}
</script>
</body>
</html>