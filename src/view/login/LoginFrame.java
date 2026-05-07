package view.login;

import controller.UserController;
import user.User;
import view.FrameUtil;
import view.game.BackgroundPanel;
import view.game.LevelSelectFrame;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class LoginFrame extends JFrame {
    private JTextField username;
    private JPasswordField password;

    public LoginFrame(int width, int height) {
        this.setTitle("登录界面");
        this.setLayout(null);
        this.setSize(width, height);
        initializeUI(width, height);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    }

    private void initializeUI(int width, int height) {
        BackgroundPanel bgLabel = new BackgroundPanel("pictures/登录界面.jpg");
        bgLabel.setBounds(0, 0, width, height);
        bgLabel.setLayout(null);
        this.setContentPane(bgLabel);
        JLabel userLabel = FrameUtil.createJLabel(this, new Point(100, 20), 70, 40, "username:");
        JLabel passLabel = FrameUtil.createJLabel(this, new Point(100, 80), 70, 40, "password:");
        username = new JTextField();
        username.setBounds(170, 20, 120, 40);
        this.add(username);
        password = new JPasswordField();
        password.setBounds(170, 80, 120, 40);
        this.add(password);
        createButtons();
    }

    private void createButtons() {
        JButton submitBtn = FrameUtil.createButton(this, "Login", new Point(20, 140), 100, 40);
        JButton registerBtn = FrameUtil.createButton(this, "Register", new Point(140, 140), 100, 40);
        JButton guestButton = FrameUtil.createButton(this, "Guest", new Point(260, 140), 100, 40);
        submitBtn.addActionListener(e -> handleLogin());
        registerBtn.addActionListener(e -> showRegisterDialog());
        guestButton.addActionListener(e -> handleGuestLogin());
    }

    private void handleLogin() {
        String inputUsername = username.getText().trim();
        String inputPassword = new String(password.getPassword());
        if (inputUsername.isEmpty() || inputPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "用户名和密码不能为空", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (UserController.validateUser(inputUsername) && UserController.passwordCorrect(inputUsername, inputPassword)) {
            User user = new User(inputUsername, inputPassword);
            LevelSelectFrame levelSelectFrame = new LevelSelectFrame(user);
            levelSelectFrame.setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "用户名或密码错误", "错误", JOptionPane.ERROR_MESSAGE);
            password.setText("");
        }
    }

    private void handleGuestLogin() {
        User guestUser = new User("Guest", null);
        LevelSelectFrame levelSelectFrame = new LevelSelectFrame(guestUser);
        levelSelectFrame.setVisible(true);
        this.dispose();
    }

    private void showRegisterDialog() {
        JDialog registerDialog = new JDialog(this, "注册", true);
        registerDialog.setSize(380, 300);
        registerDialog.setLayout(null);
        registerDialog.setLocationRelativeTo(null);
        BackgroundPanel bg = new BackgroundPanel("pictures/登录界面.jpg");
        bg.setBounds(0, 0, 380, 300);
        bg.setLayout(null);
        registerDialog.setContentPane(bg);
        JLabel userLabel = new JLabel("username:");
        userLabel.setBounds(50, 20, 70, 40);
        userLabel.setForeground(Color.WHITE);
        registerDialog.add(userLabel);
        JLabel passLabel = new JLabel("password:");
        passLabel.setBounds(50, 80, 70, 40);
        passLabel.setForeground(Color.WHITE);
        registerDialog.add(passLabel);
        JTextField newUserField = new JTextField();
        newUserField.setBounds(120, 20, 120, 40);
        registerDialog.add(newUserField);
        JPasswordField newPasswordField = new JPasswordField();
        newPasswordField.setBounds(120, 80, 120, 40);
        registerDialog.add(newPasswordField);
        JButton confirm = new JButton("确认注册");
        confirm.setBounds(130, 140, 100, 40);
        registerDialog.add(confirm);
        confirm.addActionListener(e -> handleRegistration(newUserField, newPasswordField, registerDialog));
        registerDialog.setVisible(true);
        registerDialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    }

    private void handleRegistration(JTextField usernameField, JPasswordField passwordField, JDialog dialog) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (!validateRegistrationInput(username, password, dialog)) {
            return;
        }
        try {
            createUserDirectory(username, password);
            JOptionPane.showMessageDialog(dialog, "注册成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(dialog, "注册失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validateRegistrationInput(String username, String password, JDialog dialog) {
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(dialog, "用户名和密码不能为空！", "错误", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (UserController.validateUser(username)) {
            JOptionPane.showMessageDialog(dialog, "用户名已存在！", "错误", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void createUserDirectory(String username, String password) throws IOException {
        String path = String.format("save/%s", username);
        File dir = new File(path);
        if (!dir.mkdirs() && !dir.exists()) {
            throw new IOException("无法创建用户目录");
        }
        Files.write(Path.of(path + "/password.txt"), password.getBytes());
        Files.write(Path.of(path + "/points.txt"), "0".getBytes());
    }
}
