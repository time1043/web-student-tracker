<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%--@elvariable id="COURSE_LIST" type="com.time1043.webstudenttracker.model.Course[]"--%>

<%@ include file="../common/i18n.jsp" %>

<html>
    <head>
        <title><fmt:message key="title.add_clazz"/></title>
        <link type="text/css" rel="stylesheet" href="../css/style.css">
        <link type="text/css" rel="stylesheet" href="../css/form-style.css">
    </head>

    <body>
        <%@ include file="../common/header-simple.jsp" %>

        <div id="container">
            <h3><fmt:message key="title.add_clazz"/></h3>
            <form action="/clazz" method="POST">
                <input type="hidden" name="command" value="ADD">

                <table>
                    <tbody>
                    <tr>
                        <td><label for="name"><fmt:message key="label.clazz_name"/>:</label></td>
                        <td><input type="text" id="name" name="name"/></td>
                    </tr>
                    <tr>
                        <td><label><fmt:message key="label.courses"/>:</label></td>
                        <td>
                            <div class="checkbox-group">
                                <c:forEach var="course" items="${COURSE_LIST}">
                                    <label>
                                        <input type="checkbox" name="courseIds" value="${course.id}"/>
                                        ${course.name}
                                    </label>
                                </c:forEach>
                            </div>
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
                <a href="/clazz"><fmt:message key="common.back_to_list"/></a>
            </p>
        </div>
    </body>
</html>
