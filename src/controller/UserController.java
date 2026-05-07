package controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class UserController {
    public static boolean validateUser(String username) {
        File userDir = new File("save/" + username);
        return userDir.exists() && userDir.isDirectory();
    }

    public static boolean passwordCorrect(String username, String password) {
        File passwordFile = new File("save/" + username + "/password.txt");
        List<String> lines;
        if (!passwordFile.exists()) {
            return false;
        }
        try {
            lines = Files.readAllLines(passwordFile.toPath());
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
        if (!lines.isEmpty()) {
            return lines.get(0).equals(password);
        }
        return false;
    }

    public static void saveUserPoints(String username, int points) {
        if (username.equals("Guest")) {
            System.out.println("Guest 用户无法存档！");
            return;
        }
        try {
            String path = String.format("save/%s/points.txt", username);
            Files.write(Path.of(path), String.valueOf(points).getBytes());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static int loadUserPoints(String username) {
        try {
            String path = String.format("save/%s/points.txt", username);
            File pointFile = new File(path);
            if (!pointFile.exists()) {
                saveUserPoints(username, 0);
                return 0;
            }
            List<String> lines = Files.readAllLines(Path.of(path));
            if (!lines.isEmpty()) {
                return Integer.parseInt(lines.get(0));
            }
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
            return 0;
        }
        return 0;
    }
}

