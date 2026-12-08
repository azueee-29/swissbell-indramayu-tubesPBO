package view.kamar;

import model.Kamar;
import javax.swing.*;
import java.awt.*;

public class KamarFormDialog extends JDialog {
    private JTextField txtNomorKamar;
    private JComboBox<String> cbTipe;
    private JSpinner spLantai;
    private JComboBox<String> cbStatus;
    private JComboBox<String> cbView;
    private JComboBox<String> cbConnecting;
    private boolean saved = false;
    private Kamar kamar;

    public KamarFormDialog(Frame parent, String title, Kamar existing) {
        super(parent, title, true);
        this.kamar = (existing != null) ? existing : new Kamar();

        setSize(380, 320);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 8, 8));
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));

        txtNomorKamar = new JTextField(existing != null ? existing.getNomorKamar() : "");
        cbTipe = new JComboBox<>(new String[]{
            "1 - Superior", "2 - Deluxe", "3 - Grand Deluxe",
            "4 - Premier", "5 - Junior Suite", "6 - Executive Suite"
        });
        spLantai = new JSpinner(new SpinnerNumberModel(existing != null ? existing.getLantai() : 1, 1, 5, 1));
        cbStatus = new JComboBox<>(new String[]{"TERSEDIA", "TERISI", "MAINTENANCE"});
        cbView = new JComboBox<>(new String[]{"City View", "Street View", "Pool View"});
        cbConnecting = new JComboBox<>(new String[]{"Tidak", "Ya"});

        if (existing != null) {
            cbTipe.setSelectedIndex(Math.max(0, existing.getIdTipe() - 1));
            cbStatus.setSelectedItem(existing.getStatus());
            cbView.setSelectedItem(existing.getView());
            cbConnecting.setSelectedItem(existing.getConnectingRoom());
        }

        formPanel.add(new JLabel("Nomor Kamar:"));
        formPanel.add(txtNomorKamar);
        formPanel.add(new JLabel("Tipe Kamar:"));
        formPanel.add(cbTipe);
        formPanel.add(new JLabel("Lantai:"));
        formPanel.add(spLantai);
        formPanel.add(new JLabel("Status:"));
        formPanel.add(cbStatus);
        formPanel.add(new JLabel("View:"));
        formPanel.add(cbView);
        formPanel.add(new JLabel("Connecting Room:"));
        formPanel.add(cbConnecting);

        add(formPanel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSimpan = new JButton("Simpan");
        JButton btnBatal = new JButton("Batal");

        btnSimpan.addActionListener(e -> {
            if (txtNomorKamar.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nomor kamar wajib diisi!");
                return;
            }
            kamar.setNomorKamar(txtNomorKamar.getText().trim());
            kamar.setIdTipe(cbTipe.getSelectedIndex() + 1);
            kamar.setLantai((int) spLantai.getValue());
            kamar.setStatus(cbStatus.getSelectedItem().toString());
            kamar.setView(cbView.getSelectedItem().toString());
            kamar.setConnectingRoom(cbConnecting.getSelectedItem().toString());
            saved = true;
            dispose();
        });

        btnBatal.addActionListener(e -> dispose());

        btnPanel.add(btnSimpan);
        btnPanel.add(btnBatal);
        add(btnPanel, BorderLayout.SOUTH);
    }

    public boolean isSaved() { return saved; }
    public Kamar getKamar() { return kamar; }
}