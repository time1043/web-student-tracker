# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build Commands

```bash
# Build WAR package
mvn clean package

# Deploy to Tomcat (standalone)
cp target/web-student-tracker-1.0-SNAPSHOT.war $CATALINA_HOME/webapps/

# Database setup
mysql -u root -p < sql/schema.sql
mysql -u root -p < sql/seed.sql
```

### IntelliJ IDEA Development

When running from IntelliJ IDEA with Tomcat:
- Deploy as ROOT context (no context path prefix)
- Access URL: `http://localhost:8080/` (not `/web-student-tracker-1.0-SNAPSHOT/`)
- Example: `http://localhost:8080/teacher` for teacher module

## Architecture

This is a JSP/Servlet MVC application with session-based authentication.

### Layer Structure
- **Model** (`model/`): POJOs with fields, constructors, getters/setters
- **DAO** (`dao/`): Database operations using JDBC with DataSource connection pooling
- **Controller** (`controller/`): Servlets handling HTTP requests via `command` parameter routing
- **Filter** (`filter/`): `AuthFilter` enforces authentication on protected routes
- **View** (`webapp/`): JSP pages organized by module (student/, teacher/, course/, clazz/, auth/)

### Request Flow
1. `AuthFilter` intercepts all requests, checks whitelist (`/auth`, `/css/`, `/js/`, `/images/`)
2. Non-whitelisted routes require `USER` session attribute, otherwise redirect to `/auth`
3. Controllers use `command` parameter to route actions (LIST, ADD, UPDATE, DELETE, UPLOAD, DOWNLOAD)
4. DAOs use `@Resource(name = "jdbc/web_student_tracker")` for connection pooling

### Entity Relationships
```
Teacher (1) ──── (1) Course     // 1:1 relationship (UNIQUE constraint on teacher_id)
Clazz   (m) <──> (n) Course     // m:n relationship (via clazz_course junction table)
Clazz   (1) ──── (n) Student    // 1:n relationship
```

### Session Attributes
- `USER`: Student or Teacher object after login
- `USER_TYPE`: "student" or "teacher"

## Code Conventions

- Controller pattern: `doGet`/`doPost` with switch on `command` parameter
- DAO pattern: try-finally with manual connection close (returns to pool)
- CSV upload uses `@MultipartConfig` annotation
- Batch operations use transactions (`setAutoCommit(false)`, `commit()`, `rollback()`)

## Database Connection

Configured in `src/main/webapp/META-INF/context.xml` as JNDI DataSource `jdbc/web_student_tracker`.

## Code Style

- **Language**: All code, comments, and documentation must be in English only. No Chinese or other non-English characters allowed.
- **Comments**: Use clear, concise English comments to explain complex logic
- **Naming**: Use descriptive English names for variables, methods, and classes
