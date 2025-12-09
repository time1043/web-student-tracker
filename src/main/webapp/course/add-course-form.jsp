<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%--@elvariable id="TEACHER_LIST" type="com.time1043.webstudenttracker.model.Teacher[]"--%>

<%@ include file="../common/i18n.jsp" %>

<html>
    <head>
        <title><fmt:message key="title.add_course"/></title>
        <link type="text/css" rel="stylesheet" href="../css/style.css">
        <link type="text/css" rel="stylesheet" href="../css/form-style.css">
    </head>

    <body>
        <%@ include file="../common/header-simple.jsp" %>

        <div id="container">
            <h3><fmt:message key="title.add_course"/></h3>
            <form action="/course" method="POST">
                <input type="hidden" name="command" value="ADD">

                <table>
                    <tbody>
                    <tr>
                        <td><label for="name"><fmt:message key="label.course_name"/>:</label></td>
                        <td><input type="text" id="name" name="name"/></td>
                    </tr>
                    <tr>
                        <td><label for="teacherId"><fmt:message key="label.teacher"/>:</label></td>
                        <td>
                            <select id="teacherId" name="teacherId">
                                <c:forEach var="teacher" items="${TEACHER_LIST}">
                                    <option value="${teacher.id}">${teacher.fullname}</option>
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
                <a href="/course"><fmt:message key="common.back_to_list"/></a>
            </p>
        </div>
    </body>
</html>
