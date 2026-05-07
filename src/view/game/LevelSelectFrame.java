package view.game;

import model.MapModel;
import user.User;
import view.FrameUtil;

import javax.swing.*;
import java.awt.*;

public class LevelSelectFrame extends JFrame {
    private final User user;

    public LevelSelectFrame(User user) {
        this.user = user;
        this.setTitle("关卡选择界面");
        this.setSize(400, 300);
        this.setLayout(null);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        BackgroundPanel bgLabel = new BackgroundPanel("pictures/关卡选择界面.jpg");
        bgLabel.setBounds(0, 0, 400, 300);
        bgLabel.setLayout(null);
        this.setContentPane(bgLabel);
        JLabel titleLabel = new JLabel("关卡选择", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titleLabel.setBounds(0, 20, 400, 40);
        this.add(titleLabel);
        JButton level1Btn = FrameUtil.createButton(this, "金蝉脱壳", new Point(150, 80), 100, 40);
        JButton level2Btn = FrameUtil.createButton(this, "瞒天过海", new Point(150, 140), 100, 40);
        JButton level3Btn = FrameUtil.createButton(this, "暗度陈仓", new Point(150, 200), 100, 40);
        level1Btn.addActionListener(e -> {
            MapModel mapModel = new MapModel(new int[][]{
                    {1, 7, 7, 1},
                    {1, 7, 7, 1},
                    {3, 2, 2, 6},
                    {3, 4, 5, 6},
                    {0, 4, 5, 0}
            });
            openDifficultySelect(mapModel);
        });
        level2Btn.addActionListener(e -> {
            MapModel mapModel = new MapModel(new int[][]{
                    {7, 7, 0, 0},
                    {7, 7, 2, 2},
                    {3, 4, 1, 1},
                    {3, 4, 5, 6},
                    {1, 1, 5, 6}
            });
            openDifficultySelect(mapModel);
        });
        level3Btn.addActionListener(e -> {
            MapModel mapModel = new MapModel(new int[][]{
                    {1, 7, 7, 1},
                    {3, 7, 7, 6},
                    {3, 1, 1, 6},
                    {4, 2, 2, 5},
                    {4, 0, 0, 5}
            });
            openDifficultySelect(mapModel);
        });
    }

    private void openDifficultySelect(MapModel mapModel) {
        DifficultySelectFrame difficultyFrame = new DifficultySelectFrame(mapModel, user);
        difficultyFrame.setVisible(true);
        this.setVisible(false);
    }
}
