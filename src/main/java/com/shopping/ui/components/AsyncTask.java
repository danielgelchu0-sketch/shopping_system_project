package com.shopping.ui.components;

import javax.swing.SwingWorker;
import java.awt.Component;
import java.awt.Cursor;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/**
 * Concise SwingWorker wrapper to keep JDBC queries and file I/O off the Swing EDT.
 */
public final class AsyncTask {

    private AsyncTask() {
    }

    public static <T> void run(Component owner, Callable<T> backgroundWork, Consumer<T> onSuccess) {
        run(owner, backgroundWork, onSuccess, ex -> UiTheme.showError(owner, extractMessage(ex)));
    }

    public static <T> void run(Component owner, Callable<T> backgroundWork,
                               Consumer<T> onSuccess, Consumer<Throwable> onError) {
        Cursor prevCursor = owner != null ? owner.getCursor() : null;
        if (owner != null) {
            owner.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        }

        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return backgroundWork.call();
            }

            @Override
            protected void done() {
                if (owner != null && prevCursor != null) {
                    owner.setCursor(prevCursor);
                }
                try {
                    T result = get();
                    if (onSuccess != null) {
                        onSuccess.accept(result);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    if (onError != null) {
                        onError.accept(cause);
                    }
                }
            }
        }.execute();
    }

    public static String extractMessage(Throwable ex) {
        if (ex == null) return "An unexpected error occurred.";
        String msg = ex.getMessage();
        return (msg == null || msg.isBlank()) ? ex.getClass().getSimpleName() : msg;
    }
}
