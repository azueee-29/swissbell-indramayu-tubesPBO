package view.laporan;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import view.theme.SwissBelTheme;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LaporanPanel extends JPanel {
    private final int[] dailyOccupancy = {64, 78, 74, 82, 92, 84, 88};
    private final String[] dayLabels = {"01 Des", "02 Des", "03 Des", "04 Des", "05 Des", "06 Des", "07 Des"};

    private final DefaultTableModel summaryModel = new DefaultTableModel(
        new Object[]{"nama_tipe", "Reservasi", "Malam Terjual", "Okupansi", "Pendapatan"}, 0
    );

    private final JPanel chartCanvas;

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
        btnPdf.addActionListener(e -> exportPdf());
        actions.add(btnCsv);
        actions.add(btnPdf);

        top.add(title, BorderLayout.WEST);
        top.add(actions, BorderLayout.EAST);

        chartCanvas = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawOccupancyChart((Graphics2D) g, getWidth(), getHeight());
            }
        };
        chartCanvas.setOpaque(false);

        JPanel chartCard = SwissBelTheme.createCard();
        chartCard.setPreferredSize(new Dimension(0, 220));
        chartCard.setLayout(new BorderLayout(0, 6));
        chartCard.add(new JLabel("Okupansi Harian (01-07 Des 2026)"), BorderLayout.NORTH);
        chartCard.add(chartCanvas, BorderLayout.CENTER);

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

    private void drawOccupancyChart(Graphics2D g2, int w, int h) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int barW = 36;
        int gap = Math.max(18, (w - 80) / dailyOccupancy.length - barW);

        for (int i = 0; i < dailyOccupancy.length; i++) {
            int barH = (int) ((dailyOccupancy[i] / 100.0) * Math.max(20, h - 62));
            int x = 35 + i * (barW + gap);
            int y = h - 30 - barH;

            g2.setColor(SwissBelTheme.ACCENT_GOLD);
            g2.fillRoundRect(x, y, barW, barH, 8, 8);

            g2.setColor(SwissBelTheme.TEXT_DARK);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
            g2.drawString(dailyOccupancy[i] + "%", x + 2, y - 5);
            g2.drawString(dayLabels[i], x, h - 10);
        }
    }

    private void exportCsv() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("laporan-swissbel.csv"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = ensureExtension(fc.getSelectedFile(), ".csv");
            try (FileWriter fw = new FileWriter(file)) {
                fw.write("TipeKamar,Reservasi,MalamTerjual,Okupansi,Pendapatan\n");
                for (int i = 0; i < summaryModel.getRowCount(); i++) {
                    fw.write(
                        csvEscape(summaryModel.getValueAt(i, 0)) + "," +
                        csvEscape(summaryModel.getValueAt(i, 1)) + "," +
                        csvEscape(summaryModel.getValueAt(i, 2)) + "," +
                        csvEscape(summaryModel.getValueAt(i, 3)) + "," +
                        csvEscape(summaryModel.getValueAt(i, 4)) + "\n"
                    );
                }
                JOptionPane.showMessageDialog(this, "CSV berhasil disimpan:\n" + file.getAbsolutePath());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Gagal ekspor CSV: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportPdf() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("PDF Document (*.pdf)", "pdf"));
        fc.setSelectedFile(new File("laporan-swissbel.pdf"));

        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File targetFile = ensureExtension(fc.getSelectedFile(), ".pdf");

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
                try (FileOutputStream fos = new FileOutputStream(targetFile)) {
                    PdfWriter.getInstance(doc, fos);
                    doc.open();

                    com.lowagie.text.Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
                    com.lowagie.text.Font metaFont = FontFactory.getFont(FontFactory.HELVETICA, 10);
                    com.lowagie.text.Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
                    com.lowagie.text.Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

                    Paragraph title = new Paragraph("Laporan Okupansi & Pendapatan - Swiss-Belhotel Indramayu", titleFont);
                    title.setSpacingAfter(4f);
                    doc.add(title);

                    String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
                    Paragraph meta = new Paragraph("Periode: 01-07 Des 2026 | Dicetak: " + timestamp, metaFont);
                    meta.setSpacingAfter(14f);
                    doc.add(meta);

                    // Snapshot grafik batang okupansi harian
                    int imgW = Math.max(500, chartCanvas.getWidth() > 0 ? chartCanvas.getWidth() : 520);
                    int imgH = 180;
                    BufferedImage img = new BufferedImage(imgW, imgH, BufferedImage.TYPE_INT_ARGB);
                    Graphics2D g2 = img.createGraphics();
                    g2.setColor(Color.WHITE);
                    g2.fillRect(0, 0, imgW, imgH);
                    drawOccupancyChart(g2, imgW, imgH);
                    g2.dispose();

                    java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                    javax.imageio.ImageIO.write(img, "png", baos);
                    com.lowagie.text.Image chartPdfImg = com.lowagie.text.Image.getInstance(baos.toByteArray());
                    chartPdfImg.scaleToFit(PageSize.A4.getWidth() - 72, 180);
                    chartPdfImg.setAlignment(Element.ALIGN_CENTER);
                    chartPdfImg.setSpacingAfter(14f);
                    doc.add(chartPdfImg);

                    // Tabel ringkasan pendapatan & reservasi
                    int cols = summaryModel.getColumnCount();
                    PdfPTable table = new PdfPTable(cols);
                    table.setWidthPercentage(100f);
                    table.setWidths(new float[]{2.5f, 1.1f, 1.3f, 1.1f, 1.7f});

                    for (int c = 0; c < cols; c++) {
                        PdfPCell cell = new PdfPCell(new Phrase(summaryModel.getColumnName(c), headFont));
                        cell.setBackgroundColor(new Color(0xF7, 0xF4, 0xEF));
                        cell.setPadding(6f);
                        table.addCell(cell);
                    }

                    for (int r = 0; r < summaryModel.getRowCount(); r++) {
                        for (int c = 0; c < cols; c++) {
                            Object val = summaryModel.getValueAt(r, c);
                            PdfPCell cell = new PdfPCell(new Phrase(val == null ? "" : val.toString(), bodyFont));
                            cell.setPadding(6f);
                            table.addCell(cell);
                        }
                    }

                    doc.add(table);
                    doc.close();
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(
                        LaporanPanel.this,
                        "PDF berhasil diekspor:\n" + targetFile.getAbsolutePath()
                    );
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                        LaporanPanel.this,
                        "Gagal ekspor PDF: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    private static File ensureExtension(File file, String ext) {
        if (file.getName().toLowerCase().endsWith(ext)) {
            return file;
        }
        return new File(file.getParentFile(), file.getName() + ext);
    }

    private static String csvEscape(Object val) {
        String s = val == null ? "" : val.toString();
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}