package controller;

import api.KamarApiClient;
import model.Kamar;
import worker.LoadKamarWorker;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class KamarController {
    private final KamarApiClient apiClient = new KamarApiClient();

    public void loadData(DefaultTableModel tableModel) {
        new LoadKamarWorker(apiClient, tableModel).execute();
    }

    public void tambahKamar(Kamar k, Runnable onSuccess) {
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return apiClient.create(k);
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(null, "Kamar berhasil ditambahkan!");
                        onSuccess.run();
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(null, "Gagal menambah kamar: " + e.getMessage());
                }
            }
        }.execute();
    }

    public void ubahKamar(Kamar k, Runnable onSuccess) {
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return apiClient.update(k);
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(null, "Data kamar berhasil diperbarui!");
                        onSuccess.run();
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(null, "Gagal mengubah kamar: " + e.getMessage());
                }
            }
        }.execute();
    }

    public void hapusKamar(int idKamar, Runnable onSuccess) {
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return apiClient.delete(idKamar);
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(null, "Kamar berhasil dihapus!");
                        onSuccess.run();
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(null, "Gagal menghapus kamar: " + e.getMessage());
                }
            }
        }.execute();
    }
}