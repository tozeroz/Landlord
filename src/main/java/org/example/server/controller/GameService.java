package org.example.server.controller;

import org.example.common.constant.KeyType;
import org.example.server.dao.UserDAO;
import org.example.server.dao.UserDAOImpl;
import org.example.server.model.PanelMessage;
import org.example.common.model.User;
import org.example.server.model.Player;
import org.example.server.model.Room;
import org.example.util.VerificationCodeCache;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class GameService {
    private final UserDAO userDAO = new UserDAOImpl();

    //验证登录是否成功
    public PanelMessage login(String username, String password) {
        PanelMessage msg = new PanelMessage();
        User user = userDAO.getUserByUsername(username);
       // System.out.println("gameservice中login获得的user数据：" + user.toString());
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

            try{
                if (user.isFirstLogin()) {
                    user.setMoney(user.getMoney() + 1000);
                    user.setFirstLogin(false); // ✅ 记得更新内存对象，否则客户端收到的仍为true
                    userDAO.updateMoneyAndFirstLogin(user.getUsername(), user.getMoney());
                    msg.setMessage("欢迎首次登录！已赠送一千金币！");
            }}catch (SQLException e){
                e.printStackTrace();
            }
            // 把用户信息放到msg里传给客户端
            msg.putData(KeyType.USERID, user.getUserId());
            msg.putData(KeyType.PASSWORD, user.getPassword());
            msg.putData(KeyType.EMAIL, user.getEmail());
            msg.putData(KeyType.USERNAME, user.getUsername());
            msg.putData(KeyType.MONEY, user.getMoney());
            msg.putData(KeyType.TOTALSCORE, user.getTotalScore());
            msg.putData(KeyType.WINCOUNT, user.getWinCount());
            msg.putData(KeyType.AMIYA, user.getAmiya());
            msg.putData(KeyType.W, user.getW());
            msg.putData(KeyType.FIRSTLOFIN, user.isFirstLogin());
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
            msg.setMessage("注册成功！已向您发送欢迎邮件，请查收！您的用户ID是：" + userId);
            NotificationService.sendWelcomeEmail(username, userId, email);
        } else {
            msg.setStatus("FAIL");
            msg.setMessage("注册失败，请稍后重试");
        }
        return msg;
    }
    public PanelMessage back_up(String username){
        PanelMessage msg = new PanelMessage();
        if (username == null || username.isEmpty()) {
            msg.setStatus("FAIL");
        }
            //数据库更新在线状态
        userDAO.updateOnlineStatus(username, false);
        msg.setStatus("SUCCESS");
        msg.setMessage("用户" + username + "已退出");


        return msg;
    }
    public PanelMessage changePassword_sendEmail(String username, String email){
        PanelMessage msg = new PanelMessage();
        if (!userDAO.usernameExists(username)) {
            msg.setStatus("FAIL");
            msg.setMessage("用户名不存在，请检查！");
            return msg;
        }
        User user = userDAO.getUserByUsername(username);
        if(!user.getEmail().equals(email)){
            msg.setStatus("FAIL");
            msg.setMessage("用户名与邮箱不匹配，请检查！");
            return msg;
        }
        String id = user.getUserId();
        String code = generateRandonCode();//随机生成四位验证码
        // 缓存验证码（自动过期）
        VerificationCodeCache.putCode(user.getUsername(), code);
        System.out.println("系统发送：" + code);
        NotificationService.sendChangePasswordEmail(username, email, code, id);
        msg.setStatus("SUCCESS");
        msg.setMessage("已发送验证码邮件，请查收！");

        return msg;
    }
    //重设密码
    public PanelMessage resetPassword(String username, String newPassword, String code){
        PanelMessage msg = new PanelMessage();

        if(!userDAO.usernameExists(username)){
            msg.setStatus("FAIL");
            msg.setMessage("用户名不存在！");
            return msg;
        }

        User user = userDAO.getUserByUsername(username);
        String userId = user.getUserId();

        if(!VerificationCodeCache.verify(username, code)){
            System.out.println(code);
            msg.setStatus("FAIL");
            msg.setMessage("验证码错误或已过期，请重试");
            return msg;
        }
        if(!userDAO.updatePassword(username, newPassword)) {
            VerificationCodeCache.removeCode(userId);

            msg.setStatus("FAIL");
            msg.setMessage("密码修改失败！");
        }
        // 验证成功，更新密码
        if(userDAO.updatePassword(username, newPassword)) {
            VerificationCodeCache.removeCode(userId);

            msg.setStatus("SUCCESS");
            msg.setMessage("密码修改成功！");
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

    private String generateRandonCode(){
        Random random = new Random();
        String code;
        code = String.format("%04d", random.nextInt(10000));
        return code;
    }

    public PanelMessage purchase(String roleName, String username) {
        PanelMessage msg = new PanelMessage();
        User user = userDAO.getUserByUsername(username);
        System.out.println("game_service-purchase: " + username + " 尝试购买 " + roleName + "，当前余额: " + user.getMoney());

            // 检查是否已拥有该角色
            if ((roleName.equals("amiya") && user.getAmiya()) ||
                    (roleName.equals("w") && user.getW())) {
                msg.setStatus("FAIL");
                msg.setMessage("您已拥有该角色");
                return msg;
            }

            // 检查余额
            if (user.getMoney() < 1000) {
                msg.setStatus("FAIL");
                msg.setMessage("余额不足，需要1000金币");
                return msg;
            }

            // 执行购买
            boolean purchaseSuccess = userDAO.purchase(roleName, username);
            boolean updateMoneySuccess = userDAO.updateMoney(username, -1000);

            if (purchaseSuccess && updateMoneySuccess) {
                // 获取更新后的用户信息
                User updatedUser = userDAO.getUserByUsername(username);

                msg.setStatus("SUCCESS");
                msg.setMessage("购买" + roleName + "成功！");

                // 添加最新数据
                msg.putData(KeyType.MONEY, updatedUser.getMoney());
                msg.putData(KeyType.AMIYA, updatedUser.getAmiya());
                msg.putData(KeyType.W, updatedUser.getW());
                msg.putData(KeyType.USERNAME, updatedUser.getUsername());
            } else {
                msg.setStatus("FAIL");
                msg.setMessage("购买失败，请稍后重试");
            }

            return msg;
    }

    public void updateResult(String username, int moneyChange, boolean isWin) {
        userDAO.updateMoneyAndStats(username, moneyChange, isWin);
    }
    //更新数据
    public void updateAfterGame(String winner, Room room) {
        List<Player> players = room.getPlayers();
        List<String> playersName = room.getPlayerNames();
        String landLord = room.getLandlordName();
        Map<String, String> roles = room.getPlayerRoles(); // 玩家名 -> 角色名

        for (String player : playersName) {
            boolean isWinner = player.equals(winner);
            boolean isLandlord = player.equals(landLord);
            String role = roles.getOrDefault(player, ""); // 比如 "w"、"amiya" 等

            int moneyChange;
            if (isWinner) {
                moneyChange = isLandlord ? 1000 : 500;
                if ("w".equals(role)) {
                    moneyChange *= 2;
                }
                userDAO.updateMoneyAndWins(player, moneyChange, 1);
            } else {
                moneyChange = isLandlord ? -1000 : -500;
                userDAO.updateMoneyAndWins(player, moneyChange, 0);
            }
        }
    }

    public List<User> getTopUsersByCoin(int limit) {
        return userDAO.getUsersOrderByCoin(limit);
    }

    public List<User> getTopUsersByWinCount(int limit) {
        return userDAO.getUsersOrderByWinCount(limit);
    }
}
