---
theme: seriph
background: https://cover.sli.dev
title: Web Student Tracker
class: text-center
transition: slide-left
mdc: true
---

# Web Student Tracker

A Student Management System Built with JSP/Servlet

<div class="pt-12">
  <span class="px-2 py-1 rounded cursor-pointer" hover="bg-white bg-opacity-10">
    Course Design Project Review
  </span>
</div>

---
transition: fade-out
---

## Table of Contents

<Toc minDepth="1" maxDepth="1" columns="2" />

---
layout: section
---

# Project Overview

---

## Background

A complete student information management system with multi-role and multi-module support

<div class="grid grid-cols-2 gap-8 mt-8">
<div>

## Core Modules

<br/>

- **Student Management** - CRUD + Class assignment
- **Teacher Management** - CRUD operations
- **Course Management** - 1:1 binding with Teacher
- **Class Management** - M:N relation with Course

</div>
<div>

## Additional Features

<br/>

- **Authentication** - Login/Register/Access Control
- **Batch Operations** - CSV Upload/Download
- **Internationalization** - EN/ZH/KO support

</div>
</div>

---

## Tech Stack

<TechStack lang="en" />

<div class="mt-6 text-sm text-gray-500">

**Why this stack**: Course requirement to master Servlet/JSP, using JNDI DataSource for connection pooling

</div>

---
layout: section
---

# System Architecture

---

## MVC Layered Architecture

```mermaid {scale: 0.65}
graph LR
    subgraph View
        JSP[JSP Pages]
    end
    subgraph Controller
        Servlet[Servlet]
    end
    subgraph Model
        DAO[DAO Layer]
        POJO[POJO]
    end
    subgraph DB
        MySQL[(MySQL)]
    end

    JSP <--> Servlet
    Servlet <--> DAO
    DAO <--> POJO
    DAO <--> MySQL
```

<ProjectStructure class="mt-4" />

---

## Request Processing Flow

<div class="overflow-auto h-100">

```mermaid {scale: 0.68}
sequenceDiagram
    participant Client
    participant AuthFilter
    participant Servlet
    participant DAO
    participant DB
    participant JSP

    Client->>AuthFilter: HTTP Request
    AuthFilter->>AuthFilter: Check whitelist
    alt Not in whitelist
        AuthFilter->>AuthFilter: Check session
        alt No session
            AuthFilter-->>Client: Redirect to /auth
        end
    end
    AuthFilter->>Servlet: Forward request
    Servlet->>Servlet: Parse command param
    Servlet->>DAO: Call DAO method
    DAO->>DB: Execute SQL
    DB-->>DAO: ResultSet
    DAO-->>Servlet: List/Object
    Servlet->>JSP: Forward with attributes
    JSP-->>Client: HTML Response
```

</div>

---
layout: section
---

# Database Design

---

## Entity Relationship Diagram

<div class="grid grid-cols-2 gap-4 items-center">
<div>

```mermaid {scale: 0.55}
erDiagram
    TEACHER ||--|| COURSE : "1:1 teaches"
    CLAZZ ||--|{ STUDENT : "1:n has"
    CLAZZ }|--|{ COURSE : "m:n takes"

    TEACHER {
        int id PK
        string fullname
        string email UK
        string password
    }
    COURSE {
        int id PK
        string name
        int teacher_id FK,UK
    }
    CLAZZ {
        int id PK
        string name
    }
    STUDENT {
        int id PK
        string fullname
        string email UK
        string password
        int clazz_id FK
    }
```

</div>
<div class="overflow-auto h-100 text-xs">

<<< @/snippets/schema.sql

</div>
</div>

---

## Relationship Constraints

<div class="grid grid-cols-2 gap-6">
<div>

### Teacher ↔ Course (1:1)

```sql
-- course.teacher_id has UNIQUE constraint
ALTER TABLE course
ADD CONSTRAINT uk_teacher
UNIQUE (teacher_id);
```

One teacher can only be responsible for one course

</div>
<div>

### Clazz ↔ Course (M:N)

```sql
-- Junction table clazz_course
CREATE TABLE clazz_course (
    clazz_id INT,
    course_id INT,
    PRIMARY KEY (clazz_id, course_id)
);
```

A class can take multiple courses, a course can be taken by multiple classes

</div>
</div>

---
layout: section
---

# Authentication System

---

## Filter-based Authentication

```java {all|3-6|8-11|13-17|all}
@WebFilter("/*")
public class AuthFilter implements Filter {
    // Whitelist - fully public
    private static final String[] WHITELIST = {
        "/", "/index.jsp", "/auth", "/css/", "/js/", "/images/"
    };

    // Read-only public - allow LIST command
    private static final String[] PUBLIC_LIST_PATHS = {
        "/teacher", "/course"
    };

    public void doFilter(...) {
        if (isWhitelisted(path)) { chain.doFilter(); return; }
        if (isPublicListAllowed(path, command)) { chain.doFilter(); return; }
        if (session.getAttribute("USER") == null) { redirect("/auth"); }
    }
}
```

---

## Access Control Strategy

<AccessControl lang="en" />

<div class="mt-6">

### Session Management

```java
// After successful login
session.setAttribute("USER", user);        // Student or Teacher object
session.setAttribute("USER_TYPE", "student"); // or "teacher"

// Logout
session.invalidate();
```

</div>

---
layout: section
---

# CRUD Operations

---

## Command Parameter Routing

Controller dispatches requests to different handlers based on `command` parameter

```java {all|2|4-11|all}
protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
    String command = req.getParameter("command");
    if (command == null) command = "LIST";

    switch (command) {
        case "LIST":     listStudents(req, resp); break;
        case "ADD_FORM": showAddForm(req, resp);  break;
        case "LOAD":     loadStudent(req, resp);  break;
        case "DELETE":   deleteStudent(req, resp); break;
        case "DOWNLOAD": downloadCsv(req, resp);  break;
    }
}
```

<ApiRoutes lang="en" class="mt-4" />

---

## DAO Layer Implementation

<div class="grid grid-cols-2 gap-4">
<div>

### Connection Pooling

```java
@Resource(name = "jdbc/web_student_tracker")
private DataSource dataSource;

public List<Student> getStudents() {
    Connection conn = null;
    try {
        conn = dataSource.getConnection();
        // ... execute query
    } finally {
        if (conn != null) conn.close();
        // Returns to pool, not really closed
    }
}
```

</div>
<div>

### Transaction Handling

```java
public void batchInsert(List<Student> list) {
    Connection conn = dataSource.getConnection();
    try {
        conn.setAutoCommit(false);
        for (Student s : list) {
            // insert each
        }
        conn.commit();
    } catch (Exception e) {
        conn.rollback();
        throw e;
    }
}
```

</div>
</div>

---
layout: section
---

# File Operations

---

## CSV Upload

Using `@MultipartConfig` to handle file uploads

```java {all|1|5-6|8-13|all}
@MultipartConfig(maxFileSize = 1024 * 1024 * 5) // 5MB
@WebServlet("/student")
public class StudentControllerServlet extends HttpServlet {

    private void uploadStudents(HttpServletRequest req, HttpServletResponse resp) {
        Part filePart = req.getPart("csvFile");

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(filePart.getInputStream(), StandardCharsets.UTF_8))) {
            reader.readLine(); // skip header
            String line;
            List<Student> students = new ArrayList<>();
            while ((line = reader.readLine()) != null) {
                String[] fields = line.split(",");
                students.add(new Student(fields[0], fields[1], Integer.parseInt(fields[2])));
            }
            studentDbUtil.batchInsert(students);
        }
    }
}
```

---

## CSV Download

```java
private void downloadStudents(HttpServletRequest req, HttpServletResponse resp) {
    resp.setContentType("text/csv; charset=UTF-8");
    resp.setHeader("Content-Disposition", "attachment; filename=students.csv");

    // Add BOM for Excel to correctly recognize UTF-8
    resp.getOutputStream().write(new byte[]{(byte)0xEF, (byte)0xBB, (byte)0xBF});

    PrintWriter writer = resp.getWriter();
    writer.println("id,fullname,email,clazz_id");

    for (Student s : studentDbUtil.getStudents()) {
        writer.printf("%d,%s,%s,%d%n",
            s.getId(), s.getFullname(), s.getEmail(), s.getClazzId());
    }
}
```

<div class="mt-4 text-sm p-3 bg-yellow-50 rounded">

**Note**: UTF-8 BOM (`EF BB BF`) is crucial for Excel to correctly display Chinese characters

</div>

---
layout: section
---

# Internationalization (i18n)

---

## i18n Implementation

<div class="grid grid-cols-2 gap-4">
<div>

### Resource Bundles

```properties
# messages.properties (English)
app.title=Student Tracker
nav.student=Student
action.add=Add

# messages_zh_CN.properties
app.title=学生管理系统
nav.student=学生
action.add=添加

# messages_ko_KR.properties
app.title=학생 관리 시스템
nav.student=학생
action.add=추가
```

</div>
<div>

### JSP Usage

```html
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %> <%@ include
file="../common/i18n.jsp" %>

<title><fmt:message key="app.title"/></title>

<a href="?lang=en">English</a>
<a href="?lang=zh">中文</a>
<a href="?lang=ko">한국어</a>
```

### Session Storage

```html
<c:set
  var="lang"
  value="${not empty param.lang ? param.lang
           : sessionScope.lang}"
  scope="session"
/>
```

</div>
</div>

---
layout: section
---

# Live Demo

---

## Application Demo

<AppDemo path="/" height="450px" />

<div class="mt-2 text-sm text-gray-500">

Make sure local Tomcat is running at `localhost:8080`

</div>

---

## Login Demo

<AppDemo path="/auth" height="450px" />

---

## Student Management

<AppDemo path="/student" height="450px" />

---
layout: section
---

# Technical Highlights

---

## Summary of Highlights

<div class="grid grid-cols-2 gap-6">
<div>

### Architecture Design

- Clear MVC layering
- Filter for unified authentication
- Flexible whitelist mechanism
- Command parameter routing pattern

### Database

- JNDI DataSource connection pooling
- Transaction support for batch operations
- Complete foreign key constraints

</div>
<div>

### Feature Implementation

- Multi-role authentication system
- CSV batch import/export
- Full UTF-8 support chain
- Three-language i18n

### Code Quality

- Consistent code conventions
- Complete error handling
- Proper resource cleanup

</div>
</div>

---
layout: center
class: text-center
---

# Thank You

<div class="text-gray-500 mt-4">
Questions are welcome
</div>
