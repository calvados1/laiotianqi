package top.heyiyuanqi.chatroom.dao;

import top.heyiyuanqi.chatroom.model.User;
import top.heyiyuanqi.chatroom.util.DBUtil;

import java.sql.*;

/**
 * 用户数据访问对象
 * 负责用户相关的数据库操作
 */
public class UserDAO {

    /**
     * 用户注册
     * @return true-注册成功, false-用户名已存在
     */
    public boolean register(String username, String password) {
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password);
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            // 用户名重复会触发唯一索引异常
            return false;
        } finally {
            DBUtil.close(conn, stmt);
        }
    }

    /**
     * 用户登录验证
     * @return 登录成功返回User对象，失败返回null
     */
    public User login(String username, String password) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password);
            rs = stmt.executeQuery();

            if (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password"));
                user.setCreateTime(rs.getTimestamp("create_time"));
                user.setLastLogin(rs.getTimestamp("last_login"));

                // 更新最后登录时间
                updateLastLogin(username);

                return user;
            }
            return null;
        } catch (SQLException e) {
            System.err.println("[ERROR] 用户登录失败 - 用户名: " + username + ", 错误: " + e.getMessage());
            return null;
        } finally {
            DBUtil.close(conn, stmt, rs);
        }
    }

    /**
     * 更新最后登录时间
     */
    private void updateLastLogin(String username) {
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE users SET last_login = NOW() WHERE username = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[WARN] 更新最后登录时间失败 - 用户名: " + username + ", 错误: " + e.getMessage());
        } finally {
            DBUtil.close(conn, stmt);
        }
    }

    /**
     * 检查用户名是否存在
     */
    public boolean userExists(String username) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } catch (SQLException e) {
            System.err.println("[ERROR] 检查用户名是否存在失败 - 用户名: " + username + ", 错误: " + e.getMessage());
            return false;
        } finally {
            DBUtil.close(conn, stmt, rs);
        }
    }
}
