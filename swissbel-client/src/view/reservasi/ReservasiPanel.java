package view.reservasi;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import view.theme.SwissBelTheme;

public class ReservasiPanel extends JPanel {
    private static class ReservasiItem {
        final String kode;
        final String nama;
        final String infoKamar;
        final String tanggal;
        String status;
        String ketAksi;

        ReservasiItem(String kode, String nama, String infoKamar, String tanggal, String status, String ketAksi) {
            this.kode = kode;
            this.nama = nama;
            this.infoKamar = infoKamar;
            this.tanggal = tanggal;
            this.status = status;
            this.ketAksi = ketAksi;
        }
    }

    private final List<ReservasiItem> data = new ArrayList<>();
    private final JPanel listContainer = new JPanel();
    private final JPanel filterContainer = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    private String activeFilter = "SEMUA";

    public ReservasiPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(SwissBelTheme.PAGE_BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        data.add(new ReservasiItem("SBI-2026-0841", "Rina Kusuma", "Deluxe King • Kamar 304", "08-10 Des 2026 (2 Malam)", "Menunggu Check-In", ""));
        data.add(new ReservasiItem("SBI-2026-0838", "Hendra Wijaya", "Executive Suite • Kamar 502", "05-07 Des 2026 (2 Malam)", "Sedang Menginap", ""));
        data.add(new ReservasiItem("SBI-2026-0835", "Siti Rahmawati", "Superior Twin • Kamar 204", "06-07 Des 2026 (1 Malam)", "Selesai Check-Out", "Selesai 11:45 WIB"));
        data.add(new ReservasiItem("SBI-2026-0832", "Bagus Prakoso", "Superior Twin • Kamar 201", "07-08 Des 2026 (1 Malam)", "Dibatalkan", "Dibatalkan tamu"));

        add(buildHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setOpaque(false);
        content.add(buildToolbar(), BorderLayout.NORTH);

        JPanel tableCard = SwissBelTheme.createCard();
        tableCard.setLayout(new BorderLayout(0, 6));
        tableCard.add(buildTableHeader(), BorderLayout.NORTH);

        listContainer.setLayout(new BoxLayout(listContainer, BoxLayout.Y_AXIS));
        listContainer.setBackground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(listContainer);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        tableCard.add(scroll, BorderLayout.CENTER);

        content.add(tableCard, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        renderFilters();
        renderRows();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        header.setOpaque(false);

        JLabel title = new JLabel("Reservasi");
        title.setFont(SwissBelTheme.FONT_TITLE);
        title.setForeground(SwissBelTheme.TEXT_PRIMARY);

        header.add(title);
        header.add(SwissBelTheme.createBadge("● Status Live", SwissBelTheme.GREEN_BG, SwissBelTheme.GREEN_TEXT));
        return header;
    }

    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setOpaque(false);

        filterContainer.setOpaque(false);

        JButton btnBaru = SwissBelTheme.createPrimaryButton("+ Buat Reservasi Baru");
        btnBaru.addActionListener(e ->
            JOptionPane.showMessageDialog(this, "Form Buat Reservasi Baru siap dihubungkan ke API.")
        );

        bar.add(filterContainer, BorderLayout.WEST);
        bar.add(btnBaru, BorderLayout.EAST);
        return bar;
    }

    private void renderFilters() {
        filterContainer.removeAll();
        filterContainer.add(createFilterBtn("Semua (" + data.size() + ")", "SEMUA"));
        filterContainer.add(createFilterBtn("Siap Check-In (" + countByStatus("Menunggu Check-In") + ")", "Menunggu Check-In"));
        filterContainer.add(createFilterBtn("Sedang Menginap (" + countByStatus("Sedang Menginap") + ")", "Sedang Menginap"));
        filterContainer.add(createFilterBtn("Check-Out Hari Ini (" + countByStatus("Selesai Check-Out") + ")", "Selesai Check-Out"));
        filterContainer.revalidate();
        filterContainer.repaint();
    }

    private int countByStatus(String target) {
        int c = 0;
        for (ReservasiItem item : data) {
            if (target.equals(item.status)) c++;
        }
        return c;
    }

    private JButton createFilterBtn(String label, String filterKey) {
        JButton btn = activeFilter.equals(filterKey)
            ? SwissBelTheme.createPrimaryButton(label)
            : SwissBelTheme.createOutlineButton(label);
        btn.addActionListener(e -> {
            activeFilter = filterKey;
            renderFilters();
            renderRows();
        });
        return btn;
    }

    private JPanel buildTableHeader() {
        JPanel row = new JPanel(new GridLayout(1, 5, 12, 0));
        row.setBackground(Color.WHITE);
        row.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, SwissBelTheme.BORDER_LIGHT),
            new EmptyBorder(0, 8, 12, 8)
        ));
        String[] cols = {"Kode Booking", "Tamu & Kamar", "Tanggal Menginap", "Status", "Aksi Operasional"};
        for (String c : cols) {
            JLabel l = new JLabel(c);
            l.setFont(SwissBelTheme.FONT_BODY_BOLD);
            l.setForeground(SwissBelTheme.TEXT_MUTED);
            row.add(l);
        }
        return row;
    }

    private void renderRows() {
        listContainer.removeAll();
        for (ReservasiItem item : data) {
            String status = item.status != null ? item.status : "";
            if (!activeFilter.equals("SEMUA") && !status.equals(activeFilter)) continue;

            JPanel row = new JPanel(new GridLayout(1, 5, 12, 0));
            row.setBackground(Color.WHITE);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
            row.setPreferredSize(new Dimension(0, 74));
            row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(242, 236, 228)),
                new EmptyBorder(12, 8, 12, 8)
            ));

            JLabel lblKode = new JLabel(item.kode);
            lblKode.setFont(SwissBelTheme.FONT_BODY_BOLD);
            lblKode.setForeground("Menunggu Check-In".equals(status) ? SwissBelTheme.GOLD_TEXT : SwissBelTheme.TEXT_PRIMARY);
            row.add(lblKode);

            JPanel pTamu = new JPanel();
            pTamu.setLayout(new BoxLayout(pTamu, BoxLayout.Y_AXIS));
            pTamu.setOpaque(false);
            JLabel lNama = new JLabel(item.nama);
            lNama.setFont(SwissBelTheme.FONT_BODY_BOLD);
            lNama.setForeground(SwissBelTheme.TEXT_PRIMARY);
            JLabel lKamar = new JLabel(item.infoKamar);
            lKamar.setFont(SwissBelTheme.FONT_SMALL);
            lKamar.setForeground(SwissBelTheme.TEXT_MUTED);
            pTamu.add(lNama);
            pTamu.add(Box.createVerticalStrut(2));
            pTamu.add(lKamar);
            row.add(pTamu);

            JLabel lblTgl = new JLabel(item.tanggal);
            lblTgl.setFont(SwissBelTheme.FONT_BODY);
            lblTgl.setForeground(SwissBelTheme.TEXT_PRIMARY);
            row.add(lblTgl);

            JPanel pStatus = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 8));
            pStatus.setOpaque(false);
            Color bg;
            Color fg;
            switch (status) {
                case "Menunggu Check-In" -> {
                    bg = SwissBelTheme.YELLOW_BG;
                    fg = SwissBelTheme.YELLOW_TEXT;
                }
                case "Sedang Menginap" -> {
                    bg = SwissBelTheme.GREEN_BG;
                    fg = SwissBelTheme.GREEN_TEXT;
                }
                case "Dibatalkan" -> {
                    bg = SwissBelTheme.RED_BG;
                    fg = SwissBelTheme.RED_TEXT;
                }
                default -> {
                    bg = SwissBelTheme.GRAY_BG;
                    fg = SwissBelTheme.GRAY_TEXT;
                }
            }
            pStatus.add(SwissBelTheme.createBadge(status, bg, fg));
            row.add(pStatus);

            JPanel pAksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
            pAksi.setOpaque(false);
            switch (status) {
                case "Menunggu Check-In" -> {
                    JButton bIn = SwissBelTheme.createPrimaryButton("Check-In");
                    bIn.addActionListener(e -> {
                        item.status = "Sedang Menginap";
                        renderFilters();
                        renderRows();
                    });
                    JButton bBatal = SwissBelTheme.createOutlineButton("Batal");
                    bBatal.addActionListener(e -> {
                        item.status = "Dibatalkan";
                        item.ketAksi = "Dibatalkan tamu";
                        renderFilters();
                        renderRows();
                    });
                    pAksi.add(bIn);
                    pAksi.add(bBatal);
                }
                case "Sedang Menginap" -> {
                    JButton bOut = SwissBelTheme.createOutlineButton("Check-Out");
                    bOut.addActionListener(e -> {
                        item.status = "Selesai Check-Out";
                        item.ketAksi = "Selesai hari ini";
                        renderFilters();
                        renderRows();
                    });
                    pAksi.add(bOut);
                }
                default -> {
                    JLabel lKet = new JLabel(item.ketAksi);
                    lKet.setFont(SwissBelTheme.FONT_SMALL);
                    lKet.setForeground(SwissBelTheme.TEXT_MUTED);
                    pAksi.add(lKet);
                }
            }
            row.add(pAksi);
            listContainer.add(row);
        }
        listContainer.revalidate();
        listContainer.repaint();
    }
}