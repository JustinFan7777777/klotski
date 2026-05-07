import view.login.LoginFrame;
import view.login.WelcomeFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            WelcomeFrame welcomeFrame = new WelcomeFrame(600, 800);
            LoginFrame loginFrame = new LoginFrame(380, 300);
            welcomeFrame.setLoginFrame(loginFrame);
            welcomeFrame.setVisible(true);
        });
    }
}
