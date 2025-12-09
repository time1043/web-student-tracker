<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%--@elvariable id="THE_STUDENT" type="com.time1043.webstudenttracker.model.Student"--%>
<%--@elvariable id="CLAZZ_LIST" type="com.time1043.webstudenttracker.model.Clazz[]"--%>

<%@ include file="../common/i18n.jsp" %>

<html>
    <head>
        <title><fmt:message key="title.update_student"/></title>
        <link type="text/css" rel="stylesheet" href="../css/style.css">
        <link type="text/css" rel="stylesheet" href="../css/form-style.css">
    </head>

    <body>
        <%@ include file="../common/header-simple.jsp" %>

        <div id="container">
            <h3><fmt:message key="title.update_student"/></h3>
            <form action="/student" method="POST">
                <input type="hidden" name="command" value="UPDATE">
                <input type="hidden" name="studentId" value="${THE_STUDENT.id}">

                <table>
                    <tbody>
                    <tr>
                        <td><label for="fullname"><fmt:message key="label.fullname"/>:</label></td>
                        <td><input type="text" id="fullname" name="fullname" value="${THE_STUDENT.fullname}"/></td>
                    </tr>
                    <tr>
                        <td><label for="email"><fmt:message key="label.email"/>:</label></td>
                        <td><input type="text" id="email" name="email" value="${THE_STUDENT.email}"/></td>
                    </tr>
                    <tr>
                        <td><label for="clazzId"><fmt:message key="label.clazz"/>:</label></td>
                        <td>
                            <select id="clazzId" name="clazzId">
                                <option value="">--</option>
                                <c:forEach var="clazz" items="${CLAZZ_LIST}">
                                    <option value="${clazz.id}"
                                            <c:if test="${clazz.id == THE_STUDENT.clazzId}">selected</c:if>>
                                        ${clazz.name}
                                    </option>
                                </c:forEach>
                            </select>
                        </td>
                    </tr>
                    <tr>
                        <td><label></label></td>
                        <td><input type="submit" value="<fmt:message key="common.save"/>" class="save"/></td>
                    </tr>
                    </tbody>
                </table>
            </form>

            <div style="clear: both;"></div>
            <p>
                <a href="/student"><fmt:message key="common.back_to_list"/></a>
            </p>
        </div>
    </body>
</html>
