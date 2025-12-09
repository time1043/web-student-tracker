# Web Student Tracker

A web-based student management system built with JSP/Servlet and MySQL, featuring complete CRUD operations, user authentication, and file upload/download capabilities.

## Features

### Core Modules

- **Student Management**: Add, update, delete, and list students with class assignment
- **Teacher Management**: Add, update, delete, and list teachers
- **Course Management**: Manage courses with teacher associations (1 Course : 1 Teacher)
- **Class Management**: Manage classes with multiple course associations (Many-to-Many)

### Authentication System

- User login/registration for both Students and Teachers
- Session-based authentication
- Route protection with whitelist filter
- User info display on all protected pages

### File Operations

- **CSV Upload**: Batch import data from CSV files
- **CSV Download**: Export data to CSV files
- Available for all modules (Student, Teacher, Course, Class)

### Internationalization (i18n)

- Multi-language support (English, Chinese, Korean)
- JSTL fmt tags for message localization
- Language switcher in navigation header
- Session-based language preference

## Tech Stack

| Layer           | Technology             |
| --------------- | ---------------------- |
| Frontend        | JSP, JSTL, HTML, CSS   |
| Backend         | Java Servlet           |
| Database        | MySQL 8.0              |
| Connection Pool | Tomcat JDBC DataSource |
| Server          | Apache Tomcat 9.x      |
| Build Tool      | Maven                  |

## Project Structure

```
web-student-tracker/
├── src/main/java/com/time1043/webstudenttracker/
│   ├── model/                    # Data Models
│   │   ├── Student.java
│   │   ├── Teacher.java
│   │   ├── Course.java
│   │   └── Clazz.java
│   ├── dao/                      # Data Access Objects
│   │   ├── StudentDbUtil.java
│   │   ├── TeacherDbUtil.java
│   │   ├── CourseDbUtil.java
│   │   └── ClazzDbUtil.java
│   ├── controller/               # Servlet Controllers
│   │   ├── StudentControllerServlet.java
│   │   ├── TeacherControllerServlet.java
│   │   ├── CourseControllerServlet.java
│   │   ├── ClazzControllerServlet.java
│   │   └── AuthControllerServlet.java
│   └── filter/                   # Servlet Filters
│       ├── AuthFilter.java
│       └── CharacterEncodingFilter.java
├── src/main/resources/
│   └── i18n/                     # i18n Resource Bundles
│       ├── messages.properties        # Default (English)
│       ├── messages_zh_CN.properties  # Chinese
│       └── messages_ko_KR.properties  # Korean
├── src/main/webapp/
│   ├── student/                  # Student JSP pages
│   │   ├── list-students.jsp
│   │   ├── add-student-form.jsp
│   │   ├── update-student-form.jsp
│   │   └── upload-student-form.jsp
│   ├── teacher/                  # Teacher JSP pages
│   ├── course/                   # Course JSP pages
│   ├── clazz/                    # Class JSP pages
│   ├── auth/                     # Authentication pages
│   │   ├── login.jsp
│   │   └── register.jsp
│   ├── css/
│   │   ├── style.css
│   │   └── form-style.css
│   └── index.jsp
├── sql/
│   ├── schema.sql                # Database schema
│   └── seed.sql                  # Sample data
├── tests/resources/              # Test CSV files
│   ├── students-upload.csv
│   ├── teachers-upload.csv
│   ├── courses-upload.csv
│   └── clazzes-upload.csv
└── pom.xml
```

## Database Design

### Entity Relationship

```
┌──────────┐       ┌──────────┐
│  Teacher │ 1───1 │  Course  │
└──────────┘       └──────────┘
                        │
                       m:n
                        │
┌──────────┐       ┌──────────┐
│  Student │ n───1 │  Clazz   │
└──────────┘       └──────────┘
```

### Tables

#### student

| Column   | Type        | Description                 |
| -------- | ----------- | --------------------------- |
| id       | INT         | Primary Key, Auto Increment |
| fullname | VARCHAR(90) | Student full name           |
| email    | VARCHAR(45) | Unique email address        |
| password | VARCHAR(64) | Login password              |
| clazz_id | INT         | Foreign Key to clazz        |

#### teacher

| Column   | Type        | Description                 |
| -------- | ----------- | --------------------------- |
| id       | INT         | Primary Key, Auto Increment |
| fullname | VARCHAR(90) | Teacher full name           |
| email    | VARCHAR(45) | Unique email address        |
| password | VARCHAR(64) | Login password              |

#### course

| Column     | Type        | Description                        |
| ---------- | ----------- | ---------------------------------- |
| id         | INT         | Primary Key, Auto Increment        |
| name       | VARCHAR(90) | Course name                        |
| teacher_id | INT         | Foreign Key to teacher (UNIQUE)    |

#### clazz

| Column | Type        | Description                 |
| ------ | ----------- | --------------------------- |
| id     | INT         | Primary Key, Auto Increment |
| name   | VARCHAR(90) | Class name                  |

#### clazz_course (Junction Table)

| Column    | Type | Description              |
| --------- | ---- | ------------------------ |
| clazz_id  | INT  | Foreign Key to clazz     |
| course_id | INT  | Foreign Key to course    |

## Getting Started

### Prerequisites

- JDK 8 or higher
- Apache Tomcat 9.x
- MySQL 8.0
- Maven 3.x

### Database Setup

1. Create database user and schema:

```bash
mysql -u root -p < sql/schema.sql
```

2. Insert sample data:

```bash
mysql -u root -p < sql/seed.sql
```

### Configuration

Configure the database connection in `src/main/webapp/META-INF/context.xml`:

```xml
<Resource name="jdbc/web_student_tracker"
          auth="Container"
          type="javax.sql.DataSource"
          maxTotal="20"
          maxIdle="5"
          maxWaitMillis="10000"
          username="webstudent"
          password="webstudent"
          driverClassName="com.mysql.cj.jdbc.Driver"
          url="jdbc:mysql://localhost:3306/web_student_tracker?useUnicode=true&amp;characterEncoding=UTF-8"/>
```

> **Note**: The `useUnicode=true&characterEncoding=UTF-8` parameters are required for proper Chinese character support.

### Build and Deploy

```bash
# Build the project
mvn clean package

# Deploy to Tomcat
cp target/web-student-tracker-1.0-SNAPSHOT.war $CATALINA_HOME/webapps/
```

### Access the Application

Open browser and navigate to: `http://localhost:8080/web-student-tracker-1.0-SNAPSHOT/`

## API Routes

### Authentication (`/auth`)

| Method | Parameter             | Description                  |
| ------ | --------------------- | ---------------------------- |
| GET    | -                     | Show login page              |
| GET    | command=REGISTER_PAGE | Show register page           |
| GET    | command=LOGOUT        | Logout and redirect to login |
| POST   | command=LOGIN         | Process login                |
| POST   | command=REGISTER      | Process registration         |

### Student (`/student`)

| Method | Parameter                  | Description              |
| ------ | -------------------------- | ------------------------ |
| GET    | -                          | List all students        |
| GET    | command=ADD_FORM           | Show add student form    |
| GET    | command=LOAD&studentId=X   | Load student for update  |
| GET    | command=DELETE&studentId=X | Delete student           |
| GET    | command=DOWNLOAD           | Download students as CSV |
| POST   | command=ADD                | Add new student          |
| POST   | command=UPDATE             | Update student           |
| POST   | command=UPLOAD             | Upload students from CSV |

### Teacher (`/teacher`)

| Method | Parameter                  | Description              |
| ------ | -------------------------- | ------------------------ |
| GET    | -                          | List all teachers        |
| GET    | command=LOAD&teacherId=X   | Load teacher for update  |
| GET    | command=DELETE&teacherId=X | Delete teacher           |
| GET    | command=DOWNLOAD           | Download teachers as CSV |
| POST   | command=ADD                | Add new teacher          |
| POST   | command=UPDATE             | Update teacher           |
| POST   | command=UPLOAD             | Upload teachers from CSV |

### Course (`/course`)

| Method | Parameter                 | Description             |
| ------ | ------------------------- | ----------------------- |
| GET    | -                         | List all courses        |
| GET    | command=ADD_FORM          | Show add course form    |
| GET    | command=LOAD&courseId=X   | Load course for update  |
| GET    | command=DELETE&courseId=X | Delete course           |
| GET    | command=DOWNLOAD          | Download courses as CSV |
| POST   | command=ADD               | Add new course          |
| POST   | command=UPDATE            | Update course           |
| POST   | command=UPLOAD            | Upload courses from CSV |

### Class (`/clazz`)

| Method | Parameter                | Description             |
| ------ | ------------------------ | ----------------------- |
| GET    | -                        | List all classes        |
| GET    | command=ADD_FORM         | Show add class form     |
| GET    | command=LOAD&clazzId=X   | Load class for update   |
| GET    | command=DELETE&clazzId=X | Delete class            |
| GET    | command=DOWNLOAD         | Download classes as CSV |
| POST   | command=ADD              | Add new class           |
| POST   | command=UPDATE           | Update class            |
| POST   | command=UPLOAD           | Upload classes from CSV |

## Security

### Access Control

The `AuthFilter` implements a layered access control system:

#### 1. Whitelist (Fully Public)

These paths are completely public with no restrictions:

| Path          | Description           |
| ------------- | --------------------- |
| `/`           | Homepage (exact match)|
| `/index.jsp`  | Homepage (exact match)|
| `/auth`       | Authentication pages  |
| `/auth/`      | Authentication assets |
| `/css/`       | Stylesheets           |
| `/js/`        | JavaScript files      |
| `/images/`    | Image resources       |

#### 2. Public LIST Access

These paths allow **read-only list viewing** without login:

| Path       | Allowed Commands     | Description                    |
| ---------- | -------------------- | ------------------------------ |
| `/teacher` | `LIST` or no command | View teacher list as guest     |
| `/course`  | `LIST` or no command | View course list as guest      |

> **Note**: ADD, UPDATE, DELETE, UPLOAD, DOWNLOAD operations on these paths still require login.

#### 3. Protected Routes

All other routes require authentication:

| Path       | Required Auth | Description                   |
| ---------- | ------------- | ----------------------------- |
| `/student` | Yes           | Full student management       |
| `/clazz`   | Yes           | Full class management         |

### User Interface

- **Header Title**: "Student Tracker" - clickable, redirects to homepage (`/`)
- **Guest Mode**: Displays "Guest | Login" when not logged in
- **Logged In**: Displays "Welcome, {name} ({role}) | Logout"

### Session Management

- User information stored in session after login
- Session attributes: `USER` (Student/Teacher object), `USER_TYPE` ("student"/"teacher")
- Session invalidated on logout

## Sample Test Data

### students-upload.csv

```csv
fullname,email,clazz_id
Liu Yang,liuyang@1043.com,1
Chen Jing,chenjing@1043.com,1
```

### teachers-upload.csv

```csv
fullname,email
Zhang Wei,zhangwei@school.com
Li Ming,liming@school.com
```

### courses-upload.csv

```csv
name,teacher_id
Java Programming,1
Database Design,2
```

### clazzes-upload.csv

```csv
name
Class 2024-A
Class 2024-B
```

## Internationalization (i18n)

### Supported Languages

| Language | Locale  | Resource File               |
| -------- | ------- | --------------------------- |
| English  | en      | messages.properties         |
| Chinese  | zh_CN   | messages_zh_CN.properties   |
| Korean   | ko_KR   | messages_ko_KR.properties   |

### Configuration

i18n is configured in `src/main/webapp/common/i18n.jsp`:

```jsp
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="lang" value="${not empty param.lang ? param.lang : (not empty sessionScope.lang ? sessionScope.lang : 'en')}" scope="session"/>
<fmt:setLocale value="${lang == 'zh' ? 'zh_CN' : (lang == 'ko' ? 'ko_KR' : 'en')}"/>
<fmt:setBundle basename="i18n.messages"/>
```

### Usage in JSP

```jsp
<%@ include file="../common/i18n.jsp" %>
<fmt:message key="app.title"/>
<fmt:message key="nav.student"/>
```

### Language Switching

Add `?lang=en`, `?lang=zh`, or `?lang=ko` parameter to any URL to switch language.

### UTF-8 Encoding Configuration

To properly support Chinese characters, the following configurations are required:

1. **Database charset** (schema.sql):
   ```sql
   CREATE DATABASE web_student_tracker
       CHARACTER SET utf8mb4
       COLLATE utf8mb4_unicode_ci;
   ```

2. **JDBC connection** (context.xml):
   ```
   url="jdbc:mysql://...?useUnicode=true&characterEncoding=UTF-8"
   ```

3. **CharacterEncodingFilter**: Automatically sets UTF-8 encoding for all requests and responses.

## License

This project is for educational purposes as part of a course design project.
