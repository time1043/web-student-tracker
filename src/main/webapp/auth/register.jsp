<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<%@ include file="../common/i18n.jsp" %>

<html>
    <head>
        <title><fmt:message key="auth.register"/></title>
        <link type="text/css" rel="stylesheet" href="../css/style.css">
        <link type="text/css" rel="stylesheet" href="../css/form-style.css">
    </head>

    <body>
        <%@ include file="../common/header-simple.jsp" %>

        <div id="container">
            <h3><fmt:message key="auth.register"/></h3>

            <c:if test="${not empty ERROR_MESSAGE}">
                <div class="message-error">${ERROR_MESSAGE}</div>
            </c:if>

            <form action="/auth" method="POST">
                <input type="hidden" name="command" value="REGISTER">

                <table>
                    <tbody>
                    <tr>
                        <td><label for="userType"><fmt:message key="label.user_type"/>:</label></td>
                        <td>
                            <select id="userType" name="userType">
                                <option value="student"><fmt:message key="role.student"/></option>
                                <option value="teacher"><fmt:message key="role.teacher"/></option>
                            </select>
                        </td>
                    </tr>
                    <tr>
                        <td><label for="fullname"><fmt:message key="label.fullname"/>:</label></td>
                        <td><input type="text" id="fullname" name="fullname"/></td>
                    </tr>
                    <tr>
                        <td><label for="email"><fmt:message key="label.email"/>:</label></td>
                        <td><input type="text" id="email" name="email"/></td>
                    </tr>
                    <tr>
                        <td><label for="password"><fmt:message key="label.password"/>:</label></td>
                        <td><input type="password" id="password" name="password"/></td>
                    </tr>
                    <tr>
                        <td><label></label></td>
                        <td><input type="submit" value="<fmt:message key="auth.register"/>" class="save"/></td>
                    </tr>
                    </tbody>
                </table>
            </form>

            <div style="clear: both;"></div>
            <p>
                <fmt:message key="auth.has_account"/> <a href="/auth"><fmt:message key="auth.login_link"/></a>
            </p>
        </div>
    </body>
</html>
