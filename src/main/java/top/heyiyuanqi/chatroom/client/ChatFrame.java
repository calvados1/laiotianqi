package top.heyiyuanqi.chatroom.client;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;

/**
 * 聊天主界面 - 现代化设计
 */
public class ChatFrame extends JFrame {
    // 主题颜色
    private static final Color PRIMARY_COLOR = new Color(66, 133, 244);
    private static final Color PRIMARY_DARK = new Color(51, 103, 214);
    private static final Color BACKGROUND = new Color(245, 246, 247);
    private static final Color SIDEBAR_BG = new Color(255, 255, 255);
    private static final Color CHAT_BG = new Color(255, 255, 255);
    private static final Color TEXT_COLOR = new Color(60, 64, 67);
    private static final Color TEXT_LIGHT = new Color(128, 134, 139);
    private static final Color BORDER_COLOR = new Color(218, 220, 224);

    private String username;
    private NetworkClient client;

    private JTextArea chatArea;
    private JTextField messageField;
    private JButton sendButton;
    private JButton sendFileButton;
    private JList<String> userList;
    private DefaultListModel<String> userListModel;
    private JComboBox<String> targetComboBox;
    private JLabel onlineCountLabel;

    private SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");

    public ChatFrame(String username, NetworkClient client) {
        this.username = username;
        this.client = client;

        setTitle("聊天室 - " + username);
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(800, 500));

        getContentPane().setBackground(BACKGROUND);

        initComponents();
        initListeners();
        requestOnlineUsers();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 0));

        // 左侧用户列表面板
        JPanel leftPanel = createLeftPanel();
        add(leftPanel, BorderLayout.WEST);

        // 右侧聊天面板
        JPanel rightPanel = createRightPanel();
        add(rightPanel, BorderLayout.CENTER);
    }

    /**
     * 创建左侧用户列表面板
     */
    private JPanel createLeftPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(SIDEBAR_BG);
        panel.setPreferredSize(new Dimension(220, 0));
        panel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_COLOR));

        // 顶部标题
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(SIDEBAR_BG);
        headerPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("在线用户");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        titleLabel.setForeground(TEXT_COLOR);

        onlineCountLabel = new JLabel("0人在线");
        onlineCountLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        onlineCountLabel.setForeground(TEXT_LIGHT);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(onlineCountLabel, BorderLayout.EAST);
        panel.add(headerPanel, BorderLayout.NORTH);

        // 用户列表
        userListModel = new DefaultListModel<>();
        userList = new JList<>(userListModel);
        userList.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        userList.setBackground(SIDEBAR_BG);
        userList.setSelectionBackground(new Color(232, 240, 254));
        userList.setSelectionForeground(PRIMARY_COLOR);
        userList.setBorder(new EmptyBorder(5, 15, 5, 15));
        userList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                label.setBorder(new EmptyBorder(8, 10, 8, 10));
                label.setOpaque(isSelected);
                if (value.equals(username)) {
                    label.setText("● " + value + " (我)");
                    label.setForeground(PRIMARY_COLOR);
                    label.setFont(label.getFont().deriveFont(Font.BOLD));
                } else {
                    label.setText("● " + value);
                }
                return label;
            }
        });

        JScrollPane userScrollPane = new JScrollPane(userList);
        userScrollPane.setBorder(null);
        userScrollPane.getViewport().setBackground(SIDEBAR_BG);
        panel.add(userScrollPane, BorderLayout.CENTER);

        // 底部刷新按钮
        JButton refreshButton = createStyledButton("刷新列表", Color.WHITE, PRIMARY_COLOR, false);
        refreshButton.addActionListener(e -> requestOnlineUsers());
        refreshButton.setPreferredSize(new Dimension(0, 45));
        refreshButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
                new EmptyBorder(8, 15, 8, 15)
        ));
        panel.add(refreshButton, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * 创建右侧聊天面板
     */
    private JPanel createRightPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CHAT_BG);

        // 顶部信息栏
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                new EmptyBorder(12, 20, 12, 20)
        ));

        JLabel chatTitleLabel = new JLabel("聊天室");
        chatTitleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        chatTitleLabel.setForeground(TEXT_COLOR);

        JPanel targetPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        targetPanel.setBackground(Color.WHITE);
        JLabel targetLabel = new JLabel("发送给:");
        targetLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        targetLabel.setForeground(TEXT_LIGHT);

        targetComboBox = new JComboBox<>(new String[]{"所有人"});
        targetComboBox.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        targetComboBox.setBackground(Color.WHITE);
        targetComboBox.setPreferredSize(new Dimension(120, 30));

        targetPanel.add(targetLabel);
        targetPanel.add(targetComboBox);

        topPanel.add(chatTitleLabel, BorderLayout.WEST);
        topPanel.add(targetPanel, BorderLayout.EAST);
        panel.add(topPanel, BorderLayout.NORTH);

        // 聊天消息区
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setBackground(CHAT_BG);
        chatArea.setForeground(TEXT_COLOR);
        chatArea.setMargin(new Insets(15, 15, 15, 15));

        JScrollPane chatScrollPane = new JScrollPane(chatArea);
        chatScrollPane.setBorder(null);
        chatScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        panel.add(chatScrollPane, BorderLayout.CENTER);

        // 底部输入区
        JPanel bottomPanel = createBottomPanel();
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * 创建底部输入面板
     */
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
                new EmptyBorder(15, 20, 15, 20)
        ));

        // 消息输入框
        messageField = new JTextField();
        messageField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        messageField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(10, 15, 10, 15)
        ));
        messageField.addActionListener(e -> sendMessage());

        // 焦点效果
        messageField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                messageField.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                        new EmptyBorder(10, 15, 10, 15)
                ));
            }

            @Override
            public void focusLost(FocusEvent e) {
                messageField.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_COLOR, 1),
                        new EmptyBorder(10, 15, 10, 15)
                ));
            }
        });

        panel.add(messageField, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(Color.WHITE);

        sendFileButton = createStyledButton("文件", Color.WHITE, TEXT_COLOR, false);
        sendFileButton.addActionListener(e -> sendFile());
        sendFileButton.setPreferredSize(new Dimension(80, 40));

        sendButton = createStyledButton("发送", PRIMARY_COLOR, Color.WHITE, true);
        sendButton.addActionListener(e -> sendMessage());
        sendButton.setPreferredSize(new Dimension(100, 40));

        buttonPanel.add(sendFileButton);
        buttonPanel.add(sendButton);
        panel.add(buttonPanel, BorderLayout.EAST);

        return panel;
    }

    /**
     * 创建样式化按钮
     */
    private JButton createStyledButton(String text, Color bgColor, Color fgColor, boolean isPrimary) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // 背景
                if (getModel().isPressed()) {
                    g2.setColor(isPrimary ? PRIMARY_DARK : BORDER_COLOR);
                } else if (getModel().isRollover()) {
                    g2.setColor(isPrimary ? PRIMARY_DARK : new Color(245, 246, 247));
                } else {
                    g2.setColor(bgColor);
                }

                if (!isPrimary) {
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.setColor(BORDER_COLOR);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                } else {
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                }

                // 文字
                g2.setColor(fgColor);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);

                g2.dispose();
            }
        };

        button.setFont(new Font("微软雅黑", Font.BOLD, 14));
        button.setForeground(fgColor);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.repaint();
            }
        });

        return button;
    }

    private void initListeners() {
        client.setMessageListener(new NetworkClient.MessageListener() {
            @Override
            public void onMessageReceived(String message) {
                handleServerMessage(message);
            }

            @Override
            public void onDisconnected() {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(ChatFrame.this,
                            "与服务器断开连接", "连接断开", JOptionPane.WARNING_MESSAGE);
                    System.exit(0);
                });
            }
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int choice = JOptionPane.showConfirmDialog(ChatFrame.this,
                        "确定要退出吗？", "退出确认", JOptionPane.YES_NO_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                    client.sendMessage("LOGOUT|" + username + "||");
                    client.close();
                    System.exit(0);
                }
            }
        });
    }

    private void sendMessage() {
        String content = messageField.getText().trim();
        if (content.isEmpty()) {
            return;
        }

        String target = getSelectedTarget();
        String message = "MESSAGE|" + username + "|" + target + "|" + content;
        client.sendMessage(message);

        appendMessage("我", target, content);
        messageField.setText("");
    }

    private void sendFile() {
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();

            if (file.length() > 5 * 1024 * 1024) {
                JOptionPane.showMessageDialog(this, "文件大小不能超过5MB", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                FileInputStream fis = new FileInputStream(file);
                byte[] fileData = new byte[(int) file.length()];
                fis.read(fileData);
                fis.close();

                String base64Data = Base64.getEncoder().encodeToString(fileData);
                String target = getSelectedTarget();
                String fileInfo = file.getName() + ":" + file.length() + ":" + base64Data;
                String message = "FILE|" + username + "|" + target + "|" + fileInfo;

                client.sendMessage(message);
                appendSystemMessage("向 " + target + " 发送文件: " + file.getName());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "文件发送失败: " + ex.getMessage(),
                        "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private String getSelectedTarget() {
        String selected = (String) targetComboBox.getSelectedItem();
        return "所有人".equals(selected) ? "ALL" : selected;
    }

    private void requestOnlineUsers() {
        client.sendMessage("ONLINE_USERS|" + username + "||");
    }

    private void handleServerMessage(String message) {
        String[] parts = message.split("\\|", 4);
        if (parts.length < 3) return;

        String type = parts[0];
        String sender = parts[1];
        String receiver = parts[2];
        String content = parts.length > 3 ? parts[3] : "";

        switch (type) {
            case "MESSAGE":
                appendMessage(sender, receiver, content);
                break;
            case "FILE":
                handleFileReceive(sender, content);
                break;
            case "SYSTEM":
                appendSystemMessage(content);
                requestOnlineUsers();
                break;
            case "ONLINE_USERS":
                updateOnlineUsers(content);
                break;
        }
    }

    private void handleFileReceive(String sender, String fileInfo) {
        String[] parts = fileInfo.split(":", 3);
        if (parts.length < 3) return;

        String filename = parts[0];
        String filesize = parts[1];
        String base64Data = parts[2];

        int choice = JOptionPane.showConfirmDialog(this,
                "收到 " + sender + " 发送的文件: " + filename + " (" + filesize + " 字节)\n是否保存？",
                "接收文件", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setSelectedFile(new File(filename));
            int result = fileChooser.showSaveDialog(this);

            if (result == JFileChooser.APPROVE_OPTION) {
                try {
                    byte[] fileData = Base64.getDecoder().decode(base64Data);
                    FileOutputStream fos = new FileOutputStream(fileChooser.getSelectedFile());
                    fos.write(fileData);
                    fos.close();
                    appendSystemMessage("文件已保存: " + fileChooser.getSelectedFile().getAbsolutePath());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "文件保存失败: " + ex.getMessage(),
                            "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private void updateOnlineUsers(String users) {
        SwingUtilities.invokeLater(() -> {
            userListModel.clear();
            targetComboBox.removeAllItems();
            targetComboBox.addItem("所有人");

            if (!users.isEmpty()) {
                String[] userArray = users.split(",");
                onlineCountLabel.setText(userArray.length + "人在线");

                for (String user : userArray) {
                    userListModel.addElement(user);
                    if (!user.equals(username)) {
                        targetComboBox.addItem(user);
                    }
                }
            } else {
                onlineCountLabel.setText("0人在线");
            }
        });
    }

    private void appendMessage(String sender, String receiver, String content) {
        SwingUtilities.invokeLater(() -> {
            String time = timeFormat.format(new Date());
            String target = "ALL".equals(receiver) ? "所有人" : receiver;
            chatArea.append(String.format("[%s] %s → %s\n  %s\n\n", time, sender, target, content));
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        });
    }

    private void appendSystemMessage(String content) {
        SwingUtilities.invokeLater(() -> {
            String time = timeFormat.format(new Date());
            chatArea.append(String.format("[%s] 📢 系统消息\n  %s\n\n", time, content));
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        });
    }
}
