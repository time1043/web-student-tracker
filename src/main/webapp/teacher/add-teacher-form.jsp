<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<%@ include file="../common/i18n.jsp" %>

<html>
    <head>
        <title><fmt:message key="title.add_teacher"/></title>
        <link type="text/css" rel="stylesheet" href="../css/style.css">
        <link type="text/css" rel="stylesheet" href="../css/form-style.css">
    </head>

    <body>
        <%@ include file="../common/header-simple.jsp" %>

        <div id="container">
            <h3><fmt:message key="title.add_teacher"/></h3>
            <form action="/teacher" method="POST">
                <input type="hidden" name="command" value="ADD">

                <table>
                    <tbody>
                    <tr>
                        <td><label for="fullname"><fmt:message key="label.fullname"/>:</label></td>
                        <td><input type="text" id="fullname" name="fullname"/></td>
                    </tr>
                    <tr>
                        <td><label for="email"><fmt:message key="label.email"/>:</label></td>
                        <td><input type="text" id="email" name="email"/></td>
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
                <a href="/teacher"><fmt:message key="common.back_to_list"/></a>
            </p>
        </div>
    </body>
</html>
