package org.example.server.controller;

import org.example.server.dao.UserDAO;
import org.example.server.dao.UserDAOImpl;
import org.example.server.model.PanelMessage;
import org.example.server.model.User;

import java.util.Random;

public class GameService {
    private final UserDAO userDAO = new UserDAOImpl();

    //验证登录是否成功
    public PanelMessage login(String username, String password){
        PanelMessage msg = new PanelMessage();
        User user = userDAO.getUserByUsername(username);
        if (user == null) {
            msg.setStatus("FAIL");
            msg.setMessage("用户不存在");
        } else if (!user.getPassword().equals(password)) {
            msg.setStatus("FAIL");
            msg.setMessage("密码错误");
        } else {
            userDAO.updateOnlineStatus(username, true);
            msg.setStatus("SUCCESS");
            msg.setMessage("登录成功");
        }
        return msg;
    }

    public PanelMessage register(String username, String password, String email) {
        PanelMessage msg = new PanelMessage();
        if (username == null || username.isEmpty()) {
            msg.setStatus("FAIL");
            msg.setMessage("用户名不能为空");
            return msg;
        }
        if (password == null || password.length() < 6) {
            msg.setStatus("FAIL");
            msg.setMessage("密码必须不少于6位");
            return msg;
        }
        if (userDAO.usernameExists(username)) {
            msg.setStatus("FAIL");
            msg.setMessage("用户名已存在");
            return msg;
        }
        String userId = generateUniqueUserId();
        User user = new User(userId, username, password, email, 0);
        boolean success = userDAO.insertUser(user);
        if (success) {
            msg.setStatus("SUCCESS");
            msg.setMessage("注册成功，您的用户ID是：" + userId);
        } else {
            msg.setStatus("FAIL");
            msg.setMessage("注册失败，请稍后重试");
        }
        return msg;
    }

    private String generateUniqueUserId() {
        Random random = new Random();
        String id;
        do {
            id = String.format("%06d", random.nextInt(1000000));
        } while (userDAO.userIdExists(id));
        return id;
    }
}
