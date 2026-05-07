package view.login;

import view.game.BackgroundPanel;

import javax.swing.*;
import java.awt.*;

public class WelcomeFrame extends JFrame {
    private LoginFrame loginFrame;

    public WelcomeFrame(int width, int height) {
        this.setTitle("欢迎界面");
        this.setSize(width, height);
        this.setLayout(null);
        this.setResizable(false);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.getContentPane().setBackground(new Color(245, 245, 255));
        BackgroundPanel bgLabel = new BackgroundPanel("pictures/欢迎界面.jpg");
        bgLabel.setBounds(0, 0, width, height);
        bgLabel.setLayout(null);
        this.setContentPane(bgLabel);
        JLabel titleLabel = new JLabel("华容道", SwingConstants.CENTER);
        titleLabel.setFont(new Font("华文行楷", Font.BOLD, 120));
        titleLabel.setForeground(new Color(70, 130, 180));
        titleLabel.setBounds(0, 70, width, 120);
        this.add(titleLabel);
        JLabel welcomeLabel = new JLabel("曹操正等着你勒", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 24));
        welcomeLabel.setForeground(new Color(60, 60, 60));
        welcomeLabel.setBounds(0, 200, width, 30);
        this.add(welcomeLabel);
        JLabel authorLabel = new JLabel("作者：Justin、Maggie", SwingConstants.CENTER);
        authorLabel.setFont(new Font("微软雅黑", Font.ITALIC, 14));
        authorLabel.setForeground(new Color(120, 120, 120));
        authorLabel.setBounds(0, 250, width, 30);
        this.add(authorLabel);
        JButton startButton = new JButton("登录界面");
        startButton.setFont(new Font("微软雅黑", Font.BOLD, 18));
        startButton.setBackground(new Color(135, 206, 250));
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        startButton.setBounds(width / 2 - 70, 300, 140, 40);
        startButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        startButton.addActionListener(e -> {
            if (loginFrame != null) {
                loginFrame.setVisible(true);
            }
            setVisible(false);
            dispose();
        });
        this.add(startButton);
        this.setLocationRelativeTo(null);
    }

    public void setLoginFrame(LoginFrame loginFrame) {
        this.loginFrame = loginFrame;
    }
}
