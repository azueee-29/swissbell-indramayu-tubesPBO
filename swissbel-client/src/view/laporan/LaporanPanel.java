package view.laporan;

import view.theme.SwissBelTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class LaporanPanel extends JPanel {
    private final int[] dailyOccupancy = {64, 78, 74, 82, 92, 84, 88};
    private final DefaultTableModel summaryModel = new DefaultTableModel(
        new Object[]{"nama_tipe", "Reservasi", "Malam Terjual", "Okupansi", "Pendapatan"}, 0
    );

    public LaporanPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(SwissBelTheme.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Laporan");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton btnCsv = new JButton("Ekspor CSV");
        JButton btnPdf = SwissBelTheme.createPrimaryButton("Ekspor PDF");
        btnCsv.addActionListener(e -> exportCsv());
        btnPdf.addActionListener(e -> JOptionPane.showMessageDialog(
            this, "Siap dihubungkan ke openpdf-1.3.39.jar di folder lib/."
        ));
        actions.add(btnCsv);
        actions.add(btnPdf);

        top.add(title, BorderLayout.WEST);
        top.add(actions, BorderLayout.EAST);

        JPanel chartCard = SwissBelTheme.createCard();
        chartCard.setPreferredSize(new Dimension(0, 210));
        chartCard.setLayout(new BorderLayout());
        chartCard.add(new JLabel("Okupansi Harian (01–07 Des 2026)"), BorderLayout.NORTH);
        chartCard.add(new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                int w = getWidth(), h = getHeight();
                int barW = 34;
                int gap = Math.max(20, (w - 80) / dailyOccupancy.length - barW);
                for (int i = 0; i < dailyOccupancy.length; i++) {
                    int barH = (int) ((dailyOccupancy[i] / 100.0) * (h - 55));
                    int x = 35 + i * (barW + gap);
                    int y = h - 25 - barH;
                    g2.setColor(SwissBelTheme.ACCENT_GOLD);
                    g2.fillRoundRect(x, y, barW, barH, 6, 6);
                    g2.setColor(SwissBelTheme.TEXT_DARK);
                    g2.drawString(dailyOccupancy[i] + "%", x, y - 4);
                }
            }
        }, BorderLayout.CENTER);

        summaryModel.addRow(new Object[]{"Superior Twin Room", 44, "86 malam", "78%", "Rp 45.150.000"});
        summaryModel.addRow(new Object[]{"Deluxe King Room", 36, "74 malam", "79%", "Rp 50.890.000"});
        summaryModel.addRow(new Object[]{"Executive Suite", 14, "26 malam", "65%", "Rp 52.610.000"});

        JPanel tableCard = SwissBelTheme.createCard();
        tableCard.setLayout(new BorderLayout(0, 6));
        tableCard.add(new JLabel("Ringkasan Laporan Pendapatan & Reservasi"), BorderLayout.NORTH);
        tableCard.add(new JScrollPane(new JTable(summaryModel)), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(chartCard, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    private void exportCsv() {
        JFileChooser fc = new JFileChooser();
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();
            try (FileWriter fw = new FileWriter(file)) {
                fw.write("TipeKamar,Reservasi,MalamTerjual,Okupansi,Pendapatan\n");
                for (int i = 0; i < summaryModel.getRowCount(); i++) {
                    fw.write(
                        summaryModel.getValueAt(i, 0) + "," +
                        summaryModel.getValueAt(i, 1) + "," +
                        summaryModel.getValueAt(i, 2) + "," +
                        summaryModel.getValueAt(i, 3) + "," +
                        summaryModel.getValueAt(i, 4) + "\n"
                    );
                }
                JOptionPane.showMessageDialog(this, "CSV berhasil disimpan: " + file.getAbsolutePath());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Gagal ekspor CSV: " + ex.getMessage());
            }
        }
    }
}