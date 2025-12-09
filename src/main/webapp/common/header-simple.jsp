<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%-- Simple header for auth/form pages without nav links --%>
<div id="wrapper">
    <div id="header">
        <div class="header-top">
            <a href="/"><h2><fmt:message key="app.title"/></h2></a>
            <div class="user-info">
                <span><fmt:message key="common.guest"/></span>
                | <a href="?lang=en">en</a> | <a href="?lang=zh">zh</a> | <a href="?lang=ko">ko</a>
            </div>
        </div>
    </div>
</div>
