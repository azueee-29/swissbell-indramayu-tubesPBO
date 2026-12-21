package worker;

import javax.swing.*;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class UiWorker {
    public static <T> void runAsync(Callable<T> task, Consumer<T> onSuccess, Consumer<String> onError) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return task.call();
            }

            @Override
            protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    onError.accept(cause.getMessage() != null ? cause.getMessage() : cause.toString());
                }
            }
        }.execute();
    }
}