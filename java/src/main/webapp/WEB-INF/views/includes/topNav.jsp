<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<nav class="top-nav">
    <div class="nav-inner">

        <!-- Logo -->
        <a href="${pageContext.request.contextPath}/?action=home" class="nav-logo" title="Home">
            <svg viewBox="0 0 24 24" width="26" height="26" fill="currentColor">
                <path d="M18.244 2.25h3.308l-7.227 8.26 8.502 11.24H16.17l-4.714-6.231-5.401 6.231H2.744l7.73-8.835L1.254 2.25H8.08l4.713 6.231zm-1.161 17.52h1.833L7.084 4.126H5.117z"/>
            </svg>
            <span class="nav-brand">TwitterClone</span>
        </a>

        <!-- Links -->
        <div class="nav-links">
            <a href="${pageContext.request.contextPath}/?action=home" class="nav-link">
                <svg viewBox="0 0 24 24" width="20" height="20" fill="currentColor">
                    <path d="M12 1.696L.622 8.807l1.06 1.696L3 9.679V19.5C3 20.881 4.119 22 5.5 22h13c1.381 0 2.5-1.119 2.5-2.5V9.679l1.318.824 1.06-1.696L12 1.696zM12 16.5c-1.933 0-3.5-1.567-3.5-3.5s1.567-3.5 3.5-3.5 3.5 1.567 3.5 3.5-1.567 3.5-3.5 3.5z"/>
                </svg>
                Home
            </a>

            <a href="${pageContext.request.contextPath}/?action=account" class="nav-link nav-profile">
                <span class="nav-avatar">${sessionScope.userInitial}</span>
                <span class="nav-username">@${sessionScope.username}</span>
            </a>

            <a href="${pageContext.request.contextPath}/?action=logout" class="nav-link nav-logout">
                <svg viewBox="0 0 24 24" width="20" height="20" fill="currentColor">
                    <path d="M15 3H7c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h8v-2H7V5h8V3zm4.618 9L16 8.382l-1.396 1.396L16.22 11.5H9v2h7.22l-1.617 1.72L16 16.618 19.618 13z"/>
                </svg>
                Logout
            </a>
        </div>
    </div>
</nav>
