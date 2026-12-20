package view.auth;

import view.MainAdminFrame;
import view.theme.SwissBelTheme;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    public LoginFrame() {
        setTitle("Masuk ke Sistem - Swiss-Belhotel Indramayu");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(960, 640);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(SwissBelTheme.BG_CANVAS);

        JPanel card = SwissBelTheme.createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(380, 440));

        JLabel title = new JLabel("Masuk ke Sistem");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(SwissBelTheme.TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Portal Staff & Resepsionis Swiss-Belhotel Indramayu");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(SwissBelTheme.TEXT_MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField txtEmail = new JTextField();
        txtEmail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JPasswordField txtPassword = new JPasswordField();
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JLabel lblErr = new JLabel(" ");
        lblErr.setForeground(new Color(0xC5, 0x22, 0x1F));
        lblErr.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblErr.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnSubmit = SwissBelTheme.createPrimaryButton("Masuk ke Portal Staff & Resepsionis");
        btnSubmit.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSubmit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        btnSubmit.addActionListener(e -> {
            String user = txtEmail.getText().trim();
            String pass = new String(txtPassword.getPassword());
            if (user.isEmpty() || pass.isEmpty()) {
                lblErr.setText("Email/username dan kata sandi wajib diisi.");
                return;
            }
            // Hubungkan ke AuthController untuk validasi kredensial backend
            dispose();
            new MainAdminFrame(user).setVisible(true);
        });

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(18));
        card.add(fieldGroup("Email / Username", txtEmail));
        card.add(Box.createVerticalStrut(12));
        card.add(fieldGroup("Kata Sandi", txtPassword));
        card.add(Box.createVerticalStrut(6));
        card.add(lblErr);
        card.add(Box.createVerticalStrut(12));
        card.add(btnSubmit);

        root.add(card);
        setContentPane(root);
    }

    private JPanel fieldGroup(String label, JComponent input) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(SwissBelTheme.TEXT_DARK);
        p.add(lbl, BorderLayout.NORTH);
        p.add(input, BorderLayout.CENTER);
        return p;
    }
}