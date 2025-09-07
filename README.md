# Campus Project Management System

[![Java](https://img.shields.io/badge/Java-24-orange.svg)](https://www.oracle.com/java/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

Aplikasi Java Swing untuk manajemen project kampus yang memungkinkan dosen dan mahasiswa untuk berkolaborasi dalam project akademik.

## 🚀 Features

### For Dosen (Faculty):
- ✅ **Project Management**: Create, edit, and manage academic projects
- ✅ **Application Review**: Accept/reject student applications 
- ✅ **Real-time Chat**: Communicate with students in project-specific chat rooms
- ✅ **Student Management**: View and manage accepted students
- ✅ **Profile Management**: View and edit personal profile, change password

### For Mahasiswa (Students):
- ✅ **Project Discovery**: Browse available projects from faculty
- ✅ **Application System**: Apply to projects with motivation letters
- ✅ **Chat Integration**: Participate in project chat rooms after acceptance
- ✅ **Application Tracking**: Monitor application status and feedback
- ✅ **Profile Management**: View and edit personal profile, change password

### System Features:
- ✅ **Real-time Messaging**: Project-based chat system with auto-refresh
- ✅ **Database Persistence**: All data stored in MySQL database
- ✅ **User Authentication**: Secure login system for dosen and mahasiswa
- ✅ **Responsive UI**: Clean Java Swing interface with tabbed navigation
- ✅ **Profile System**: Complete user profile management with secure password changes

## 🛠️ Technical Stack

- **Language**: Java 24 (Oracle JDK)
- **GUI Framework**: Java Swing
- **Database**: MySQL 8.0
- **JDBC Driver**: MySQL Connector/J 8.0.33
- **Architecture**: MVC Pattern
- **Build Tool**: Maven (optional)

## 📋 Prerequisites

1. **Java Development Kit (JDK) 24**
   - Oracle JDK 24 or later
   - Set JAVA_HOME environment variable

2. **MySQL Database Server**
   - MySQL 8.0 or later
   - XAMPP (recommended for local development)

3. **Development Environment**
   - Any Java IDE (IntelliJ IDEA, Eclipse, VS Code)
   - Or command line tools

## 🔧 Installation & Setup

### 1. Clone/Download Project
```bash
git clone [repository-url]
cd JavaApp
```

### 2. Database Setup
```bash
# Start MySQL server (XAMPP)
# Open phpMyAdmin or MySQL command line

# Create database and tables
mysql -u root -p < database_schema.sql

# Insert sample data (optional)
mysql -u root -p < init_sample_data.sql
```

### 3. Configure Database Connection
Edit database configuration in `src/main/java/org/Ferdinand/JavaApp/config/DatabaseConfig.java`:

```java
private static final String DB_HOST = "localhost";
private static final String DB_PORT = "3306";
private static final String DB_NAME = "campus_project_db";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = ""; // Your MySQL password
```

### 4. Compile Application
```bash
# Make sure Java 24 is in your PATH
export JAVA_HOME="/path/to/your/jdk24"
export PATH="$JAVA_HOME/bin:$PATH"

# Compile
./compile.sh
```

### 5. Run Application
```bash
./run_app.sh
```

## 👤 Sample Login Credentials

### Dosen (Faculty):
- **Email**: `ferdinand@dosen.kampus.ac.id`
- **Password**: `password123`

### Mahasiswa (Students):
- **Email**: `ferdinand@student.kampus.ac.id`
- **Password**: `password123`

- **Email**: `dewi.sartika@student.kampus.ac.id`
- **Password**: `password123`

## 🏗️ Project Structure

```
JavaApp/
├── src/main/java/org/Ferdinand/JavaApp/
│   ├── config/
│   │   └── DatabaseConfig.java           # Database configuration
│   ├── model/
│   │   ├── User.java                     # Base user model
│   │   ├── Dosen.java                    # Faculty model
│   │   ├── Mahasiswa.java                # Student model
│   │   ├── Project.java                  # Project model
│   │   ├── Application.java              # Application model
│   │   ├── ChatRoom.java                 # Chat room model
│   │   └── ChatMessage.java              # Chat message model
│   ├── service/
│   │   ├── CampusService.java            # Main business logic
│   │   ├── DatabaseService.java          # Database operations
│   │   └── ChatService.java              # Chat functionality
│   ├── gui/
│   │   ├── LoginFrame.java               # Login interface
│   │   ├── DosenDashboard.java           # Faculty dashboard
│   │   ├── MahasiswaDashboard.java       # Student dashboard
│   │   ├── ProfileDialog.java            # Profile management
│   │   ├── ProjectDetailDialog.java      # Project details
│   │   └── ApplyProjectDialog.java       # Application form
│   └── JavaApp.java                      # Main application entry point
├── lib/
│   └── mysql-connector-j-8.0.33.jar     # MySQL JDBC driver
├── target/classes/                       # Compiled Java classes
├── database_schema.sql                   # Database structure
├── init_sample_data.sql                 # Sample data for testing
├── compile.sh                           # Compilation script
├── run_app.sh                           # Application runner script
├── pom.xml                              # Maven configuration
├── LICENSE                              # MIT License
├── CHANGELOG.md                         # Version history
├── CONTRIBUTING.md                      # Contribution guidelines
├── .gitignore                           # Git ignore rules
└── README.md                            # This file
```

## 🔄 Workflow

### Dosen Workflow:
1. Login with faculty credentials
2. Create new projects with requirements and deadlines
3. Review student applications (accept/reject)
4. Communicate with accepted students via project chat
5. Monitor project progress

### Mahasiswa Workflow:
1. Login with student credentials
2. Browse available projects
3. Apply to interesting projects with motivation letter
4. Wait for dosen approval
5. Join project chat room after acceptance
6. Collaborate with team members

## 🛠️ Development

### Adding New Features:
1. **Models**: Add new data models in `model/` package
2. **Database**: Update `database_schema.sql` with new tables
3. **Services**: Add business logic in `service/` package
4. **GUI**: Create new UI components in `gui/` package

### Database Schema:
- **users**: Base user information
- **dosen**: Faculty-specific data
- **mahasiswa**: Student-specific data  
- **projects**: Project listings
- **applications**: Student applications
- **chat_rooms**: Project chat rooms
- **chat_room_members**: Room membership
- **chat_messages**: Chat messages

## 🚨 Troubleshooting

### Common Issues:

1. **"MySQL JDBC Driver not found"**
   ```bash
   # Make sure mysql-connector-j-8.0.33.jar is in lib/ folder
   # Check classpath in run_app.sh includes the JAR file
   ```

2. **"Unable to locate a Java Runtime"**
   ```bash
   # Set JAVA_HOME properly
   export JAVA_HOME="/path/to/your/jdk24"
   export PATH="$JAVA_HOME/bin:$PATH"
   ```

3. **"Connection refused to MySQL"**
   ```bash
   # Start MySQL server
   # Check database credentials in DatabaseConfig.java
   # Ensure database 'campus_project_db' exists
   ```

4. **Compilation Errors**
   ```bash
   # Clean and recompile
   rm -rf target/classes/*
   ./compile.sh
   ```

## � Profile Management

### New Profile Features:
- **Profile Dialog**: Accessible via "Profile" button in the header of both dashboards
- **Editable Fields**: 
  - Name (can be changed)
  - Fakultas and Jurusan (can be changed)
  - Semester (for Mahasiswa only, can be changed)
- **Read-only Fields**:
  - Email (cannot be changed for security)
  - NIP/NIM (cannot be changed as they are unique identifiers)
- **Password Change**:
  - Requires current password verification
  - New password must be at least 6 characters
  - Password confirmation required


### Security Features:
- Current password verification required for changes
- Profile updates are validated before saving

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🤝 Contributing

Please read [CONTRIBUTING.md](CONTRIBUTING.md) for details on our code of conduct and the process for submitting pull requests.

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## 📞 Support

For issues and questions:
- Check the troubleshooting section
- Review database configuration
- Ensure all dependencies are properly installed

---

**Happy Coding! 🎓💻**
