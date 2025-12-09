package com.time1043.webstudenttracker.controller;

import com.time1043.webstudenttracker.dao.StudentDbUtil;
import com.time1043.webstudenttracker.model.Clazz;
import com.time1043.webstudenttracker.model.Student;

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

@WebServlet("/student")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,      // 1 MB
        maxFileSize = 1024 * 1024 * 10,       // 10 MB
        maxRequestSize = 1024 * 1024 * 50     // 50 MB
)
public class StudentControllerServlet extends HttpServlet {
    private StudentDbUtil studentDbUtil;

    @Resource(name = "jdbc/web_student_tracker")
    private DataSource dataSource;

    @Override
    public void init() throws ServletException {
        super.init();

        try {
            studentDbUtil = new StudentDbUtil(dataSource);
        } catch (Exception exc) {
            throw new ServletException(exc);
        }
    }

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            String theCommand = request.getParameter("command");
            if (theCommand == null) theCommand = "LIST";

            switch (theCommand) {
                case "ADD_FORM":
                    showAddForm(request, response);
                    break;
                case "LOAD":
                    loadStudent(request, response);
                    break;
                case "DELETE":
                    deleteStudent(request, response);
                    break;
                case "DOWNLOAD":
                    downloadStudents(request, response);
                    break;
                case "LIST":
                default:
                    listStudents(request, response);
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
                    addStudent(request, response);
                    break;
                case "UPDATE":
                    updateStudent(request, response);
                    break;
                case "UPLOAD":
                    uploadStudents(request, response);
                    break;
            }
        } catch (Exception exc) {
            throw new ServletException(exc);
        }
    }

    private void listStudents(HttpServletRequest request, HttpServletResponse response) throws Exception {
        List<Student> students = studentDbUtil.getStudents();
        request.setAttribute("STUDENT_LIST", students);

        RequestDispatcher dispatcher = request.getRequestDispatcher("/student/list-students.jsp");
        dispatcher.forward(request, response);

    }

    private void showAddForm(HttpServletRequest request, HttpServletResponse response) throws Exception {
        // Get clazz list for dropdown selection
        List<Clazz> clazzes = studentDbUtil.getClazzes();
        request.setAttribute("CLAZZ_LIST", clazzes);

        RequestDispatcher dispatcher = request.getRequestDispatcher("/student/add-student-form.jsp");
        dispatcher.forward(request, response);
    }

    private void addStudent(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String fullname = request.getParameter("fullname");
        String email = request.getParameter("email");
        String clazzIdStr = request.getParameter("clazzId");
        int clazzId = (clazzIdStr != null && !clazzIdStr.isEmpty()) ? Integer.parseInt(clazzIdStr) : 0;

        Student theStudent = new Student(fullname, email, clazzId);
        studentDbUtil.addStudent(theStudent);

        listStudents(request, response);
    }

    private void loadStudent(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String theStudentId = request.getParameter("studentId");

        Student theStudent = studentDbUtil.getStudent(Integer.parseInt(theStudentId));
        request.setAttribute("THE_STUDENT", theStudent);

        // Get clazz list for dropdown selection
        List<Clazz> clazzes = studentDbUtil.getClazzes();
        request.setAttribute("CLAZZ_LIST", clazzes);

        RequestDispatcher dispatcher = request.getRequestDispatcher("/student/update-student-form.jsp");
        dispatcher.forward(request, response);
    }

    private void updateStudent(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String theStudentId = request.getParameter("studentId");
        String fullname = request.getParameter("fullname");
        String email = request.getParameter("email");
        String clazzIdStr = request.getParameter("clazzId");
        int clazzId = (clazzIdStr != null && !clazzIdStr.isEmpty()) ? Integer.parseInt(clazzIdStr) : 0;

        Student theStudent = new Student(Integer.parseInt(theStudentId), fullname, email, clazzId);
        studentDbUtil.updateStudent(theStudent);

        listStudents(request, response);
    }

    private void deleteStudent(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String theStudentId = request.getParameter("studentId");
        studentDbUtil.deleteStudent(Integer.parseInt(theStudentId));
        listStudents(request, response);
    }

    private void downloadStudents(HttpServletRequest request, HttpServletResponse response) throws Exception {
        List<Student> students = studentDbUtil.getStudents();

        response.setContentType("text/csv");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"students.csv\"");

        PrintWriter writer = response.getWriter();
        // CSV header
        writer.println("id,fullname,email,clazz_id,clazz_name");
        // CSV data
        for (Student student : students) {
            writer.println(student.getId() + "," + student.getFullname() + "," + student.getEmail() + ","
                    + student.getClazzId() + "," + (student.getClazzName() != null ? student.getClazzName() : ""));
        }
        writer.flush();
    }

    private void uploadStudents(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Part filePart = request.getPart("file");
        List<Student> students = new ArrayList<>();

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
                String fullname = parts[0].trim();
                String email = parts[1].trim();
                int clazzId = 0;
                if (parts.length >= 3 && !parts[2].trim().isEmpty()) {
                    clazzId = Integer.parseInt(parts[2].trim());
                }
                students.add(new Student(fullname, email, clazzId));
            }
        }
        reader.close();

        if (!students.isEmpty()) {
            studentDbUtil.addStudentsBatch(students);
        }

        request.setAttribute("UPLOAD_MESSAGE", "Successfully uploaded " + students.size() + " students.");
        listStudents(request, response);
    }
}
