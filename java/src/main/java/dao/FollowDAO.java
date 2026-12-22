package dao;

import model.User;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FollowDAO {

    // ── Write operations ───────────────────────────────────────────────────

    public boolean followUser(int followerId, int followingId) {
        final String sql =
            "INSERT IGNORE INTO follows (follower_id, following_id) VALUES (?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, followerId);
            ps.setInt(2, followingId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean unfollowUser(int followerId, int followingId) {
        final String sql =
            "DELETE FROM follows WHERE follower_id = ? AND following_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, followerId);
            ps.setInt(2, followingId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ── Read operations ────────────────────────────────────────────────────

    public boolean isFollowing(int followerId, int followingId) {
        final String sql =
            "SELECT 1 FROM follows WHERE follower_id = ? AND following_id = ? LIMIT 1";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, followerId);
            ps.setInt(2, followingId);
            return ps.executeQuery().next();

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Returns the list of users who follow userId. */
    public List<User> getFollowers(int userId) {
        final String sql =
            "SELECT u.* FROM users u " +
            "JOIN follows f ON u.user_id = f.follower_id " +
            "WHERE f.following_id = ? " +
            "ORDER BY f.created_at DESC";
        return queryUsers(sql, userId);
    }

    /** Returns the list of users that userId follows. */
    public List<User> getFollowing(int userId) {
        final String sql =
            "SELECT u.* FROM users u " +
            "JOIN follows f ON u.user_id = f.following_id " +
            "WHERE f.follower_id = ? " +
            "ORDER BY f.created_at DESC";
        return queryUsers(sql, userId);
    }

    public int getFollowerCount(int userId) {
        return countWhere("SELECT COUNT(*) FROM follows WHERE following_id = ?", userId);
    }

    public int getFollowingCount(int userId) {
        return countWhere("SELECT COUNT(*) FROM follows WHERE follower_id = ?", userId);
    }

    // ── Private helpers ────────────────────────────────────────────────────

    private List<User> queryUsers(String sql, int param) {
        List<User> users = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, param);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                User u = new User();
                u.setUserId(rs.getInt("user_id"));
                u.setUsername(rs.getString("username"));
                u.setEmail(rs.getString("email"));
                u.setDisplayName(rs.getString("display_name"));
                u.setBio(rs.getString("bio"));
                u.setCreatedAt(rs.getTimestamp("created_at"));
                users.add(u);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    private int countWhere(String sql, int param) {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, param);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
