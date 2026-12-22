<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"  %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Home / TwitterClone</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/style.css?v=2">
</head>
<body>

<jsp:include page="includes/topNav.jsp"/>

<div class="layout">
    <main class="feed-col">

        <div class="section-header">
            <h2>Home Timeline</h2>
        </div>

        <!-- ── Compose box ─────────────────────────────────────── -->
        <div class="compose-box">
            <div class="compose-avatar">
                <span class="avatar">${currentUser.initial}</span>
            </div>
            <div class="compose-right">
                <form method="post" action="${pageContext.request.contextPath}/"
                      enctype="multipart/form-data" id="tweetForm">
                    <input type="hidden" name="action" value="postTweet">
                    <textarea name="content" id="tweetContent"
                              class="compose-textarea"
                              placeholder="What's happening?"
                              maxlength="280"
                              oninput="updateCounter(this)"></textarea>
                    <div class="compose-footer">
                        <div class="compose-tools">
                            <label class="icon-btn" title="Add image"> Add photo
                                <svg viewBox="0 0 24 24" width="20" height="20" fill="#1d9bf0">
                                    <path d="M3 5.5C3 4.119 4.119 3 5.5 3h13C19.881 3 21 4.119 21 5.5v13c0 1.381-1.119 2.5-2.5 2.5h-13C4.119 21 3 19.881 3 18.5v-13zM5.5 5c-.276 0-.5.224-.5.5v9.086l3-3 3 3 5-5 3 3V5.5c0-.276-.224-.5-.5-.5h-13zM19 15.414l-3-3-5 5-3-3-3 3V18.5c0 .276.224.5.5.5h13c.276 0 .5-.224.5-.5v-3.086z"/>
                                </svg>
                                <input type="file" name="image" accept="image/*"
                                       style="display:none" onchange="showFile(this)">
                            </label>
                            <span id="fileLabel" class="file-label"></span>
                        </div>
                        <div class="compose-submit">
                            <span id="charCounter" class="char-counter">280</span>
                            <button type="submit" class="btn btn-primary">Tweet</button>
                        </div>
                    </div>
                </form>
            </div>
        </div>

        <!-- ── Tweet feed ──────────────────────────────────────── -->
        <c:choose>
            <c:when test="${empty feed}">
                <div class="empty-state">
                    <svg viewBox="0 0 24 24" width="48" height="48" fill="#536471">
                        <path d="M1.751 10c0-4.42 3.584-8 8.005-8h4.366c4.49 0 7.501 3.58 7.501 8 0 4.41-3.011 8-7.5 8h-4.367c-4.421 0-8.005-3.58-8.005-8zm8.005-6c-3.317 0-6.005 2.69-6.005 6s2.688 6 6.005 6h4.366c3.31 0 5.501-2.69 5.501-6s-2.19-6-5.5-6H9.756z"/>
                    </svg>
                    <p>Nothing here yet!</p>
                    <p class="muted">Follow people or post your first tweet to get started.</p>
                </div>
            </c:when>
            <c:otherwise>
                <c:forEach var="tweet" items="${feed}">
                    <article class="tweet-card">
                        <a href="${pageContext.request.contextPath}/?action=profile&username=${tweet.username}"
                           class="tweet-avatar-link">
                            <span class="avatar">${tweet.initial}</span>
                        </a>
                        <div class="tweet-body">
                            <div class="tweet-meta">
                                <a href="${pageContext.request.contextPath}/?action=profile&username=${tweet.username}"
                                   class="display-name">${tweet.displayName}</a>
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
                                    <input type="hidden" name="redirect" value="home">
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

    </main>
</div>

<script>
function updateCounter(ta) {
    document.getElementById('charCounter').textContent = 280 - ta.value.length;
}
function showFile(input) {
    const lbl = document.getElementById('fileLabel');
    lbl.textContent = input.files[0] ? input.files[0].name : '';
}
</script>
</body>
</html>
