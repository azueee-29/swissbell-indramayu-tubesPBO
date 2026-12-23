
package controller;

import api.TransaksiApiClient;
import java.util.List;
import java.util.function.Consumer;
import model.Pembayaran;
import model.Reservasi;
import worker.UiWorker;

public class TransaksiController {

    private final TransaksiApiClient api = new TransaksiApiClient();


    public void muatReservasi(
            String status,
            Consumer<List<Reservasi>> ok,
            Consumer<String> gagal) {

        UiWorker.runAsync(
            () -> api.getReservasi(status),
            hasil -> {
                if (ok != null) {
                    ok.accept(hasil);
                }
            },
            err -> {
                if (gagal != null) {
                    gagal.accept(err);
                }
            }
        );
    }

    public void muatPembayaran(
            Consumer<List<Pembayaran>> ok,
            Consumer<String> gagal) {

        UiWorker.runAsync(
            () -> api.getPembayaran(),
            hasil -> {
                if (ok != null) {
                    ok.accept(hasil);
                }
            },
            err -> {
                if (gagal != null) {
                    gagal.accept(err);
                }
            }
        );
    }

    public void kirim(
            String method,
            String path,
            Object data,
            Runnable ok,
            Consumer<String> gagal) {

        UiWorker.runAsync(
            () -> api.kirim(method, path, data),
            hasil -> {
                if (ok != null) {
                    ok.run();
                }
            },
            err -> {
                if (gagal != null) {
                    gagal.accept(
                        err != null ? err : "Terjadi kesalahan saat mengirim data."
                    );
                }
            }
        );
    }
}
