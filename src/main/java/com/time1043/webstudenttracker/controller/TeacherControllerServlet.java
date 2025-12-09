package com.time1043.webstudenttracker.controller;

import com.time1043.webstudenttracker.dao.TeacherDbUtil;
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

@WebServlet("/teacher")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,      // 1 MB
        maxFileSize = 1024 * 1024 * 10,       // 10 MB
        maxRequestSize = 1024 * 1024 * 50     // 50 MB
)
public class TeacherControllerServlet extends HttpServlet {
    private TeacherDbUtil teacherDbUtil;

    @Resource(name = "jdbc/web_student_tracker")
    private DataSource dataSource;

    @Override
    public void init() throws ServletException {
        super.init();

        try {
            teacherDbUtil = new TeacherDbUtil(dataSource);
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
                    loadTeacher(request, response);
                    break;
                case "DELETE":
                    deleteTeacher(request, response);
                    break;
                case "DOWNLOAD":
                    downloadTeachers(request, response);
                    break;
                case "LIST":
                default:
                    listTeachers(request, response);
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
                    addTeacher(request, response);
                    break;
                case "UPDATE":
                    updateTeacher(request, response);
                    break;
                case "UPLOAD":
                    uploadTeachers(request, response);
                    break;
            }
        } catch (Exception exc) {
            throw new ServletException(exc);
        }
    }

    private void listTeachers(HttpServletRequest request, HttpServletResponse response) throws Exception {
        List<Teacher> teachers = teacherDbUtil.getTeachers();
        request.setAttribute("TEACHER_LIST", teachers);

        RequestDispatcher dispatcher = request.getRequestDispatcher("/teacher/list-teachers.jsp");
        dispatcher.forward(request, response);

    }

    private void addTeacher(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String fullname = request.getParameter("fullname");
        String email = request.getParameter("email");

        Teacher theTeacher = new Teacher(fullname, email);
        teacherDbUtil.addTeacher(theTeacher);

        listTeachers(request, response);
    }

    private void loadTeacher(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String theTeacherId = request.getParameter("teacherId");

        Teacher theTeacher = teacherDbUtil.getTeacher(Integer.parseInt(theTeacherId));
        request.setAttribute("THE_TEACHER", theTeacher);

        RequestDispatcher dispatcher = request.getRequestDispatcher("/teacher/update-teacher-form.jsp");
        dispatcher.forward(request, response);
    }

    private void updateTeacher(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String theTeacherId = request.getParameter("teacherId");
        String fullname = request.getParameter("fullname");
        String email = request.getParameter("email");

        Teacher theTeacher = new Teacher(Integer.parseInt(theTeacherId), fullname, email);
        teacherDbUtil.updateTeacher(theTeacher);

        listTeachers(request, response);
    }

    private void deleteTeacher(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String theTeacherId = request.getParameter("teacherId");
        teacherDbUtil.deleteTeacher(Integer.parseInt(theTeacherId));
        listTeachers(request, response);
    }

    private void downloadTeachers(HttpServletRequest request, HttpServletResponse response) throws Exception {
        List<Teacher> teachers = teacherDbUtil.getTeachers();

        response.setContentType("text/csv");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"teachers.csv\"");

        PrintWriter writer = response.getWriter();
        // CSV header
        writer.println("id,fullname,email");
        // CSV data
        for (Teacher teacher : teachers) {
            writer.println(teacher.getId() + "," + teacher.getFullname() + "," + teacher.getEmail());
        }
        writer.flush();
    }

    private void uploadTeachers(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Part filePart = request.getPart("file");
        List<Teacher> teachers = new ArrayList<>();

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
                teachers.add(new Teacher(fullname, email));
            }
        }
        reader.close();

        if (!teachers.isEmpty()) {
            teacherDbUtil.addTeachersBatch(teachers);
        }

        request.setAttribute("UPLOAD_MESSAGE", "Successfully uploaded " + teachers.size() + " teachers.");
        listTeachers(request, response);
    }
}
