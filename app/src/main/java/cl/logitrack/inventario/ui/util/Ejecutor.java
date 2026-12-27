package cl.logitrack.inventario.ui.util;

import android.app.Activity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Pequeno utilitario para ejecutar operaciones de datos fuera del hilo principal
 * (obligatorio para operaciones de red/JDBC en Android) y entregar el resultado
 * en el hilo de UI.
 */
public final class Ejecutor {

    private static final ExecutorService POOL = Executors.newCachedThreadPool();

    private Ejecutor() {
    }

    /**
     * Ejecuta {@code tarea} en segundo plano y entrega el resultado en el hilo de
     * UI a {@code alTerminar}, o el error a {@code alFallar}.
     */
    public static <T> void enSegundoPlano(Activity activity, Supplier<T> tarea,
                                          Consumer<T> alTerminar, Consumer<Exception> alFallar) {
        POOL.execute(() -> {
            try {
                T resultado = tarea.get();
                activity.runOnUiThread(() -> alTerminar.accept(resultado));
            } catch (Exception e) {
                activity.runOnUiThread(() -> alFallar.accept(e));
            }
        });
    }
}
