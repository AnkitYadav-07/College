<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Register - College Portal</title>
    <link rel="stylesheet" href="css/style.css">
    <style>
        .password-strength {
            margin-top: 5px;
            font-size: 12px;
            display: none;
        }
        .password-weak { color: red; }
        .password-medium { color: orange; }
        .password-strong { color: green; }
    </style>
</head>
<body>
    <div class="auth-container">
        <div class="auth-box">
            <h2>Register for College Portal</h2>
            
            <% if (request.getAttribute("error") != null) { %>
                <div class="alert alert-error"><%= request.getAttribute("error") %></div>
            <% } %>
            
            <% if (request.getAttribute("success") != null) { %>
                <div class="alert alert-success"><%= request.getAttribute("success") %></div>
            <% } %>
            
            <form action="RegisterServlet" method="post" onsubmit="return validateForm()">
                
                <div class="form-group">
                    <label for="username">Username</label>
                    <input type="text" id="username" name="username" required 
                           minlength="3" placeholder="At least 3 characters">
                    <small id="usernameHelp"></small>
                </div>
                
                <div class="form-group">
                    <label for="password">Password</label>
                    <input type="password" id="password" name="password" required 
                           minlength="6" placeholder="At least 6 characters"
                           onkeyup="checkPasswordStrength()">
                    <div id="passwordStrength" class="password-strength"></div>
                </div>
                
                <div class="form-group">
                    <label for="email">Email</label>
                    <input type="email" id="email" name="email" required placeholder="your@email.com">
                </div>
                
                <div class="form-group">
                    <label for="fullName">Full Name</label>
                    <input type="text" id="fullName" name="fullName" required placeholder="Your Full Name">
                </div>
                
                <div class="form-group">
                    <label for="phone">Phone Number</label>
                    <input type="tel" id="phone" name="phone" required 
                           placeholder="10-digit phone number" minlength="10">
                </div>
                
                <div class="form-group">
                    <label for="role">Role</label>
                    <select id="role" name="role" required>
                        <option value="">Select Role</option>
                        <option value="student">Student</option>
                        <option value="faculty">Faculty</option>
                    </select>
                </div>
                
                <div class="form-group">
                    <label for="department">Department</label>
                    <select id="department" name="department" required>
                        <option value="">Select Department</option>
                        <option value="Computer Science">Computer Science</option>
                        <option value="Electronics">Electronics</option>
                        <option value="Mechanical">Mechanical</option>
                        <option value="Civil">Civil</option>
                        <option value="All Departments">All Departments</option>
                    </select>
                </div>
                
                <button type="submit" class="btn btn-primary btn-block">Register</button>
            </form>
            
            <p class="auth-link">Already have an account? <a href="login.jsp">Login here</a></p>
            <p class="auth-link"><a href="index.jsp">Back to Home</a></p>
        </div>
    </div>
    
    <script>
        function validateForm() {
            const password = document.getElementById("password").value;
            if (password.length < 6) {
                alert("Password must be at least 6 characters!");
                return false;
            }
            return true;
        }
        
        function checkPasswordStrength() {
            const password = document.getElementById("password").value;
            const strengthDiv = document.getElementById("passwordStrength");
            
            if (password.length === 0) {
                strengthDiv.style.display = "none";
                return;
            }
            
            strengthDiv.style.display = "block";
            
            if (password.length < 6) {
                strengthDiv.textContent = "Password too short (min 6)";
                strengthDiv.className = "password-strength password-weak";
            } else if (password.length < 10) {
                strengthDiv.textContent = "Password strength: Medium";
                strengthDiv.className = "password-strength password-medium";
            } else if (/[a-z]/.test(password) && /[A-Z]/.test(password) && /[0-9]/.test(password)) {
                strengthDiv.textContent = "Password strength: Strong";
                strengthDiv.className = "password-strength password-strong";
            } else {
                strengthDiv.textContent = "Password strength: Medium";
                strengthDiv.className = "password-strength password-medium";
            }
        }
    </script>
</body>
</html>