package org.example.client.net;

import java.io.BufferedReader;

//专用线程接受服务器消息
public class ClientReceiverThread {

    public void run(){
     try{
         BufferedReader reader = SocketClient.getReader();
         String msg;
         while((msg = reader.readLine()) != null){
             System.out.println("【收到服务器消息】" + msg);

             // TODO: 可以根据协议格式解析后分发到界面处理逻辑
         }
    }catch(Exception e){
         System.err.println("[客户端] 接收消息失败：" + e.getMessage());
     }
    }
}
