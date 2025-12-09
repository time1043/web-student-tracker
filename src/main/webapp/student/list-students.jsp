<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%--@elvariable id="STUDENT_LIST" type="com.time1043.webstudenttracker.model.Student[]"--%>
<%--@elvariable id="UPLOAD_MESSAGE" type="java.lang.String"--%>

<%@ include file="../common/i18n.jsp" %>

<html>
    <head>
        <title><fmt:message key="title.list_students"/></title>
        <link rel="stylesheet" type="text/css" href="../css/style.css">
    </head>
    <body>
        <%@ include file="../common/header.jsp" %>

        <div id="container">
            <div id="content">
                <c:if test="${not empty UPLOAD_MESSAGE}">
                    <div class="message-success">${UPLOAD_MESSAGE}</div>
                </c:if>

                <input type="button" value="<fmt:message key="btn.add_student"/>" class="add-student-button"
                       onclick="window.location.href='/student?command=ADD_FORM'; return false;"/>
                <input type="button" value="<fmt:message key="btn.upload_csv"/>" class="add-student-button"
                       onclick="window.location.href='student/upload-student-form.jsp'; return false;"/>
                <input type="button" value="<fmt:message key="btn.download_csv"/>" class="add-student-button"
                       onclick="window.location.href='/student?command=DOWNLOAD'; return false;"/>

                <table>
                    <tr>
                        <th><fmt:message key="th.fullname"/></th>
                        <th><fmt:message key="th.email"/></th>
                        <th><fmt:message key="th.clazz"/></th>
                        <th><fmt:message key="common.action"/></th>
                    </tr>
                    <c:forEach var="student" items="${STUDENT_LIST}">
                        <c:url var="updateLink" value="">
                            <c:param name="command" value="LOAD"/>
                            <c:param name="studentId" value="${student.id}"/>
                        </c:url>
                        <c:url var="deleteLink" value="">
                            <c:param name="command" value="DELETE"/>
                            <c:param name="studentId" value="${student.id}"/>
                        </c:url>
                        <tr>
                            <td>${student.fullname}</td>
                            <td>${student.email}</td>
                            <td>${student.clazzName}</td>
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
                return confirm('<fmt:message key="confirm.delete_student"/>');
            }
        </script>
    </body>
</html>
