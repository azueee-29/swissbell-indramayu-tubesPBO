package view.kamar;

import java.awt.*;
import java.lang.reflect.Method;
import javax.swing.*;
import model.Kamar;

public class KamarFormDialog extends JDialog {
    private final JTextField txtNomorKamar;
    private final JComboBox<String> cbTipe;
    private final JSpinner spLantai;
    private final JComboBox<String> cbStatus;
    private final JComboBox<String> cbView;
    private final JComboBox<String> cbConnecting;
    private boolean saved = false;
    private final Kamar kamar;

    public KamarFormDialog(Frame parent, String title, Kamar existing) {
        super(parent, title, true);
        this.kamar = (existing != null) ? existing : new Kamar();

        setSize(380, 320);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 8, 8));
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));

        txtNomorKamar = new JTextField(existing != null && existing.getNomorKamar() != null ? existing.getNomorKamar() : "");
        cbTipe = new JComboBox<>(new String[]{
            "1 - Superior", "2 - Deluxe", "3 - Grand Deluxe",
            "4 - Premier", "5 - Junior Suite", "6 - Executive Suite"
        });
        spLantai = new JSpinner(new SpinnerNumberModel(existing != null && existing.getLantai() > 0 ? existing.getLantai() : 1, 1, 5, 1));
        cbStatus = new JComboBox<>(new String[]{"TERSEDIA", "TERISI", "MAINTENANCE"});
        cbView = new JComboBox<>(new String[]{"City View", "Street View", "Pool View"});
        cbConnecting = new JComboBox<>(new String[]{"Tidak", "Ya"});

        if (existing != null) {
            if (existing.getIdTipe() > 0) {
                cbTipe.setSelectedIndex(Math.min(cbTipe.getItemCount() - 1, Math.max(0, existing.getIdTipe() - 1)));
            }
            if (existing.getStatus() != null) {
                cbStatus.setSelectedItem(existing.getStatus());
            }
            if (existing.getView() != null) {
                cbView.setSelectedItem(existing.getView());
            }
            cbConnecting.setSelectedItem(readConnectingFlag(existing) ? "Ya" : "Tidak");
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
            String selectedTipe = cbTipe.getSelectedItem().toString();
            boolean isConnecting = "Ya".equalsIgnoreCase(cbConnecting.getSelectedItem().toString());

            kamar.setNomorKamar(txtNomorKamar.getText().trim());
            kamar.setIdTipe(cbTipe.getSelectedIndex() + 1);
            kamar.setNamaTipe(selectedTipe.replaceFirst("^\\d+\\s*-\\s*", ""));
            kamar.setLantai((int) spLantai.getValue());
            kamar.setStatus(cbStatus.getSelectedItem().toString());
            kamar.setView(cbView.getSelectedItem().toString());
            writeConnectingFlag(kamar, isConnecting);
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

    private static boolean readConnectingFlag(Kamar target) {
        for (String name : new String[]{"isConnectingRoom", "getConnectingRoom", "getConnecting_room"}) {
            try {
                Method m = target.getClass().getMethod(name);
                Object val = m.invoke(target);
                if (val instanceof Boolean b) return b;
                if (val != null) {
                    String s = val.toString().trim().toLowerCase();
                    return s.equals("ya") || s.equals("true") || s.equals("1");
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return false;
    }

    private static void writeConnectingFlag(Kamar target, boolean isConnecting) {
        try {
            Method boolSetter = target.getClass().getMethod("setConnectingRoom", boolean.class);
            boolSetter.invoke(target, isConnecting);
            return;
        } catch (ReflectiveOperationException ignored) {
        }

        for (String name : new String[]{"setConnectingRoom", "setConnecting_room"}) {
            try {
                Method strSetter = target.getClass().getMethod(name, String.class);
                strSetter.invoke(target, isConnecting ? "Ya" : "Tidak");
                return;
            } catch (ReflectiveOperationException ignored) {
            }
        }
    }
}