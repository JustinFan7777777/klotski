package controller;

import model.Direction;
import model.MapModel;
import user.User;
import view.game.BoxComponent;
import view.game.GameFrame;
import view.game.GamePanel;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public class GameController {
    private final GamePanel view;
    private final MapModel model;
    private final User user;
    private boolean isGameSaved = false;

    public boolean isGameSaved() {
        return isGameSaved;
    }

    public GameController(GamePanel view, MapModel model, User user) {
        this.view = view;
        this.model = model;
        this.user = user;
        view.setController(this);
    }

    public boolean isGuestUser() {
        return "guest".equalsIgnoreCase(user.getUsername());
    }

    private String getCurrentLevelAndDifficulty() {
        Window window = SwingUtilities.getWindowAncestor(view);
        if (window instanceof GameFrame gameFrame) {
            return gameFrame.getLevelName() + "_" + gameFrame.getDifficulty();
        }
        return "";
    }

    public void loadGame(String path1, String path2) {
        String levelAndDifficulty = getCurrentLevelAndDifficulty();
        if (levelAndDifficulty.isEmpty()) {
            return;
        }
        String fullPath1 = path1.replace("data.txt", levelAndDifficulty + "_data.txt");
        String fullPath2 = path2.replace("step.txt", levelAndDifficulty + "_steps.txt");
        File saveFile1 = new File(fullPath1);
        File backupFile1 = new File(fullPath1 + ".backup");
        File saveFile2 = new File(fullPath2);
        File backupFile2 = new File(fullPath2 + ".backup");
        if (!FileCheck.isFileIntegrityValid(fullPath1)) {
            System.out.println("错误：存档数据可能已被篡改，无法加载！");
            if (backupFile1.exists()) {
                try {
                    Files.copy(backupFile1.toPath(), saveFile1.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    System.out.println("棋盘存档已恢复！");
                    JOptionPane.showMessageDialog(null, "棋盘存档已恢复，正在加载游戏！", "提示", JOptionPane.INFORMATION_MESSAGE);
                } catch (IOException e) {
                    System.out.println("棋盘恢复失败：" + e.getMessage());
                    JOptionPane.showMessageDialog(null, "棋盘存档恢复失败，请检查文件！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } else {
                System.out.println("无可用的备份存档，无法恢复！");
                JOptionPane.showMessageDialog(null, "没有可用的存档备份，加载失败！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } else {
            System.out.println("存档完整，无误！");
        }
        if (!FileCheck.isFileIntegrityValid(fullPath2)) {
            System.out.println("错误：存档数据可能已被篡改，无法加载！");
            if (backupFile2.exists()) {
                try {
                    Files.copy(backupFile2.toPath(), saveFile2.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    System.out.println("步数存档已恢复！");
                    JOptionPane.showMessageDialog(null, "步数存档已恢复，正在加载游戏！", "提示", JOptionPane.INFORMATION_MESSAGE);
                } catch (IOException e) {
                    System.out.println("步数恢复失败：" + e.getMessage());
                    JOptionPane.showMessageDialog(null, "步数存档恢复失败，请检查文件！", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } else {
                System.out.println("无可用的备份存档，无法恢复！");
                JOptionPane.showMessageDialog(null, "没有可用的存档备份，加载失败！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } else {
            System.out.println("存档完整，无误！");
        }
        try {
            List<String> lines = Files.readAllLines(Path.of(fullPath1));
            int[][] map = new int[5][4];
            for (int i = 0; i < 5; i++) {
                String[] values = lines.get(i).split(" ");
                for (int j = 0; j < 4; j++) {
                    map[i][j] = Integer.parseInt(values[j]);
                }
            }
            model.setMatrix(map);
            this.view.clearAllBoxFromPanel();
            this.view.initialGame();
            List<String> steps = Files.readAllLines(Path.of(fullPath2));
            int step = Integer.parseInt(steps.get(0));
            this.view.setSteps(step);
            this.view.getStepLabel().setText(String.format("Step: %d", step));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void saveGame(User user) {
        if (isGuestUser()) {
            System.out.println("游客模式不支持保存游戏哦！");
            return;
        }
        String levelAndDifficulty = getCurrentLevelAndDifficulty();
        if (levelAndDifficulty.isEmpty()) {
            return;
        }
        int[][] map = model.getMatrix();
        List<String> gameData = new ArrayList<>();
        List<String> steps = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        for (int[] line : map) {
            for (int value : line) {
                sb.append(value).append(" ");
            }
            gameData.add(sb.toString());
            sb.setLength(0);//clear StringBuilder
        }
        steps.add(String.valueOf(view.getSteps()));
        for (String s : gameData) {
            System.out.println(s);
        }
        String path = String.format("save/%s", user.getUsername());
        File dir = new File(path);
        dir.mkdirs();
        try {
            String fullPath1 = path + "/" + levelAndDifficulty + "_data.txt";
            Files.write(Path.of(fullPath1), gameData);
            String fullPath2 = path + "/" + levelAndDifficulty + "_steps.txt";
            Files.write(Path.of(fullPath2), steps);
            Files.copy(Path.of(fullPath1), Path.of(fullPath1 + ".backup"), StandardCopyOption.REPLACE_EXISTING);
            Files.copy(Path.of(fullPath2), Path.of(fullPath2 + ".backup"), StandardCopyOption.REPLACE_EXISTING);
            isGameSaved = true;
            FileCheck.saveChecksum(fullPath1);
            FileCheck.saveChecksum(fullPath2);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean doMove(int row, int col, Direction dir) {
        BoxComponent box = view.getSelectedBox();
        if (box == null) return false;
        int w = box.getWidth() / view.getGRID_SIZE();
        int h = box.getHeight() / view.getGRID_SIZE();
        int[][] map = model.getMatrix();
        int newRow = row + dir.getRow();
        int newCol = col + dir.getCol();
        if (newRow < 0 || newCol < 0 ||
                newRow + h > model.getHeight() ||
                newCol + w > model.getWidth()) {
            return false;
        }
        int blockId = map[row][col];
        for (int i = 0; i < h; i++) {
            for (int j = 0; j < w; j++) {
                if (map[newRow + i][newCol + j] != 0 && map[newRow + i][newCol + j] != blockId) {
                    return false;
                }
            }
        }
        for (int i = 0; i < h; i++) {
            for (int j = 0; j < w; j++) {
                map[row + i][col + j] = 0;
            }
        }
        for (int i = 0; i < h; i++) {
            for (int j = 0; j < w; j++) {
                map[newRow + i][newCol + j] = blockId;
            }
        }
        box.setRow(newRow);
        box.setCol(newCol);
        box.setLocation(newCol * view.getGRID_SIZE() + 2,
                newRow * view.getGRID_SIZE() + 2);
        return true;
    }

    public void restartGame() {
        model.reset();
        view.removeAll();
        view.initialGame();
        view.repaint();
    }
}
