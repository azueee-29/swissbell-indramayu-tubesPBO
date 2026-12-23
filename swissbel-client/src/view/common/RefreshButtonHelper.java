package view.common;

import java.awt.event.ActionListener;
import javax.swing.*;

public final class RefreshButtonHelper {
    private RefreshButtonHelper() {}

    public static JButton create(String label, ActionListener onClick) {
        JButton btn = new JButton(label);
        btn.setFocusPainted(false);
        btn.setToolTipText("Muat ulang data");
        btn.addActionListener(onClick);
        return btn;
    }

    public static String formatJenisKelamin(String kode) {
        if (kode == null) return "-";
        return switch (kode.trim().toUpperCase()) {
            case "L", "LAKI-LAKI", "M" -> "Laki-laki";
            case "P", "PEREMPUAN", "F" -> "Perempuan";
            default -> kode;
        };
    }
}