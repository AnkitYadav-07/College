# College Event and News Portal

A comprehensive web-based application for managing college events, news, and announcements.

## Features

- **User Management**: Role-based access for Students, Faculty, and Admin
- **Event Management**: Create, update, delete, and register for events
- **News & Announcements**: Publish and manage college news
- **Dashboard**: Role-specific dashboards with relevant information
- **Search & Filter**: Find events and news easily

## Technology Stack

- **Backend**: Java Servlets, JSP
- **Database**: MySQL
- **Server**: Apache Tomcat
- **Architecture**: MVC Pattern

## Installation Instructions

### Prerequisites
1. NetBeans IDE 8.2 or higher
2. Apache Tomcat 8.x or 9.x
3. MySQL Server 5.7 or higher
4. JDK 1.8 or higher

### Setup Steps

1. **Import Project in NetBeans**
   - Open NetBeans IDE
   - File -> Open Project
   - Select the CollegeEventPortal folder
   - Right-click project -> Resolve Project Problems (if any)

2. **Setup Database**
   - Open MySQL Workbench or phpMyAdmin
   - Run the SQL script from `database/college_portal.sql`
   - This will create the database and tables with sample data

3. **Configure Database Connection**
   - Open `src/java/com/college/portal/util/DatabaseConnection.java`
   - Update the following if needed:
     ```java
     private static final String URL = "jdbc:mysql://localhost:3306/college_portal";
     private static final String USER = "root";
     private static final String PASSWORD = "";
     ```

4. **Add MySQL Connector JAR**
   - Download MySQL Connector/J from: https://dev.mysql.com/downloads/connector/j/
   - Copy mysql-connector-java-x.x.xx.jar to `web/WEB-INF/lib/` folder
   - Or add via NetBeans: Right-click Libraries -> Add JAR/Folder

5. **Configure Tomcat Server**
   - In NetBeans: Tools -> Servers
   - Add Server -> Apache Tomcat
   - Set Tomcat installation directory

6. **Deploy and Run**
   - Right-click on project -> Clean and Build
   - Right-click on project -> Run
   - The application will open in your default browser

### Default Login Credentials

**Admin:**
- Username: admin
- Password: admin123

**Faculty:**
- Username: faculty1
- Password: faculty123

**Student:**
- Username: student1
- Password: student123

## Project Structure

```
CollegeEventPortal/
├── src/java/com/college/portal/
│   ├── controller/        # Servlets (LoginServlet, EventServlet, etc.)
│   ├── model/            # Model classes (User, Event, News)
│   ├── dao/              # Data Access Objects
│   └── util/             # Utility classes (DatabaseConnection, etc.)
├── web/
│   ├── WEB-INF/
│   │   ├── web.xml       # Web application configuration
│   │   └── lib/          # JAR files (add MySQL connector here)
│   ├── css/              # Stylesheets
│   ├── js/               # JavaScript files
│   ├── student/          # Student JSP pages
│   ├── faculty/          # Faculty JSP pages
│   ├── admin/            # Admin JSP pages
│   ├── index.jsp         # Home page
│   ├── login.jsp         # Login page
│   └── register.jsp      # Registration page
├── database/
│   └── college_portal.sql # Database schema
├── nbproject/            # NetBeans project files
└── README.md             # This file
```

## Database Schema

### Tables:
- **users**: User accounts (students, faculty, admin)
- **events**: College events information
- **news**: News and announcements
- **event_registrations**: Student event registrations
- **notifications**: User notifications

## Features by Role

### Student
- View upcoming events
- Register for events
- View news and announcements
- Manage profile

### Faculty
- Create and manage events
- Create and manage news/announcements
- View event registrations
- Dashboard with statistics

### Admin
- Manage all users
- View system statistics
- Overall system management

## Troubleshooting

### Common Issues:

1. **Database Connection Error**
   - Check MySQL service is running
   - Verify database credentials in DatabaseConnection.java
   - Ensure database is created

2. **ClassNotFoundException: com.mysql.jdbc.Driver**
   - MySQL connector JAR not added
   - Add mysql-connector-java.jar to WEB-INF/lib

3. **Port Already in Use**
   - Change Tomcat port in server configuration
   - Or stop the process using the port

4. **JSP Compilation Error**
   - Clean and build project
   - Check for syntax errors in JSP files

## Support

For issues or questions, please contact the development team.

## License

This is an academic project developed for educational purposes.

---
**Developed by**: Group 2  
**Version**: 1.0  
**Last Updated**: October 2025
