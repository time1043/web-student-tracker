package com.time1043.webstudenttracker.dao;

import com.time1043.webstudenttracker.model.Course;
import com.time1043.webstudenttracker.model.Teacher;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CourseDbUtil {
    private final DataSource dataSource;

    public CourseDbUtil(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<Course> getCourses() throws Exception {
        List<Course> courses = new ArrayList<>();

        Connection myConn = null;
        Statement myStmt = null;
        ResultSet myRs = null;

        try {
            myConn = dataSource.getConnection();
            // JOIN query to get teacher name
            String sql = "SELECT c.id, c.name, c.teacher_id, t.fullname as teacher_name "
                    + "FROM course c "
                    + "LEFT JOIN teacher t ON c.teacher_id = t.id "
                    + "ORDER BY c.id";
            myStmt = myConn.createStatement();
            myRs = myStmt.executeQuery(sql);
            while (myRs.next()) {
                int id = myRs.getInt("id");
                String name = myRs.getString("name");
                int teacherId = myRs.getInt("teacher_id");
                String teacherName = myRs.getString("teacher_name");
                Course tempCourse = new Course(id, name, teacherId, teacherName);
                courses.add(tempCourse);
            }
            return courses;
        } finally {
            close(myConn, myStmt, myRs);
        }

    }

    public void addCourse(Course theCourse) throws Exception {
        Connection myConn = null;
        PreparedStatement myStmt = null;

        try {
            myConn = dataSource.getConnection();
            String sql = "INSERT INTO course "
                    + "(name, teacher_id) "
                    + "VALUES (?, ?)";
            myStmt = myConn.prepareStatement(sql);
            myStmt.setString(1, theCourse.getName());
            myStmt.setInt(2, theCourse.getTeacherId());
            myStmt.execute();
        } finally {
            close(myConn, myStmt, null);
        }

    }

    public Course getCourse(int theCourseId) throws Exception {
        Course theCourse = null;

        Connection myConn = null;
        PreparedStatement myStmt = null;
        ResultSet myRs = null;

        try {
            myConn = dataSource.getConnection();
            String sql = "SELECT c.id, c.name, c.teacher_id, t.fullname as teacher_name "
                    + "FROM course c "
                    + "LEFT JOIN teacher t ON c.teacher_id = t.id "
                    + "WHERE c.id=?";
            myStmt = myConn.prepareStatement(sql);
            myStmt.setInt(1, theCourseId);
            myRs = myStmt.executeQuery();
            if (myRs.next()) {
                int id = myRs.getInt("id");
                String name = myRs.getString("name");
                int teacherId = myRs.getInt("teacher_id");
                String teacherName = myRs.getString("teacher_name");
                theCourse = new Course(id, name, teacherId, teacherName);
            } else {
                throw new Exception("Could not find course id: " + theCourseId);
            }
            return theCourse;
        } finally {
            close(myConn, myStmt, myRs);
        }

    }

    public void updateCourse(Course theCourse) throws Exception {
        Connection myConn = null;
        PreparedStatement myStmt = null;

        try {
            myConn = dataSource.getConnection();
            String sql = "UPDATE course "
                    + "SET name=?, teacher_id=? "
                    + "WHERE id=?";
            myStmt = myConn.prepareStatement(sql);
            myStmt.setString(1, theCourse.getName());
            myStmt.setInt(2, theCourse.getTeacherId());
            myStmt.setInt(3, theCourse.getId());
            myStmt.execute();
        } finally {
            close(myConn, myStmt, null);
        }
    }


    public void deleteCourse(int theCourseId) throws Exception {
        Connection myConn = null;
        PreparedStatement myStmt = null;

        try {
            myConn = dataSource.getConnection();
            String sql = "DELETE FROM course WHERE id=?";
            myStmt = myConn.prepareStatement(sql);
            myStmt.setInt(1, theCourseId);
            myStmt.execute();
        } finally {
            close(myConn, myStmt, null);
        }
    }

    public void addCoursesBatch(List<Course> courses) throws Exception {
        Connection myConn = null;
        PreparedStatement myStmt = null;

        try {
            myConn = dataSource.getConnection();
            myConn.setAutoCommit(false);
            String sql = "INSERT INTO course "
                    + "(name, teacher_id) "
                    + "VALUES (?, ?)";
            myStmt = myConn.prepareStatement(sql);
            for (Course course : courses) {
                myStmt.setString(1, course.getName());
                myStmt.setInt(2, course.getTeacherId());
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

    // Get all teachers (for dropdown selection)
    // Only returns teachers who don't have a course yet (1:1 relationship)
    public List<Teacher> getAvailableTeachers() throws Exception {
        List<Teacher> teachers = new ArrayList<>();

        Connection myConn = null;
        Statement myStmt = null;
        ResultSet myRs = null;

        try {
            myConn = dataSource.getConnection();
            String sql = "SELECT t.* FROM teacher t "
                    + "WHERE t.id NOT IN (SELECT teacher_id FROM course WHERE teacher_id IS NOT NULL) "
                    + "ORDER BY t.id";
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
            close(myConn, myStmt, myRs);
        }
    }

    // Get all teachers (for dropdown selection when updating)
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
            close(myConn, myStmt, myRs);
        }
    }

    // Get available teachers for a specific course (current teacher + available)
    public List<Teacher> getAvailableTeachersForCourse(int courseId) throws Exception {
        List<Teacher> teachers = new ArrayList<>();

        Connection myConn = null;
        PreparedStatement myStmt = null;
        ResultSet myRs = null;

        try {
            myConn = dataSource.getConnection();
            String sql = "SELECT t.* FROM teacher t "
                    + "WHERE t.id NOT IN ("
                    + "  SELECT teacher_id FROM course WHERE teacher_id IS NOT NULL AND id != ?"
                    + ") "
                    + "ORDER BY t.id";
            myStmt = myConn.prepareStatement(sql);
            myStmt.setInt(1, courseId);
            myRs = myStmt.executeQuery();
            while (myRs.next()) {
                int id = myRs.getInt("id");
                String fullname = myRs.getString("fullname");
                String email = myRs.getString("email");
                Teacher tempTeacher = new Teacher(id, fullname, email);
                teachers.add(tempTeacher);
            }
            return teachers;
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
