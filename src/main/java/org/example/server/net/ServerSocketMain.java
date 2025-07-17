package org.example.server.net;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.example.server.net.SocketSender;

//服务器端监听端口，使用线程池处理客户端连接
public class ServerSocketMain {
    private static final int PORT = 8888;
    private static final int MAX_THREADS = 10;//线程池最大连接

    public static void start(){
        // 创建单例的SocketSender，管理所有客户端连接和消息广播
        SocketSender socketSender = SocketSender.getInstance();

        try(ServerSocket serverSocket = new ServerSocket(PORT)){
            System.out.println("服务器已启动，监听端口：" + PORT);

            //创建一个固定大小的线程池
            ExecutorService pool = Executors.newFixedThreadPool(MAX_THREADS);

            while(true){
                Socket clientSocket = serverSocket.accept();//接受连接请求
                System.out.println("客户端已连接" + clientSocket.getInetAddress());

                //使用线程池处理客户端连接
                pool.execute(new ClientHandler(clientSocket, socketSender));
            }
        }catch(Exception e){
            e.printStackTrace();
        }
    }
}
