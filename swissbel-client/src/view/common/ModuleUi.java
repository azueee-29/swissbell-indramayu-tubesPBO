package view.common;

import view.theme.SwissBelTheme;

import javax.swing.*;
import java.awt.*;

public class ModuleUi {
    public static JPanel headerBar(String titleText, String badgeText) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel title = new JLabel(titleText);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(SwissBelTheme.TEXT_DARK);
        p.add(title, BorderLayout.WEST);
        p.add(SwissBelTheme.statusBadge(badgeText), BorderLayout.EAST);
        return p;
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }
}