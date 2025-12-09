<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%--@elvariable id="COURSE_LIST" type="com.time1043.webstudenttracker.model.Course[]"--%>
<%--@elvariable id="UPLOAD_MESSAGE" type="java.lang.String"--%>

<%@ include file="../common/i18n.jsp" %>

<html>
    <head>
        <title><fmt:message key="title.list_courses"/></title>
        <link rel="stylesheet" type="text/css" href="../css/style.css">
    </head>
    <body>
        <%@ include file="../common/header.jsp" %>

        <div id="container">
            <div id="content">
                <c:if test="${not empty UPLOAD_MESSAGE}">
                    <div class="message-success">${UPLOAD_MESSAGE}</div>
                </c:if>

                <input type="button" value="<fmt:message key="btn.add_course"/>" class="add-student-button"
                       onclick="window.location.href='/course?command=ADD_FORM'; return false;"/>
                <input type="button" value="<fmt:message key="btn.upload_csv"/>" class="add-student-button"
                       onclick="window.location.href='course/upload-course-form.jsp'; return false;"/>
                <input type="button" value="<fmt:message key="btn.download_csv"/>" class="add-student-button"
                       onclick="window.location.href='/course?command=DOWNLOAD'; return false;"/>

                <table>
                    <tr>
                        <th><fmt:message key="th.course_name"/></th>
                        <th><fmt:message key="th.teacher"/></th>
                        <th><fmt:message key="common.action"/></th>
                    </tr>
                    <c:forEach var="course" items="${COURSE_LIST}">
                        <c:url var="updateLink" value="">
                            <c:param name="command" value="LOAD"/>
                            <c:param name="courseId" value="${course.id}"/>
                        </c:url>
                        <c:url var="deleteLink" value="">
                            <c:param name="command" value="DELETE"/>
                            <c:param name="courseId" value="${course.id}"/>
                        </c:url>
                        <tr>
                            <td>${course.name}</td>
                            <td>${course.teacherName}</td>
                            <td>
                                <a href="${updateLink}"><fmt:message key="common.update"/></a> |
                                <a href="${deleteLink}" onclick="return ConfirmDeletion()"><fmt:message key="common.delete"/></a>
                            </td>
                        </tr>
                    </c:forEach>
                </table>
            </div>
        </div>

        <script>
            function ConfirmDeletion() {
                return confirm('<fmt:message key="confirm.delete_course"/>');
            }
        </script>
    </body>
</html>
