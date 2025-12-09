package com.time1043.webstudenttracker.filter;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@WebFilter(urlPatterns = "/*", dispatcherTypes = {DispatcherType.REQUEST, DispatcherType.FORWARD})
public class AuthFilter implements Filter {

    // Whitelist paths (fully public, no auth required)
    private static final List<String> WHITE_LIST = Arrays.asList(
            "/", "/index.jsp",
            "/auth", "/auth/",
            "/css/", "/js/", "/images/"
    );

    // Paths that allow public LIST access (read-only without login)
    private static final List<String> PUBLIC_LIST_PATHS = Arrays.asList(
            "/teacher", "/course"
    );

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String requestURI = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();
        String path = requestURI.substring(contextPath.length());
        String command = httpRequest.getParameter("command");

        // Debug log (remove in production)
        System.out.println("[AuthFilter] requestURI=" + requestURI + ", contextPath=" + contextPath + ", path=" + path + ", command=" + command);

        // Allow FORWARD requests (internal server forwards already passed initial REQUEST check)
        if (httpRequest.getDispatcherType() == DispatcherType.FORWARD) {
            chain.doFilter(request, response);
            return;
        }

        // Check if path is in whitelist (fully public)
        if (isWhiteListed(path)) {
            chain.doFilter(request, response);
            return;
        }

        // Check if path allows public LIST access
        if (isPublicListAllowed(path, httpRequest)) {
            chain.doFilter(request, response);
            return;
        }

        // Check if user is logged in
        HttpSession session = httpRequest.getSession(false);
        if (session != null && session.getAttribute("USER") != null) {
            chain.doFilter(request, response);
            return;
        }

        // Not logged in, redirect to login page
        httpResponse.sendRedirect(contextPath + "/auth");
    }

    private boolean isWhiteListed(String path) {
        for (String whitePath : WHITE_LIST) {
            // Use exact match for root path, startsWith for others
            if (whitePath.equals("/") || whitePath.equals("/index.jsp")) {
                if (path.equals(whitePath)) return true;
            } else {
                if (path.startsWith(whitePath)) return true;
            }
        }
        return false;
    }

    private boolean isPublicListAllowed(String path, HttpServletRequest request) {
        for (String publicPath : PUBLIC_LIST_PATHS) {
            if (path.equals(publicPath) || path.equals(publicPath + "/")) {
                String command = request.getParameter("command");
                // Allow access only if command is LIST or null (default is LIST)
                return command == null || command.equals("LIST");
            }
        }
        return false;
    }

    @Override
    public void destroy() {
    }
}
