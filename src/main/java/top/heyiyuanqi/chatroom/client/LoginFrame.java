package top.heyiyuanqi.chatroom.client;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * 登录/注册界面 - 现代化设计
 */
public class LoginFrame extends JFrame {
    // 主题颜色
    private static final Color PRIMARY_COLOR = new Color(66, 133, 244);      // 蓝色主题
    private static final Color PRIMARY_DARK = new Color(51, 103, 214);       // 深蓝色
    private static final Color BACKGROUND = new Color(250, 251, 252);        // 浅灰背景
    private static final Color TEXT_COLOR = new Color(60, 64, 67);           // 深灰文字
    private static final Color TEXT_LIGHT = new Color(128, 134, 139);        // 浅灰文字
    private static final Color INPUT_BORDER = new Color(218, 220, 224);      // 输入框边框

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private NetworkClient client;

    public LoginFrame() {
        setTitle("聊天室");
        setSize(450, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setUndecorated(false);

        // 设置背景颜色
        getContentPane().setBackground(BACKGROUND);

        initComponents();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(BACKGROUND);
        mainPanel.setBorder(new EmptyBorder(40, 50, 40, 50));

        // 标题区域
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(BACKGROUND);
        titlePanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("欢迎使用聊天室");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 32));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("连接你我，沟通无界");
        subtitleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        subtitleLabel.setForeground(TEXT_LIGHT);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        titlePanel.add(titleLabel);
        titlePanel.add(Box.createVerticalStrut(10));
        titlePanel.add(subtitleLabel);
        mainPanel.add(titlePanel);
        mainPanel.add(Box.createVerticalStrut(50));

        // 用户名输入
        usernameField = new JTextField();
        JPanel usernamePanel = createInputPanel("用户名", usernameField);
        mainPanel.add(usernamePanel);
        mainPanel.add(Box.createVerticalStrut(20));

        // 密码输入
        passwordField = new JPasswordField();
        JPanel passwordPanel = createInputPanel("密码", passwordField);
        mainPanel.add(passwordPanel);
        mainPanel.add(Box.createVerticalStrut(35));

        // 登录按钮
        loginButton = createStyledButton("登录", PRIMARY_COLOR, Color.WHITE);
        loginButton.addActionListener(e -> login());
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(loginButton);
        mainPanel.add(Box.createVerticalStrut(15));

        // 注册按钮
        registerButton = createStyledButton("注册账号", BACKGROUND, PRIMARY_COLOR);
        registerButton.setBackground(Color.WHITE);
        registerButton.addActionListener(e -> register());
        registerButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(registerButton);

        // 底部提示
        mainPanel.add(Box.createVerticalStrut(30));
        JLabel hintLabel = new JLabel("按 Enter 键快速登录");
        hintLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        hintLabel.setForeground(TEXT_LIGHT);
        hintLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(hintLabel);

        add(mainPanel);

        // 回车登录
        ActionListener enterAction = e -> login();
        usernameField.addActionListener(enterAction);
        passwordField.addActionListener(enterAction);
    }

    /**
     * 创建输入面板
     */
    private JPanel createInputPanel(String labelText, JTextField field) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BACKGROUND);
        panel.setMaximumSize(new Dimension(350, 80));
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("微软雅黑", Font.BOLD, 14));
        label.setForeground(TEXT_COLOR);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setPreferredSize(new Dimension(350, 20));
        label.setMaximumSize(new Dimension(350, 20));
        panel.add(label);
        panel.add(Box.createVerticalStrut(8));

        field.setFont(new Font("微软雅黑", Font.PLAIN, 15));
        field.setPreferredSize(new Dimension(350, 45));
        field.setMaximumSize(new Dimension(350, 45));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INPUT_BORDER, 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        // 焦点效果
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                        BorderFactory.createEmptyBorder(10, 15, 10, 15)
                ));
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(INPUT_BORDER, 1),
                        BorderFactory.createEmptyBorder(10, 15, 10, 15)
                ));
            }
        });

        panel.add(field);
        return panel;
    }

    /**
     * 创建样式化按钮
     */
    private JButton createStyledButton(String text, Color bgColor, Color fgColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // 背景
                if (getModel().isPressed()) {
                    g2.setColor(PRIMARY_DARK);
                } else if (getModel().isRollover() && bgColor.equals(PRIMARY_COLOR)) {
                    g2.setColor(PRIMARY_DARK);
                } else {
                    g2.setColor(bgColor);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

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

        button.setFont(new Font("微软雅黑", Font.BOLD, 16));
        button.setPreferredSize(new Dimension(350, 48));
        button.setMaximumSize(new Dimension(350, 48));
        button.setForeground(fgColor);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // 鼠标悬停效果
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

    /**
     * 登录
     */
    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            showStyledMessage("用户名和密码不能为空", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 禁用按钮防止重复点击
        loginButton.setEnabled(false);
        loginButton.setText("登录中...");

        // 使用新线程处理网络请求，避免阻塞UI
        new Thread(() -> {
            try {
                client = new NetworkClient("localhost", 8888);
                client.sendMessage("LOGIN|" + username + "|" + password + "|");

                String response = client.receiveMessage();
                SwingUtilities.invokeLater(() -> {
                    if (response != null && response.startsWith("LOGIN_SUCCESS")) {
                        // 打开聊天窗口
                        ChatFrame chatFrame = new ChatFrame(username, client);
                        chatFrame.setVisible(true);
                        this.dispose();
                    } else {
                        showStyledMessage("用户名或密码错误", "登录失败", JOptionPane.ERROR_MESSAGE);
                        client.close();
                        loginButton.setEnabled(true);
                        loginButton.setText("登录");
                    }
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    showStyledMessage("连接服务器失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                    loginButton.setEnabled(true);
                    loginButton.setText("登录");
                });
            }
        }).start();
    }

    /**
     * 注册
     */
    private void register() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            showStyledMessage("用户名和密码不能为空", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        registerButton.setEnabled(false);
        registerButton.setText("注册中...");

        new Thread(() -> {
            try {
                NetworkClient tempClient = new NetworkClient("localhost", 8888);
                tempClient.sendMessage("REGISTER|" + username + "|" + password + "|");

                String response = tempClient.receiveMessage();
                SwingUtilities.invokeLater(() -> {
                    if (response != null && response.startsWith("REGISTER_SUCCESS")) {
                        showStyledMessage("注册成功！请登录", "成功", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        showStyledMessage("用户名已存在", "注册失败", JOptionPane.ERROR_MESSAGE);
                    }
                    tempClient.close();
                    registerButton.setEnabled(true);
                    registerButton.setText("注册账号");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    showStyledMessage("连接服务器失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                    registerButton.setEnabled(true);
                    registerButton.setText("注册账号");
                });
            }
        }).start();
    }

    /**
     * 显示样式化消息对话框
     */
    private void showStyledMessage(String message, String title, int type) {
        UIManager.put("OptionPane.messageFont", new Font("微软雅黑", Font.PLAIN, 14));
        UIManager.put("OptionPane.buttonFont", new Font("微软雅黑", Font.BOLD, 13));
        JOptionPane.showMessageDialog(this, message, title, type);
    }

    public static void main(String[] args) {
        // 设置全局UI样式
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("异常");
        }

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
