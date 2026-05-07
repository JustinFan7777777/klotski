package view.game;

import controller.GameController;
import controller.UserController;
import model.Direction;
import model.MapModel;
import sound.SoundEffect;
import user.User;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class GamePanel extends ListenerPanel {
    private static final int GRID_SIZE = 80;
    private static final Image CAOCAO_IMAGE = new ImageIcon("pictures/曹操.jpg").getImage();
    private static final Image XIAOBING_IMAGE = new ImageIcon("pictures/小兵.jpg").getImage();
    private static final Image ZHANGFEI_IMAGE = new ImageIcon("pictures/张飞（横）.jpg").getImage();
    private static final Image GUANYU_IMAGE = new ImageIcon("pictures/关羽（竖）.jpg").getImage();
    private static final Image LVBU_IMAGE = new ImageIcon("pictures/吕布（竖）.jpg").getImage();
    private static final Image ZHAOYUN_IMAGE = new ImageIcon("pictures/赵云（竖）.jpg").getImage();
    private static final Image ZHUGELIANG_IMAGE = new ImageIcon("pictures/诸葛亮（竖）.jpg").getImage();
    private final List<BoxComponent> boxes = new ArrayList<>();
    private final MapModel model;
    private GameController controller;
    private BoxComponent selectedBox;
    private User user;
    private int steps;
    private int seconds;
    private boolean gameIsOver;
    private int timeLimit = -1;
    private JLabel stepLabel;
    private JLabel timeLabel;
    private Timer timer;
    private final Stack<int[][]> history = new Stack<>();
    private final SoundEffect moveSound = new SoundEffect("music/移动音效.wav");

    public GamePanel(MapModel model) {
        this.model = model;
        setUpPanel();
        initialGame();
    }

    private void setUpPanel() {
        this.setVisible(true);
        this.setFocusable(true);
        this.setLayout(null);
        this.setSize(model.getWidth() * GRID_SIZE + 4, model.getHeight() * GRID_SIZE + 4);
    }

    public int[][] deepCopy(int[][] src) {
        int[][] copy = new int[src.length][];
        for (int i = 0; i < src.length; i++) {
            copy[i] = src[i].clone();
        }
        return copy;
    }

    public void clearAllBoxFromPanel() {
        for (BoxComponent box : boxes) {
            removeBoxFromPanel(box);
        }
        this.boxes.clear();
        this.repaint();
    }

    public void removeBoxFromPanel(BoxComponent box) {
        this.remove(box);
        this.revalidate();
    }

    public void setTimeLabel(JLabel timeLabel) {
        this.timeLabel = timeLabel;
    }

    public void setTimeLimit(int timeLimit) {
        this.timeLimit = timeLimit;
    }

    public void setSteps(int steps) {
        this.steps = steps;
    }

    private void startTimer() {
        if (timer != null) timer.stop();
        seconds = 0;
        if (timeLabel != null) timeLabel.setText("Time: 0s");
        timer = new Timer(1000, e -> {
            seconds++;
            if (timeLabel != null) timeLabel.setText("Time: " + seconds + "s");
            if (timeLimit > 0 && seconds >= timeLimit && !gameIsOver) {
                gameOver();
            }
        });
        timer.start();
    }

    public void initialGame() {
        this.steps = 0;
        if (stepLabel != null) {
            stepLabel.setText(String.format("Step: %d", this.steps));
        }
        int[][] map = new int[model.getHeight()][model.getWidth()];
        for (int i = 0; i < map.length; i++) {
            for (int j = 0; j < map[0].length; j++) {
                map[i][j] = model.getId(i, j);
            }
        }
        for (int i = 0; i < map.length; i++) {
            for (int j = 0; j < map[0].length; j++) {
                BoxComponent box = getBoxComponent(map, i, j);
                if (box != null) {
                    box.setLocation(j * GRID_SIZE + 2, i * GRID_SIZE + 2);
                    boxes.add(box);
                    this.add(box);
                }
            }
        }
        this.repaint();
        startTimer();
    }

    private BoxComponent getBoxComponent(int[][] map, int i, int j) {
        BoxComponent box = null;
        if (map[i][j] == 1) {
            box = new BoxComponent(Color.ORANGE, i, j, XIAOBING_IMAGE);
            box.setSize(GRID_SIZE, GRID_SIZE);
            map[i][j] = 0;
        } else if (map[i][j] == 2) {
            box = new BoxComponent(Color.PINK, i, j, ZHANGFEI_IMAGE);
            box.setSize(GRID_SIZE * 2, GRID_SIZE);
            map[i][j] = 0;
            map[i][j + 1] = 0;
        } else if (map[i][j] == 3) {
            box = new BoxComponent(Color.BLUE, i, j, GUANYU_IMAGE);
            box.setSize(GRID_SIZE, GRID_SIZE * 2);
            map[i][j] = 0;
            map[i + 1][j] = 0;
        } else if (map[i][j] == 4) {
            box = new BoxComponent(Color.BLUE, i, j, LVBU_IMAGE);
            box.setSize(GRID_SIZE, GRID_SIZE * 2);
            map[i][j] = 0;
            map[i + 1][j] = 0;
        } else if (map[i][j] == 5) {
            box = new BoxComponent(Color.BLUE, i, j, ZHAOYUN_IMAGE);
            box.setSize(GRID_SIZE, GRID_SIZE * 2);
            map[i][j] = 0;
            map[i + 1][j] = 0;
        } else if (map[i][j] == 6) {
            box = new BoxComponent(Color.BLUE, i, j, ZHUGELIANG_IMAGE);
            box.setSize(GRID_SIZE, GRID_SIZE * 2);
            map[i][j] = 0;
            map[i + 1][j] = 0;
        } else if (map[i][j] == 7) {
            box = new BoxComponent(Color.GREEN, i, j, CAOCAO_IMAGE);
            box.setSize(GRID_SIZE * 2, GRID_SIZE * 2);
            map[i][j] = 0;
            map[i + 1][j] = 0;
            map[i][j + 1] = 0;
            map[i + 1][j + 1] = 0;
        }
        return box;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.LIGHT_GRAY);
        g.fillRect(0, 0, this.getWidth(), this.getHeight());
        Border border = BorderFactory.createLineBorder(Color.DARK_GRAY, 2);
        this.setBorder(border);
    }

    @Override
    public void doMouseClick(Point point) {
        Component component = this.getComponentAt(point);
        if (component instanceof BoxComponent clickedComponent) {
            if (selectedBox == null) {
                selectedBox = clickedComponent;
                selectedBox.setSelected(true);
            } else if (selectedBox != clickedComponent) {
                selectedBox.setSelected(false);
                clickedComponent.setSelected(true);
                selectedBox = clickedComponent;
            } else {
                clickedComponent.setSelected(false);
                selectedBox = null;
            }
        }
    }

    @Override
    public void doMoveRight() {
        System.out.println("Click VK_RIGHT");
        if (selectedBox != null) {
            if (canMove(selectedBox, Direction.RIGHT)) {
                history.push(deepCopy(model.getMatrix()));
                if (controller.doMove(selectedBox.getRow(), selectedBox.getCol(), Direction.RIGHT)) {
                    moveSound.play();
                    afterMove();
                }
            }
        }
    }

    @Override
    public void doMoveLeft() {
        System.out.println("Click VK_LEFT");
        if (selectedBox != null) {
            if (canMove(selectedBox, Direction.LEFT)) {
                history.push(deepCopy(model.getMatrix()));
                if (controller.doMove(selectedBox.getRow(), selectedBox.getCol(), Direction.LEFT)) {
                    moveSound.play();
                    afterMove();
                }
            }
        }
    }

    @Override
    public void doMoveUp() {
        System.out.println("Click VK_Up");
        if (selectedBox != null) {
            if (canMove(selectedBox, Direction.UP)) {
                history.push(deepCopy(model.getMatrix()));
                if (controller.doMove(selectedBox.getRow(), selectedBox.getCol(), Direction.UP)) {
                    moveSound.play();
                    afterMove();
                }
            }
        }
    }

    @Override
    public void doMoveDown() {
        System.out.println("Click VK_DOWN");
        if (selectedBox != null) {
            if (canMove(selectedBox, Direction.DOWN)) {
                history.push(deepCopy(model.getMatrix()));
                if (controller.doMove(selectedBox.getRow(), selectedBox.getCol(), Direction.DOWN)) {
                    moveSound.play();
                    afterMove();
                }
            }
        }
    }

    private boolean canMove(BoxComponent box, Direction dir) {
        int row = box.getRow();
        int col = box.getCol();
        int w = box.getWidth() / GRID_SIZE;
        int h = box.getHeight() / GRID_SIZE;
        int[][] map = model.getMatrix();
        switch (dir) {
            case RIGHT -> {
                if (col + w >= model.getWidth()) return false;
                for (int i = 0; i < h; i++) {
                    if (map[row + i][col + w] != 0) return false;
                }
            }
            case LEFT -> {
                if (col - 1 < 0) return false;
                for (int i = 0; i < h; i++) {
                    if (map[row + i][col - 1] != 0) return false;
                }
            }
            case UP -> {
                if (row - 1 < 0) return false;
                for (int i = 0; i < w; i++) {
                    if (map[row - 1][col + i] != 0) return false;
                }
            }
            case DOWN -> {
                if (row + h >= model.getHeight()) return false;
                for (int i = 0; i < w; i++) {
                    if (map[row + h][col + i] != 0) return false;
                }
            }
        }
        return true;
    }

    public void afterMove() {
        this.steps++;
        this.stepLabel.setText(String.format("Step: %d", this.steps));
        checkWinCondition();
    }

    public void undo() {
        if (!history.isEmpty()) {
            model.updateMatrix(history.pop());
            this.removeAll();
            this.boxes.clear();
            this.selectedBox = null;
            int[][] map = model.getMatrix();
            for (int i = 0; i < map.length; i++) {
                for (int j = 0; j < map[0].length; j++) {
                    BoxComponent box = getBoxComponentFromMap(map, i, j);
                    if (box != null) {
                        box.setLocation(j * GRID_SIZE + 2, i * GRID_SIZE + 2);
                        boxes.add(box);
                        this.add(box);
                    }
                }
            }
            if (steps > 0) steps--;
            if (stepLabel != null) stepLabel.setText(String.format("Step: %d", steps));
            this.repaint();
            moveSound.play();
        }
    }

    private BoxComponent getBoxComponentFromMap(int[][] map, int i, int j) {
        BoxComponent box = null;
        int blockId = map[i][j];
        if (blockId != 0) {
            if (blockId == 1) {
                box = new BoxComponent(Color.ORANGE, i, j, XIAOBING_IMAGE);
                box.setSize(GRID_SIZE, GRID_SIZE);
            } else if (blockId == 2 && j + 1 < map[0].length && map[i][j + 1] == 2) {
                box = new BoxComponent(Color.PINK, i, j, ZHANGFEI_IMAGE);
                box.setSize(GRID_SIZE * 2, GRID_SIZE);
            } else if (blockId == 3 && i + 1 < map.length && map[i + 1][j] == 3) {
                box = new BoxComponent(Color.BLUE, i, j, GUANYU_IMAGE);
                box.setSize(GRID_SIZE, GRID_SIZE * 2);
            } else if (blockId == 4 && i + 1 < map.length && map[i + 1][j] == 4) {
                box = new BoxComponent(Color.BLUE, i, j, LVBU_IMAGE);
                box.setSize(GRID_SIZE, GRID_SIZE * 2);
            } else if (blockId == 5 && i + 1 < map.length && map[i + 1][j] == 5) {
                box = new BoxComponent(Color.BLUE, i, j, ZHAOYUN_IMAGE);
                box.setSize(GRID_SIZE, GRID_SIZE * 2);
            } else if (blockId == 6 && i + 1 < map.length && map[i + 1][j] == 6) {
                box = new BoxComponent(Color.BLUE, i, j, ZHUGELIANG_IMAGE);
                box.setSize(GRID_SIZE, GRID_SIZE * 2);
            } else if (blockId == 7 && i + 1 < map.length && j + 1 < map[0].length && map[i + 1][j] == 7 && map[i][j + 1] == 7 && map[i + 1][j + 1] == 7) {
                box = new BoxComponent(Color.GREEN, i, j, CAOCAO_IMAGE);
                box.setSize(GRID_SIZE * 2, GRID_SIZE * 2);
            }
        }
        return box;
    }

    public void setStepLabel(JLabel stepLabel) {
        this.stepLabel = stepLabel;
    }

    public JLabel getStepLabel() {
        return stepLabel;
    }

    public void setController(GameController controller) {
        this.controller = controller;
    }

    public BoxComponent getSelectedBox() {
        return selectedBox;
    }

    public int getGRID_SIZE() {
        return GRID_SIZE;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public int getSteps() {
        return steps;
    }

    private boolean isGameWon() {
        int[][] map = model.getMatrix();
        int height = model.getHeight();
        int width = model.getWidth();

        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                if (map[i][j] == 7 && i == height - 2 && j == width / 2 - 1) {
                    if (i + 1 < height && j + 1 < width && map[i + 1][j] == 7 && map[i][j + 1] == 7 && map[i + 1][j + 1] == 7) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void returnToLevelSelect() {
        Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) {
            window.dispose();
            LevelSelectFrame levelSelectFrame = new LevelSelectFrame(user);
            levelSelectFrame.setVisible(true);
        }
    }

    private void gameOver() {
        gameIsOver = true;
        timer.stop();
        Object[] options = {"返回关卡选择"};
        int result = JOptionPane.showOptionDialog(this, "非常遗憾，你没能在规定时间内把曹操救出！",
                "游戏失败",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]);
        if (result == 0 || result == JOptionPane.CLOSED_OPTION) {
            returnToLevelSelect();
        }
        GameFrame.stopMusic();
    }

    private void checkWinCondition() {
        if (isGameWon()) {
            gameIsOver = true;
            timer.stop();
            GameFrame.stopMusic();
            Window window = SwingUtilities.getWindowAncestor(this);
            String levelName = "";
            String difficulty = "";
            if (window instanceof GameFrame gameFrame) {
                levelName = gameFrame.getLevelName();
                difficulty = gameFrame.getDifficulty();
            }
            if (!user.getUsername().equalsIgnoreCase("guest")) {
                int earnedPoints;
                if (timeLimit == -1) {
                    earnedPoints = 10;
                } else if (timeLimit == 120) {
                    earnedPoints = 20;
                } else {
                    earnedPoints = 30;
                }
                int currentPoints = UserController.loadUserPoints(user.getUsername());
                int newPoints = currentPoints + earnedPoints;
                UserController.saveUserPoints(user.getUsername(), newPoints);
                user.setPoint(newPoints);
                if (window instanceof GameFrame) {
                    ((GameFrame) window).updatePoints(newPoints);
                }
                StringBuilder message = new StringBuilder();
                message.append("恭喜脱围，你简直就是曹操的贵人！\n");
                message.append(String.format("关卡：%s\n", levelName));
                message.append(String.format("难度：%s\n", difficulty));
                message.append(String.format("用时：%d秒\n", seconds));
                message.append(String.format("步数：%d步\n", steps));
                message.append(String.format("获得分数：%d分\n", earnedPoints));
                message.append(String.format("当前总分：%d分", newPoints));
                Object[] options = {"返回关卡选择界面"};
                do {
                    int result = JOptionPane.showOptionDialog(this,
                            message.toString(),
                            "游戏胜利",
                            JOptionPane.DEFAULT_OPTION,
                            JOptionPane.INFORMATION_MESSAGE,
                            null,
                            options,
                            options[0]);

                    if (result == 0 || result == JOptionPane.CLOSED_OPTION) {
                        returnToLevelSelect();
                        break;
                    }
                } while (true);
            } else {
                // 游客模式不计分，但显示其他信息
                StringBuilder message = new StringBuilder();
                message.append("恭喜脱围，你简直就是曹操的贵人！\n");
                message.append(String.format("关卡：%s\n", levelName));
                message.append(String.format("难度：%s\n", difficulty));
                message.append(String.format("用时：%d秒\n", seconds));
                message.append(String.format("步数：%d步\n", steps));
                message.append("游客模式不计分");
                Object[] options = {"返回关卡选择界面"};
                do {
                    int result = JOptionPane.showOptionDialog(this,
                            message.toString(),
                            "游戏胜利",
                            JOptionPane.DEFAULT_OPTION,
                            JOptionPane.INFORMATION_MESSAGE,
                            null,
                            options,
                            options[0]);
                    if (result == 0 || result == JOptionPane.CLOSED_OPTION) {
                        returnToLevelSelect();
                        break;
                    }
                } while (true);
            }
        }
    }

    public MapModel getModel() {
        return model;
    }
}
