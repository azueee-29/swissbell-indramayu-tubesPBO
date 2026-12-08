import com.formdev.flatlaf.FlatLightLaf;
import controller.AuthController;
import controller.KamarController;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import view.MainAdminFrame;
import view.auth.LoginFrame;

public class SwissBelApp {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {
            System.err.println("Gagal mengatur FlatLaf: " + ex.getMessage());
        }

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            MainAdminFrame adminFrame = new MainAdminFrame();
            KamarController kamarController = new KamarController(adminFrame);
            new AuthController(loginFrame, adminFrame, kamarController::loadKamarAsync);
            loginFrame.setVisible(true);
        });
    }
}