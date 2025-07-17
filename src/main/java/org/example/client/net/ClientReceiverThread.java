package org.example.client.net;

import org.example.client.controller.GameDispatcher;
import org.example.common.model.GameMessage;

import java.io.BufferedReader;

//专用线程接受服务器消息
public class ClientReceiverThread implements Runnable{

    public void run(){
     try{
         BufferedReader reader = SocketClient.getReader();
         String line;
         while((line = reader.readLine()) != null){
             System.out.println("【收到服务器消息】" + line);

             // 解析成 GameMessage 对象
             GameMessage msg = GameMessage.fromJson(line);
             GameDispatcher.getInstance().dispatch(msg);
             // 分发给统一处理模块
         }
    }catch(Exception e){
         System.err.println("[客户端] 接收消息失败：" + e.getMessage());
     }
    }
}
