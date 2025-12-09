<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%-- i18n setup --%>
<c:set var="lang" value="${not empty param.lang ? param.lang : (not empty sessionScope.lang ? sessionScope.lang : 'en')}" scope="session"/>
<fmt:setLocale value="${lang == 'zh' ? 'zh_CN' : (lang == 'ko' ? 'ko_KR' : 'en')}"/>
<fmt:setBundle basename="i18n.messages"/>
