---
theme: seriph
background: https://cover.sli.dev
title: Web Student Tracker
class: text-center
transition: slide-left
mdc: true
---

# Web Student Tracker

基于 JSP/Servlet 的学生管理系统

<div class="pt-12">
  <span class="px-2 py-1 rounded cursor-pointer" hover="bg-white bg-opacity-10">
    课程设计项目复盘
  </span>
</div>

---
transition: fade-out
---

## 目录

<Toc minDepth="1" maxDepth="1" columns="2" />

---
layout: section
---

# 项目概述

---

## 项目背景

一个完整的学生信息管理系统，支持多角色、多模块管理

<div class="grid grid-cols-2 gap-8 mt-8">
<div>

## 核心模块

<br/>

- **学生管理** - 增删改查 + 班级关联
- **教师管理** - 增删改查
- **课程管理** - 与教师 1:1 绑定
- **班级管理** - 与课程 M:N 关联

</div>
<div>

## 附加功能

<br/>

- **认证系统** - 登录/注册/权限控制
- **批量操作** - CSV 上传/下载
- **国际化** - 中/英/韩 三语言

</div>
</div>

---

## 技术选型

<TechStack lang="zh" />

<div class="mt-6 text-sm text-gray-500">

**选型理由**：课程要求掌握 Servlet/JSP 技术栈，使用 JNDI DataSource 实现连接池

</div>

---
layout: section
---

# 系统架构

---

## MVC 分层架构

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

## 请求处理流程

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

# 数据库设计

---

## 实体关系图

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

## 关系约束说明

<div class="grid grid-cols-2 gap-6">
<div>

### Teacher ↔ Course (1:1)

```sql
-- course.teacher_id 有 UNIQUE 约束
ALTER TABLE course
ADD CONSTRAINT uk_teacher
UNIQUE (teacher_id);
```

一个教师只能负责一门课程

</div>
<div>

### Clazz ↔ Course (M:N)

```sql
-- 中间表 clazz_course
CREATE TABLE clazz_course (
    clazz_id INT,
    course_id INT,
    PRIMARY KEY (clazz_id, course_id)
);
```

一个班级可以选多门课，一门课可以被多个班级选

</div>
</div>

---
layout: section
---

# 认证系统

---

## Filter 认证机制

```java {all|3-6|8-11|13-17|all}
@WebFilter("/*")
public class AuthFilter implements Filter {
    // 白名单 - 完全公开
    private static final String[] WHITELIST = {
        "/", "/index.jsp", "/auth", "/css/", "/js/", "/images/"
    };

    // 只读公开 - 允许 LIST 命令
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

## 访问控制策略

<AccessControl lang="zh" />

<div class="mt-6">

### Session 管理

```java
// 登录成功后
session.setAttribute("USER", user);        // Student 或 Teacher 对象
session.setAttribute("USER_TYPE", "student"); // 或 "teacher"

// 登出
session.invalidate();
```

</div>

---
layout: section
---

# CRUD 操作

---

## Command 参数路由

Controller 通过 `command` 参数分发请求到不同处理方法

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

<ApiRoutes lang="zh" class="mt-4" />

---

## DAO 层实现

<div class="grid grid-cols-2 gap-4">
<div>

### 连接池获取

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
        // 返回连接池，不是真正关闭
    }
}
```

</div>
<div>

### 事务处理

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

# 文件操作

---

## CSV 上传

使用 `@MultipartConfig` 处理文件上传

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

## CSV 下载

```java
private void downloadStudents(HttpServletRequest req, HttpServletResponse resp) {
    resp.setContentType("text/csv; charset=UTF-8");
    resp.setHeader("Content-Disposition", "attachment; filename=students.csv");

    // 添加 BOM 以支持 Excel 正确识别 UTF-8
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

**注意**：UTF-8 BOM (`EF BB BF`) 是让 Excel 正确识别中文的关键

</div>

---
layout: section
---

# 国际化 (i18n)

---

## i18n 实现

<div class="grid grid-cols-2 gap-4">
<div>

### 资源文件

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

### JSP 使用

```html
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %> <%@ include
file="../common/i18n.jsp" %>

<title><fmt:message key="app.title"/></title>

<a href="?lang=en">English</a>
<a href="?lang=zh">中文</a>
<a href="?lang=ko">한국어</a>
```

### Session 存储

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

# 现场演示

---

## 应用演示

<AppDemo path="/" height="450px" />

<div class="mt-2 text-sm text-gray-500">

确保本地 Tomcat 在 `localhost:8080` 运行

</div>

---

## 登录演示

<AppDemo path="/auth" height="450px" />

---

## 学生管理

<AppDemo path="/student" height="450px" />

---
layout: section
---

# 技术亮点

---

## 亮点总结

<div class="grid grid-cols-2 gap-6">
<div>

### 架构设计

- 清晰的 MVC 分层
- Filter 实现统一认证
- 灵活的白名单机制
- Command 参数路由模式

### 数据库

- JNDI DataSource 连接池
- 事务支持批量操作
- 完整的外键约束

</div>
<div>

### 功能实现

- 多角色认证系统
- CSV 批量导入导出
- UTF-8 全链路支持
- 三语言国际化

### 代码质量

- 统一的代码规范
- 完整的错误处理
- 资源正确释放

</div>
</div>

---
layout: center
class: text-center
---

# 谢谢

<div class="text-gray-500 mt-4">
欢迎提问
</div>
