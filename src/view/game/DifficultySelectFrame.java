package view.game;

import model.MapModel;
import user.User;
import view.FrameUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class DifficultySelectFrame extends JFrame {
    private final MapModel mapModel;
    private final User user;

    public DifficultySelectFrame(MapModel mapModel, User user) {
        this.mapModel = mapModel;
        this.user = user;
        this.setTitle("难度选择界面");
        this.setSize(400, 300);
        this.setLayout(null);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        BackgroundPanel bgLabel = new BackgroundPanel("pictures/关卡选择界面.jpg");
        bgLabel.setBounds(0, 0, 400, 300);
        bgLabel.setLayout(null);
        this.setContentPane(bgLabel);
        JLabel titleLabel = new JLabel("难度选择", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titleLabel.setBounds(0, 20, 400, 40);
        this.add(titleLabel);
        JButton easyBtn = FrameUtil.createButton(this, "简单模式", new Point(150, 80), 100, 40);
        JButton mediumBtn = FrameUtil.createButton(this, "困难模式", new Point(150, 140), 100, 40);
        JButton hardBtn = FrameUtil.createButton(this, "地狱模式", new Point(150, 200), 100, 40);
        easyBtn.addActionListener(e -> startGame(-1));
        mediumBtn.addActionListener(e -> startGame(120));
        hardBtn.addActionListener(e -> startGame(60));

        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                LevelSelectFrame levelSelectFrame = new LevelSelectFrame(user);
                levelSelectFrame.setVisible(true);
            }
        });
    }

    private void startGame(int timeLimit) {
        String difficulty;
        if (timeLimit == -1) {
            difficulty = "简单模式";
        } else if (timeLimit == 120) {
            difficulty = "困难模式";
        } else {
            difficulty = "地狱模式";
        }
        GameFrame gameFrame = new GameFrame(600, 600, mapModel, user, getLevelName(), difficulty);
        gameFrame.getGamePanel().setTimeLimit(timeLimit);
        gameFrame.setVisible(true);
        this.dispose();
    }

    private String getLevelName() {
        int[][] map = mapModel.getMatrix();
        if (map[4][0] == 0) {
            return "金蝉脱壳";
        } else if (map[4][0] == 1) {
            return "瞒天过海";
        } else {
            return "暗度陈仓";
        }
    }
}
