package dao;

import model.Tweets;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TweetsDAO {

    private static final String SELECT_WITH_USER =
        "SELECT t.tweet_id, t.user_id, t.content, t.image_path, t.like_count, t.created_at, " +
        "       u.username, u.display_name " +
        "FROM tweets t JOIN users u ON t.user_id = u.user_id ";

    // ── Write operations ───────────────────────────────────────────────────

    public boolean postTweet(Tweets tweet) {
        final String sql =
            "INSERT INTO tweets (user_id, content, image_path) VALUES (?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, tweet.getUserId());
            ps.setString(2, tweet.getContent());
            ps.setString(3, tweet.getImagePath());   // may be null
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean likeTweet(int tweetId) {
        final String sql =
            "UPDATE tweets SET like_count = like_count + 1 WHERE tweet_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, tweetId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ── Read operations ────────────────────────────────────────────────────

    /**
     * Returns tweets from the given user AND every user they follow,
     * ordered newest-first. This is the home-feed query.
     */
    public List<Tweets> getFeedTweets(int userId) {
        final String sql = SELECT_WITH_USER +
            "WHERE t.user_id = ? " +
            "   OR t.user_id IN (SELECT following_id FROM follows WHERE follower_id = ?) " +
            "ORDER BY t.created_at DESC";

        List<Tweets> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Returns all tweets by a specific user, newest-first. */
    public List<Tweets> getTweetsByUserId(int userId) {
        final String sql = SELECT_WITH_USER +
            "WHERE t.user_id = ? ORDER BY t.created_at DESC";

        List<Tweets> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Tweets getTweetById(int tweetId) {
        final String sql = SELECT_WITH_USER + "WHERE t.tweet_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, tweetId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // ── Mapping helper ─────────────────────────────────────────────────────

    private Tweets mapRow(ResultSet rs) throws SQLException {
        Tweets t = new Tweets();
        t.setTweetId(rs.getInt("tweet_id"));
        t.setUserId(rs.getInt("user_id"));
        t.setContent(rs.getString("content"));
        t.setImagePath(rs.getString("image_path"));
        t.setLikeCount(rs.getInt("like_count"));
        t.setCreatedAt(rs.getTimestamp("created_at"));
        t.setUsername(rs.getString("username"));
        t.setDisplayName(rs.getString("display_name"));
        return t;
    }
}
