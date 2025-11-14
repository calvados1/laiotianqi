package top.heyiyuanqi.chatroom.server;

import top.heyiyuanqi.chatroom.dao.UserDAO;
import top.heyiyuanqi.chatroom.model.User;

import java.io.*;
import java.net.Socket;
import java.util.Base64;

/**
 * 客户端处理线程
 * 每个连接的客户端对应一个ClientHandler线程
 */
public class ClientHandler implements Runnable {
    private Socket socket;
    private String username;
    private BufferedReader reader;
    private PrintWriter writer;
    private UserDAO userDAO;

    public ClientHandler(Socket socket) {
        this.socket = socket;
        this.userDAO = new UserDAO();
        try {
            this.reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
            this.writer = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
        } catch (IOException e) {
            System.err.println("[ERROR] 初始化客户端IO流失败: " + e.getMessage());
        }
    }

    @Override
    public void run() {
        try {
            String message;
            while ((message = reader.readLine()) != null) {
                System.out.println("收到消息: " + message);
                handleMessage(message);
            }
        } catch (IOException e) {
            System.out.println("客户端断开连接: " + username);
        } finally {
            logout();
        }
    }

    /**
     * 处理客户端消息
     * 协议格式: TYPE|SENDER|RECEIVER|CONTENT
     */
    private void handleMessage(String message) {
        String[] parts = message.split("\\|", 4);
        if (parts.length < 3) {
            sendMessage("ERROR||" + username + "|消息格式错误");
            return;
        }

        String type = parts[0];
        String sender = parts[1];
        String receiver = parts.length > 2 ? parts[2] : "";
        String content = parts.length > 3 ? parts[3] : "";

        switch (type) {
            case "REGISTER":
                handleRegister(sender, receiver);
                break;
            case "LOGIN":
                handleLogin(sender, receiver);
                break;
            case "MESSAGE":
                handleChatMessage(sender, receiver, content);
                break;
            case "FILE":
                handleFileTransfer(sender, receiver, content);
                break;
            case "ONLINE_USERS":
                handleOnlineUsers();
                break;
            case "LOGOUT":
                logout();
                break;
            default:
                sendMessage("ERROR||" + username + "|未知命令类型");
        }
    }

    /**
     * 处理注册
     */
    private void handleRegister(String username, String password) {
        if (userDAO.register(username, password)) {
            sendMessage("REGISTER_SUCCESS||" + username + "|注册成功");
            System.out.println("用户注册成功: " + username);
        } else {
            sendMessage("REGISTER_FAIL||" + username + "|用户名已存在");
        }
    }

    /**
     * 处理登录
     */
    private void handleLogin(String username, String password) {
        User user = userDAO.login(username, password);
        if (user != null) {
            this.username = username;
            ChatServer.addClient(username, this);
            sendMessage("LOGIN_SUCCESS||" + username + "|登录成功");

            // 广播上线消息
            ChatServer.broadcast("SYSTEM||ALL|用户 " + username + " 上线了", null);
            System.out.println("用户登录成功: " + username);
        } else {
            sendMessage("LOGIN_FAIL||" + username + "|用户名或密码错误");
        }
    }

    /**
     * 处理聊天消息
     */
    private void handleChatMessage(String sender, String receiver, String content) {
        if ("ALL".equals(receiver)) {
            // 群发消息
            ChatServer.broadcast("MESSAGE|" + sender + "|ALL|" + content, sender);
        } else {
            // 私聊消息
            ChatServer.sendToUser(receiver, "MESSAGE|" + sender + "|" + receiver + "|" + content);
        }
    }

    /**
     * 处理文件传输
     */
    private void handleFileTransfer(String sender, String receiver, String fileData) {
        // fileData格式: filename:filesize:base64data
        if ("ALL".equals(receiver)) {
            ChatServer.broadcast("FILE|" + sender + "|ALL|" + fileData, sender);
        } else {
            ChatServer.sendToUser(receiver, "FILE|" + sender + "|" + receiver + "|" + fileData);
        }
    }

    /**
     * 获取在线用户列表
     */
    private void handleOnlineUsers() {
        String users = ChatServer.getOnlineUsers();
        sendMessage("ONLINE_USERS||" + username + "|" + users);
    }

    /**
     * 发送消息到客户端
     */
    public void sendMessage(String message) {
        if (writer != null) {
            writer.println(message);
        }
    }

    /**
     * 登出处理
     */
    private void logout() {
        if (username != null) {
            ChatServer.removeClient(username);
            ChatServer.broadcast("SYSTEM||ALL|用户 " + username + " 下线了", null);
            System.out.println("用户下线: " + username);
        }
        try {
            if (reader != null) reader.close();
            if (writer != null) writer.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            System.err.println("[WARN] 关闭客户端连接资源失败 - 用户: " + username + ", 错误: " + e.getMessage());
        }
    }

    public String getUsername() {
        return username;
    }
}
