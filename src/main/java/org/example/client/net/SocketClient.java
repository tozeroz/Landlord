package org.example.client.net;

import org.example.common.model.GameMessage;

import java.net.Socket;
import java.io.*;

//负责连接服务器，发送消息
public class SocketClient {
    private static Socket socket;
    private static BufferedReader in;
    private static PrintWriter out;

    public static void connect(String ip, int port) throws IOException {
        socket = new Socket(ip, port);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()),true);
        System.out.println("Connected to " + ip + ":" + port);

    }

    public static BufferedReader getReader() {
        return in;
    }

    //发送信息
    public static void sendMessage(GameMessage msg){
        if(out != null){
            String json = msg.toJson();
            out.println(json);
            out.flush();
            System.out.println("【客户端已发送】" + json);
        }
    }

    public static void close(){
        try{
            if(socket != null) socket.close();
        }catch(IOException e){
            e.printStackTrace();
        }
    }

}
