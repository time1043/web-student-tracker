package com.time1043.webstudenttracker.controller;

import com.time1043.webstudenttracker.dao.CourseDbUtil;
import com.time1043.webstudenttracker.model.Course;
import com.time1043.webstudenttracker.model.Teacher;

import javax.annotation.Resource;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/course")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,      // 1 MB
        maxFileSize = 1024 * 1024 * 10,       // 10 MB
        maxRequestSize = 1024 * 1024 * 50     // 50 MB
)
public class CourseControllerServlet extends HttpServlet {
    private CourseDbUtil courseDbUtil;

    @Resource(name = "jdbc/web_student_tracker")
    private DataSource dataSource;

    @Override
    public void init() throws ServletException {
        super.init();

        try {
            courseDbUtil = new CourseDbUtil(dataSource);
        } catch (Exception exc) {
            throw new ServletException(exc);
        }
    }

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            String theCommand = request.getParameter("command");
            if (theCommand == null) theCommand = "LIST";

            switch (theCommand) {
                case "LOAD":
                    loadCourse(request, response);
                    break;
                case "DELETE":
                    deleteCourse(request, response);
                    break;
                case "ADD_FORM":
                    showAddForm(request, response);
                    break;
                case "DOWNLOAD":
                    downloadCourses(request, response);
                    break;
                case "LIST":
                default:
                    listCourses(request, response);
            }

        } catch (Exception exc) {
            throw new ServletException(exc);
        }
    }

    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            String theCommand = request.getParameter("command");
            switch (theCommand) {
                case "ADD":
                    addCourse(request, response);
                    break;
                case "UPDATE":
                    updateCourse(request, response);
                    break;
                case "UPLOAD":
                    uploadCourses(request, response);
                    break;
            }
        } catch (Exception exc) {
            throw new ServletException(exc);
        }
    }

    private void listCourses(HttpServletRequest request, HttpServletResponse response) throws Exception {
        List<Course> courses = courseDbUtil.getCourses();
        request.setAttribute("COURSE_LIST", courses);

        RequestDispatcher dispatcher = request.getRequestDispatcher("/course/list-courses.jsp");
        dispatcher.forward(request, response);

    }

    private void showAddForm(HttpServletRequest request, HttpServletResponse response) throws Exception {
        // Get available teachers for dropdown selection (only teachers without a course)
        List<Teacher> teachers = courseDbUtil.getAvailableTeachers();
        request.setAttribute("TEACHER_LIST", teachers);

        RequestDispatcher dispatcher = request.getRequestDispatcher("/course/add-course-form.jsp");
        dispatcher.forward(request, response);
    }

    private void addCourse(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String name = request.getParameter("name");
        int teacherId = Integer.parseInt(request.getParameter("teacherId"));

        Course theCourse = new Course(name, teacherId);
        courseDbUtil.addCourse(theCourse);

        listCourses(request, response);
    }

    private void loadCourse(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String theCourseId = request.getParameter("courseId");
        int courseId = Integer.parseInt(theCourseId);

        Course theCourse = courseDbUtil.getCourse(courseId);
        request.setAttribute("THE_COURSE", theCourse);

        // Get available teachers for this course (current teacher + available)
        List<Teacher> teachers = courseDbUtil.getAvailableTeachersForCourse(courseId);
        request.setAttribute("TEACHER_LIST", teachers);

        RequestDispatcher dispatcher = request.getRequestDispatcher("/course/update-course-form.jsp");
        dispatcher.forward(request, response);
    }

    private void updateCourse(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String theCourseId = request.getParameter("courseId");
        String name = request.getParameter("name");
        int teacherId = Integer.parseInt(request.getParameter("teacherId"));

        Course theCourse = new Course(Integer.parseInt(theCourseId), name, teacherId);
        courseDbUtil.updateCourse(theCourse);

        listCourses(request, response);
    }

    private void deleteCourse(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String theCourseId = request.getParameter("courseId");
        courseDbUtil.deleteCourse(Integer.parseInt(theCourseId));
        listCourses(request, response);
    }

    private void downloadCourses(HttpServletRequest request, HttpServletResponse response) throws Exception {
        List<Course> courses = courseDbUtil.getCourses();

        response.setContentType("text/csv");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"courses.csv\"");

        PrintWriter writer = response.getWriter();
        // CSV header
        writer.println("id,name,teacher_id,teacher_name");
        // CSV data
        for (Course course : courses) {
            writer.println(course.getId() + "," + course.getName() + "," + course.getTeacherId() + "," + course.getTeacherName());
        }
        writer.flush();
    }

    private void uploadCourses(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Part filePart = request.getPart("file");
        List<Course> courses = new ArrayList<>();

        BufferedReader reader = new BufferedReader(new InputStreamReader(filePart.getInputStream(), "UTF-8"));
        String line;
        boolean isFirstLine = true;

        while ((line = reader.readLine()) != null) {
            // skip header line
            if (isFirstLine) {
                isFirstLine = false;
                continue;
            }
            // skip empty lines
            if (line.trim().isEmpty()) continue;

            String[] parts = line.split(",");
            if (parts.length >= 2) {
                String name = parts[0].trim();
                int teacherId = Integer.parseInt(parts[1].trim());
                courses.add(new Course(name, teacherId));
            }
        }
        reader.close();

        if (!courses.isEmpty()) {
            courseDbUtil.addCoursesBatch(courses);
        }

        request.setAttribute("UPLOAD_MESSAGE", "Successfully uploaded " + courses.size() + " courses.");
        listCourses(request, response);
    }
}
