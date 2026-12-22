<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"  %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <c:choose>
        <c:when test="${not empty profileUser}">
            <title>${profileUser.displayName} (@${profileUser.username}) / TwitterClone</title>
        </c:when>
        <c:otherwise><title>Profile / TwitterClone</title></c:otherwise>
    </c:choose>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/style.css?v=2">
</head>
<body>

<jsp:include page="includes/topNav.jsp"/>

<div class="layout">
    <main class="feed-col">

        <c:choose>
            <%-- ── User not found ── --%>
            <c:when test="${not empty error}">
                <div class="section-header">
                    <a href="${pageContext.request.contextPath}/?action=home" class="back-btn">
                        <svg viewBox="0 0 24 24" width="20" height="20" fill="currentColor">
                            <path d="M7.414 13l5.043 5.04-1.414 1.42L3.586 12l7.457-7.46 1.414 1.42L7.414 11H21v2H7.414z"/>
                        </svg>
                    </a>
                    <h2>Profile</h2>
                </div>
                <div class="empty-state">
                    <p>${error}</p>
                </div>
            </c:when>

            <%-- ── Valid profile ── --%>
            <c:otherwise>

                <!-- Back + name header -->
                <div class="section-header with-back">
                    <a href="${pageContext.request.contextPath}/?action=home" class="back-btn" title="Back">
                        <svg viewBox="0 0 24 24" width="20" height="20" fill="currentColor">
                            <path d="M7.414 13l5.043 5.04-1.414 1.42L3.586 12l7.457-7.46 1.414 1.42L7.414 11H21v2H7.414z"/>
                        </svg>
                    </a>
                    <div>
                        <h2>${profileUser.displayName}</h2>
                    </div>
                </div>

                <!-- Banner -->
                <div class="profile-banner"></div>

                <!-- Avatar + follow button -->
                <div class="profile-header">
                    <span class="avatar avatar-lg">${profileUser.initial}</span>
                    <div class="profile-actions">
                        <c:choose>
                            <c:when test="${isFollowing}">
                                <form method="post" action="${pageContext.request.contextPath}/">
                                    <input type="hidden" name="action"   value="unfollow">
                                    <input type="hidden" name="username" value="${profileUser.username}">
                                    <button type="submit" class="btn btn-outline-dark following-btn"
                                            onmouseover="this.textContent='Unfollow'"
                                            onmouseout="this.textContent='Following'">Following</button>
                                </form>
                            </c:when>
                            <c:otherwise>
                                <form method="post" action="${pageContext.request.contextPath}/">
                                    <input type="hidden" name="action"   value="follow">
                                    <input type="hidden" name="username" value="${profileUser.username}">
                                    <button type="submit" class="btn btn-dark">Follow</button>
                                </form>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>

                <!-- Info -->
                <div class="profile-info">
                    <h3 class="profile-display-name">${profileUser.displayName}</h3>
                    <p class="screen-name">@${profileUser.username}</p>
                    <c:if test="${not empty profileUser.bio}">
                        <p class="profile-bio"><c:out value="${profileUser.bio}"/></p>
                    </c:if>
                    <div class="profile-stats">
                        <span class="stat-link">
                            <strong>${followingCount}</strong> <span class="muted">Following</span>
                        </span>
                        <span class="stat-link">
                            <strong>${followerCount}</strong> <span class="muted">Followers</span>
                        </span>
                    </div>
                </div>

                <!-- Tweets -->
                <div class="section-divider"></div>

                <c:choose>
                    <c:when test="${empty tweets}">
                        <div class="empty-state">
                            <p>@${profileUser.username} hasn't tweeted yet.</p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="tweet" items="${tweets}">
                            <article class="tweet-card">
                                <span class="avatar">${tweet.initial}</span>
                                <div class="tweet-body">
                                    <div class="tweet-meta">
                                        <span class="display-name">${tweet.displayName}</span>
                                        <span class="screen-name">@${tweet.username}</span>
                                        <span class="dot">·</span>
                                        <span class="tweet-date">
                                            <fmt:formatDate value="${tweet.createdAt}" pattern="MMM d, yyyy"/>
                                        </span>
                                    </div>
                                    <p class="tweet-text"><c:out value="${tweet.content}"/></p>
                                    <c:if test="${not empty tweet.imagePath}">
                                        <img src="${pageContext.request.contextPath}/${tweet.imagePath}"
                                             alt="Tweet image" class="tweet-img">
                                    </c:if>
                                    <div class="tweet-actions">
                                        <form method="post" action="${pageContext.request.contextPath}/" class="like-form">
                                            <input type="hidden" name="action"   value="likeTweet">
                                            <input type="hidden" name="tweetId"  value="${tweet.tweetId}">
                                            <input type="hidden" name="redirect" value="profile">
                                            <input type="hidden" name="username" value="${profileUser.username}">
                                            <button type="submit" class="icon-btn like-btn" title="Like">
                                                <svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor">
                                                    <path d="M16.697 5.5c-1.222-.06-2.679.51-3.89 2.16l-.805 1.09-.806-1.09C9.984 6.01 8.526 5.44 7.304 5.5c-1.243.07-2.349.78-2.91 1.91-.552 1.12-.633 2.78.479 4.82 1.074 1.97 3.257 4.27 7.129 6.61 3.87-2.34 6.052-4.64 7.126-6.61 1.111-2.04 1.03-3.7.477-4.82-.561-1.13-1.666-1.84-2.908-1.91zm4.187 7.69c-1.351 2.48-4.001 5.12-8.379 7.67l-.503.3-.504-.3c-4.379-2.55-7.029-5.19-8.382-7.67-1.36-2.5-1.41-4.86-.514-6.67.887-1.79 2.647-2.91 4.601-3.01 1.651-.09 3.368.56 4.798 2.01 1.429-1.45 3.146-2.1 4.796-2.01 1.954.1 3.714 1.22 4.601 3.01.896 1.81.846 4.17-.514 6.67z"/>
                                                </svg>
                                                <span class="like-count">${tweet.likeCount}</span>
                                            </button>
                                        </form>
                                    </div>
                                </div>
                            </article>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>

            </c:otherwise>
        </c:choose>

    </main>
</div>
</body>
</html>
