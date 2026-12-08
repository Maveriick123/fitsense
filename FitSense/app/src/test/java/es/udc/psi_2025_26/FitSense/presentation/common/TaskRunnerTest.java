package es.udc.psi_2025_26.FitSense.presentation.common;

import static com.google.common.truth.Truth.assertThat;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.Executor;

// Tests de TaskRunner. En vez de hilos de verdad se usan dos Executor que guardan las tareas
// en una cola, así se ve en qué "hilo" va cada cosa y en qué orden
public class TaskRunnerTest {

    private Queue<Runnable> background;
    private Queue<Runnable> main;
    private TaskRunner taskRunner;
    private List<String> calls;

    @Before
    public void setUp() {
        background = new ArrayDeque<>();
        main = new ArrayDeque<>();
        Executor backgroundExecutor = background::add;
        Executor mainExecutor = main::add;
        taskRunner = new TaskRunner(backgroundExecutor, mainExecutor);
        calls = new ArrayList<>();
    }

    @Test
    public void execute_TareaCorrecta_SeHaceEnSegundoPlanoYElResultadoLlegaEnElPrincipal() {
        taskRunner.execute(() -> {
            calls.add("tarea");
            return 42;
        }, callback());

        // Al llamar a execute todavía no se ha hecho nada: solo se ha encolado en segundo plano
        assertThat(calls).isEmpty();
        assertThat(background).hasSize(1);

        background.poll().run();
        // La tarea ya se hizo, pero el resultado espera en la cola del hilo principal
        assertThat(calls).containsExactly("tarea");
        assertThat(main).hasSize(1);

        main.poll().run();
        assertThat(calls).containsExactly("tarea", "onSuccess 42").inOrder();
    }

    @Test
    public void execute_TareaLanzaExcepcion_LlegaOnErrorEnElPrincipal() {
        taskRunner.execute(() -> {
            throw new IllegalStateException("sin red");
        }, callback());

        background.poll().run();
        main.poll().run();

        assertThat(calls).containsExactly("onError sin red");
    }

    @Test
    public void execute_ExecutorsSincronos_TodoPasaAlMomento() {
        // Con Runnable::run en los dos, como en los tests de los Presenters
        TaskRunner sync = new TaskRunner(Runnable::run, Runnable::run);

        sync.execute(() -> "ok", callback());

        assertThat(calls).containsExactly("onSuccess ok");
    }

    private <R> TaskRunner.Callback<R> callback() {
        return new TaskRunner.Callback<R>() {
            @Override
            public void onSuccess(R result) {
                calls.add("onSuccess " + result);
            }

            @Override
            public void onError(Exception e) {
                calls.add("onError " + e.getMessage());
            }
        };
    }
}
