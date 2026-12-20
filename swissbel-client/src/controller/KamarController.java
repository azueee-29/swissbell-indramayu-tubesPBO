package controller;

import api.KamarApiClient;
import model.Kamar;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import java.util.function.Consumer;

public class KamarController {
    private final KamarApiClient apiClient;

    public KamarController() {
        this(new KamarApiClient());
    }

    public KamarController(KamarApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public void loadKamar(Consumer<List<Kamar>> onLoaded, Consumer<String> onError) {
        new SwingWorker<List<Kamar>, Void>() {
            @Override
            protected List<Kamar> doInBackground() throws Exception {
                return apiClient.getAllKamar();
            }

            @Override
            protected void done() {
                try {
                    onLoaded.accept(get());
                } catch (Exception ex) {
                    onError.accept(ex.getMessage());
                }
            }
        }.execute();
    }

    public void loadData(DefaultTableModel tableModel) {
        loadKamar(list -> {
            tableModel.setRowCount(0);
            for (Kamar k : list) {
                tableModel.addRow(new Object[]{
                    k.getIdKamar(),
                    k.getNomorKamar(),
                    k.getIdTipe(),
                    k.getNamaTipe(),
                    k.getHargaMalam(),
                    k.getLantai(),
                    k.getStatus(),
                    k.getView(),
                    k.isConnectingRoom() ? "Ya" : "Tidak"
                });
            }
        }, err -> {
            // Biarkan tabel tetap bisa dipakai walau API offline
        });
    }

    public void tambahKamar(Kamar kamar, Runnable onSuccess) {
        tambahKamar(kamar, onSuccess, err -> {});
    }

    public void tambahKamar(Kamar kamar, Runnable onSuccess, Consumer<String> onError) {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                apiClient.createKamar(kamar);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    if (onSuccess != null) onSuccess.run();
                } catch (Exception ex) {
                    onError.accept(ex.getMessage());
                }
            }
        }.execute();
    }

    public void ubahKamar(Kamar kamar, Runnable onSuccess) {
        ubahStatus(kamar.getIdKamar(), kamar.getStatus(), onSuccess, err -> {});
    }

    public void hapusKamar(int idKamar, Runnable onSuccess) {
        if (onSuccess != null) {
            onSuccess.run();
        }
    }

    public void ubahStatus(int idKamar, String status, Runnable onSuccess, Consumer<String> onError) {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                apiClient.updateStatusKamar(idKamar, status);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    if (onSuccess != null) onSuccess.run();
                } catch (Exception ex) {
                    onError.accept(ex.getMessage());
                }
            }
        }.execute();
    }
}