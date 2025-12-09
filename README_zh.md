# Web 学生管理系统

一个基于 JSP/Servlet 和 MySQL 构建的 Web 学生管理系统，具备完整的 CRUD 操作、用户认证和文件上传下载功能。

## 功能特性

### 核心模块

- **学生管理**：学生信息的增删改查，支持班级分配
- **教师管理**：教师信息的增删改查
- **课程管理**：管理课程及其关联的教师（1 个课程对应 1 个教师）
- **班级管理**：管理班级及其关联的多门课程（多对多关系）

### 认证系统

- 学生和教师的登录/注册功能
- 基于 Session 的身份认证
- 路由保护与白名单过滤器
- 所有受保护页面显示当前用户信息

### 文件操作

- **CSV 上传**：从 CSV 文件批量导入数据
- **CSV 下载**：将数据导出为 CSV 文件
- 支持所有模块（学生、教师、课程、班级）

### 国际化 (i18n)

- 多语言支持（英文、中文、韩文）
- 使用 JSTL fmt 标签实现消息本地化
- 导航栏语言切换器
- 基于 Session 的语言偏好设置

## 技术栈

| 层级     | 技术                   |
| -------- | ---------------------- |
| 前端     | JSP, JSTL, HTML, CSS   |
| 后端     | Java Servlet           |
| 数据库   | MySQL 8.0              |
| 连接池   | Tomcat JDBC DataSource |
| 服务器   | Apache Tomcat 9.x      |
| 构建工具 | Maven                  |

## 项目结构

```
web-student-tracker/
├── src/main/java/com/time1043/webstudenttracker/
│   ├── model/                    # 数据模型层
│   │   ├── Student.java
│   │   ├── Teacher.java
│   │   ├── Course.java
│   │   └── Clazz.java
│   ├── dao/                      # 数据访问层
│   │   ├── StudentDbUtil.java
│   │   ├── TeacherDbUtil.java
│   │   ├── CourseDbUtil.java
│   │   └── ClazzDbUtil.java
│   ├── controller/               # 控制器层
│   │   ├── StudentControllerServlet.java
│   │   ├── TeacherControllerServlet.java
│   │   ├── CourseControllerServlet.java
│   │   ├── ClazzControllerServlet.java
│   │   └── AuthControllerServlet.java
│   └── filter/                   # 过滤器
│       ├── AuthFilter.java
│       └── CharacterEncodingFilter.java
├── src/main/resources/
│   └── i18n/                     # 国际化资源文件
│       ├── messages.properties        # 默认（英文）
│       ├── messages_zh_CN.properties  # 中文
│       └── messages_ko_KR.properties  # 韩文
├── src/main/webapp/
│   ├── student/                  # 学生页面
│   │   ├── list-students.jsp
│   │   ├── add-student-form.jsp
│   │   ├── update-student-form.jsp
│   │   └── upload-student-form.jsp
│   ├── teacher/                  # 教师页面
│   ├── course/                   # 课程页面
│   ├── clazz/                    # 班级页面
│   ├── auth/                     # 认证页面
│   │   ├── login.jsp
│   │   └── register.jsp
│   ├── css/
│   │   ├── style.css
│   │   └── form-style.css
│   └── index.jsp
├── sql/
│   ├── schema.sql                # 数据库结构
│   └── seed.sql                  # 示例数据
├── tests/resources/              # 测试 CSV 文件
│   ├── students-upload.csv
│   ├── teachers-upload.csv
│   ├── courses-upload.csv
│   └── clazzes-upload.csv
└── pom.xml
```

## 数据库设计

### 实体关系图

```
┌──────────┐       ┌──────────┐
│   教师   │ 1───1 │   课程   │
│ Teacher  │       │  Course  │
└──────────┘       └──────────┘
                        │
                       m:n
                        │
┌──────────┐       ┌──────────┐
│   学生   │ n───1 │   班级   │
│ Student  │       │  Clazz   │
└──────────┘       └──────────┘
```

### 数据表结构

#### student（学生表）

| 字段     | 类型        | 说明             |
| -------- | ----------- | ---------------- |
| id       | INT         | 主键，自增       |
| fullname | VARCHAR(90) | 学生姓名         |
| email    | VARCHAR(45) | 邮箱地址（唯一） |
| password | VARCHAR(64) | 登录密码         |
| clazz_id | INT         | 外键，关联班级表 |

#### teacher（教师表）

| 字段     | 类型        | 说明             |
| -------- | ----------- | ---------------- |
| id       | INT         | 主键，自增       |
| fullname | VARCHAR(90) | 教师姓名         |
| email    | VARCHAR(45) | 邮箱地址（唯一） |
| password | VARCHAR(64) | 登录密码         |

#### course（课程表）

| 字段       | 类型        | 说明                       |
| ---------- | ----------- | -------------------------- |
| id         | INT         | 主键，自增                 |
| name       | VARCHAR(90) | 课程名称                   |
| teacher_id | INT         | 外键，关联教师表（唯一）   |

#### clazz（班级表）

| 字段 | 类型        | 说明       |
| ---- | ----------- | ---------- |
| id   | INT         | 主键，自增 |
| name | VARCHAR(90) | 班级名称   |

#### clazz_course（班级-课程关联表）

| 字段      | 类型 | 说明             |
| --------- | ---- | ---------------- |
| clazz_id  | INT  | 外键，关联班级表 |
| course_id | INT  | 外键，关联课程表 |

## 快速开始

### 环境要求

- JDK 8 或更高版本
- Apache Tomcat 9.x
- MySQL 8.0
- Maven 3.x

### 数据库配置

1. 创建数据库用户和表结构：

```bash
mysql -u root -p < sql/schema.sql
```

2. 插入示例数据：

```bash
mysql -u root -p < sql/seed.sql
```

### 连接配置

在 `src/main/webapp/META-INF/context.xml` 中配置数据库连接：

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

> **注意**：`useUnicode=true&characterEncoding=UTF-8` 参数是支持中文字符的必要配置。

### 构建与部署

```bash
# 构建项目
mvn clean package

# 部署到 Tomcat
cp target/web-student-tracker-1.0-SNAPSHOT.war $CATALINA_HOME/webapps/
```

### 访问应用

打开浏览器访问：`http://localhost:8080/web-student-tracker-1.0-SNAPSHOT/`

## API 路由

### 认证模块 (`/auth`)

| 方法 | 参数                  | 说明                   |
| ---- | --------------------- | ---------------------- |
| GET  | -                     | 显示登录页面           |
| GET  | command=REGISTER_PAGE | 显示注册页面           |
| GET  | command=LOGOUT        | 退出登录并跳转到登录页 |
| POST | command=LOGIN         | 处理登录请求           |
| POST | command=REGISTER      | 处理注册请求           |

### 学生模块 (`/student`)

| 方法 | 参数                       | 说明                 |
| ---- | -------------------------- | -------------------- |
| GET  | -                          | 获取学生列表         |
| GET  | command=ADD_FORM           | 显示添加学生表单     |
| GET  | command=LOAD&studentId=X   | 加载学生信息用于编辑 |
| GET  | command=DELETE&studentId=X | 删除学生             |
| GET  | command=DOWNLOAD           | 下载学生数据为 CSV   |
| POST | command=ADD                | 添加新学生           |
| POST | command=UPDATE             | 更新学生信息         |
| POST | command=UPLOAD             | 从 CSV 批量上传学生  |

### 教师模块 (`/teacher`)

| 方法 | 参数                       | 说明                 |
| ---- | -------------------------- | -------------------- |
| GET  | -                          | 获取教师列表         |
| GET  | command=LOAD&teacherId=X   | 加载教师信息用于编辑 |
| GET  | command=DELETE&teacherId=X | 删除教师             |
| GET  | command=DOWNLOAD           | 下载教师数据为 CSV   |
| POST | command=ADD                | 添加新教师           |
| POST | command=UPDATE             | 更新教师信息         |
| POST | command=UPLOAD             | 从 CSV 批量上传教师  |

### 课程模块 (`/course`)

| 方法 | 参数                      | 说明                 |
| ---- | ------------------------- | -------------------- |
| GET  | -                         | 获取课程列表         |
| GET  | command=ADD_FORM          | 显示添加课程表单     |
| GET  | command=LOAD&courseId=X   | 加载课程信息用于编辑 |
| GET  | command=DELETE&courseId=X | 删除课程             |
| GET  | command=DOWNLOAD          | 下载课程数据为 CSV   |
| POST | command=ADD               | 添加新课程           |
| POST | command=UPDATE            | 更新课程信息         |
| POST | command=UPLOAD            | 从 CSV 批量上传课程  |

### 班级模块 (`/clazz`)

| 方法 | 参数                     | 说明                 |
| ---- | ------------------------ | -------------------- |
| GET  | -                        | 获取班级列表         |
| GET  | command=ADD_FORM         | 显示添加班级表单     |
| GET  | command=LOAD&clazzId=X   | 加载班级信息用于编辑 |
| GET  | command=DELETE&clazzId=X | 删除班级             |
| GET  | command=DOWNLOAD         | 下载班级数据为 CSV   |
| POST | command=ADD              | 添加新班级           |
| POST | command=UPDATE           | 更新班级信息         |
| POST | command=UPLOAD           | 从 CSV 批量上传班级  |

## 安全机制

### 访问控制

`AuthFilter` 过滤器实现了分层访问控制系统：

#### 1. 白名单（完全公开）

以下路径完全公开，无任何限制：

| 路径          | 说明               |
| ------------- | ------------------ |
| `/`           | 首页（精确匹配）   |
| `/index.jsp`  | 首页（精确匹配）   |
| `/auth`       | 认证相关页面       |
| `/auth/`      | 认证相关资源       |
| `/css/`       | 样式表文件         |
| `/js/`        | JavaScript 文件    |
| `/images/`    | 图片资源           |

#### 2. 公开列表访问

以下路径允许**未登录时只读查看列表**：

| 路径       | 允许的操作           | 说明                     |
| ---------- | -------------------- | ------------------------ |
| `/teacher` | `LIST` 或无 command  | 游客可查看教师列表       |
| `/course`  | `LIST` 或无 command  | 游客可查看课程列表       |

> **注意**：这些路径的 ADD、UPDATE、DELETE、UPLOAD、DOWNLOAD 操作仍需登录。

#### 3. 受保护路由

其他所有路由均需要登录认证：

| 路径       | 需要认证 | 说明               |
| ---------- | -------- | ------------------ |
| `/student` | 是       | 完整的学生管理功能 |
| `/clazz`   | 是       | 完整的班级管理功能 |

### 用户界面

- **页面标题**："Student Tracker" - 可点击，跳转到首页（`/`）
- **游客模式**：未登录时显示 "Guest | Login"
- **已登录**：显示 "Welcome, {姓名} ({角色}) | Logout"

### Session 管理

- 用户登录后，信息存储在 Session 中
- Session 属性：`USER`（Student/Teacher 对象）、`USER_TYPE`（"student"/"teacher"）
- 退出登录时 Session 失效

## 测试数据示例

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

## 国际化 (i18n)

### 支持的语言

| 语言 | 区域设置 | 资源文件                    |
| ---- | -------- | --------------------------- |
| 英文 | en       | messages.properties         |
| 中文 | zh_CN    | messages_zh_CN.properties   |
| 韩文 | ko_KR    | messages_ko_KR.properties   |

### 配置说明

国际化配置位于 `src/main/webapp/common/i18n.jsp`：

```jsp
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="lang" value="${not empty param.lang ? param.lang : (not empty sessionScope.lang ? sessionScope.lang : 'en')}" scope="session"/>
<fmt:setLocale value="${lang == 'zh' ? 'zh_CN' : (lang == 'ko' ? 'ko_KR' : 'en')}"/>
<fmt:setBundle basename="i18n.messages"/>
```

### 在 JSP 中使用

```jsp
<%@ include file="../common/i18n.jsp" %>
<fmt:message key="app.title"/>
<fmt:message key="nav.student"/>
```

### 切换语言

在任意 URL 后添加 `?lang=en`、`?lang=zh` 或 `?lang=ko` 参数即可切换语言。

### UTF-8 编码配置

为正确支持中文字符，需要以下配置：

1. **数据库字符集** (schema.sql)：
   ```sql
   CREATE DATABASE web_student_tracker
       CHARACTER SET utf8mb4
       COLLATE utf8mb4_unicode_ci;
   ```

2. **JDBC 连接** (context.xml)：
   ```
   url="jdbc:mysql://...?useUnicode=true&characterEncoding=UTF-8"
   ```

3. **CharacterEncodingFilter**：自动为所有请求和响应设置 UTF-8 编码。

## 许可证

本项目仅用于课程设计教学目的。
