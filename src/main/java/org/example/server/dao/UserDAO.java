package org.example.server.dao;

import org.example.common.model.User;

import java.sql.SQLException;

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
}
