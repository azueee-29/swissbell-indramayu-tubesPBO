package view.auth;

import api.KamarApiClient;
import controller.AuthController;
import java.awt.*;
import javax.swing.*;
import view.MainAdminFrame;
import view.theme.SwissBelTheme;

public class LoginFrame extends JFrame {
    private final AuthController authController;
    private final KamarApiClient apiClient;
    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JLabel lblError = new JLabel(" ");
    private final JButton btnLogin = new JButton("Masuk ke Portal Staff & Resepsionis");

    public LoginFrame() {
        this(new KamarApiClient());
    }

    public LoginFrame(KamarApiClient apiClient) {
        this.apiClient = apiClient;
        this.authController = new AuthController(apiClient);
        initFrame();
        initUi();
    }

    public LoginFrame(AuthController authController) {
        this.apiClient = null;
        this.authController = authController;
        initFrame();
        initUi();
    }

    private void initFrame() {
        setTitle("Masuk ke Sistem - Swiss-Belhotel Indramayu");
        setSize(540, 620);
        setMinimumSize(new Dimension(460, 540));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private void initUi() {
        // Container luar: menengahkan kartu secara horizontal & vertikal
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(SwissBelTheme.BG_CANVAS);
        root.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Kartu login berukuran compact di tengah
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(430, 440));
        card.setMinimumSize(new Dimension(360, 410));
        card.setMaximumSize(new Dimension(460, 480));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(224, 218, 206), 1),
            BorderFactory.createEmptyBorder(28, 28, 28, 28)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;

        int row = 0;

        JLabel lblTitle = new JLabel("Masuk ke Sistem", SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblTitle.setForeground(SwissBelTheme.TEXT_DARK);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(lblTitle, gbc);

        JLabel lblSubtitle = new JLabel("Portal Staff & Resepsionis Swiss-Belhotel Indramayu", SwingConstants.CENTER);
        lblSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSubtitle.setForeground(new Color(105, 100, 92));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 22, 0);
        card.add(lblSubtitle, gbc);

        JLabel lblUser = new JLabel("Email / Username");
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblUser.setForeground(SwissBelTheme.TEXT_DARK);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(lblUser, gbc);

        styleInputField(txtUsername);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 14, 0);
        card.add(txtUsername, gbc);

        JLabel lblPass = new JLabel("Kata Sandi");
        lblPass.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblPass.setForeground(SwissBelTheme.TEXT_DARK);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(lblPass, gbc);

        styleInputField(txtPassword);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 8, 0);
        card.add(txtPassword, gbc);

        lblError.setHorizontalAlignment(SwingConstants.CENTER);
        lblError.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblError.setForeground(new Color(180, 45, 45));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(lblError, gbc);

        btnLogin.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnLogin.setBackground(new Color(18, 18, 18));
        btnLogin.setForeground(new Color(235, 204, 138));
        btnLogin.setFocusPainted(false);
        btnLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Dimension btnSize = new Dimension(0, 44);
        btnLogin.setPreferredSize(btnSize);
        btnLogin.setMinimumSize(new Dimension(160, 44));
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnLogin.addActionListener(e -> handleLogin());

        gbc.gridy = row++;
        gbc.insets = new Insets(4, 0, 0, 0);
        card.add(btnLogin, gbc);

        GridBagConstraints centerCard = new GridBagConstraints();
        centerCard.gridx = 0;
        centerCard.gridy = 0;
        centerCard.weightx = 1.0;
        centerCard.weighty = 1.0;
        centerCard.anchor = GridBagConstraints.CENTER;
        root.add(card, centerCard);

        setContentPane(root);
        getRootPane().setDefaultButton(btnLogin);
    }

    private void styleInputField(JTextField field) {
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setBackground(Color.WHITE);
        field.setForeground(SwissBelTheme.TEXT_DARK);
        field.setCaretColor(SwissBelTheme.TEXT_DARK);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(196, 190, 178), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        Dimension fixedHeight = new Dimension(0, 42);
        field.setPreferredSize(fixedHeight);
        field.setMinimumSize(new Dimension(120, 42));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
    }

    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            lblError.setText("Email / Username dan Kata Sandi wajib diisi.");
            return;
        }

        lblError.setText(" ");
        btnLogin.setEnabled(false);
        btnLogin.setText("Memproses...");

        if (authController == null) {
            btnLogin.setEnabled(true);
            btnLogin.setText("Masuk ke Portal Staff & Resepsionis");
            lblError.setText("Controller autentikasi belum tersedia.");
            return;
        }

        authController.loginAsync(
            username,
            password,
            token -> SwingUtilities.invokeLater(() -> {
                dispose();
                MainAdminFrame mainFrame = new MainAdminFrame(username);
                mainFrame.setVisible(true);
            }),
            errMsg -> SwingUtilities.invokeLater(() -> {
                btnLogin.setEnabled(true);
                btnLogin.setText("Masuk ke Portal Staff & Resepsionis");
                lblError.setText(
                    (errMsg == null || errMsg.isBlank())
                        ? "Login gagal. Periksa kembali kredensial Anda."
                        : errMsg
                );
            })
        );
    }
}