package org.example.server.controller;


import org.example.util.MailUtil;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

//用于封装给用户发送邮件的内容
public class NotificationService {
    //欢迎邮件
    public static void sendWelcomeEmail(String username, String id,String email) {
        try {
            String subject = "喵斯斗地主邮箱绑定成功通知";
            //使用HTML的格式内容
            String content = "<html>" +
                    "<body style='font-family: Arial, sans-serif; color: #333;'>" +
                    "<div style='max-width: 600px; margin: auto; padding: 20px; border: 1px solid #ccc; border-radius: 10px;'>" +
                    "<h2 style='color: #4CAF50;'>喵斯斗地主邮箱绑定成功通知</h2>" +
                    "<p>亲爱的 <strong>" + username + "</strong>，</p>" +
                    "<p>您已成功绑定邮箱：<strong style='color: #1E88E5;'>" + email + "</strong></p>" +
                    "<p>您的用户id为<strong style='color: #1E88E5;'>" + id + "</strong></p>" +
                    "<p>今后将会通过此邮箱向您发送账号<strong>" + username + "</strong>的验证码，请留意。</p>" +
//                    "<p>今后将会通过此邮箱向您发送一些<strong>奇奇怪怪</strong>的消息，请留意。</p>" +
//                    "<p>zwf说让你给她一个原谅你的理由，就可以原谅你</p>" +
                    "<hr style='border: none; border-top: 1px solid #eee;'>" +
                    "<p style='font-size: 12px; color: #999;'>本邮件由系统自动发送，请勿回复。</p>" +
                    "</div>" +
                    "</body>" +
                    "</html>";
            MailUtil.sendEmail(email, subject, content);
        } catch (Exception e) {
            System.err.println("[欢迎邮件发送失败]：" + e.getMessage());
        }
    }
    //验证码邮件
    public static void sendChangePasswordEmail(String username, String email, String code, String id){
        try {
            String subject = "密码修改申请通知 - 喵斯斗地主";
            String formattedTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            // 优化后的HTML邮件内容
            String content = "<!DOCTYPE html>" +
                    "<html>" +
                    "<head>" +
                    "  <meta charset='UTF-8'>" +
                    "  <style>" +
                    "    body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f8f9fa; color: #343a40; line-height: 1.6; }" +
                    "    .container { max-width: 600px; margin: 30px auto; background: white; border-radius: 10px; box-shadow: 0 5px 15px rgba(0,0,0,0.05); overflow: hidden; }" +
                    "    .header { background: linear-gradient(135deg, #4CAF50, #2E7D32); padding: 25px; text-align: center; }" +
                    "    h1 { color: white; margin: 0; font-size: 24px; font-weight: 600; }" +
                    "    .content { padding: 30px; }" +
                    "    .info-card { background: #e8f5e9; border-left: 4px solid #4CAF50; padding: 15px; margin: 20px 0; border-radius: 0 4px 4px 0; }" +
                    "    .highlight { color: #1E88E5; font-weight: 600; }" +
                    "    .verification-code { font-size: 28px; letter-spacing: 3px; background: #f1f8fe; display: inline-block; padding: 15px 25px; margin: 15px 0; border-radius: 8px; border: 1px dashed #64b5f6; }" +
                    "    .footer { text-align: center; padding: 20px; background-color: #f1f1f1; color: #6c757d; font-size: 12px; }" +
                    "    .warning { background: #fff8e1; padding: 10px; border-radius: 4px; margin-top: 20px; border-left: 4px solid #ffc107; }" +
                    "  </style>" +
                    "</head>" +
                    "<body>" +
                    "  <div class='container'>" +
                    "    <div class='header'>" +
                    "      <h1>密码修改申请通知</h1>" +
                    "    </div>" +
                    "    <div class='content'>" +
                    "      <p>亲爱的 <strong>" + username + "</strong>，</p>" +
                    "      <div class='info-card'>" +
                    "        <p>您的账号 <span class='highlight'>" + id + "</span> 在 <span class='highlight'>" + formattedTime + "</span> 发起了密码修改申请</p>" +
                    "      </div>" +
                    "      <p>请确认是否为本人操作，</p>" +
                    "      <p>验证码如下：</p>" +
                    "      <div style='text-align: center; margin: 25px 0;'>" +
                    "        <div class='verification-code'>" + code + "</div>" +
                    "        <p style='font-size: 14px; color: #6c757d;'>验证码10分钟内有效</p>" +
                    "      </div>" +
                    "      <div class='warning'>" +
                    "        <p><strong>安全提示：</strong></p>" +
                    "        <ul style='margin-top: 5px; padding-left: 20px;'>" +
                    "          <li>请勿向任何人泄露此验证码</li>" +
                    "          <li>如非本人操作，请立即修改账号密码</li>" +
                    "          <li>官方不会以任何形式索要验证码</li>" +
                    "        </ul>" +
                    "      </div>" +
                    "    </div>" +
                    "    <div class='footer'>" +
                    "      <p>本邮件由喵斯斗地主系统自动发送，请勿直接回复</p>" +
                    "      <p>© " + LocalDate.now().getYear() + " 喵斯斗地主 版权所有</p>" +
                    "    </div>" +
                    "  </div>" +
                    "</body>" +
                    "</html>";
            MailUtil.sendEmail(email, subject, content);
        } catch (Exception e) {
            System.err.println("[邮件发送失败]：" + e.getMessage());
        }
    }
}
