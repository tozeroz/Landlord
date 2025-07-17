package org.example.util;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

public class MailUtil {
    private static final String FROM = "1817058172@qq.com";
    private static final String AUTH_CODE = "elbxnpqbxyhxcdid";

    public static boolean sendEmail(String to, String subject, String content){
        Properties props = new Properties();
        props.setProperty("mail.smtp.host", "smtp.qq.com");//SMTP服务器地址
        props.setProperty("mail.smtp.port", "587");//端口
        props.setProperty("mail.smtp.auth", "true");//进行 SMTP 认证
        props.setProperty("mail.smtp.starttls.enable", "true");//开启了 STARTTLS 技术

        //创建邮件会话
        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(FROM, AUTH_CODE);
            }
        });

        try{
            //创建邮件
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(FROM, "喵斯斗地主系统"));//设置发件人
            message.setRecipient(Message.RecipientType.TO, new InternetAddress(to));//设置收件人
            //设置邮件标题
            message.setSubject(subject);
            //设置邮件正文内容
            message.setText(content);
            // 设置 HTML 内容
            message.setContent(content, "text/html;charset=UTF-8");

            //发送邮件
            Transport.send(message);
            System.out.println("邮件已发送到" + to);
            //ConsoleLogMananger.log("INFO", "邮件已发送到" + to);
            //ConsoleLogMananger.info("邮件已发送到" + to);
            return true;
        }catch(Exception e){
            System.err.println("邮件发送失败：" + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
