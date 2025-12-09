package com.time1043.webstudenttracker.dao;

import com.time1043.webstudenttracker.model.Clazz;
import com.time1043.webstudenttracker.model.Course;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClazzDbUtil {
    private final DataSource dataSource;

    public ClazzDbUtil(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<Clazz> getClazzes() throws Exception {
        Map<Integer, Clazz> clazzMap = new HashMap<>();

        Connection myConn = null;
        Statement myStmt = null;
        ResultSet myRs = null;

        try {
            myConn = dataSource.getConnection();
            // Get all clazzes with their courses via JOIN
            String sql = "SELECT cl.id, cl.name, c.id as course_id, c.name as course_name "
                    + "FROM clazz cl "
                    + "LEFT JOIN clazz_course cc ON cl.id = cc.clazz_id "
                    + "LEFT JOIN course c ON cc.course_id = c.id "
                    + "ORDER BY cl.id, c.id";
            myStmt = myConn.createStatement();
            myRs = myStmt.executeQuery(sql);
            while (myRs.next()) {
                int clazzId = myRs.getInt("id");
                String clazzName = myRs.getString("name");

                Clazz clazz = clazzMap.get(clazzId);
                if (clazz == null) {
                    clazz = new Clazz(clazzId, clazzName);
                    clazzMap.put(clazzId, clazz);
                }

                // Add course if exists
                int courseId = myRs.getInt("course_id");
                if (courseId > 0) {
                    String courseName = myRs.getString("course_name");
                    Course course = new Course(courseId, courseName);
                    clazz.getCourses().add(course);
                }
            }
            return new ArrayList<>(clazzMap.values());
        } finally {
            close(myConn, myStmt, myRs);
        }
    }

    public void addClazz(Clazz theClazz) throws Exception {
        Connection myConn = null;
        PreparedStatement myStmt = null;
        ResultSet generatedKeys = null;

        try {
            myConn = dataSource.getConnection();
            myConn.setAutoCommit(false);

            // Insert clazz
            String sql = "INSERT INTO clazz (name) VALUES (?)";
            myStmt = myConn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            myStmt.setString(1, theClazz.getName());
            myStmt.executeUpdate();

            generatedKeys = myStmt.getGeneratedKeys();
            int clazzId = 0;
            if (generatedKeys.next()) {
                clazzId = generatedKeys.getInt(1);
            }

            // Insert clazz_course relationships
            if (theClazz.getCourses() != null && !theClazz.getCourses().isEmpty()) {
                String linkSql = "INSERT INTO clazz_course (clazz_id, course_id) VALUES (?, ?)";
                PreparedStatement linkStmt = myConn.prepareStatement(linkSql);
                for (Course course : theClazz.getCourses()) {
                    linkStmt.setInt(1, clazzId);
                    linkStmt.setInt(2, course.getId());
                    linkStmt.addBatch();
                }
                linkStmt.executeBatch();
                linkStmt.close();
            }

            myConn.commit();
        } catch (Exception e) {
            if (myConn != null) myConn.rollback();
            throw e;
        } finally {
            if (myConn != null) myConn.setAutoCommit(true);
            close(myConn, myStmt, generatedKeys);
        }
    }

    public Clazz getClazz(int theClazzId) throws Exception {
        Clazz theClazz = null;

        Connection myConn = null;
        PreparedStatement myStmt = null;
        ResultSet myRs = null;

        try {
            myConn = dataSource.getConnection();
            String sql = "SELECT cl.id, cl.name, c.id as course_id, c.name as course_name "
                    + "FROM clazz cl "
                    + "LEFT JOIN clazz_course cc ON cl.id = cc.clazz_id "
                    + "LEFT JOIN course c ON cc.course_id = c.id "
                    + "WHERE cl.id=?";
            myStmt = myConn.prepareStatement(sql);
            myStmt.setInt(1, theClazzId);
            myRs = myStmt.executeQuery();

            while (myRs.next()) {
                if (theClazz == null) {
                    int id = myRs.getInt("id");
                    String name = myRs.getString("name");
                    theClazz = new Clazz(id, name);
                }

                int courseId = myRs.getInt("course_id");
                if (courseId > 0) {
                    String courseName = myRs.getString("course_name");
                    Course course = new Course(courseId, courseName);
                    theClazz.getCourses().add(course);
                }
            }

            if (theClazz == null) {
                throw new Exception("Could not find clazz id: " + theClazzId);
            }
            return theClazz;
        } finally {
            close(myConn, myStmt, myRs);
        }
    }

    public void updateClazz(Clazz theClazz) throws Exception {
        Connection myConn = null;
        PreparedStatement myStmt = null;

        try {
            myConn = dataSource.getConnection();
            myConn.setAutoCommit(false);

            // Update clazz name
            String sql = "UPDATE clazz SET name=? WHERE id=?";
            myStmt = myConn.prepareStatement(sql);
            myStmt.setString(1, theClazz.getName());
            myStmt.setInt(2, theClazz.getId());
            myStmt.execute();
            myStmt.close();

            // Delete old course relationships
            String deleteSql = "DELETE FROM clazz_course WHERE clazz_id=?";
            myStmt = myConn.prepareStatement(deleteSql);
            myStmt.setInt(1, theClazz.getId());
            myStmt.execute();
            myStmt.close();

            // Insert new course relationships
            if (theClazz.getCourses() != null && !theClazz.getCourses().isEmpty()) {
                String linkSql = "INSERT INTO clazz_course (clazz_id, course_id) VALUES (?, ?)";
                myStmt = myConn.prepareStatement(linkSql);
                for (Course course : theClazz.getCourses()) {
                    myStmt.setInt(1, theClazz.getId());
                    myStmt.setInt(2, course.getId());
                    myStmt.addBatch();
                }
                myStmt.executeBatch();
            }

            myConn.commit();
        } catch (Exception e) {
            if (myConn != null) myConn.rollback();
            throw e;
        } finally {
            if (myConn != null) myConn.setAutoCommit(true);
            close(myConn, myStmt, null);
        }
    }

    public void deleteClazz(int theClazzId) throws Exception {
        Connection myConn = null;
        PreparedStatement myStmt = null;

        try {
            myConn = dataSource.getConnection();
            // clazz_course will be deleted automatically due to ON DELETE CASCADE
            String sql = "DELETE FROM clazz WHERE id=?";
            myStmt = myConn.prepareStatement(sql);
            myStmt.setInt(1, theClazzId);
            myStmt.execute();
        } finally {
            close(myConn, myStmt, null);
        }
    }

    public void addClazzesBatch(List<Clazz> clazzes) throws Exception {
        Connection myConn = null;
        PreparedStatement myStmt = null;

        try {
            myConn = dataSource.getConnection();
            myConn.setAutoCommit(false);
            String sql = "INSERT INTO clazz (name) VALUES (?)";
            myStmt = myConn.prepareStatement(sql);
            for (Clazz clazz : clazzes) {
                myStmt.setString(1, clazz.getName());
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

    // Get all courses (for multi-select)
    public List<Course> getCourses() throws Exception {
        List<Course> courses = new ArrayList<>();

        Connection myConn = null;
        Statement myStmt = null;
        ResultSet myRs = null;

        try {
            myConn = dataSource.getConnection();
            String sql = "SELECT * FROM course ORDER BY id";
            myStmt = myConn.createStatement();
            myRs = myStmt.executeQuery(sql);
            while (myRs.next()) {
                int id = myRs.getInt("id");
                String name = myRs.getString("name");
                int teacherId = myRs.getInt("teacher_id");
                Course tempCourse = new Course(id, name, teacherId);
                courses.add(tempCourse);
            }
            return courses;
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
