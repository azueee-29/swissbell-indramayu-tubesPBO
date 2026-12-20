package controller;

import api.KamarApiClient;
import model.Kamar;

import javax.swing.*;
import java.util.List;
import java.util.function.Consumer;

public class KamarController {
    private final KamarApiClient apiClient;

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
                    onSuccess.run();
                } catch (Exception ex) {
                    onError.accept(ex.getMessage());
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
                    onSuccess.run();
                } catch (Exception ex) {
                    onError.accept(ex.getMessage());
                }
            }
        }.execute();
    }
}