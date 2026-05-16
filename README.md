Student Management System
=========================

A complete REST API for managing students, courses, and enrollments.
Built with Spring Boot 3, Spring Security, JPA/Hibernate, SQLite, and Swagger UI.
Includes a full Admin Panel (web GUI) accessible from the browser.

Default login : admin / admin123
Database      : SQLite (file smsdb.db is created automatically, no setup needed)
Server runs on: http://localhost:8080


================================================================
WINDOWS — MANUAL SETUP AND RUN (VS Code)
================================================================

Follow all steps below in order. Do not skip any step.


PART 1 — Install Required Tools
--------------------------------

1) Install Java 17

   Go to this link in your browser:
   https://adoptium.net/temurin/releases/?version=17

   1a) Select: Operating System = Windows, Architecture = x64, Package Type = JDK
   1b) Download the .msi file (it will be named something like OpenJDK17U-jdk_x64_windows.msi)
   1c) Run the installer
   1d) IMPORTANT: During installation, on the "Custom Setup" screen, make sure these
       two options are ENABLED (click on them and select "Will be installed"):
       - Set JAVA_HOME variable
       - Add to PATH
   1e) Complete the installation


2) Verify Java is installed

   Close any open terminal windows. Then open a new one (search "cmd" or "PowerShell"
   in Start Menu) and type:

   > java -version

   You should see output like: openjdk version "17.0.x"
   If you see an error, reinstall Java and make sure "Add to PATH" was selected.


3) Install Maven

   Go to: https://maven.apache.org/download.cgi

   3a) Download the "Binary zip archive" (apache-maven-3.x.x-bin.zip)
   3b) Extract the ZIP to a simple folder, for example: C:\maven
       After extracting you will have a folder like: C:\maven\apache-maven-3.9.6
   3c) Inside that folder there is a "bin" folder. Copy its full path, for example:
       C:\maven\apache-maven-3.9.6\bin


4) Add Maven to Environment Variables (PATH)

   4a) Press Windows key, search for "environment variables", click
       "Edit the system environment variables"
   4b) In the window that opens, click the "Environment Variables" button at the bottom
   4c) In the "System variables" section (lower half), find "Path" and double-click it
   4d) Click "New" and paste the Maven bin folder path you copied in step 3c
       Example: C:\maven\apache-maven-3.9.6\bin
   4e) Click OK on all windows to save

   4f) IMPORTANT: Close all terminal windows and VS Code completely.
       The new PATH only works in newly opened terminals.

   4g) Open a new terminal and verify Maven works:

   > mvn -version

   You should see: Apache Maven 3.x.x


5) Install VS Code

   Go to: https://code.visualstudio.com
   Download and install VS Code for Windows.


6) Install Java Extensions in VS Code

   6a) Open VS Code
   6b) Press Ctrl+Shift+X to open Extensions panel
   6c) Search for "Extension Pack for Java" (by Microsoft) and click Install
   6d) Search for "Spring Boot Extension Pack" (by VMware) and click Install
   6e) Restart VS Code after extensions are installed


PART 2 — Open and Run the Project
-----------------------------------

7) Open the Project Folder

   7a) In VS Code, go to File > Open Folder
   7b) Navigate to and select the student-management-system folder
   7c) VS Code may show a popup asking to trust the folder — click "Yes, I trust the authors"


8) Run the Project using Maven Wrapper

   The project includes a file called mvnd.cmd which is a built-in Maven runner.
   You do NOT need Maven installed separately if you use this.

   8a) Open terminal inside VS Code: press Ctrl and the backtick key (the key above Tab)
   8b) Make sure the terminal shows the student-management-system folder path
       If not, type: cd path\to\student-management-system
   8c) Run this command:

   > .\mvnd spring-boot:run

   First time: it downloads all dependencies — this takes 2 to 5 minutes.
   After that: the app starts in about 30 seconds.

   When you see this line in the terminal, the server is ready:
   "Started StudentManagementSystemApplication in X seconds"


9) Alternative: Run using Spring Boot Dashboard (easier)

   9a) After installing Java extensions, a "Spring Boot Dashboard" icon appears
       in the left sidebar of VS Code (looks like a leaf)
   9b) Click it
   9c) You will see "student-management-system" listed
   9d) Click the play (triangle) button next to it to start the app


PART 3 — Open in Browser
--------------------------

Once the server is running, open these URLs in your browser:

Admin Panel (GUI)   : http://localhost:8080
Swagger API Docs    : http://localhost:8080/swagger-ui.html
All Students (JSON) : http://localhost:8080/api/admin/students
All Courses (JSON)  : http://localhost:8080/api/admin/courses

Login with Username: admin and Password: admin123


PART 4 — Useful Commands (run inside VS Code terminal)
--------------------------------------------------------

Start the app:
   > .\mvnd spring-boot:run

Run unit tests:
   > .\mvnd test

Build the project (compile only, no run):
   > .\mvnd package -DskipTests

Stop the app:
   Press Ctrl+C in the terminal where the app is running


PART 5 — Common Problems on Windows
--------------------------------------

Problem: '.\mvnd' is not recognized or access denied
Fix: Make sure you are inside the student-management-system folder.
     Type: cd path\to\student-management-system
     Then try: .\mvnd spring-boot:run
     If still failing, try: mvn spring-boot:run (if Maven is installed separately)

Problem: java is not recognized
Fix: Java PATH was not set during install. Go to System Environment Variables,
     find Path under System variables, and add your Java bin folder path.
     Example: C:\Program Files\Eclipse Adoptium\jdk-17.x.x\bin
     Then close and reopen the terminal.

Problem: mvn is not recognized
Fix: Maven bin folder is not in PATH. Follow Part 1 Step 4 again carefully.
     Make sure to close and reopen the terminal after saving.

Problem: Port 8080 already in use
Fix: Open a new terminal and run:
     > netstat -ano | findstr :8080
     Note the PID number shown at the end, then run:
     > taskkill /PID <that number> /F
     Then start the app again.

Problem: BUILD FAILURE with dependency errors
Fix: Your internet connection may have been interrupted during the first download.
     Delete the .m2 folder from C:\Users\YourName\.m2 and run the app again.
     It will re-download all dependencies.


================================================================
WINDOWS — AUTOMATIC SETUP (start.bat — One Click Method)
================================================================

If you do not want to install anything manually, use the start.bat file.
It sets up and runs everything automatically.

How it works:
1) Right-click start.bat and select "Run as administrator"
2) The script checks what is already installed and skips those steps
3) It enables WSL (Windows Subsystem for Linux) if not already done
4) If your PC needs a restart to enable WSL, it restarts automatically
   and continues the setup after reboot — you do not need to do anything
5) It creates a private Ubuntu environment inside WSL called SMS-Ubuntu
6) It installs Java 17 and Maven inside that Ubuntu automatically
7) It builds and starts the Spring Boot application
8) When done, it opens the browser automatically to http://localhost:8080

What the script creates:
   WSL distro name : SMS-Ubuntu
   Root password   : 7507
   Project location: /opt/student-management-system (inside WSL)
   Database file   : /opt/student-management-system/smsdb.db

Useful commands after the app is running via start.bat:
   Open WSL shell : wsl -d SMS-Ubuntu --user root
   View app logs  : wsl -d SMS-Ubuntu --user root -- tail -f /tmp/sms.log
   Stop the app   : wsl -d SMS-Ubuntu --user root -- bash -c "fuser -k 8080/tcp"
   Restart app    : Run start.bat again as administrator

Important notes about start.bat:
   - Always run as administrator, otherwise it will fail
   - If interrupted midway, just run it again — it skips already completed steps
   - If you already ran it before and everything is set up, it goes straight to
     starting the app without reinstalling anything
   - SMS-Ubuntu is a separate Ubuntu that does not affect any existing Ubuntu
     you may already have installed


================================================================
UBUNTU / LINUX — MANUAL SETUP AND RUN
================================================================

PART 1 — Install Required Tools
---------------------------------

1) Update your package list:

   > sudo apt update


2) Install Java 17:

   > sudo apt install openjdk-17-jdk -y

   Verify it worked:

   > java -version

   You should see: openjdk version "17.x.x"


3) Install Maven:

   > sudo apt install maven -y

   Verify it worked:

   > mvn -version

   You should see: Apache Maven 3.x.x


4) (Optional) Install VS Code on Ubuntu:

   Go to https://code.visualstudio.com and download the .deb file for Linux.
   Then run:

   > sudo dpkg -i code_*.deb


PART 2 — Open and Run the Project
-----------------------------------

5) Navigate to the project folder:

   > cd /path/to/student-management-system


6) Run the application:

   Using Maven directly:
   > mvnd spring-boot:run

   Or using the included Maven Wrapper:
   > ./mvnd spring-boot:run

   If you get permission denied on mvnd, first run:
   > chmod +x mvnd
   Then run again.

   First time: downloads dependencies (2-5 minutes).
   After that: starts in about 30 seconds.
   Ready when you see: "Started StudentManagementSystemApplication"


PART 3 — Open in Browser
--------------------------

Admin Panel (GUI)   : http://localhost:8080
Swagger API Docs    : http://localhost:8080/swagger-ui.html
All Students (JSON) : http://localhost:8080/api/admin/students
All Courses (JSON)  : http://localhost:8080/api/admin/courses

Login: admin / admin123


PART 4 — Useful Commands
--------------------------

Start the app:
   > mvn spring-boot:run

Run tests:
   > mvn test

Build only:
   > mvn package -DskipTests

Stop the app:
   Press Ctrl+C in the terminal


PART 5 — Common Problems on Ubuntu
-------------------------------------

Problem: Permission denied on ./mvnd
Fix: > chmod +x mvnd

Problem: Port 8080 already in use
Fix: > sudo fuser -k 8080/tcp

Problem: Java not found
Fix: > sudo apt install openjdk-17-jdk -y
     > export JAVA_HOME=$(dirname $(dirname $(readlink -f $(which java))))

Problem: Maven download fails during build
Fix: Check your internet connection and run again.
     Maven resumes partial downloads.


================================================================
UBUNTU — AUTO SETUP (start.sh)
================================================================

If you want one-click setup on Ubuntu or Linux:

1) Open terminal in the project folder
2) Make the script executable:
   > chmod +x start.sh
3) Run it:
   > ./start.sh
4) The script installs Java and Maven if not present, then starts the app


================================================================
API ENDPOINTS
================================================================

STUDENT ENDPOINTS (Admin)

GET    http://localhost:8080/api/admin/students                        - Get all students
GET    http://localhost:8080/api/admin/students/1                      - Get student by ID
GET    http://localhost:8080/api/admin/students/code/STU001            - Get by student code
GET    http://localhost:8080/api/admin/students/search?name=Rahul      - Search by name
GET    http://localhost:8080/api/admin/students/course/1               - Students in a course
POST   http://localhost:8080/api/admin/students                        - Admit new student
POST   http://localhost:8080/api/admin/students/1/courses/1            - Assign course
DELETE http://localhost:8080/api/admin/students/1/courses/1            - Remove course

COURSE ENDPOINTS (Admin)

GET    http://localhost:8080/api/admin/courses                         - Get all courses
GET    http://localhost:8080/api/admin/courses/1                       - Get course by ID
GET    http://localhost:8080/api/admin/courses/search?keyword=java     - Search courses
POST   http://localhost:8080/api/admin/courses                         - Create course
PUT    http://localhost:8080/api/admin/courses/1                       - Update course
DELETE http://localhost:8080/api/admin/courses/1                       - Delete course

STUDENT SELF-SERVICE

POST   http://localhost:8080/api/student/validate                      - Validate student identity
PUT    http://localhost:8080/api/student/1/profile                     - Update own profile
GET    http://localhost:8080/api/student/1/courses                     - My enrolled courses
GET    http://localhost:8080/api/student/1/courses/search?keyword=java - Search my courses
DELETE http://localhost:8080/api/student/1/courses/1/leave             - Leave a course


================================================================
SAMPLE REQUEST BODIES (use in Swagger UI or Postman)
================================================================

Admit a new student — POST http://localhost:8080/api/admin/students

{
  "name": "Rahul Sharma",
  "dateOfBirth": "2000-05-15",
  "gender": "Male",
  "email": "rahul@example.com",
  "mobileNumber": "9876543210",
  "fatherName": "Ramesh Sharma",
  "motherName": "Sunita Sharma",
  "studentCode": "STU001",
  "addresses": [
    {
      "street": "123 MG Road",
      "city": "Mumbai",
      "state": "Maharashtra",
      "pincode": "400001",
      "addressType": "PERMANENT"
    }
  ]
}

Create a course — POST http://localhost:8080/api/admin/courses

{
  "courseName": "Java Programming",
  "description": "Core and advanced Java concepts",
  "courseType": "Technical",
  "duration": "3 months",
  "topics": "OOP, Collections, Spring Boot, REST APIs"
}

Validate student — POST http://localhost:8080/api/student/validate

{
  "studentCode": "STU001",
  "dateOfBirth": "2000-05-15"
}


================================================================
PROJECT STRUCTURE
================================================================

student-management-system/
  pom.xml                        - Maven dependencies and build config
  mvnd                           - Maven Wrapper for Linux/Mac
  mvnd.cmd                       - Maven Wrapper for Windows
  start.bat                      - Windows one-click auto setup
  start.sh                       - Linux one-click auto setup
  smsdb.db                       - SQLite database (created on first run)
  src/main/java/com/platformcommons/sms/
    StudentManagementSystemApplication.java
    config/
      DataInitializer.java       - Creates admin user on startup
      GlobalExceptionHandler.java
      SwaggerConfig.java
    controller/
      AdminStudentController.java
      AdminCourseController.java
      StudentController.java
    dto/                         - Request and Response objects
    entity/
      Student.java
      Course.java
      Address.java
      AdminUser.java
    repository/                  - Database access layer
    security/
      SecurityConfig.java
    service/
      StudentService.java
      CourseService.java
      CustomUserDetailsService.java
  src/main/resources/
    static/index.html            - Admin Panel web GUI
    application.properties       - Database and app config
  src/test/                      - Unit tests


================================================================
DATABASE DETAILS
================================================================

The app uses SQLite — a file-based database.
The file smsdb.db is created automatically in the project folder
when the app runs for the first time.

No installation needed. No configuration needed.
No separate database server needed.
All data is stored in this single file.


================================================================
ENTITY RELATIONSHIPS
================================================================

Student to Address : One student can have multiple addresses
                     Types: PERMANENT, CORRESPONDENCE, CURRENT

Student to Course  : Many-to-Many relationship
                     One student can enroll in many courses
                     One course can have many students enrolled
                     Managed via student_courses join table
