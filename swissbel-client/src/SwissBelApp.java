import com.formdev.flatlaf.FlatLightLaf;
import view.auth.LoginFrame;

import javax.swing.*;

public class SwissBelApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                FlatLightLaf.setup();
            } catch (Exception ignored) {
            }
            new LoginFrame().setVisible(true);
        });
    }
}