<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%-- Header component with i18n support --%>
<div id="wrapper">
    <div id="header">
        <div class="header-top">
            <a href="/"><h2><fmt:message key="app.title"/></h2></a>
            <div class="user-info">
                <c:choose>
                    <c:when test="${not empty sessionScope.USER}">
                        <span><fmt:message key="common.welcome"/>, ${sessionScope.USER.fullname}
                            (<c:choose>
                                <c:when test="${sessionScope.USER_TYPE == 'student'}"><fmt:message key="role.student"/></c:when>
                                <c:when test="${sessionScope.USER_TYPE == 'teacher'}"><fmt:message key="role.teacher"/></c:when>
                            </c:choose>)
                        </span>
                        | <a href="/auth?command=LOGOUT"><fmt:message key="common.logout"/></a>
                    </c:when>
                    <c:otherwise>
                        <span><fmt:message key="common.guest"/></span> | <a href="/auth"><fmt:message key="common.login"/></a>
                    </c:otherwise>
                </c:choose>
                | <a href="?lang=en">en</a> | <a href="?lang=zh">zh</a> | <a href="?lang=ko">ko</a>
            </div>
        </div>
        <div class="nav-links">
            <a href="/student"><fmt:message key="nav.student"/></a> |
            <a href="/teacher"><fmt:message key="nav.teacher"/></a> |
            <a href="/course"><fmt:message key="nav.course"/></a> |
            <a href="/clazz"><fmt:message key="nav.clazz"/></a>
        </div>
    </div>
</div>
