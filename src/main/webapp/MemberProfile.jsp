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
    <title>Member Profile</title>
    <style>
        /* Reset and base styles */
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }
        
        body { 
            font-family: sans-serif;
            margin: 0;
            padding: 20px;
            color: #333;  
            background-color: #f5f5f5;
            min-height: 100vh;
            overflow-y: auto;
            overflow-x: hidden;
        }
        
        .container { 
            max-width: 900px;
            margin: 0 auto;
            background: white;
            padding: 25px;
            border-radius: 8px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        }
        
        /* Profile Header with Photo */
        .profile-header {
            display: flex;
            align-items: center;
            gap: 30px;
            margin-bottom: 30px;
            padding-bottom: 20px;
            border-bottom: 2px solid #4CAF50;
        }
        
        /* Photo Container */
        .photo-container {
            position: relative;
            width: 150px;
        }
        
        .profile-photo {
            width: 150px;
            height: 150px;
            border-radius: 50%;
            object-fit: cover;
            border: 4px solid #4CAF50;
            box-shadow: 0 4px 10px rgba(0,0,0,0.2);
            background: #f0f0f0;
        }
        
        .default-avatar {
            background: #4CAF50;
            color: white;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 3em;
            font-weight: bold;
            text-transform: uppercase;
        }
        
        /* Photo Actions - Always visible */
        .photo-actions {
            margin-top: 15px;
            text-align: center;
            display: flex;
            gap: 10px;
            justify-content: center;
        }
        
        .btn-small {
            padding: 8px 15px;
            font-size: 0.9em;
            border: none;
            border-radius: 4px;
            cursor: pointer;
            font-weight: bold;
            transition: background 0.2s;
        }
        
        .btn-blue { 
            background: #007bff;
            color: white;
        }
        
        .btn-blue:hover {
            background: #0056b3;
        }
        
        .btn-red { 
            background: #dc3545;
            color: white;
        }
        
        .btn-red:hover {
            background: #bd2130;
        }
        
        /* Loading indicator */
        .loading {
            position: absolute;
            top: 0;
            left: 0;
            right: 0;
            bottom: 0;
            background: rgba(255,255,255,0.8);
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 1.2em;
            color: #4CAF50;
            z-index: 10;
        }
        
        .profile-title {
            flex: 1;
        }
        
        .profile-title h2 {
            margin: 0 0 10px 0;
            font-size: 2em;
            color: #333;
        }
        
        .profile-title .member-id {
            color: #666;
            font-size: 1.1em;
        }
        
        h3 { 
            font-size: 1.2em;
            margin: 25px 0 15px 0;
            color: #555;
            border-left: 4px solid #4CAF50;
            padding-left: 10px;
        }
        
        .info-table { 
            width: 100%;
            border-collapse: collapse;
            margin-bottom: 25px;
            background: #f9f9f9;
            border-radius: 4px;
        }
        
        .info-table td { 
            padding: 12px 10px;
            border-bottom: 1px solid #ddd;
        }
        
        .info-table tr:last-child td {
            border-bottom: none;
        }
        
        .label { 
            font-weight: bold;
            color: #666; 
            width: 150px;
            background: #f0f0f0;
        }
        
        .limit-box { 
            background: #e8f5e9; 
            padding: 20px;
            border-radius: 8px;
            margin: 20px 0;
            border: 1px solid #c8e6c9;
        }
        
        ul { 
            list-style: none;
            padding: 0;
            margin: 10px 0;
        }
        
        li { 
            padding: 12px 15px;
            background: #f8f9fa;
            border: 1px solid #dee2e6;
            margin-bottom: 8px;
            border-radius: 4px;
            display: flex;
            justify-content: space-between;
            align-items: center;
            transition: background 0.2s;
        }
        
        li:hover {
            background: #e9ecef;
        }
        
        .btn { 
            padding: 8px 16px;
            border-radius: 4px;
            cursor: pointer;
            border: none;
            font-size: 0.9em;
            text-decoration: none;
            display: inline-block;
            transition: all 0.2s;
        }
        
        .back-link { 
            color: #007bff;
            text-decoration: none;
            font-size: 1em;
            margin-bottom: 20px;
            display: inline-block;
        }
        
        .back-link:hover {
            text-decoration: underline;
        }
        
        .error { 
            color: #dc3545;
            font-size: 0.9em;
            padding: 10px;
            background: #f8d7da;
            border: 1px solid #f5c6cb;
            border-radius: 4px;
            margin: 10px 0;
        }
        
        .success { 
            color: #155724;
            font-size: 0.9em;
            padding: 10px;
            background: #d4edda;
            border: 1px solid #c3e6cb;
            border-radius: 4px;
            margin: 10px 0;
        }
        
        select, input[type="number"] { 
            padding: 8px;
            border: 1px solid #ced4da;
            border-radius: 4px;
            margin-right: 10px;
        }
        
        select {
            min-width: 200px;
        }
        
        .add-section {
            margin-top: 30px;
            padding: 20px;
            background: #f8f9fa;
            border-radius: 8px;
            border: 1px solid #dee2e6;
        }
        
        .form-group {
            margin: 15px 0;
        }
        
        hr {
            border: none;
            border-top: 2px solid #dee2e6;
            margin: 30px 0;
        }
        
        small {
            color: #6c757d;
            font-size: 0.85em;
        }

        /* File input styling */
        input[type="file"] {
            display: none;
        }
    </style>
</head>
<body>

<div class="container">
    <a href="index.jsp" class="back-link">← Back to Members List</a>

<%
    String success = request.getParameter("success");
    String error = request.getParameter("error");
    if (success != null) {
        out.println("<div class='success'>" + success + "</div>");
    }
    if (error != null) {
        out.println("<div class='error'>Error: " + error + "</div>");
    }
	
    String memberID = request.getParameter("id");
    if (memberID == null || memberID.isEmpty()) {
        out.println("<div class='error'>No Member ID provided.</div>");
    } else {
        Connection con = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/ClubManagementSystem", "root", "2410");

            // Get member details including photo
            String sql = "SELECT *, TIMESTAMPDIFF(YEAR, DateOfBirth, CURDATE()) as Age, ProfilePhoto FROM Members WHERE MemberID = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, memberID);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int currentLimit = rs.getInt("MaxActivityLimit");
                int mId = rs.getInt("MemberID");
                String memberName = rs.getString("MemberName");
                
                // Check if photo exists
                Blob photoBlob = rs.getBlob("ProfilePhoto");
                boolean hasPhoto = (photoBlob != null);
                
                // Generate cache-busting timestamp
                long timestamp = System.currentTimeMillis();
%>

<!-- Profile Header with Photo -->
<div class="profile-header">
    <div style="text-align: center;">
        <% if(hasPhoto) { %>
            <img src="MemberPhotoServlet?id=<%= mId %>&t=<%= timestamp %>" 
                 alt="<%= memberName %>" 
                 class="profile-photo"
                 id="profilePhoto"
                 onerror="this.style.display='none'; document.getElementById('defaultAvatar').style.display='flex';">
            <div class="profile-photo default-avatar" id="defaultAvatar" style="display: none; margin-bottom: 15px;">
                <%= memberName.substring(0, 1).toUpperCase() %>
            </div>
        <% } else { %>
            <div class="profile-photo default-avatar" id="defaultAvatar" style="margin-bottom: 15px;">
                <%= memberName.substring(0, 1).toUpperCase() %>
            </div>
        <% } %>
        
        <!-- Photo Management Buttons - Always visible -->
        <div class="photo-actions">
            <label for="photoUpload" class="btn-small btn-blue" style="cursor: pointer;">
                Change Photo
            </label>
            <form id="uploadPhotoForm" action="UpdateMemberPhotoServlet" method="post" enctype="multipart/form-data" style="display: inline;">
                <input type="hidden" name="memberID" value="<%= mId %>">
                <input type="file" id="photoUpload" name="photo" accept="image/*" onchange="uploadPhoto()">
            </form>
            
            <% if(hasPhoto) { %>
            <form id="removePhotoForm" action="RemoveMemberPhotoServlet" method="post" style="display: inline;" 
                  onsubmit="return confirm('Are you sure you want to remove this photo?');">
                <input type="hidden" name="memberID" value="<%= mId %>">
                <button type="submit" class="btn-small btn-red">
                    Remove Photo
                </button>
            </form>
            <% } %>
        </div>
    </div>
    
    <div class="profile-title">
        <h2><%= memberName %></h2>
        <div class="member-id">Member ID: <%= mId %></div>
    </div>
</div>

<table class="info-table">
<tr><td class="label">National ID</td><td><%= rs.getString("NationalID") %></td></tr>
<tr><td class="label">Age</td><td><%= rs.getInt("Age") %> years</td></tr>
<tr><td class="label">Email</td><td><%= rs.getString("Email") %></td></tr>
<tr><td class="label">Phone</td><td><%= rs.getString("Phone") %></td></tr>
<tr><td class="label">Date of Birth</td><td><%= rs.getDate("DateOfBirth") %></td></tr>
</table>

<div class="limit-box">
    <form action="${pageContext.request.contextPath}/UpdateMemberLimitServlet" method="POST" style="display: flex; align-items: center; gap: 10px; flex-wrap: wrap;">
        <input type="hidden" name="memberID" value="<%= mId %>">
        <label style="font-weight: bold;">Max Activity Limit:</label>
        <input type="number" name="newLimit" value="<%= currentLimit %>" min="1" max="10" style="width: 80px;">
        <button type="submit" class="btn btn-blue">Update Limit</button>
    </form>
</div>

<h3>My Skills</h3>
<ul>
<%
    String sqlMySkills = "SELECT s.SkillID, s.SkillName FROM MemberSkills ms JOIN Skills s ON ms.SkillID = s.SkillID WHERE ms.MemberID = ?";
    PreparedStatement psMySkills = con.prepareStatement(sqlMySkills);
    psMySkills.setInt(1, mId);
    ResultSet rsMySkills = psMySkills.executeQuery();
    boolean hasSkills = false;
    while(rsMySkills.next()) {
        hasSkills = true;
%>
<li><%= rsMySkills.getString("SkillName") %></li>
<% } 
    if (!hasSkills) {
        out.println("<li style='color:#999;'>No skills added yet</li>");
    }
    rsMySkills.close();
    psMySkills.close();
%>
</ul>

<div class="form-group">
    <form action="${pageContext.request.contextPath}/MemberSkillsServlet" method="POST" style="display: flex; gap: 10px; align-items: center; flex-wrap: wrap;">
        <input type="hidden" name="memberID" value="<%= mId %>">
        <select name="skills" required style="flex: 1; min-width: 200px;">
            <option value="">-- Select Skill to Add --</option>
            <%
                String sqlAvailableSkills = 
                    "SELECT * FROM Skills WHERE SkillID NOT IN " +
                    "(SELECT SkillID FROM MemberSkills WHERE MemberID = ?)";
                PreparedStatement psAvailableSkills = con.prepareStatement(sqlAvailableSkills);
                psAvailableSkills.setInt(1, mId);
                ResultSet rsAllSkills = psAvailableSkills.executeQuery();
                while(rsAllSkills.next()) {
            %>
            <option value="<%= rsAllSkills.getInt("SkillID") %>"><%= rsAllSkills.getString("SkillName") %></option>
            <% } 
                rsAllSkills.close();
                psAvailableSkills.close();
            %>
        </select>
        <button type="submit" class="btn btn-blue">Add Skill</button>
    </form>
</div>

<h3>Registered Activities</h3>
<ul>
<%
    String sqlShips = "SELECT a.ActivityName, ms.MemberShipID, ms.MembershipDate " +
                      "FROM MemberShip ms JOIN Activities a ON ms.ActivityID = a.ActivityID " +
                      "WHERE ms.MemberID = ?";
    PreparedStatement psShips = con.prepareStatement(sqlShips);
    psShips.setInt(1, mId);
    ResultSet rsShips = psShips.executeQuery();
    int registeredCount = 0;
    while (rsShips.next()) {
        registeredCount++;
%>
<li>
    <span>
        <strong><%= rsShips.getString("ActivityName") %></strong> 
        <small style="color:#666;">(Since: <%= rsShips.getDate("MembershipDate") %>)</small>
    </span>
    <a href="${pageContext.request.contextPath}/DeleteActivityRegistrationServlet?id=<%= rsShips.getInt("MemberShipID") %>&memberID=<%= mId %>"
       class="btn btn-red" onclick="return confirm('Remove this activity?')">Remove</a>
</li>
<%
    }
    if (registeredCount == 0) {
        out.println("<li style='color:#999;'>No activities registered yet</li>");
    }
    rsShips.close();
    psShips.close();
%>
</ul>

<div class="add-section">
    <h3 style="margin-top: 0;">Assign New Activity</h3>
    
    <form action="${pageContext.request.contextPath}/AddExistingMemberToActivityServlet" method="POST" id="addActivityForm" style="display: flex; gap: 10px; align-items: center; flex-wrap: wrap;">
        <input type="hidden" name="memberID" value="<%= mId %>">
        <select name="activityID" required style="flex: 1; min-width: 200px;">
            <option value="">-- Select Activity --</option>
            <%
                String sqlAvail = "SELECT ActivityID, ActivityName FROM Activities WHERE ActivityID NOT IN (SELECT ActivityID FROM MemberShip WHERE MemberID = ?)";
                PreparedStatement psAvail = con.prepareStatement(sqlAvail);
                psAvail.setInt(1, mId);
                ResultSet rsAvail = psAvail.executeQuery();
                while (rsAvail.next()) {
            %>
            <option value="<%= rsAvail.getInt("ActivityID") %>"><%= rsAvail.getString("ActivityName") %></option>
            <% } 
                rsAvail.close();
                psAvail.close();
            %>
        </select>
        <button type="submit" class="btn btn-blue">Register Activity</button>
    </form>
    
    <div id="responseMsg" style="margin-top: 10px;"></div>
</div>

<%
            } else {
                out.println("<div class='error'>Member not found.</div>");
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            out.println("<div class='error'>Error: " + e.getMessage() + "</div>");
            e.printStackTrace();
        } finally {
            if (con != null) con.close();
        }
    }
%>
</div>

<script>
// Photo upload handling
function uploadPhoto() {
    var fileInput = document.getElementById('photoUpload');
    var form = document.getElementById('uploadPhotoForm');
    var photoContainer = document.querySelector('.profile-photo').parentElement;
    
    if (fileInput.files.length > 0) {
        // Show loading
        var loadingDiv = document.createElement('div');
        loadingDiv.className = 'loading';
        loadingDiv.innerHTML = 'Uploading...';
        photoContainer.appendChild(loadingDiv);
        
        var formData = new FormData(form);
        
        fetch('UpdateMemberPhotoServlet', {
            method: 'POST',
            body: formData
        })
        .then(function(response) {
            if (response.redirected) {
                // Get the redirect URL and add cache busting
                var redirectUrl = response.url;
                if (redirectUrl.includes('?')) {
                    window.location.href = redirectUrl + '&t=' + new Date().getTime();
                } else {
                    window.location.href = redirectUrl + '?t=' + new Date().getTime();
                }
            } else {
                // Show error
                loadingDiv.remove();
                alert('Error uploading photo');
            }
        })
        .catch(function(error) {
            loadingDiv.remove();
            alert('Error: ' + error);
        });
    }
}

// Force photo refresh without page reload
function refreshPhoto() {
    var photo = document.getElementById('profilePhoto');
    var defaultAvatar = document.getElementById('defaultAvatar');
    
    if (photo) {
        // Add timestamp to force reload
        var currentSrc = photo.src.split('?')[0];
        photo.src = currentSrc + '?t=' + new Date().getTime();
        
        // Show photo, hide default avatar
        photo.style.display = 'block';
        if (defaultAvatar) {
            defaultAvatar.style.display = 'none';
        }
    }
}

// Smooth scrolling and form handling
document.addEventListener('DOMContentLoaded', function() {
    console.log("Member profile loaded");
    
    var addForm = document.getElementById("addActivityForm");
    if (addForm) {
        addForm.addEventListener("submit", function(e) {
            e.preventDefault();
            var formData = new FormData(this);
            var params = new URLSearchParams(formData);
            var responseMsg = document.getElementById("responseMsg");

            fetch("${pageContext.request.contextPath}/AddExistingMemberToActivityServlet", {
                method: "POST",
                body: params,
                headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
            })
            .then(function(res) { return res.json(); })
            .then(function(data) {
                if(data.success) {
                    responseMsg.innerHTML = "<div class='success'>Activity registered successfully! Reloading...</div>";
                    setTimeout(function() {
                        location.reload();
                    }, 1000);
                } else {
                    responseMsg.innerHTML = "<div class='error'>" + data.error + "</div>";
                }
            })
            .catch(function(err) {
                console.error(err);
                responseMsg.innerHTML = "<div class='error'>Connection error</div>";
            });
        });
    }
    
    // Check for success message to refresh photo
    var urlParams = new URLSearchParams(window.location.search);
    if (urlParams.get('success') && urlParams.get('success').includes('photo')) {
        setTimeout(refreshPhoto, 500);
    }
});

// Prevent any scroll interference
window.addEventListener('scroll', function(e) {
    e.stopPropagation();
}, { passive: true });
</script>

</body> 
</html>