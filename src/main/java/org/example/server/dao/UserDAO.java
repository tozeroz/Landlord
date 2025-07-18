package org.example.server.dao;

import org.example.common.model.User;

import java.sql.SQLException;
import java.util.List;

public interface UserDAO {

    boolean userIdExists(String userId);
    boolean usernameExists(String username);
    boolean insertUser(User user);
    User getUserByUsername(String username);
    User getUserById(String userId);
    boolean updateOnlineStatus(String username, boolean online);
    //更改用户密码
    boolean updatePassword(String username, String newPassword);
    boolean purchase(String name, String username);
    boolean updateMoney(String username, int money);
    int getMoney(String username);
    void updateMoneyAndFirstLogin(String username, int newMoney)throws SQLException;

    void updateMoneyAndStats(String username, int moneyChange, boolean isWin);
    void updateMoneyAndWins(String username, int deltaMoney, int winIncrement);

    List<User> getUsersOrderByCoin(int limit);
    List<User> getUsersOrderByWinCount(int limit);
}
