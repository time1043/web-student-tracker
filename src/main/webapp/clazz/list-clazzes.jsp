<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%--@elvariable id="CLAZZ_LIST" type="com.time1043.webstudenttracker.model.Clazz[]"--%>
<%--@elvariable id="UPLOAD_MESSAGE" type="java.lang.String"--%>

<%@ include file="../common/i18n.jsp" %>

<html>
    <head>
        <title><fmt:message key="title.list_clazzes"/></title>
        <link rel="stylesheet" type="text/css" href="../css/style.css">
    </head>
    <body>
        <%@ include file="../common/header.jsp" %>

        <div id="container">
            <div id="content">
                <c:if test="${not empty UPLOAD_MESSAGE}">
                    <div class="message-success">${UPLOAD_MESSAGE}</div>
                </c:if>

                <input type="button" value="<fmt:message key="btn.add_clazz"/>" class="add-student-button"
                       onclick="window.location.href='/clazz?command=ADD_FORM'; return false;"/>
                <input type="button" value="<fmt:message key="btn.upload_csv"/>" class="add-student-button"
                       onclick="window.location.href='clazz/upload-clazz-form.jsp'; return false;"/>
                <input type="button" value="<fmt:message key="btn.download_csv"/>" class="add-student-button"
                       onclick="window.location.href='/clazz?command=DOWNLOAD'; return false;"/>

                <table>
                    <tr>
                        <th><fmt:message key="th.clazz_name"/></th>
                        <th><fmt:message key="th.courses"/></th>
                        <th><fmt:message key="common.action"/></th>
                    </tr>
                    <c:forEach var="clazz" items="${CLAZZ_LIST}">
                        <c:url var="updateLink" value="">
                            <c:param name="command" value="LOAD"/>
                            <c:param name="clazzId" value="${clazz.id}"/>
                        </c:url>
                        <c:url var="deleteLink" value="">
                            <c:param name="command" value="DELETE"/>
                            <c:param name="clazzId" value="${clazz.id}"/>
                        </c:url>
                        <tr>
                            <td>${clazz.name}</td>
                            <td>${clazz.courseNames}</td>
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
                return confirm('<fmt:message key="confirm.delete_clazz"/>');
            }
        </script>
    </body>
</html>
