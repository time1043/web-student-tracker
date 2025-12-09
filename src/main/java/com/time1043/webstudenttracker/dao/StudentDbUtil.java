package com.time1043.webstudenttracker.dao;

import com.time1043.webstudenttracker.model.Clazz;
import com.time1043.webstudenttracker.model.Student;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class StudentDbUtil {
    private final DataSource dataSource;

    public StudentDbUtil(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<Student> getStudents() throws Exception {
        List<Student> students = new ArrayList<>();

        Connection myConn = null;
        Statement myStmt = null;
        ResultSet myRs = null;

        try {
            myConn = dataSource.getConnection();
            // JOIN query to get clazz name
            String sql = "SELECT s.id, s.fullname, s.email, s.clazz_id, c.name as clazz_name "
                    + "FROM student s "
                    + "LEFT JOIN clazz c ON s.clazz_id = c.id "
                    + "ORDER BY s.id";
            myStmt = myConn.createStatement();
            myRs = myStmt.executeQuery(sql);
            while (myRs.next()) {
                int id = myRs.getInt("id");
                String fullname = myRs.getString("fullname");
                String email = myRs.getString("email");
                int clazzId = myRs.getInt("clazz_id");
                String clazzName = myRs.getString("clazz_name");
                Student tempStudent = new Student(id, fullname, email, clazzId, clazzName);
                students.add(tempStudent);
            }
            return students;
        } finally {
            close(myConn, myStmt, myRs);
        }

    }

    public void addStudent(Student theStudent) throws Exception {
        Connection myConn = null;
        PreparedStatement myStmt = null;

        try {
            myConn = dataSource.getConnection();
            String sql = "INSERT INTO student "
                    + "(fullname, email, clazz_id) "
                    + "VALUES (?, ?, ?)";
            myStmt = myConn.prepareStatement(sql);
            myStmt.setString(1, theStudent.getFullname());
            myStmt.setString(2, theStudent.getEmail());
            if (theStudent.getClazzId() > 0) {
                myStmt.setInt(3, theStudent.getClazzId());
            } else {
                myStmt.setNull(3, java.sql.Types.INTEGER);
            }
            myStmt.execute();
        } finally {
            close(myConn, myStmt, null);
        }

    }

    public Student getStudent(int theStudentId) throws Exception {
        Student theStudent = null;

        Connection myConn = null;
        PreparedStatement myStmt = null;
        ResultSet myRs = null;

        try {
            myConn = dataSource.getConnection();
            String sql = "SELECT s.id, s.fullname, s.email, s.clazz_id, c.name as clazz_name "
                    + "FROM student s "
                    + "LEFT JOIN clazz c ON s.clazz_id = c.id "
                    + "WHERE s.id=?";
            myStmt = myConn.prepareStatement(sql);
            myStmt.setInt(1, theStudentId);
            myRs = myStmt.executeQuery();
            if (myRs.next()) {
                int id = myRs.getInt("id");
                String fullname = myRs.getString("fullname");
                String email = myRs.getString("email");
                int clazzId = myRs.getInt("clazz_id");
                String clazzName = myRs.getString("clazz_name");
                theStudent = new Student(id, fullname, email, clazzId, clazzName);
            } else {
                throw new Exception("Could not find student id: " + theStudentId);
            }
            return theStudent;
        } finally {
            close(myConn, myStmt, myRs);
        }

    }

    public void updateStudent(Student theStudent) throws Exception {
        Connection myConn = null;
        PreparedStatement myStmt = null;

        try {
            myConn = dataSource.getConnection();
            String sql = "UPDATE student "
                    + "SET fullname=?, email=?, clazz_id=? "
                    + "WHERE id=?";
            myStmt = myConn.prepareStatement(sql);
            myStmt.setString(1, theStudent.getFullname());
            myStmt.setString(2, theStudent.getEmail());
            if (theStudent.getClazzId() > 0) {
                myStmt.setInt(3, theStudent.getClazzId());
            } else {
                myStmt.setNull(3, java.sql.Types.INTEGER);
            }
            myStmt.setInt(4, theStudent.getId());
            myStmt.execute();
        } finally {
            close(myConn, myStmt, null);
        }
    }


    public void deleteStudent(int theStudentId) throws Exception {
        Connection myConn = null;
        PreparedStatement myStmt = null;

        try {
            myConn = dataSource.getConnection();
            String sql = "DELETE FROM student WHERE id=?";
            myStmt = myConn.prepareStatement(sql);
            myStmt.setInt(1, theStudentId);
            myStmt.execute();
        } finally {
            close(myConn, myStmt, null);
        }
    }

    public void addStudentsBatch(List<Student> students) throws Exception {
        Connection myConn = null;
        PreparedStatement myStmt = null;

        try {
            myConn = dataSource.getConnection();
            myConn.setAutoCommit(false);
            String sql = "INSERT INTO student "
                    + "(fullname, email, clazz_id) "
                    + "VALUES (?, ?, ?)";
            myStmt = myConn.prepareStatement(sql);
            for (Student student : students) {
                myStmt.setString(1, student.getFullname());
                myStmt.setString(2, student.getEmail());
                if (student.getClazzId() > 0) {
                    myStmt.setInt(3, student.getClazzId());
                } else {
                    myStmt.setNull(3, java.sql.Types.INTEGER);
                }
                myStmt.addBatch();
            }
            myStmt.executeBatch();
            myConn.commit();
        } catch (Exception e) {
            if (myConn != null) myConn.rollback();
            throw e;
        } finally {
            if (myConn != null) myConn.setAutoCommit(true);
            close(myConn, myStmt, null);
        }
    }

    public Student login(String email, String password) throws Exception {
        Student theStudent = null;

        Connection myConn = null;
        PreparedStatement myStmt = null;
        ResultSet myRs = null;

        try {
            myConn = dataSource.getConnection();
            String sql = "SELECT * FROM student WHERE email=? AND password=?";
            myStmt = myConn.prepareStatement(sql);
            myStmt.setString(1, email);
            myStmt.setString(2, password);
            myRs = myStmt.executeQuery();
            if (myRs.next()) {
                int id = myRs.getInt("id");
                String fullname = myRs.getString("fullname");
                int clazzId = myRs.getInt("clazz_id");
                theStudent = new Student(id, fullname, email, password, clazzId);
            }
            return theStudent;
        } finally {
            close(myConn, myStmt, myRs);
        }
    }

    public void register(Student theStudent) throws Exception {
        Connection myConn = null;
        PreparedStatement myStmt = null;

        try {
            myConn = dataSource.getConnection();
            String sql = "INSERT INTO student "
                    + "(fullname, email, password, clazz_id) "
                    + "VALUES (?, ?, ?, ?)";
            myStmt = myConn.prepareStatement(sql);
            myStmt.setString(1, theStudent.getFullname());
            myStmt.setString(2, theStudent.getEmail());
            myStmt.setString(3, theStudent.getPassword());
            if (theStudent.getClazzId() > 0) {
                myStmt.setInt(4, theStudent.getClazzId());
            } else {
                myStmt.setNull(4, java.sql.Types.INTEGER);
            }
            myStmt.execute();
        } finally {
            close(myConn, myStmt, null);
        }
    }

    public boolean isEmailExists(String email) throws Exception {
        Connection myConn = null;
        PreparedStatement myStmt = null;
        ResultSet myRs = null;

        try {
            myConn = dataSource.getConnection();
            String sql = "SELECT id FROM student WHERE email=?";
            myStmt = myConn.prepareStatement(sql);
            myStmt.setString(1, email);
            myRs = myStmt.executeQuery();
            return myRs.next();
        } finally {
            close(myConn, myStmt, myRs);
        }
    }

    // Get all clazzes (for dropdown selection)
    public List<Clazz> getClazzes() throws Exception {
        List<Clazz> clazzes = new ArrayList<>();

        Connection myConn = null;
        Statement myStmt = null;
        ResultSet myRs = null;

        try {
            myConn = dataSource.getConnection();
            String sql = "SELECT * FROM clazz ORDER BY id";
            myStmt = myConn.createStatement();
            myRs = myStmt.executeQuery(sql);
            while (myRs.next()) {
                int id = myRs.getInt("id");
                String name = myRs.getString("name");
                Clazz tempClazz = new Clazz(id, name);
                clazzes.add(tempClazz);
            }
            return clazzes;
        } finally {
            close(myConn, myStmt, myRs);
        }
    }

    private void close(Connection myConn, Statement myStmt, ResultSet myRs) {
        try {
            if (myRs != null) myRs.close();
            if (myStmt != null) myStmt.close();
            if (myConn != null) myConn.close(); // doesn't really close it ... just puts back in connection pool
        } catch (Exception exc) {
            exc.printStackTrace();
        }
    }
}
