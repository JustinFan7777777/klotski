package controller;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;

public class FileCheck {
    public static String generateChecksum(String filePath) {
        try {
            byte[] fileBytes = Files.readAllBytes(Paths.get(filePath));
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(fileBytes);
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void saveChecksum(String filePath) {
        try {
            String checksum = generateChecksum(filePath);
            if (checksum != null) {
                Files.write(Paths.get(filePath + ".checksum"), checksum.getBytes());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static boolean isFileIntegrityValid(String filePath) {
        try {
            String originalChecksum = new String(Files.readAllBytes(Paths.get(filePath + ".checksum")));
            String currentChecksum = generateChecksum(filePath);
            return originalChecksum.equals(currentChecksum);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
