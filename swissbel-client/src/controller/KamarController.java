package controller;

import api.KamarApiClient;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Kamar;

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
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    onError.accept(ex.getMessage());
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    onError.accept(cause.getMessage());
                }
            }
        }.execute();
    }

    public void loadData(DefaultTableModel tableModel) {
        loadKamar(list -> {
            tableModel.setRowCount(0);
            for (Kamar k : list) {
                Object harga = readProperty(k, 0.0, "getHargaMalam", "getHarga_malam", "getHarga");
                Object connecting = readProperty(k, false, "isConnectingRoom", "getConnectingRoom", "isConnecting_room");
                String connectingLabel = Boolean.TRUE.equals(connecting) ? "Ya" : "Tidak";

                tableModel.addRow(new Object[]{
                    k.getIdKamar(),
                    k.getNomorKamar(),
                    k.getIdTipe(),
                    k.getNamaTipe(),
                    harga,
                    k.getLantai(),
                    k.getStatus(),
                    k.getView(),
                    connectingLabel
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
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    onError.accept(ex.getMessage());
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    onError.accept(cause.getMessage());
                }
            }
        }.execute();
    }

    public void ubahKamar(Kamar kamar, Runnable onSuccess) {
        ubahStatus(kamar.getIdKamar(), kamar.getStatus(), onSuccess, err -> {});
    }

    public void hapusKamar(int idKamar, Runnable onSuccess) {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                apiClient.deleteKamar(idKamar);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    if (onSuccess != null) onSuccess.run();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ignored) {
                    if (onSuccess != null) onSuccess.run();
                }
            }
        }.execute();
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
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    onError.accept(ex.getMessage());
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    onError.accept(cause.getMessage());
                }
            }
        }.execute();
    }

    private static Object readProperty(Object target, Object fallback, String... methodNames) {
        if (target == null) return fallback;
        for (String name : methodNames) {
            try {
                Method m = target.getClass().getMethod(name);
                return m.invoke(target);
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return fallback;
    }
}