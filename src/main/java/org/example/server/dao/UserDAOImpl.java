package org.example.server.dao;

import org.example.common.model.User;
import org.example.util.DBUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UserDAOImpl implements UserDAO{
    //是否能通过id找到用户
    public boolean userIdExists(String userId){
        String sql = "SELECT 1 FROM users WHERE user_id = ?";
        try(Connection con = DBUtil.getConnection()){
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, userId);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        }catch(Exception e){
            e.printStackTrace();
        }
        return false;
    }
    //是否能通过用户名找到用户
    public boolean usernameExists(String username){
        String sql = "SELECT 1 FROM users WHERE username = ?";
        try(Connection con = DBUtil.getConnection()){
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        }catch(Exception e){
            e.printStackTrace();
        }
        return false;
    }

    // 插入用户信息到数据库
    public boolean insertUser(User user) {
        String sql = "INSERT INTO users " +
                "(user_id, username, password, email, online, total_score, win_count, money, create_time, amiya, w, first_login) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW(), false, false, true)";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getUserId());
            stmt.setString(2, user.getUsername());
            stmt.setString(3, user.getPassword());
            stmt.setString(4, user.getEmail());
            stmt.setBoolean(5, false); // 在线状态
            stmt.setInt(6, 0);         // 初始总分
            stmt.setInt(7, 0);         // 初始胜场
            stmt.setInt(8, user.getMoney()); // 初始金币（从 user 对象里获取）

            return stmt.executeUpdate() > 0;

        } catch (Exception e) {
            System.err.println("[UserDAO] 插入用户失败：");
            System.err.println("SQL: " + sql);
            e.printStackTrace();
        }
        return false;
    }
    //通过用户名找到用户
    public User getUserByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return parseUser(rs);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    //通过用户id找到用户
    public User getUserById(String userId) {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return parseUser(rs);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    //更新在线状态
    public boolean updateOnlineStatus(String username, boolean online) {
        String sql = "UPDATE users SET online = ? WHERE username = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBoolean(1, online);
            stmt.setString(2, username);
            return stmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
    //更改用户密码
    public boolean updatePassword(String username, String newPassword){
        String sql = "UPDATE users SET password = ? WHERE username = ?";
        try(Connection conn = DBUtil.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)){
            stmt.setString(1, newPassword );
            stmt.setString(2, username);
            int rows = stmt.executeUpdate(); // 执行更新，返回影响的行数
            return rows > 0; // 若更新成功返回 true

        } catch (Exception e) {
            e.printStackTrace(); // 打印异常信息（开发阶段）
        }
        return false; // 更新失败
    }

    private User parseUser(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getString("user_id"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setEmail(rs.getString("email"));
        u.setOnline(rs.getBoolean("online"));
        u.setTotalScore(rs.getInt("total_score"));
        u.setWinCount(rs.getInt("win_count"));
        u.setMoney(rs.getInt("money"));
        u.setFirstLogin(rs.getBoolean("first_login"));
        u.setAmiya(rs.getBoolean("amiya"));
        u.setW(rs.getBoolean("w"));

//        Timestamp ts = rs.getTimestamp("create_time");
//        LocalDateTime createTime = ts.toLocalDateTime();
//        u.setCreateTime(createTime);

        return u;
    }
    //更新金额
    public boolean updateMoney(String username, int money){
        String sql = "UPDATE users SET money = money + ? WHERE username = ?";
        try(Connection conn = DBUtil.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)){

            ps.setInt(1, money);
            ps.setString(2, username);
            int rows = ps.executeUpdate();
            return rows > 0;

        }catch(SQLException e){
            e.printStackTrace();
            return false;
        }
    }
    //查询用户当前金额
    public int getMoney(String username){
        String sql = "SELECT money FROM users WHERE username = ?";
        try(Connection conn = DBUtil.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("money");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // 查询失败或不存在，返回 -1 表示错误
    }

    public boolean purchase(String name, String username){
        //验证输入参数
        if(name == null || username == null ||(!name.equals("amiya") && !name.equals("w"))){
            return false;
        }

        String sql = "UPDATE users SET " + name + " = true WHERE username = ?";

        try(Connection conn = DBUtil.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, username);
            // 执行更新
            int rowsAffected = ps.executeUpdate();

            // 返回是否成功更新了记录
            return rowsAffected > 0;
        }catch (SQLException e) {
            System.err.println("购买角色时发生数据库错误: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public void updateMoneyAndFirstLogin(String username, int newMoney)throws SQLException{
        String sql = "UPDATE users SET money = ?, first_login = FALSE WHERE username = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, newMoney);
            stmt.setString(2, username);
            stmt.executeUpdate();
        }
    }

    public void updateMoneyAndStats(String username, int moneyChange, boolean isWin) {
        String sql = "UPDATE users SET money = money + ?, win_count = win_count + ? WHERE username = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, moneyChange);
            stmt.setInt(2, isWin ? 1 : 0);
            stmt.setString(3, username);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateMoneyAndWins(String username, int deltaMoney, int winIncrement) {
        String sql = "UPDATE users SET money = money + ?, win_count = win_count + ? WHERE username = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, deltaMoney);
            ps.setInt(2, winIncrement);
            ps.setString(3, username);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<User> getUsersOrderByCoin(int limit){
        List<User> list = new ArrayList<>();
        String sql = "SELECT username, email, money, win_count FROM users ORDER BY money DESC LIMIT ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, limit);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                User user = new User();
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));
                user.setMoney(rs.getInt("money"));
                user.setWinCount(rs.getInt("win_count"));
                list.add(user);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<User> getUsersOrderByWinCount(int limit){
        List<User> list = new ArrayList<>();
        String sql = "SELECT username, email, money, win_count FROM users ORDER BY win_count DESC LIMIT ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, limit);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                User user = new User();
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));
                user.setMoney(rs.getInt("money"));
                user.setWinCount(rs.getInt("win_count"));
                list.add(user);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

}

