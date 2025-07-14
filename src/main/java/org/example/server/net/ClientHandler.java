package org.example.server.net;

import com.google.gson.Gson;
import org.example.common.GameMessage;
import org.example.common.KeyType;
import org.example.common.MessageType;
import org.example.server.controller.GameService;
import org.example.server.dao.UserDAOImpl;
import org.example.server.model.PanelMessage;
import org.example.server.model.User;

import java.io.*;
import java.net.Socket;
import java.util.Map;

//处理客户端连接
public class ClientHandler implements Runnable {
    private final Socket socket;
    private final GameService gameService = new GameService();
    private final Gson gson = new Gson();

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true)) {

            String line;
            while ((line = in.readLine()) != null) {
                System.out.println("[Request] " + line);
                //获取请求
                GameMessage request = GameMessage.fromJson(line);//反序列化成GameMessage

                GameMessage response = handle(request);//处理核心

                if (response != null) {
                    out.println(response.toJson());//序列化成字符串
                    out.flush();
                }
            }

        } catch (Exception e) {
            System.err.println("[ClientHandler] 连接处理异常: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                socket.close();
                System.out.println("[ClientHandler] Client disconnected: " + socket.getInetAddress());
            } catch (IOException e) {
                System.err.println("[ClientHandler] Error closing socket: " + e.getMessage());
            }
        }
    }

    //根据请求处理并输出响应
    private GameMessage handle(GameMessage request){
        if (request == null) {
            return createErrorResponse("Null request received");
        }
        String type = request.getType();
        System.out.println("[Handle] Processing:" + type);
        PanelMessage panelMessage;
        //回应
        GameMessage response = null;

        switch (type) {
            case "HELLO":
                response = new GameMessage("HELLO_ACK");
                response.put(KeyType.STATUS, "SUCCESS");
                response.put(KeyType.PANELMESSAGE, "欢迎连接服务器！");
                break;

            case MessageType.LOGIN:
                panelMessage = gameService.login(request.getString(KeyType.USERNAME), request.getString(KeyType.PASSWORD) );
                response = new GameMessage(MessageType.LOGIN_RESULT);
                response.put(KeyType.STATUS, panelMessage.getStatus());//是否成功
                response.put(KeyType.PANELMESSAGE, panelMessage.getMessage());//具体原因

                // 把data Map里的内容全部放入response
                for (Map.Entry<String, Object> entry : panelMessage.getData().entrySet()) {
                    response.put(entry.getKey(), entry.getValue());
                }
                break;

            case MessageType.REGISTER:
                panelMessage = gameService.register(request.getString(KeyType.USERNAME), request.getString(KeyType.PASSWORD), request.getString(KeyType.EMAIL));

                response = new GameMessage(MessageType.REGISTER_RESULT);
                response.put(KeyType.STATUS, panelMessage.getStatus());
                response.put(KeyType.PANELMESSAGE, panelMessage.getMessage());
                break;

            case MessageType.BACKUP:
                System.out.println(request);
                panelMessage = gameService.back_up(request.getString(KeyType.USERNAME));
                response = new GameMessage(MessageType.BACKUP_RESULT);
                response.put(KeyType.STATUS, panelMessage.getStatus());
                response.put(KeyType.PANELMESSAGE, panelMessage.getMessage());
                break;

            case MessageType.SEND_EMAIL:
                panelMessage = gameService.changePassword_sendEmail(request.getString(KeyType.USERNAME), request.getString(KeyType.PASSWORD));

                response = new GameMessage(MessageType.SEND_EMAIL_RESULT);
                response.put(KeyType.STATUS, panelMessage.getStatus());
                response.put(KeyType.PANELMESSAGE, panelMessage.getMessage());
                break;

            case MessageType.CHANGE_PASSWORD:
                panelMessage = gameService.resetPassword(request.getString(KeyType.USERNAME), request.getString(KeyType.PASSWORD), request.getString(KeyType.CODE));
                response = new GameMessage(MessageType.CHANGE_PASSWORD_RESULT);
                response.put(KeyType.STATUS, panelMessage.getStatus());
                response.put(KeyType.PANELMESSAGE, panelMessage.getMessage());
                break;

            case MessageType.PURCHASE:
                panelMessage = gameService.purchase(request.getString(KeyType.PURCHASE_TYPE), request.getString(KeyType.USERNAME));
                response = new GameMessage(MessageType.PURCHASE_RESULT);
                response.put(KeyType.STATUS, panelMessage.getStatus());
                response.put(KeyType.PANELMESSAGE, panelMessage.getMessage());
                break;

            default:
                return createErrorResponse("未知请求类型：" + type);
        }
        return response;
    }
    private GameMessage createErrorResponse(String errorMessage) {
        GameMessage response = new GameMessage(MessageType.ERROR);
        response.put(KeyType.STATUS, "ERROR");
        response.put(KeyType.MESSAGE, errorMessage);
        return response;
    }

}