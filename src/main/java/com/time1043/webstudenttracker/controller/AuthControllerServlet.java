package com.time1043.webstudenttracker.controller;

import com.time1043.webstudenttracker.dao.StudentDbUtil;
import com.time1043.webstudenttracker.dao.TeacherDbUtil;
import com.time1043.webstudenttracker.model.Student;
import com.time1043.webstudenttracker.model.Teacher;

import javax.annotation.Resource;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.sql.DataSource;
import java.io.IOException;

@WebServlet("/auth")
public class AuthControllerServlet extends HttpServlet {
    private StudentDbUtil studentDbUtil;
    private TeacherDbUtil teacherDbUtil;

    @Resource(name = "jdbc/web_student_tracker")
    private DataSource dataSource;

    @Override
    public void init() throws ServletException {
        super.init();

        try {
            studentDbUtil = new StudentDbUtil(dataSource);
            teacherDbUtil = new TeacherDbUtil(dataSource);
        } catch (Exception exc) {
            throw new ServletException(exc);
        }
    }

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            String theCommand = request.getParameter("command");
            if (theCommand == null) theCommand = "LOGIN_PAGE";

            switch (theCommand) {
                case "REGISTER_PAGE":
                    showRegisterPage(request, response);
                    break;
                case "LOGOUT":
                    logout(request, response);
                    break;
                case "LOGIN_PAGE":
                default:
                    showLoginPage(request, response);
            }

        } catch (Exception exc) {
            throw new ServletException(exc);
        }
    }

    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            String theCommand = request.getParameter("command");
            switch (theCommand) {
                case "LOGIN":
                    login(request, response);
                    break;
                case "REGISTER":
                    register(request, response);
                    break;
            }
        } catch (Exception exc) {
            throw new ServletException(exc);
        }
    }

    private void showLoginPage(HttpServletRequest request, HttpServletResponse response) throws Exception {
        RequestDispatcher dispatcher = request.getRequestDispatcher("/auth/login.jsp");
        dispatcher.forward(request, response);
    }

    private void showRegisterPage(HttpServletRequest request, HttpServletResponse response) throws Exception {
        RequestDispatcher dispatcher = request.getRequestDispatcher("/auth/register.jsp");
        dispatcher.forward(request, response);
    }

    private void login(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String userType = request.getParameter("userType");

        HttpSession session = request.getSession();

        if ("student".equals(userType)) {
            Student student = studentDbUtil.login(email, password);
            if (student != null) {
                session.setAttribute("USER", student);
                session.setAttribute("USER_TYPE", "student");
                response.sendRedirect("/student");
                return;
            }
        } else if ("teacher".equals(userType)) {
            Teacher teacher = teacherDbUtil.login(email, password);
            if (teacher != null) {
                session.setAttribute("USER", teacher);
                session.setAttribute("USER_TYPE", "teacher");
                response.sendRedirect("/teacher");
                return;
            }
        }

        // login failed
        request.setAttribute("ERROR_MESSAGE", "Invalid email or password.");
        showLoginPage(request, response);
    }

    private void register(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String fullname = request.getParameter("fullname");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String userType = request.getParameter("userType");

        if ("student".equals(userType)) {
            // check if email exists
            if (studentDbUtil.isEmailExists(email)) {
                request.setAttribute("ERROR_MESSAGE", "Email already exists.");
                showRegisterPage(request, response);
                return;
            }
            Student student = new Student(fullname, email, password);
            studentDbUtil.register(student);
        } else if ("teacher".equals(userType)) {
            // check if email exists
            if (teacherDbUtil.isEmailExists(email)) {
                request.setAttribute("ERROR_MESSAGE", "Email already exists.");
                showRegisterPage(request, response);
                return;
            }
            Teacher teacher = new Teacher(fullname, email, password);
            teacherDbUtil.register(teacher);
        }

        request.setAttribute("SUCCESS_MESSAGE", "Registration successful. Please login.");
        showLoginPage(request, response);
    }

    private void logout(HttpServletRequest request, HttpServletResponse response) throws Exception {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        response.sendRedirect("/auth");
    }
}
