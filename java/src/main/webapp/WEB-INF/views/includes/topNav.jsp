<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<nav class="top-nav">
    <div class="nav-inner">

        <!-- Logo -->
        <a href="${pageContext.request.contextPath}/?action=home" class="nav-logo" title="Home">
            <img src="${pageContext.request.contextPath}/bird.svg" width="50" height="42" alt="">
            <span class="nav-brand">Twitter Clone</span>
        </a>

        <!-- Links -->
        <div class="nav-links">
            <a href="${pageContext.request.contextPath}/?action=home" class="nav-link">
                
                Home
            </a>

            <a href="${pageContext.request.contextPath}/?action=account" class="nav-link nav-profile">
                <span class="nav-avatar">${sessionScope.userInitial}</span>
                <span class="nav-username">@${sessionScope.username}</span>
            </a>

            <a href="${pageContext.request.contextPath}/?action=logout" class="nav-link nav-logout">
                
                Logout
            </a>
        </div>
    </div>
</nav>
