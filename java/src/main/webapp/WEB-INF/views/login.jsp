<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>TwitterClone</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/style.css">
</head>
<body class="auth-page">

<div class="auth-hero">
    <svg viewBox="0 0 24 24" width="72" height="72" fill="white">
        <path d="M18.244 2.25h3.308l-7.227 8.26 8.502 11.24H16.17l-4.714-6.231-5.401 6.231H2.744l7.73-8.835L1.254 2.25H8.08l4.713 6.231zm-1.161 17.52h1.833L7.084 4.126H5.117z"/>
    </svg>
    <h1>Happening now</h1>
    <p>Join TwitterClone today.</p>
</div>

<div class="auth-card">

    <!-- Tab switcher -->
    <div class="auth-tabs">
        <button id="tab-login-btn"
                class="auth-tab-btn <c:if test="${activeTab ne 'register'}">active</c:if>"
                onclick="switchTab('login')">Sign in</button>
        <button id="tab-register-btn"
                class="auth-tab-btn <c:if test="${activeTab eq 'register'}">active</c:if>"
                onclick="switchTab('register')">Create account</button>
    </div>

    <!-- ── LOGIN ──────────────────────────────────────────────── -->
    <div id="tab-login" class="auth-form-wrap"
         style="<c:choose><c:when test="${activeTab eq 'register'}">display:none</c:when><c:otherwise>display:block</c:otherwise></c:choose>">

        <h2>Sign in to TwitterClone</h2>

        <c:if test="${not empty loginError}">
            <div class="alert alert-error">${loginError}</div>
        </c:if>
        <c:if test="${not empty registerSuccess}">
            <div class="alert alert-success">${registerSuccess}</div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/" novalidate>
            <input type="hidden" name="action" value="login">
            <div class="field">
                <input type="text" name="identifier" class="form-input"
                       placeholder="Username or email address" required autofocus>
            </div>
            <div class="field">
                <input type="password" name="password" class="form-input"
                       placeholder="Password" required>
            </div>
            <button type="submit" class="btn btn-primary btn-block">Sign in</button>
        </form>

        <p class="auth-switch">
            Don't have an account?
            <a href="#" onclick="switchTab('register')">Create one</a>
        </p>
    </div>

    <!-- ── REGISTER ───────────────────────────────────────────── -->
    <div id="tab-register" class="auth-form-wrap"
         style="<c:choose><c:when test="${activeTab eq 'register'}">display:block</c:when><c:otherwise>display:none</c:otherwise></c:choose>">

        <h2>Create your account</h2>

        <c:if test="${not empty registerError}">
            <div class="alert alert-error">${registerError}</div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/" novalidate>
            <input type="hidden" name="action" value="register">
            <div class="field">
                <input type="text" name="username" class="form-input"
                       placeholder="Username (required)" required maxlength="50">
            </div>
            <div class="field">
                <input type="email" name="email" class="form-input"
                       placeholder="Email address (required)" required maxlength="100">
            </div>
            <div class="field">
                <input type="text" name="displayName" class="form-input"
                       placeholder="Display name (optional)" maxlength="100">
            </div>
            <div class="field">
                <input type="password" name="password" class="form-input"
                       placeholder="Password (required)" required minlength="6">
            </div>
            <div class="field">
                <textarea name="bio" class="form-input form-textarea"
                          placeholder="Short bio (optional)" maxlength="160"></textarea>
            </div>
            <button type="submit" class="btn btn-primary btn-block">Create account</button>
        </form>

        <p class="auth-switch">
            Already have an account?
            <a href="#" onclick="switchTab('login')">Sign in</a>
        </p>
    </div>

</div><!-- .auth-card -->

<script>
function switchTab(tab) {
    document.getElementById('tab-login').style.display    = tab === 'login'    ? 'block' : 'none';
    document.getElementById('tab-register').style.display = tab === 'register' ? 'block' : 'none';
    document.getElementById('tab-login-btn').classList.toggle('active',    tab === 'login');
    document.getElementById('tab-register-btn').classList.toggle('active', tab === 'register');
}
</script>
</body>
</html>
