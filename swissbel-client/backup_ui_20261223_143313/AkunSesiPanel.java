package view.akun;

import api.KamarApiClient;
import view.auth.LoginFrame;
import view.theme.SwissBelTheme;

import javax.swing.*;
import java.awt.*;

public class AkunSesiPanel extends JPanel {
    private final KamarApiClient apiClient;
    private final String username;

    public AkunSesiPanel() {
        this("Admin", null);
    }

    public AkunSesiPanel(String username) {
        this(username, null);
    }

    public AkunSesiPanel(KamarApiClient apiClient) {
        this("Admin", apiClient);
    }

    public AkunSesiPanel(String username, KamarApiClient apiClient) {
        this.username = (username == null || username.isBlank()) ? "Admin" : username;
        this.apiClient = apiClient;

        setLayout(new BorderLayout(0, 14));
        setBackground(SwissBelTheme.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("Akun & Sesi");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        add(title, BorderLayout.NORTH);

        JPanel card = SwissBelTheme.createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel info = new JLabel("Sesi aktif: " + this.username + " • Swiss-Belhotel Indramayu");
        info.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnLogout = SwissBelTheme.createGoldButton("Logout");
        btnLogout.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogout.addActionListener(e -> {
            if (this.apiClient != null) {
                this.apiClient.setAuthToken(null);
            }
            Window win = SwingUtilities.getWindowAncestor(this);
            if (win != null) {
                win.dispose();
            }
            new LoginFrame().setVisible(true);
        });

        JButton btnExit = new JButton("Keluar Aplikasi");
        btnExit.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnExit.addActionListener(e -> System.exit(0));

        card.add(info);
        card.add(Box.createVerticalStrut(16));
        card.add(btnLogout);
        card.add(Box.createVerticalStrut(8));
        card.add(btnExit);

        add(card, BorderLayout.CENTER);
    }
}