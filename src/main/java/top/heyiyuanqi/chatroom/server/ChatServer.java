package top.heyiyuanqi.chatroom.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 聊天室服务器
 * 负责监听客户端连接，维护在线用户列表
 */
public class ChatServer {
    private static final int PORT = 8888;

    // 在线客户端映射表: username -> ClientHandler
    // 使用ConcurrentHashMap保证线程安全
    private static ConcurrentHashMap<String, ClientHandler> onlineClients = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("        聊天室服务器启动中...");
        System.out.println("========================================");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("服务器启动成功，监听端口: " + PORT);
            System.out.println("等待客户端连接...\n");

            while (true) {
                // 阻塞等待客户端连接
                Socket clientSocket = serverSocket.accept();
                System.out.println("新客户端连接: " + clientSocket.getInetAddress().getHostAddress());

                // 为每个客户端创建独立线程处理
                ClientHandler handler = new ClientHandler(clientSocket);
                Thread thread = new Thread(handler);
                thread.start();
            }
        } catch (IOException e) {
            System.err.println("[FATAL] 服务器启动失败: " + e.getMessage());
            System.err.println("[FATAL] 可能原因: 端口" + PORT + "已被占用或权限不足");
        }
    }

    /**
     * 添加在线客户端
     */
    public static void addClient(String username, ClientHandler handler) {
        onlineClients.put(username, handler);
        System.out.println("当前在线用户数: " + onlineClients.size());
    }

    /**
     * 移除在线客户端
     */
    public static void removeClient(String username) {
        onlineClients.remove(username);
        System.out.println("当前在线用户数: " + onlineClients.size());
    }

    /**
     * 广播消息给所有在线用户（除了发送者自己）
     * @param message 消息内容
     * @param excludeUser 排除的用户（发送者自己）
     */
    public static void broadcast(String message, String excludeUser) {
        for (String username : onlineClients.keySet()) {
            if (excludeUser == null || !username.equals(excludeUser)) {
                ClientHandler handler = onlineClients.get(username);
                handler.sendMessage(message);
            }
        }
    }

    /**
     * 发送消息给指定用户
     * @param username 目标用户名
     * @param message 消息内容
     */
    public static void sendToUser(String username, String message) {
        ClientHandler handler = onlineClients.get(username);
        if (handler != null) {
            handler.sendMessage(message);
        } else {
            System.out.println("用户 " + username + " 不在线");
        }
    }

    /**
     * 获取在线用户列表
     * @return 逗号分隔的用户名列表
     */
    public static String getOnlineUsers() {
        return String.join(",", onlineClients.keySet());
    }
}
