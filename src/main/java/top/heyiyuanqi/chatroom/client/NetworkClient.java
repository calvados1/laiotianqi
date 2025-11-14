package top.heyiyuanqi.chatroom.client;

import java.io.*;
import java.net.Socket;

/**
 * 网络客户端
 * 负责与服务器的Socket通信
 */
public class NetworkClient {
    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;
    private MessageListener listener;

    public NetworkClient(String host, int port) throws IOException {
        this.socket = new Socket(host, port);
        this.reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
        this.writer = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
    }

    /**
     * 发送消息到服务器
     */
    public void sendMessage(String message) {
        if (writer != null) {
            writer.println(message);
        }
    }

    /**
     * 接收一条消息（阻塞）
     */
    public String receiveMessage() throws IOException {
        return reader.readLine();
    }

    /**
     * 设置消息监听器
     */
    public void setMessageListener(MessageListener listener) {
        this.listener = listener;
        // 启动接收线程
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String message;
                    while ((message = reader.readLine()) != null) {
                        if (listener != null) {
                            listener.onMessageReceived(message);
                        }
                    }
                } catch (IOException e) {
                    if (listener != null) {
                        listener.onDisconnected();
                    }
                }
            }
        }).start();
    }

    /**
     * 关闭连接
     */
    public void close() {
        try {
            if (reader != null) reader.close();
            if (writer != null) writer.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            System.out.println("关闭失败");
        }
    }

    /**
     * 消息监听器接口
     */
    public interface MessageListener {
        void onMessageReceived(String message);
        void onDisconnected();
    }
}
