package view.game;

import controller.GameController;
import controller.UserController;
import model.MapModel;
import sound.AudioPlayer;
import user.User;
import view.FrameUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class GameFrame extends JFrame {
    private GameController controller;
    private GamePanel gamePanel;
    private final User user;
    private JLabel pointsLabel;
    private final String levelName;
    private final String difficulty;
    private static AudioPlayer bgMusic;

    public GameFrame(int width, int height, MapModel mapModel, User user, String levelName, String difficulty) {
        this.levelName = levelName;
        this.difficulty = difficulty;
        this.user = user;
        initializeFrame(width, height);
        initializeGamePanel(mapModel, width, height);
        createControls(width);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setupWindowListeners();
        gamePanel.requestFocusInWindow();
    }

    private void initializeFrame(int width, int height) {
        this.setTitle("游戏界面");
        this.setLayout(null);
        this.setSize(width, height);
        BackgroundPanel bgLabel = new BackgroundPanel("pictures/欢迎界面.jpg");
        bgLabel.setBounds(0, 0, width, height);
        bgLabel.setLayout(null);
        this.setContentPane(bgLabel);
    }

    private void initializeGamePanel(MapModel mapModel, int width, int height) {
        gamePanel = new GamePanel(mapModel);
        gamePanel.setLocation(30, height / 2 - gamePanel.getHeight() / 2);
        gamePanel.setUser(user);
        this.add(gamePanel);
        this.controller = new GameController(gamePanel, mapModel, user);
        JLabel nameLabel = FrameUtil.createJLabel(this, String.format("%s - %s", this.levelName, this.difficulty),
                new Font("微软雅黑", Font.BOLD, 22), new Point(30, 5), 300, 40);
        JLabel timeLabel = FrameUtil.createJLabel(this, "Time: 0",
                new Font("serif", Font.ITALIC, 22), new Point(30, 45), 150, 40);
        JLabel stepLabel = FrameUtil.createJLabel(this, "Step: 0",
                new Font("serif", Font.ITALIC, 22), new Point(150, 45), 150, 40);
        int totalPoints = UserController.loadUserPoints(user.getUsername());
        pointsLabel = FrameUtil.createJLabel(this, "Point: " + totalPoints,
                new Font("serif", Font.ITALIC, 22), new Point(260, 45), 150, 40);
        gamePanel.setTimeLabel(timeLabel);
        gamePanel.setStepLabel(stepLabel);
    }

    private void createControls(int width) {
        JLabel userLabel = FrameUtil.createJLabel(this, user.getUsername(), new Font("serif", Font.ITALIC, 22), new Point(280, 3), 180, 50);
        JButton restartBtn = FrameUtil.createButton(this, "Restart", new Point(400, 20), 150, 80);
        JButton undoBtn = FrameUtil.createButton(this, "Undo", new Point(400, 100), 150, 80);
        JButton loadBtn = FrameUtil.createButton(this, "Load", new Point(400, 180), 150, 80);
        JButton saveBtn = FrameUtil.createButton(this, "Save", new Point(400, 260), 150, 80);
        JButton upBtn = FrameUtil.createButton(this, "↑", new Point(450, 350), 50, 50);
        JButton downBtn = FrameUtil.createButton(this, "↓", new Point(450, 450), 50, 50);
        JButton leftBtn = FrameUtil.createButton(this, "←", new Point(400, 400), 50, 50);
        JButton rightBtn = FrameUtil.createButton(this, "→", new Point(500, 400), 50, 50);
        JButton backBtn = FrameUtil.createButton(this, "难度选择", new Point(35, 510), 150, 40);
        JButton musicBtn = FrameUtil.createButton(this, "关闭音乐", new Point(200, 510), 150, 40);
        restartBtn.addActionListener(e -> {
            controller.restartGame();
            gamePanel.requestFocusInWindow();
        });
        undoBtn.addActionListener(e -> {
            gamePanel.undo();
            gamePanel.requestFocusInWindow();
        });
        loadBtn.addActionListener(e -> {
            String path1 = String.format("save/%s/data.txt", user.getUsername());
            String path2 = String.format("save/%s/step.txt", user.getUsername());
            controller.loadGame(path1, path2);
            gamePanel.requestFocusInWindow();
        });
        saveBtn.addActionListener(e -> {
            controller.saveGame(user);
            JOptionPane.showMessageDialog(gamePanel, "游戏已成功保存!");
            gamePanel.requestFocusInWindow();
        });
        upBtn.addActionListener(e -> {
            gamePanel.doMoveUp();
            gamePanel.requestFocusInWindow();
        });
        downBtn.addActionListener(e -> {
            gamePanel.doMoveDown();
            gamePanel.requestFocusInWindow();
        });
        leftBtn.addActionListener(e -> {
            gamePanel.doMoveLeft();
            gamePanel.requestFocusInWindow();
        });
        rightBtn.addActionListener(e -> {
            gamePanel.doMoveRight();
            gamePanel.requestFocusInWindow();
        });
        bgMusic = new AudioPlayer("music/_- 卧龙吟.wav");
        bgMusic.play();
        musicBtn.addActionListener(e -> {
            if (bgMusic.isPlaying()) {
                bgMusic.stop();
                musicBtn.setText("打开音乐");
            } else {
                bgMusic.play();
                musicBtn.setText("关闭音乐");
            }
        });
        backBtn.addActionListener(e -> {
            stopMusic();
            Window window = SwingUtilities.getWindowAncestor(backBtn);
            if (window != null) {
                window.dispose();
                DifficultySelectFrame difficultySelectFrame = new DifficultySelectFrame(gamePanel.getModel(), user);
                difficultySelectFrame.setVisible(true);
            }
        });
        boolean isGuestUser = "guest".equalsIgnoreCase(user.getUsername());
        if (isGuestUser) {
            saveBtn.setEnabled(false);
            loadBtn.setEnabled(false);
        }
    }

    public static void stopMusic() {
        if (bgMusic != null) {
            bgMusic.stop();
        }
    }


    private void setupWindowListeners() {
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (!controller.isGameSaved() && !"guest".equalsIgnoreCase(user.getUsername())) {
                    int choice = JOptionPane.showConfirmDialog(
                            null, "是否保存游戏进度？", "退出游戏",
                            JOptionPane.YES_NO_OPTION);
                    if (choice == JOptionPane.YES_OPTION) {
                        controller.saveGame(user);
                    }
                }
                System.exit(0);
            }
        });
        this.addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                gamePanel.requestFocusInWindow();
            }
        });
    }

    public GamePanel getGamePanel() {
        return gamePanel;
    }

    public String getLevelName() {
        return levelName;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void updatePoints(int newPoints) {
        if (pointsLabel != null) {
            pointsLabel.setText("Point: " + newPoints);
        }
    }
}
