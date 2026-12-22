package servlet;

import dao.FollowDAO;
import dao.TweetsDAO;
import dao.UserDAO;
import model.Tweets;
import model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.UUID;

/**
 * Single front-controller servlet.
 * All URLs go through here; routing is done via the "action" query/form param.
 *
 * Mapped to "/" in web.xml. Static resources (.css, images) are
 * delegated back to Tomcat's DefaultServlet so they are served normally.
 */
@MultipartConfig(fileSizeThreshold = 1024 * 1024, // 1 MB before spooling to disk
        maxFileSize = 5 * 1024 * 1024, // 5 MB per file
        maxRequestSize = 10 * 1024 * 1024 // 10 MB total request
)
public class TwitterCloneServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final TweetsDAO tweetsDAO = new TweetsDAO();
    private final FollowDAO followDAO = new FollowDAO();

    // ── Routing ────────────────────────────────────────────────────────────

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String uri = req.getRequestURI();

        // Pass JSPs to the JSP engine (prevents infinite forward loop)
        if (uri.endsWith(".jsp")) {
            getServletContext().getNamedDispatcher("jsp").forward(req, res);
            return;
        }

        // Let Tomcat's DefaultServlet handle all static assets
        if (isStaticResource(uri)) {
            getServletContext().getNamedDispatcher("default").forward(req, res);
            return;
        }

        String action = param(req, "action", "home");
        switch (action) {
            case "login":
            case "register":
                showLoginPage(req, res);
                break;
            case "logout":
                logout(req, res);
                break;
            case "account":
                showAccount(req, res);
                break;
            case "profile":
                showProfile(req, res);
                break;
            default:
                showHome(req, res);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String action = param(req, "action", "home");
        switch (action) {
            case "login":
                processLogin(req, res);
                break;
            case "register":
                processRegister(req, res);
                break;
            case "postTweet":
                postTweet(req, res);
                break;
            case "likeTweet":
                likeTweet(req, res);
                break;
            case "follow":
                follow(req, res);
                break;
            case "unfollow":
                unfollow(req, res);
                break;
            case "updateProfile":
                updateProfile(req, res);
                break;
            default:
                res.sendRedirect(base(req) + "?action=home");
        }
    }

    // ── Auth ───────────────────────────────────────────────────────────────

    private void showLoginPage(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (sessionUserId(req) != null) {
            res.sendRedirect(base(req) + "?action=home");
            return;
        }
        forward(req, res, "/WEB-INF/views/login.jsp"); // ← add WEB-INF
    }

    private void processLogin(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String identifier = trim(req.getParameter("identifier"));
        String password = trim(req.getParameter("password"));

        if (identifier.isEmpty() || password.isEmpty()) {
            req.setAttribute("loginError", "Please fill in all fields.");
            req.setAttribute("activeTab", "login");
            forward(req, res, "/WEB-INF/views/login.jsp");
            return;
        }

        User user = userDAO.getUserByCredentials(identifier, hashPassword(password));
        if (user == null) {
            req.setAttribute("loginError", "Invalid username/email or password.");
            req.setAttribute("activeTab", "login");
            forward(req, res, "/WEB-INF/views/login.jsp");
            return;
        }

        HttpSession session = req.getSession();
        session.setAttribute("userId", user.getUserId());
        session.setAttribute("username", user.getUsername());
        session.setAttribute("displayName", user.getDisplayName());
        session.setAttribute("userInitial", user.getInitial());
        res.sendRedirect(base(req) + "?action=home");
    }

    private void processRegister(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        req.setAttribute("activeTab", "register");

        String username = trim(req.getParameter("username"));
        String email = trim(req.getParameter("email"));
        String password = trim(req.getParameter("password"));
        String displayName = trim(req.getParameter("displayName"));
        String bio = trim(req.getParameter("bio"));

        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            req.setAttribute("registerError", "Username, email and password are required.");
            forward(req, res, "/WEB-INF/views/login.jsp");
            return;
        }

        if (userDAO.isUsernameTaken(username)) {
            req.setAttribute("registerError", "That username is already taken.");
            forward(req, res, "/WEB-INF/views/login.jsp");
            return;
        }

        if (userDAO.isEmailTaken(email)) {
            req.setAttribute("registerError", "That email address is already registered.");
            forward(req, res, "/WEB-INF/views/login.jsp");
            return;
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(hashPassword(password));
        user.setDisplayName(displayName.isEmpty() ? username : displayName);
        user.setBio(bio);

        if (userDAO.registerUser(user)) {
            req.setAttribute("registerSuccess", "Account created! Please sign in.");
            req.setAttribute("activeTab", "login");
            forward(req, res, "/WEB-INF/views/login.jsp");
        } else {
            req.setAttribute("registerError", "Registration failed. Please try again.");
            forward(req, res, "/WEB-INF/views/login.jsp");
        }
    }

    private void logout(HttpServletRequest req, HttpServletResponse res) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null)
            session.invalidate();
        res.sendRedirect(base(req) + "?action=login");
    }

    // ── Page handlers ──────────────────────────────────────────────────────

    private void showHome(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        Integer userId = requireLogin(req, res);
        if (userId == null)
            return;

        List<Tweets> feed = tweetsDAO.getFeedTweets(userId);
        req.setAttribute("feed", feed);
        req.setAttribute("currentUser", userDAO.getUserById(userId));
        forward(req, res, "/WEB-INF/views/index.jsp");
    }

    private void showAccount(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        Integer userId = requireLogin(req, res);
        if (userId == null)
            return;

        User user = userDAO.getUserById(userId);
        req.setAttribute("profileUser", user);
        req.setAttribute("currentUser", user);
        req.setAttribute("tweets", tweetsDAO.getTweetsByUserId(userId));
        req.setAttribute("followerCount", followDAO.getFollowerCount(userId));
        req.setAttribute("followingCount", followDAO.getFollowingCount(userId));
        forward(req, res, "/WEB-INF/views/account.jsp");
    }

    private void showProfile(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        Integer currentUserId = requireLogin(req, res);
        if (currentUserId == null)
            return;

        String username = trim(req.getParameter("username"));
        if (username.isEmpty()) {
            res.sendRedirect(base(req) + "?action=account");
            return;
        }

        User profileUser = userDAO.getUserByUsername(username);
        if (profileUser == null) {
            req.setAttribute("error", "User \"" + username + "\" not found.");
            forward(req, res, "/WEB-INF/views/profile.jsp");
            return;
        }

        // Redirect to own account page if the user looks at their own profile
        if (profileUser.getUserId() == currentUserId) {
            res.sendRedirect(base(req) + "?action=account");
            return;
        }

        req.setAttribute("profileUser", profileUser);
        req.setAttribute("currentUser", userDAO.getUserById(currentUserId));
        req.setAttribute("tweets", tweetsDAO.getTweetsByUserId(profileUser.getUserId()));
        req.setAttribute("followerCount", followDAO.getFollowerCount(profileUser.getUserId()));
        req.setAttribute("followingCount", followDAO.getFollowingCount(profileUser.getUserId()));
        req.setAttribute("isFollowing", followDAO.isFollowing(currentUserId, profileUser.getUserId()));
        forward(req, res, "/WEB-INF/views/profile.jsp");
    }

    // ── Action handlers ────────────────────────────────────────────────────

    private void postTweet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        Integer userId = requireLogin(req, res);
        if (userId == null)
            return;

        String content = trim(req.getParameter("content"));
        if (content.isEmpty()) {
            res.sendRedirect(base(req) + "?action=home");
            return;
        }

        String imagePath = null;
        try {
            Part filePart = req.getPart("image");
            if (filePart != null && filePart.getSize() > 0
                    && filePart.getSubmittedFileName() != null
                    && !filePart.getSubmittedFileName().isEmpty()) {
                imagePath = saveUploadedFile(filePart, req);
            }
        } catch (Exception e) {
            // Multipart parsing can fail if the form isn't enctype=multipart; ignore
        }

        Tweets tweet = new Tweets();
        tweet.setUserId(userId);
        tweet.setContent(content);
        tweet.setImagePath(imagePath);
        tweetsDAO.postTweet(tweet);

        res.sendRedirect(base(req) + "?action=home");
    }

    private void likeTweet(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        Integer userId = sessionUserId(req);
        if (userId == null) {
            res.sendRedirect(base(req) + "?action=login");
            return;
        }

        String idStr = req.getParameter("tweetId");
        if (idStr != null) {
            try {
                tweetsDAO.likeTweet(Integer.parseInt(idStr));
            } catch (NumberFormatException ignored) {
            }
        }

        String redirect = param(req, "redirect", "home");
        String username = param(req, "username", "");
        switch (redirect) {
            case "profile":
                res.sendRedirect(base(req) + "?action=profile&username=" + username);
                break;
            case "account":
                res.sendRedirect(base(req) + "?action=account");
                break;
            default:
                res.sendRedirect(base(req) + "?action=home");
        }
    }

    private void follow(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        Integer currentUserId = sessionUserId(req);
        if (currentUserId == null) {
            res.sendRedirect(base(req) + "?action=login");
            return;
        }

        String targetUsername = trim(req.getParameter("username"));
        if (!targetUsername.isEmpty()) {
            User target = userDAO.getUserByUsername(targetUsername);
            if (target != null && target.getUserId() != currentUserId)
                followDAO.followUser(currentUserId, target.getUserId());
        }
        res.sendRedirect(base(req) + "?action=profile&username=" + targetUsername);
    }

    private void unfollow(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        Integer currentUserId = sessionUserId(req);
        if (currentUserId == null) {
            res.sendRedirect(base(req) + "?action=login");
            return;
        }

        String targetUsername = trim(req.getParameter("username"));
        if (!targetUsername.isEmpty()) {
            User target = userDAO.getUserByUsername(targetUsername);
            if (target != null)
                followDAO.unfollowUser(currentUserId, target.getUserId());
        }
        res.sendRedirect(base(req) + "?action=profile&username=" + targetUsername);
    }

    private void updateProfile(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        Integer userId = sessionUserId(req);
        if (userId == null) {
            res.sendRedirect(base(req) + "?action=login");
            return;
        }

        String displayName = trim(req.getParameter("displayName"));
        String bio = trim(req.getParameter("bio"));

        User user = new User();
        user.setUserId(userId);
        user.setDisplayName(displayName.isEmpty() ? (String) req.getSession().getAttribute("username") : displayName);
        user.setBio(bio);

        if (userDAO.updateUser(user)) {
            HttpSession session = req.getSession();
            session.setAttribute("displayName", user.getDisplayName());
            session.setAttribute("userInitial", user.getInitial());
        }

        res.sendRedirect(base(req) + "?action=account");
    }

    // ── Helpers ────────────────────────────────────────────────────────────

    /** Returns userId from session, or null if not authenticated. */
    private Integer sessionUserId(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null)
            return null;
        Object id = session.getAttribute("userId");
        return (id instanceof Integer) ? (Integer) id : null;
    }

    /**
     * Checks authentication; redirects to login and returns null if not logged in.
     * Callers must return immediately when this returns null.
     */
    private Integer requireLogin(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        Integer userId = sessionUserId(req);
        if (userId == null) {
            res.sendRedirect(base(req) + "?action=login");
            return null;
        }
        return userId;
    }

    /**
     * Saves an uploaded file under webapp/uploads/ and returns the relative path.
     */
    private String saveUploadedFile(Part filePart, HttpServletRequest req) {
        String uploadDir = req.getServletContext().getRealPath("/") + "uploads";
        File dir = new File(uploadDir);
        if (!dir.exists())
            dir.mkdirs();

        String ext = getExtension(filePart.getSubmittedFileName());
        String fileName = UUID.randomUUID() + ext;
        try {
            filePart.write(uploadDir + File.separator + fileName);
            return "uploads/" + fileName;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains("."))
            return ".jpg";
        return filename.substring(filename.lastIndexOf('.')).toLowerCase();
    }

    private boolean isStaticResource(String uri) {
        return uri.endsWith(".css") || uri.endsWith(".js")
                || uri.endsWith(".png") || uri.endsWith(".jpg")
                || uri.endsWith(".jpeg") || uri.endsWith(".gif")
                || uri.endsWith(".ico") || uri.endsWith(".svg")
                || uri.endsWith(".woff") || uri.endsWith(".woff2")
                || uri.contains("/uploads/");
    }

    private void forward(HttpServletRequest req, HttpServletResponse res, String path)
            throws ServletException, IOException {
        req.getRequestDispatcher(path).forward(req, res);
    }

    /** Returns the context-path root URL (e.g. "/TwitterClone/"). */
    private String base(HttpServletRequest req) {
        return req.getContextPath() + "/";
    }

    private String param(HttpServletRequest req, String name, String defaultVal) {
        String v = req.getParameter(name);
        return (v != null && !v.isEmpty()) ? v : defaultVal;
    }

    private String trim(String s) {
        return (s == null) ? "" : s.trim();
    }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(64);
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 unavailable", e);
        }
    }
}

