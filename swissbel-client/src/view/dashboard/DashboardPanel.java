package view.dashboard;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import net.miginfocom.swing.MigLayout;

public class DashboardPanel extends JPanel {

    // Palette
    private static final Color CONTENT_BG = new Color(0xFA, 0xF8, 0xF4);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color CARD_INNER_BG = new Color(0xFA, 0xF7, 0xF2);
    private static final Color BORDER_LIGHT = new Color(0xE8, 0xE3, 0xD9);
    private static final Color BORDER_INNER = new Color(0xEF, 0xEC, 0xE4);

    private static final Color TEXT_PRIMARY = new Color(0x1C, 0x1B, 0x18);
    private static final Color TEXT_SECONDARY = new Color(0x75, 0x70, 0x65);
    private static final Color TEXT_MUTED = new Color(0x8A, 0x84, 0x78);

    private static final Color GOLD_TEXT = new Color(0x9A, 0x7B, 0x29);
    private static final Color GREEN_PRIMARY = new Color(0x1A, 0x84, 0x49);
    private static final Color GREEN_SOFT_BG = new Color(0xE6, 0xF7, 0xEC);
    private static final Color GREEN_BORDER = new Color(0xB8, 0xE4, 0xC7);
    private static final Color GREEN_BANNER_TITLE = new Color(0x16, 0x5E, 0x35);
    private static final Color GREEN_BANNER_TEXT = new Color(0x1C, 0x52, 0x33);

    private static final Color AMBER_PRIMARY = new Color(0x9A, 0x71, 0x16);
    private static final Color AMBER_SOFT_BG = new Color(0xFD, 0xF2, 0xD6);

    private static final Color BTN_DARK_BG = new Color(0x17, 0x16, 0x14);
    private static final Color BTN_DARK_HOVER = new Color(0x2B, 0x29, 0x24);
    private static final Color BTN_DARK_TEXT = new Color(0xEB, 0xD0, 0x83);
    private static final Color BTN_OUTLINE_BORDER = new Color(0xC9, 0xC1, 0xB2);

    public enum QueueStatus {
        SIAP_CHECK_IN,
        MENGINAP,
        SELESAI
    }

    public static class QueueItem {
        private final String guestName;
        private final String bookingCode;
        private final String roomName;
        private final String roomTypeKey;
        private QueueStatus status;

        public QueueItem(String guestName, String bookingCode, String roomName, QueueStatus status) {
            this(guestName, bookingCode, roomName, inferRoomType(roomName), status);
        }

        public QueueItem(String guestName, String bookingCode, String roomName, String roomTypeKey, QueueStatus status) {
            this.guestName = guestName;
            this.bookingCode = bookingCode;
            this.roomName = roomName;
            this.roomTypeKey = roomTypeKey;
            this.status = status;
        }

        private static String inferRoomType(String roomName) {
            if (roomName == null) {
                return "Superior Twin Room";
            }
            String lower = roomName.toLowerCase(Locale.ROOT);
            if (lower.contains("suite")) {
                return "Executive Suite";
            }
            if (lower.contains("deluxe")) {
                return "Deluxe King Room";
            }
            return "Superior Twin Room";
        }

        public String getGuestName() {
            return guestName;
        }

        public String getBookingCode() {
            return bookingCode;
        }

        public String getRoomName() {
            return roomName;
        }

        public String getRoomTypeKey() {
            return roomTypeKey;
        }

        public QueueStatus getStatus() {
            return status;
        }

        public void setStatus(QueueStatus status) {
            this.status = status;
        }
    }

    public static class RoomTypeSummary {
        private final String typeName;
        private final long pricePerNight;
        private int readyCount;
        private final boolean highlightAmber;

        public RoomTypeSummary(String typeName, long pricePerNight, int readyCount) {
            this(typeName, pricePerNight, readyCount, false);
        }

        public RoomTypeSummary(String typeName, long pricePerNight, int readyCount, boolean highlightAmber) {
            this.typeName = typeName;
            this.pricePerNight = pricePerNight;
            this.readyCount = readyCount;
            this.highlightAmber = highlightAmber;
        }

        public String getTypeName() {
            return typeName;
        }

        public long getPricePerNight() {
            return pricePerNight;
        }

        public int getReadyCount() {
            return readyCount;
        }

        public void setReadyCount(int readyCount) {
            this.readyCount = Math.max(0, readyCount);
        }

        public boolean isLowStock() {
            return highlightAmber;
        }
    }

    private Consumer<String> onNavigate;

    private final PillLabel liveStatusPill;
    private final JLabel dateLabel;
    private final JLabel bannerTitleLabel;
    private final JLabel bannerMessageLabel;

    private final JLabel kpiOccupancyValue;
    private final JLabel kpiOccupancySub;
    private final JLabel kpiReadyValue;
    private final JLabel kpiReadySub;
    private final JLabel kpiCheckInOutValue;
    private final JLabel kpiCheckInOutSub;
    private final JLabel kpiRevenueValue;
    private final JLabel kpiRevenueSub;

    private final JPanel queueListPanel;
    private final JPanel roomTypeListPanel;

    private final List<QueueItem> queueItems = new ArrayList<>();
    private final List<RoomTypeSummary> roomTypeSummaries = new ArrayList<>();

    private int occupiedRooms = 34;
    private int totalRooms = 50;
    private int readyRooms = 11;
    private int cleaningRooms = 5;
    private int checkInCount = 5;
    private int checkOutCount = 4;
    private long revenueRupiah = 18_400_000L;
    private String revenueDeltaText = "+12% dari kemarin";
    private int bookingSequence = 842;

    public DashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(CONTENT_BG);

        // Top Bar
        JPanel topBar = new JPanel(new MigLayout("insets 14 26 14 26, fillx", "[][grow][]", "[]"));
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT));

        JLabel titleLabel = new JLabel("Dashboard Admin");
        titleLabel.setFont(fontBold(20));
        titleLabel.setForeground(TEXT_PRIMARY);

        liveStatusPill = new PillLabel("Operasional Live", GREEN_SOFT_BG, GREEN_PRIMARY, true);

        JPanel leftTop = new JPanel(new MigLayout("insets 0, gapx 12", "[][]", "[]"));
        leftTop.setOpaque(false);
        leftTop.add(titleLabel);
        leftTop.add(liveStatusPill, "aligny center");

        dateLabel = new JLabel("07 Des 2026");
        dateLabel.setFont(fontRegular(13));
        dateLabel.setForeground(TEXT_SECONDARY);

        JButton createReservationBtn = createDarkButton(
                "Buat Reservasi",
                createPlusCircleIcon(BTN_DARK_TEXT, 15),
                10,
                new Insets(8, 14, 8, 16)
        );
        createReservationBtn.addActionListener(e -> handleCreateReservation());

        JPanel rightTop = new JPanel(new MigLayout("insets 0, gapx 16", "[][]", "[]"));
        rightTop.setOpaque(false);
        rightTop.add(dateLabel, "aligny center");
        rightTop.add(createReservationBtn);

        JPanel spacer = new JPanel();
        spacer.setOpaque(false);
        topBar.add(leftTop, "left");
        topBar.add(spacer, "growx");
        topBar.add(rightTop, "right");

        add(topBar, BorderLayout.NORTH);

        // Body
        JPanel body = new JPanel(new MigLayout(
                "insets 20 26 26 26, fillx, wrap 1, gapy 18",
                "[grow, fill]",
                "[][][grow, top]"
        ));
        body.setBackground(CONTENT_BG);

        // 1. Live Status Banner
        RoundedPanel liveBanner = new RoundedPanel(
                new MigLayout("insets 11 16 11 16, fillx", "[][grow][]", "[]"),
                GREEN_SOFT_BG,
                GREEN_BORDER,
                12
        );
        JLabel bellIcon = new JLabel(createBellIcon(GREEN_PRIMARY, 16));

        JPanel bannerTextPanel = new JPanel(new MigLayout("insets 0, gapx 6", "[][grow]", "[]"));
        bannerTextPanel.setOpaque(false);

        bannerTitleLabel = new JLabel("Status Kamar Live:");
        bannerTitleLabel.setFont(fontBold(12.5f));
        bannerTitleLabel.setForeground(GREEN_BANNER_TITLE);

        bannerMessageLabel = new JLabel("11 kamar siap huni hari ini. Kamar 204 dan 305 baru selesai dibersihkan.");
        bannerMessageLabel.setFont(fontRegular(12.5f));
        bannerMessageLabel.setForeground(GREEN_BANNER_TEXT);

        bannerTextPanel.add(bannerTitleLabel);
        bannerTextPanel.add(bannerMessageLabel, "growx");

        JButton manageRoomsLink = createLinkButton("Kelola Kamar", GREEN_PRIMARY, true);
        manageRoomsLink.addActionListener(e -> handleManageRooms());

        liveBanner.add(bellIcon, "aligny center");
        liveBanner.add(bannerTextPanel, "growx, pushx, aligny center");
        liveBanner.add(manageRoomsLink, "right, aligny center");

        body.add(liveBanner, "growx");

        // 2. KPI Cards Row
        JPanel kpiGrid = new JPanel(new MigLayout(
                "insets 0, fillx, gapx 16",
                "[grow, fill, sg kpi][grow, fill, sg kpi][grow, fill, sg kpi][grow, fill, sg kpi]",
                "[fill]"
        ));
        kpiGrid.setOpaque(false);

        kpiOccupancyValue = new JLabel();
        kpiOccupancySub = new JLabel();
        kpiGrid.add(buildKpiCard("Okupansi Hari Ini", kpiOccupancyValue, GOLD_TEXT, kpiOccupancySub, TEXT_SECONDARY));

        kpiReadyValue = new JLabel();
        kpiReadySub = new JLabel();
        kpiGrid.add(buildKpiCard("Kamar Ready", kpiReadyValue, GREEN_PRIMARY, kpiReadySub, TEXT_SECONDARY));

        kpiCheckInOutValue = new JLabel();
        kpiCheckInOutSub = new JLabel();
        kpiGrid.add(buildKpiCard("Check-In / Check-Out", kpiCheckInOutValue, TEXT_PRIMARY, kpiCheckInOutSub, TEXT_SECONDARY));

        kpiRevenueValue = new JLabel();
        kpiRevenueSub = new JLabel();
        kpiGrid.add(buildKpiCard("Pendapatan Hari Ini", kpiRevenueValue, TEXT_PRIMARY, kpiRevenueSub, GREEN_PRIMARY));

        body.add(kpiGrid, "growx");

        // 3. Bottom Two-Column Section
        JPanel bottomGrid = new JPanel(new MigLayout(
                "insets 0, fillx, gapx 18",
                "[63%, grow, fill][37%, grow, fill]",
                "[top]"
        ));
        bottomGrid.setOpaque(false);

        // Left Card: Antrean Check-In & Check-Out Hari Ini
        RoundedPanel queueCard = new RoundedPanel(
                new MigLayout("insets 18 20 18 20, fillx, wrap 1, gapy 12", "[grow, fill]", "[][][]"),
                CARD_BG,
                BORDER_LIGHT,
                14
        );

        JPanel queueHeader = new JPanel(new MigLayout("insets 0, fillx", "[grow][]", "[]"));
        queueHeader.setOpaque(false);

        JLabel queueTitle = new JLabel("Antrean Check-In & Check-Out Hari Ini");
        queueTitle.setFont(fontBold(15));
        queueTitle.setForeground(TEXT_PRIMARY);

        JButton viewAllLink = createLinkButton("Lihat Semua", GOLD_TEXT, false);
        viewAllLink.addActionListener(e -> handleViewAllQueue());

        queueHeader.add(queueTitle, "left");
        queueHeader.add(viewAllLink, "right");
        queueCard.add(queueHeader, "growx");

        JPanel tableHeader = new JPanel(new MigLayout(
                "insets 6 0 10 0, fillx",
                "[grow, fill][115!][135!][105!]",
                "[]"
        ));
        tableHeader.setOpaque(false);
        tableHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT));
        tableHeader.add(createColumnHeader("Tamu & Booking", SwingConstants.LEFT));
        tableHeader.add(createColumnHeader("Kamar", SwingConstants.LEFT));
        tableHeader.add(createColumnHeader("Status", SwingConstants.LEFT));
        tableHeader.add(createColumnHeader("Aksi", SwingConstants.RIGHT), "right");
        queueCard.add(tableHeader, "growx");

        queueListPanel = new JPanel(new MigLayout("insets 0, fillx, wrap 1, gapy 0", "[grow, fill]", ""));
        queueListPanel.setOpaque(false);
        queueCard.add(queueListPanel, "growx");

        // Right Card: Ketersediaan per Tipe Kamar
        RoundedPanel availabilityCard = new RoundedPanel(
                new MigLayout("insets 18 20 18 20, fillx, wrap 1, gapy 12", "[grow, fill]", "[][]"),
                CARD_BG,
                BORDER_LIGHT,
                14
        );

        JPanel availHeader = new JPanel(new MigLayout("insets 0, fillx", "[grow][]", "[]"));
        availHeader.setOpaque(false);

        JLabel availTitle = new JLabel("Ketersediaan per Tipe Kamar");
        availTitle.setFont(fontBold(15));
        availTitle.setForeground(TEXT_PRIMARY);

        JButton detailLink = createLinkButton("Detail", GOLD_TEXT, false);
        detailLink.addActionListener(e -> handleRoomDetail());

        availHeader.add(availTitle, "left");
        availHeader.add(detailLink, "right");
        availabilityCard.add(availHeader, "growx");

        roomTypeListPanel = new JPanel(new MigLayout("insets 0, fillx, wrap 1, gapy 10", "[grow, fill]", ""));
        roomTypeListPanel.setOpaque(false);
        availabilityCard.add(roomTypeListPanel, "growx");

        bottomGrid.add(queueCard, "growx, top");
        bottomGrid.add(availabilityCard, "growx, top");

        body.add(bottomGrid, "growx");

        JScrollPane scrollPane = new JScrollPane(body);
        scrollPane.setBorder(null);
        scrollPane.setBackground(CONTENT_BG);
        scrollPane.getViewport().setBackground(CONTENT_BG);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        add(scrollPane, BorderLayout.CENTER);

        seedDefaultData();
        refreshComputedKpis();
    }

    private RoundedPanel buildKpiCard(
            String labelText,
            JLabel valueLabel,
            Color valueColor,
            JLabel subLabel,
            Color subColor
    ) {
        RoundedPanel card = new RoundedPanel(
                new MigLayout("insets 16 18 16 18, fillx, wrap 1, gapy 4", "[grow, fill]", "[][][]"),
                CARD_BG,
                BORDER_LIGHT,
                14
        );
        JLabel title = new JLabel(labelText);
        title.setFont(fontRegular(12.5f));
        title.setForeground(TEXT_SECONDARY);

        valueLabel.setFont(fontBold(28));
        valueLabel.setForeground(valueColor);

        subLabel.setFont(fontRegular(12));
        subLabel.setForeground(subColor);

        card.add(title);
        card.add(valueLabel, "gaptop 2, gapbottom 2");
        card.add(subLabel);
        return card;
    }

    private JLabel createColumnHeader(String text, int alignment) {
        JLabel label = new JLabel(text, alignment);
        label.setFont(fontSemiBold(12));
        label.setForeground(TEXT_MUTED);
        return label;
    }

    private void seedDefaultData() {
        queueItems.clear();
        queueItems.add(new QueueItem("Rina Kusuma", "SBI-2026-0841", "Deluxe 304", "Deluxe King Room", QueueStatus.SIAP_CHECK_IN));
        queueItems.add(new QueueItem("Hendra Wijaya", "SBI-2026-0838", "Suite 502", "Executive Suite", QueueStatus.MENGINAP));

        roomTypeSummaries.clear();
        roomTypeSummaries.add(new RoomTypeSummary("Superior Twin Room", 525_000L, 6, false));
        roomTypeSummaries.add(new RoomTypeSummary("Deluxe King Room", 685_000L, 3, true));
        roomTypeSummaries.add(new RoomTypeSummary("Executive Suite", 1_150_000L, 2, false));

        renderQueueRows();
        renderRoomTypes();
    }

    private void renderQueueRows() {
        queueListPanel.removeAll();
        if (queueItems.isEmpty()) {
            JLabel empty = new JLabel("Tidak ada antrean check-in atau check-out hari ini.");
            empty.setFont(fontRegular(13));
            empty.setForeground(TEXT_SECONDARY);
            empty.setBorder(new EmptyBorder(18, 0, 10, 0));
            queueListPanel.add(empty);
        } else {
            for (int i = 0; i < queueItems.size(); i++) {
                QueueItem item = queueItems.get(i);
                boolean isLast = (i == queueItems.size() - 1);

                JPanel row = new JPanel(new MigLayout(
                        "insets 13 0 13 0, fillx",
                        "[grow, fill][115!][135!][105!]",
                        "[]"
                ));
                row.setOpaque(false);
                if (!isLast) {
                    row.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_INNER));
                }

                JPanel guestCol = new JPanel(new MigLayout("insets 0, wrap 1, gapy 2", "[]", "[][]"));
                guestCol.setOpaque(false);
                JLabel guestName = new JLabel(item.getGuestName());
                guestName.setFont(fontSemiBold(13.5f));
                guestName.setForeground(TEXT_PRIMARY);
                JLabel bookingCode = new JLabel(item.getBookingCode());
                bookingCode.setFont(fontRegular(11.5f));
                bookingCode.setForeground(TEXT_SECONDARY);
                guestCol.add(guestName);
                guestCol.add(bookingCode);

                JLabel roomLabel = new JLabel(item.getRoomName());
                roomLabel.setFont(fontRegular(13));
                roomLabel.setForeground(TEXT_PRIMARY);

                PillLabel statusPill;
                JButton actionBtn;
                if (item.getStatus() == QueueStatus.SIAP_CHECK_IN) {
                    statusPill = new PillLabel("Siap Check-In", AMBER_SOFT_BG, AMBER_PRIMARY, false);
                    actionBtn = createDarkButton("Check-In", null, 8, new Insets(6, 15, 6, 15));
                    actionBtn.addActionListener(e -> handleCheckIn(item));
                } else if (item.getStatus() == QueueStatus.MENGINAP) {
                    statusPill = new PillLabel("Menginap", GREEN_SOFT_BG, GREEN_PRIMARY, false);
                    actionBtn = createOutlineButton("Check-Out", 8, new Insets(6, 13, 6, 13));
                    actionBtn.addActionListener(e -> handleCheckOut(item));
                } else {
                    statusPill = new PillLabel("Selesai", CARD_INNER_BG, TEXT_SECONDARY, false);
                    actionBtn = createOutlineButton("Selesai", 8, new Insets(6, 16, 6, 16));
                    actionBtn.setEnabled(false);
                }
                actionBtn.setPreferredSize(new Dimension(92, 32));

                row.add(guestCol, "aligny center");
                row.add(roomLabel, "aligny center");
                row.add(statusPill, "left, aligny center");
                row.add(actionBtn, "right, aligny center");

                queueListPanel.add(row, "growx");
            }
        }
        queueListPanel.revalidate();
        queueListPanel.repaint();
    }

    private void renderRoomTypes() {
        roomTypeListPanel.removeAll();
        for (RoomTypeSummary summary : roomTypeSummaries) {
            RoundedPanel itemCard = new RoundedPanel(
                    new MigLayout("insets 12 14 12 14, fillx", "[grow][]", "[]"),
                    CARD_INNER_BG,
                    BORDER_INNER,
                    10
            );

            JPanel infoCol = new JPanel(new MigLayout("insets 0, wrap 1, gapy 2", "[]", "[][]"));
            infoCol.setOpaque(false);

            JLabel typeLabel = new JLabel(summary.getTypeName());
            typeLabel.setFont(fontSemiBold(13.5f));
            typeLabel.setForeground(TEXT_PRIMARY);

            JLabel rateLabel = new JLabel(formatRupiah(summary.getPricePerNight()) + " / malam");
            rateLabel.setFont(fontRegular(11.5f));
            rateLabel.setForeground(TEXT_SECONDARY);

            infoCol.add(typeLabel);
            infoCol.add(rateLabel);

            boolean low = summary.isLowStock();
            Color pillBg = low ? AMBER_SOFT_BG : GREEN_SOFT_BG;
            Color pillFg = low ? AMBER_PRIMARY : GREEN_PRIMARY;
            PillLabel readyPill = new PillLabel(summary.getReadyCount() + " Ready", pillBg, pillFg, false);

            itemCard.add(infoCol, "growx, aligny center");
            itemCard.add(readyPill, "right, aligny center");

            roomTypeListPanel.add(itemCard, "growx");
        }
        roomTypeListPanel.revalidate();
        roomTypeListPanel.repaint();
    }

    private void handleCheckIn(QueueItem item) {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Konfirmasi Check-In untuk " + item.getGuestName() + " (" + item.getRoomName() + ")?",
                "Konfirmasi Check-In",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            item.setStatus(QueueStatus.MENGINAP);
            occupiedRooms = Math.min(totalRooms, occupiedRooms + 1);
            readyRooms = Math.max(0, readyRooms - 1);
            checkInCount = Math.max(0, checkInCount - 1);

            RoomTypeSummary matched = findRoomType(item.getRoomTypeKey());
            if (matched != null) {
                matched.setReadyCount(matched.getReadyCount() - 1);
                revenueRupiah += matched.getPricePerNight();
            }

            refreshComputedKpis();
            renderQueueRows();
            renderRoomTypes();
            bannerMessageLabel.setText(
                    readyRooms + " kamar siap huni hari ini. " + item.getGuestName() + " berhasil check-in ke " + item.getRoomName() + "."
            );
        }
    }

    private void handleCheckOut(QueueItem item) {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Konfirmasi Check-Out untuk " + item.getGuestName() + " (" + item.getRoomName() + ")?",
                "Konfirmasi Check-Out",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            item.setStatus(QueueStatus.SELESAI);
            occupiedRooms = Math.max(0, occupiedRooms - 1);
            cleaningRooms += 1;
            checkOutCount = Math.max(0, checkOutCount - 1);

            refreshComputedKpis();
            renderQueueRows();
            bannerMessageLabel.setText(
                    readyRooms + " kamar siap huni hari ini. " + item.getRoomName() + " masuk proses cleaning setelah check-out."
            );
        }
    }

    private void handleCreateReservation() {
        if (onNavigate != null) {
            onNavigate.accept("reservasi");
            return;
        }
        showQuickReservationDialog();
    }

    private void handleManageRooms() {
        if (onNavigate != null) {
            onNavigate.accept("kamar");
            return;
        }
        showQuickRoomStatusDialog();
    }

    private void handleViewAllQueue() {
        if (onNavigate != null) {
            onNavigate.accept("reservasi");
            return;
        }
        StringBuilder sb = new StringBuilder("Daftar Antrean Hari Ini:\n\n");
        for (QueueItem item : queueItems) {
            sb.append("• ").append(item.getGuestName())
              .append(" (").append(item.getBookingCode()).append(") — ")
              .append(item.getRoomName()).append(" [")
              .append(statusDisplayText(item.getStatus())).append("]\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "Antrean Check-In & Check-Out", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleRoomDetail() {
        if (onNavigate != null) {
            onNavigate.accept("kamar");
            return;
        }
        StringBuilder sb = new StringBuilder("Rincian Ketersediaan Tipe Kamar:\n\n");
        for (RoomTypeSummary summary : roomTypeSummaries) {
            sb.append("• ").append(summary.getTypeName())
              .append(": ").append(summary.getReadyCount()).append(" Ready (")
              .append(formatRupiah(summary.getPricePerNight())).append(" / malam)\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "Detail Ketersediaan Kamar", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showQuickReservationDialog() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Buat Reservasi Cepat", JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(420, 320);
        dialog.setLocationRelativeTo(this);

        JPanel form = new JPanel(new MigLayout("insets 20, fillx, wrap 1, gapy 8", "[grow, fill]", ""));
        form.setBackground(Color.WHITE);

        JTextField guestField = new JTextField();
        guestField.setPreferredSize(new Dimension(0, 34));

        String[] typeNames = roomTypeSummaries.stream().map(RoomTypeSummary::getTypeName).toArray(String[]::new);
        JComboBox<String> typeBox = new JComboBox<>(typeNames);
        typeBox.setPreferredSize(new Dimension(0, 34));

        JTextField roomNumberField = new JTextField("306");
        roomNumberField.setPreferredSize(new Dimension(0, 34));

        JButton saveBtn = createDarkButton("Simpan ke Antrean", null, 8, new Insets(8, 16, 8, 16));
        JButton cancelBtn = createOutlineButton("Batal", 8, new Insets(8, 14, 8, 14));

        saveBtn.addActionListener(e -> {
            String name = guestField.getText().trim();
            String roomNo = roomNumberField.getText().trim();
            if (name.isEmpty() || roomNo.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Nama tamu dan nomor kamar wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String selectedType = (String) typeBox.getSelectedItem();
            String prefix = selectedType != null && selectedType.contains("Suite") ? "Suite "
                    : (selectedType != null && selectedType.contains("Deluxe") ? "Deluxe " : "Superior ");
            String bookingCode = String.format("SBI-2026-%04d", bookingSequence++);

            queueItems.add(0, new QueueItem(name, bookingCode, prefix + roomNo, selectedType, QueueStatus.SIAP_CHECK_IN));
            checkInCount += 1;
            refreshComputedKpis();
            renderQueueRows();
            bannerMessageLabel.setText(
                    readyRooms + " kamar siap huni hari ini. Reservasi baru " + bookingCode + " atas nama " + name + " ditambahkan."
            );
            dialog.dispose();
        });
        cancelBtn.addActionListener(e -> dialog.dispose());

        JPanel actions = new JPanel(new MigLayout("insets 8 0 0 0, fillx", "[grow][][]", "[]"));
        actions.setOpaque(false);
        JPanel gap = new JPanel();
        gap.setOpaque(false);
        actions.add(gap, "growx");
        actions.add(cancelBtn);
        actions.add(saveBtn);

        form.add(labelField("Nama Tamu"));
        form.add(guestField);
        form.add(labelField("Tipe Kamar"));
        form.add(typeBox);
        form.add(labelField("Nomor Kamar"));
        form.add(roomNumberField);
        form.add(actions, "growx");

        dialog.setContentPane(form);
        dialog.setVisible(true);
    }

    private void showQuickRoomStatusDialog() {
        int res = JOptionPane.showConfirmDialog(
                this,
                "Status saat ini: " + readyRooms + " kamar Ready, " + cleaningRooms + " kamar proses cleaning.\n"
                        + "Tandai 1 kamar selesai dibersihkan menjadi Ready?",
                "Kelola Status Kamar Live",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE
        );
        if (res == JOptionPane.YES_OPTION && cleaningRooms > 0) {
            cleaningRooms -= 1;
            readyRooms += 1;
            if (!roomTypeSummaries.isEmpty()) {
                RoomTypeSummary first = roomTypeSummaries.get(0);
                first.setReadyCount(first.getReadyCount() + 1);
            }
            refreshComputedKpis();
            renderRoomTypes();
            bannerMessageLabel.setText(readyRooms + " kamar siap huni hari ini. 1 kamar baru selesai dibersihkan.");
        }
    }

    private JLabel labelField(String text) {
        JLabel label = new JLabel(text);
        label.setFont(fontSemiBold(12));
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    private RoomTypeSummary findRoomType(String typeName) {
        for (RoomTypeSummary s : roomTypeSummaries) {
            if (s.getTypeName().equalsIgnoreCase(typeName)) {
                return s;
            }
        }
        return null;
    }

    private void refreshComputedKpis() {
        int pct = totalRooms > 0 ? Math.round((occupiedRooms * 100f) / totalRooms) : 0;
        kpiOccupancyValue.setText(pct + "%");
        kpiOccupancySub.setText(occupiedRooms + " dari " + totalRooms + " kamar terisi");

        kpiReadyValue.setText(String.valueOf(readyRooms));
        kpiReadySub.setText(cleaningRooms + " kamar proses cleaning");

        kpiCheckInOutValue.setText(checkInCount + " / " + checkOutCount);
        kpiCheckInOutSub.setText("Jadwal tamu hari ini");

        kpiRevenueValue.setText(formatRevenueShort(revenueRupiah));
        kpiRevenueSub.setText(revenueDeltaText);
    }

    private static String statusDisplayText(QueueStatus status) {
        switch (status) {
            case SIAP_CHECK_IN:
                return "Siap Check-In";
            case MENGINAP:
                return "Menginap";
            default:
                return "Selesai";
        }
    }

    private static String formatRupiah(long amount) {
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"));
        return "Rp " + nf.format(amount);
    }

    private static String formatRevenueShort(long amount) {
        if (amount >= 1_000_000L) {
            double jt = amount / 1_000_000.0;
            String formatted = String.format(Locale.forLanguageTag("id-ID"), "%.1f", jt);
            if (formatted.endsWith(",0")) {
                formatted = formatted.substring(0, formatted.length() - 2);
            }
            return "Rp " + formatted + " Jt";
        }
        return formatRupiah(amount);
    }

    // Public API for integration with Controllers / WebSocket
    public void setOnNavigate(Consumer<String> onNavigate) {
        this.onNavigate = onNavigate;
    }

    public void setDateText(String dateText) {
        this.dateLabel.setText(dateText);
    }

    public void setLiveBanner(String title, String message) {
        this.bannerTitleLabel.setText(title);
        this.bannerMessageLabel.setText(message);
    }

    public void setLiveOperationalStatus(boolean isLive) {
        if (isLive) {
            liveStatusPill.updateStyle("Operasional Live", GREEN_SOFT_BG, GREEN_PRIMARY);
        } else {
            liveStatusPill.updateStyle("Mode Offline", AMBER_SOFT_BG, AMBER_PRIMARY);
        }
    }

    public void setKpiStats(
            int occupied,
            int total,
            int ready,
            int cleaning,
            int checkIn,
            int checkOut,
            long revenue,
            String deltaText
    ) {
        this.occupiedRooms = occupied;
        this.totalRooms = Math.max(1, total);
        this.readyRooms = ready;
        this.cleaningRooms = cleaning;
        this.checkInCount = checkIn;
        this.checkOutCount = checkOut;
        this.revenueRupiah = revenue;
        this.revenueDeltaText = deltaText;
        refreshComputedKpis();
    }

    public void setQueueItems(List<QueueItem> items) {
        this.queueItems.clear();
        if (items != null) {
            this.queueItems.addAll(items);
        }
        renderQueueRows();
    }

    public void addQueueItem(QueueItem item) {
        if (item != null) {
            this.queueItems.add(0, item);
            renderQueueRows();
        }
    }

    public void setRoomTypeSummaries(List<RoomTypeSummary> summaries) {
        this.roomTypeSummaries.clear();
        if (summaries != null) {
            this.roomTypeSummaries.addAll(summaries);
        }
        renderRoomTypes();
    }

    // Self-contained Typography & UI Helpers
    private static Font fontRegular(float size) {
        return new Font("Segoe UI", Font.PLAIN, Math.round(size));
    }

    private static Font fontBold(float size) {
        return new Font("Segoe UI", Font.BOLD, Math.round(size));
    }

    private static Font fontSemiBold(float size) {
        Font base = new Font("Segoe UI Semibold", Font.PLAIN, Math.round(size));
        if (!base.getFamily().equalsIgnoreCase("Segoe UI Semibold")) {
            return new Font("Segoe UI", Font.BOLD, Math.round(size));
        }
        return base;
    }

    private static JButton createDarkButton(String text, Icon icon, int arc, Insets padding) {
        return new JButton(text, icon) {
            private boolean hovered = false;

            {
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
                setOpaque(false);
                setForeground(BTN_DARK_TEXT);
                setFont(fontSemiBold(12.5f));
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                setMargin(padding);
                setBorder(new EmptyBorder(padding.top, padding.left, padding.bottom, padding.right));
                setIconTextGap(8);
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hovered ? BTN_DARK_HOVER : BTN_DARK_BG);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), arc, arc));
                g2.dispose();
                super.paintComponent(g);
            }
        };
    }

    private static JButton createOutlineButton(String text, int arc, Insets padding) {
        return new JButton(text) {
            private boolean hovered = false;

            {
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
                setOpaque(false);
                setForeground(TEXT_PRIMARY);
                setFont(fontSemiBold(12.5f));
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                setMargin(padding);
                setBorder(new EmptyBorder(padding.top, padding.left, padding.bottom, padding.right));
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hovered ? CARD_INNER_BG : CARD_BG);
                g2.fill(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, arc, arc));
                g2.setColor(BTN_OUTLINE_BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, arc, arc));
                g2.dispose();
                super.paintComponent(g);
            }
        };
    }

    private static JButton createLinkButton(String text, Color color, boolean underlined) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (underlined) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(getForeground());
                    FontMetrics fm = g2.getFontMetrics(getFont());
                    int textWidth = fm.stringWidth(getText());
                    int x = (getWidth() - textWidth) / 2;
                    int y = (getHeight() + fm.getAscent()) / 2 + 1;
                    g2.drawLine(x, y, x + textWidth, y);
                    g2.dispose();
                }
            }
        };
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setForeground(color);
        btn.setFont(fontSemiBold(12.5f));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(2, 4, 2, 4));
        return btn;
    }

    private static Icon createPlusCircleIcon(Color color, int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.translate(x, y);
                float s = size / 16.0f;
                g2.scale(s, s);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.35f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawOval(2, 2, 12, 12);
                g2.draw(new Line2D.Float(8, 5.2f, 8, 10.8f));
                g2.draw(new Line2D.Float(5.2f, 8, 10.8f, 8));
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    private static Icon createBellIcon(Color color, int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.translate(x, y);
                float s = size / 16.0f;
                g2.scale(s, s);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.35f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                GeneralPath bell = new GeneralPath();
                bell.moveTo(4.2, 10.5);
                bell.lineTo(4.2, 7.2);
                bell.curveTo(4.2, 4.5, 6, 3, 8, 3);
                bell.curveTo(10, 3, 11.8, 4.5, 11.8, 7.2);
                bell.lineTo(11.8, 10.5);
                bell.lineTo(13, 12);
                bell.lineTo(3, 12);
                bell.closePath();
                g2.draw(bell);
                g2.draw(new Arc2D.Float(6.5f, 12f, 3f, 2.2f, 180, 180, Arc2D.OPEN));
                g2.draw(new Line2D.Float(8, 1.8f, 8, 2.8f));
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    private static class RoundedPanel extends JPanel {
        private final Color backgroundColor;
        private final Color borderColor;
        private final int arc;

        RoundedPanel(LayoutManager layout, Color backgroundColor, Color borderColor, int arc) {
            super(layout);
            this.backgroundColor = backgroundColor;
            this.borderColor = borderColor;
            this.arc = arc;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            float w = getWidth();
            float h = getHeight();
            if (backgroundColor != null) {
                g2.setColor(backgroundColor);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));
            }
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, arc, arc));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class PillLabel extends JLabel {
        private Color pillBg;
        private Color dotColor;
        private final boolean showDot;

        PillLabel(String text, Color pillBg, Color textColor, boolean showDot) {
            super(text, SwingConstants.CENTER);
            this.pillBg = pillBg;
            this.dotColor = textColor;
            this.showDot = showDot;
            setForeground(textColor);
            setFont(fontSemiBold(11.5f));
            setOpaque(false);
            int leftPad = showDot ? 20 : 12;
            setBorder(new EmptyBorder(4, leftPad, 4, 12));
        }

        void updateStyle(String text, Color pillBg, Color textColor) {
            setText(text);
            this.pillBg = pillBg;
            this.dotColor = textColor;
            setForeground(textColor);
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width, Math.max(d.height, 26));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int arc = getHeight();
            g2.setColor(pillBg);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), arc, arc));
            if (showDot) {
                g2.setColor(dotColor);
                int dotSize = 6;
                g2.fillOval(10, (getHeight() - dotSize) / 2, dotSize, dotSize);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Standalone preview launcher for DashboardPanel
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Swiss-Belinn Indramayu — Dashboard Admin");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1080, 740);
            frame.setMinimumSize(new Dimension(900, 620));
            frame.setLocationRelativeTo(null);
            frame.setContentPane(new DashboardPanel());
            frame.setVisible(true);
        });
    }
}
