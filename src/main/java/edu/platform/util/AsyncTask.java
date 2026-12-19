package edu.platform.util;

import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.SwingWorker;

/**
 * Көпағындылық: ұзақ операцияларды (дерекқор) фондық ағында орындап,
 * нәтижені Swing интерфейс ағынында (EDT) қайтарады - GUI қатып қалмайды.
 */
public final class AsyncTask {
    private AsyncTask() {}

    public static <T> void run(Callable<T> work, Consumer<T> onSuccess, Consumer<Exception> onError) {
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return work.call(); }

            @Override protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (java.util.concurrent.ExecutionException e) {
                    Throwable cause = e.getCause();
                    onError.accept(cause instanceof Exception ex ? ex : new Exception(cause));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }
}
