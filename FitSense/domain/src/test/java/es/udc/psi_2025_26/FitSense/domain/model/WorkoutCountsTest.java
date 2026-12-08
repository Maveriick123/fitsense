package es.udc.psi_2025_26.FitSense.domain.model;

import static com.google.common.truth.Truth.assertThat;

import org.junit.Test;

// Tests de WorkoutCounts, los contadores de la rutina en curso (uno por ejercicio)
public class WorkoutCountsTest {

    @Test
    public void empty_SinRepeticiones_TodosLosContadoresA0() {
        WorkoutCounts counts = WorkoutCounts.empty();
        for (ExerciseType type : ExerciseType.values()) {
            assertThat(counts.get(type)).isEqualTo(0);
        }
        assertThat(counts.isEmpty()).isTrue();
    }

    @Test
    public void get_ContadoresPorOrdinal_RetornaElDeCadaEjercicio() {
        // El array va en el orden de ExerciseType: SALTOS, FLEXIONES, PASOS, DOMINADAS
        WorkoutCounts counts = new WorkoutCounts(new int[]{5, 0, 120, 3});

        assertThat(counts.get(ExerciseType.SALTOS)).isEqualTo(5);
        assertThat(counts.get(ExerciseType.FLEXIONES)).isEqualTo(0);
        assertThat(counts.get(ExerciseType.PASOS)).isEqualTo(120);
        assertThat(counts.get(ExerciseType.DOMINADAS)).isEqualTo(3);
    }

    @Test
    public void isEmpty_AlgunContadorMayorQue0_RetornaFalse() {
        assertThat(new WorkoutCounts(new int[]{0, 0, 0, 1}).isEmpty()).isFalse();
    }

    @Test
    public void constructor_ArrayNull_EquivaleAVacio() {
        assertThat(new WorkoutCounts(null).isEmpty()).isTrue();
    }

    @Test
    public void constructor_ArrayCorto_ElRestoQuedaA0() {
        WorkoutCounts counts = new WorkoutCounts(new int[]{7});

        assertThat(counts.get(ExerciseType.SALTOS)).isEqualTo(7);
        assertThat(counts.get(ExerciseType.DOMINADAS)).isEqualTo(0);
    }

    @Test
    public void constructor_ArrayLargo_SeIgnoraLoQueSobra() {
        // No tiene que petar si llegan más contadores que ejercicios
        WorkoutCounts counts = new WorkoutCounts(new int[]{1, 2, 3, 4, 99, 99});

        assertThat(counts.get(ExerciseType.DOMINADAS)).isEqualTo(4);
    }

    @Test
    public void constructor_SeModificaElArrayDespues_LosContadoresNoCambian() {
        // Se hace una copia, así nadie puede cambiar los contadores por debajo
        int[] raw = {1, 2, 3, 4};
        WorkoutCounts counts = new WorkoutCounts(raw);
        raw[0] = 100;

        assertThat(counts.get(ExerciseType.SALTOS)).isEqualTo(1);
    }
}
