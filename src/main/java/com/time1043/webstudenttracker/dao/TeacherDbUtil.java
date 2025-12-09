package com.time1043.webstudenttracker.dao;

import com.time1043.webstudenttracker.model.Teacher;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TeacherDbUtil {
    private final DataSource dataSource;

    public TeacherDbUtil(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<Teacher> getTeachers() throws Exception {
        List<Teacher> teachers = new ArrayList<>();

        Connection myConn = null;
        Statement myStmt = null;
        ResultSet myRs = null;

        try {
            myConn = dataSource.getConnection();
            String sql = "SELECT * FROM teacher ORDER BY id";
            myStmt = myConn.createStatement();
            myRs = myStmt.executeQuery(sql);
            while (myRs.next()) {
                int id = myRs.getInt("id");
                String fullname = myRs.getString("fullname");
                String email = myRs.getString("email");
                Teacher tempTeacher = new Teacher(id, fullname, email);
                teachers.add(tempTeacher);
            }
            return teachers;
        } finally {
            clone(myConn, myStmt, myRs);
        }

    }

    public void addTeacher(Teacher theTeacher) throws Exception {
        Connection myConn = null;
        PreparedStatement myStmt = null;

        try {
            myConn = dataSource.getConnection();
            String sql = "INSERT INTO teacher "
                    + "(fullname, email) "
                    + "VALUES (?, ?)";
            myStmt = myConn.prepareStatement(sql);
            myStmt.setString(1, theTeacher.getFullname());
            myStmt.setString(2, theTeacher.getEmail());
            myStmt.execute();
        } finally {
            clone(myConn, myStmt, null);
        }

    }

    public Teacher getTeacher(int theTeacherId) throws Exception {
        Teacher theTeacher = null;

        Connection myConn = null;
        PreparedStatement myStmt = null;
        ResultSet myRs = null;

        try {
            myConn = dataSource.getConnection();
            String sql = "SELECT * FROM teacher WHERE id=?";
            myStmt = myConn.prepareStatement(sql);
            myStmt.setInt(1, theTeacherId);
            myRs = myStmt.executeQuery();
            if (myRs.next()) {
                int id = myRs.getInt("id");
                String fullname = myRs.getString("fullname");
                String email = myRs.getString("email");
                theTeacher = new Teacher(id, fullname, email);
            } else {
                throw new Exception("Could not find teacher id: " + theTeacherId);
            }
            return theTeacher;
        } finally {
            clone(myConn, myStmt, myRs);
        }

    }

    public void updateTeacher(Teacher theTeacher) throws Exception {
        Connection myConn = null;
        PreparedStatement myStmt = null;

        try {
            myConn = dataSource.getConnection();
            String sql = "UPDATE teacher "
                    + "SET fullname=?, email=? "
                    + "WHERE id=?";
            myStmt = myConn.prepareStatement(sql);
            myStmt.setString(1, theTeacher.getFullname());
            myStmt.setString(2, theTeacher.getEmail());
            myStmt.setInt(3, theTeacher.getId());
            myStmt.execute();
        } finally {
            clone(myConn, myStmt, null);
        }
    }


    public void deleteTeacher(int theTeacherId) throws Exception {
        Connection myConn = null;
        PreparedStatement myStmt = null;

        try {
            myConn = dataSource.getConnection();
            String sql = "DELETE FROM teacher WHERE id=?";
            myStmt = myConn.prepareStatement(sql);
            myStmt.setInt(1, theTeacherId);
            myStmt.execute();
        } finally {
            clone(myConn, myStmt, null);
        }
    }

    public void addTeachersBatch(List<Teacher> teachers) throws Exception {
        Connection myConn = null;
        PreparedStatement myStmt = null;

        try {
            myConn = dataSource.getConnection();
            myConn.setAutoCommit(false);
            String sql = "INSERT INTO teacher "
                    + "(fullname, email) "
                    + "VALUES (?, ?)";
            myStmt = myConn.prepareStatement(sql);
            for (Teacher teacher : teachers) {
                myStmt.setString(1, teacher.getFullname());
                myStmt.setString(2, teacher.getEmail());
                myStmt.addBatch();
            }
            myStmt.executeBatch();
            myConn.commit();
        } catch (Exception e) {
            if (myConn != null) myConn.rollback();
            throw e;
        } finally {
            if (myConn != null) myConn.setAutoCommit(true);
            clone(myConn, myStmt, null);
        }
    }

    public Teacher login(String email, String password) throws Exception {
        Teacher theTeacher = null;

        Connection myConn = null;
        PreparedStatement myStmt = null;
        ResultSet myRs = null;

        try {
            myConn = dataSource.getConnection();
            String sql = "SELECT * FROM teacher WHERE email=? AND password=?";
            myStmt = myConn.prepareStatement(sql);
            myStmt.setString(1, email);
            myStmt.setString(2, password);
            myRs = myStmt.executeQuery();
            if (myRs.next()) {
                int id = myRs.getInt("id");
                String fullname = myRs.getString("fullname");
                theTeacher = new Teacher(id, fullname, email, password);
            }
            return theTeacher;
        } finally {
            clone(myConn, myStmt, myRs);
        }
    }

    public void register(Teacher theTeacher) throws Exception {
        Connection myConn = null;
        PreparedStatement myStmt = null;

        try {
            myConn = dataSource.getConnection();
            String sql = "INSERT INTO teacher "
                    + "(fullname, email, password) "
                    + "VALUES (?, ?, ?)";
            myStmt = myConn.prepareStatement(sql);
            myStmt.setString(1, theTeacher.getFullname());
            myStmt.setString(2, theTeacher.getEmail());
            myStmt.setString(3, theTeacher.getPassword());
            myStmt.execute();
        } finally {
            clone(myConn, myStmt, null);
        }
    }

    public boolean isEmailExists(String email) throws Exception {
        Connection myConn = null;
        PreparedStatement myStmt = null;
        ResultSet myRs = null;

        try {
            myConn = dataSource.getConnection();
            String sql = "SELECT id FROM teacher WHERE email=?";
            myStmt = myConn.prepareStatement(sql);
            myStmt.setString(1, email);
            myRs = myStmt.executeQuery();
            return myRs.next();
        } finally {
            clone(myConn, myStmt, myRs);
        }
    }

    private void clone(Connection myConn, Statement myStmt, ResultSet myRs) {
        try {
            if (myRs != null) myRs.close();
            if (myStmt != null) myStmt.close();
            if (myConn != null) myConn.close(); // doesn't really close it ... just puts back in connection pool
        } catch (Exception exc) {
            exc.printStackTrace();
        }
    }
}
