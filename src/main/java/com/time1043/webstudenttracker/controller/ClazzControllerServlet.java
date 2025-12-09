package com.time1043.webstudenttracker.controller;

import com.time1043.webstudenttracker.dao.ClazzDbUtil;
import com.time1043.webstudenttracker.model.Clazz;
import com.time1043.webstudenttracker.model.Course;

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

@WebServlet("/clazz")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,      // 1 MB
        maxFileSize = 1024 * 1024 * 10,       // 10 MB
        maxRequestSize = 1024 * 1024 * 50     // 50 MB
)
public class ClazzControllerServlet extends HttpServlet {
    private ClazzDbUtil clazzDbUtil;

    @Resource(name = "jdbc/web_student_tracker")
    private DataSource dataSource;

    @Override
    public void init() throws ServletException {
        super.init();

        try {
            clazzDbUtil = new ClazzDbUtil(dataSource);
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
                    loadClazz(request, response);
                    break;
                case "DELETE":
                    deleteClazz(request, response);
                    break;
                case "ADD_FORM":
                    showAddForm(request, response);
                    break;
                case "DOWNLOAD":
                    downloadClazzes(request, response);
                    break;
                case "LIST":
                default:
                    listClazzes(request, response);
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
                    addClazz(request, response);
                    break;
                case "UPDATE":
                    updateClazz(request, response);
                    break;
                case "UPLOAD":
                    uploadClazzes(request, response);
                    break;
            }
        } catch (Exception exc) {
            throw new ServletException(exc);
        }
    }

    private void listClazzes(HttpServletRequest request, HttpServletResponse response) throws Exception {
        List<Clazz> clazzes = clazzDbUtil.getClazzes();
        request.setAttribute("CLAZZ_LIST", clazzes);

        RequestDispatcher dispatcher = request.getRequestDispatcher("/clazz/list-clazzes.jsp");
        dispatcher.forward(request, response);

    }

    private void showAddForm(HttpServletRequest request, HttpServletResponse response) throws Exception {
        // Get course list for multi-select
        List<Course> courses = clazzDbUtil.getCourses();
        request.setAttribute("COURSE_LIST", courses);

        RequestDispatcher dispatcher = request.getRequestDispatcher("/clazz/add-clazz-form.jsp");
        dispatcher.forward(request, response);
    }

    private void addClazz(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String name = request.getParameter("name");
        String[] courseIds = request.getParameterValues("courseIds");

        Clazz theClazz = new Clazz(name);
        if (courseIds != null) {
            for (String courseId : courseIds) {
                Course course = new Course();
                course.setId(Integer.parseInt(courseId));
                theClazz.getCourses().add(course);
            }
        }
        clazzDbUtil.addClazz(theClazz);

        listClazzes(request, response);
    }

    private void loadClazz(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String theClazzId = request.getParameter("clazzId");

        Clazz theClazz = clazzDbUtil.getClazz(Integer.parseInt(theClazzId));
        request.setAttribute("THE_CLAZZ", theClazz);

        // Get course list for multi-select
        List<Course> courses = clazzDbUtil.getCourses();
        request.setAttribute("COURSE_LIST", courses);

        RequestDispatcher dispatcher = request.getRequestDispatcher("/clazz/update-clazz-form.jsp");
        dispatcher.forward(request, response);
    }

    private void updateClazz(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String theClazzId = request.getParameter("clazzId");
        String name = request.getParameter("name");
        String[] courseIds = request.getParameterValues("courseIds");

        Clazz theClazz = new Clazz(Integer.parseInt(theClazzId), name);
        if (courseIds != null) {
            for (String courseId : courseIds) {
                Course course = new Course();
                course.setId(Integer.parseInt(courseId));
                theClazz.getCourses().add(course);
            }
        }
        clazzDbUtil.updateClazz(theClazz);

        listClazzes(request, response);
    }

    private void deleteClazz(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String theClazzId = request.getParameter("clazzId");
        clazzDbUtil.deleteClazz(Integer.parseInt(theClazzId));
        listClazzes(request, response);
    }

    private void downloadClazzes(HttpServletRequest request, HttpServletResponse response) throws Exception {
        List<Clazz> clazzes = clazzDbUtil.getClazzes();

        response.setContentType("text/csv");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"clazzes.csv\"");

        PrintWriter writer = response.getWriter();
        // CSV header
        writer.println("id,name,courses");
        // CSV data
        for (Clazz clazz : clazzes) {
            writer.println(clazz.getId() + "," + clazz.getName() + ",\"" + clazz.getCourseNames() + "\"");
        }
        writer.flush();
    }

    private void uploadClazzes(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Part filePart = request.getPart("file");
        List<Clazz> clazzes = new ArrayList<>();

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
            if (parts.length >= 1) {
                String name = parts[0].trim();
                clazzes.add(new Clazz(name));
            }
        }
        reader.close();

        if (!clazzes.isEmpty()) {
            clazzDbUtil.addClazzesBatch(clazzes);
        }

        request.setAttribute("UPLOAD_MESSAGE", "Successfully uploaded " + clazzes.size() + " clazzes.");
        listClazzes(request, response);
    }
}
