package es.udc.psi_2025_26.FitSense.domain.model;

import static com.google.common.truth.Truth.assertThat;

import org.junit.Test;

// Tests de Routine, la rutina que se sube al historial
public class RoutineTest {

    @Test
    public void constructor_EjercicioConocido_GuardaLosDatos() {
        Routine routine = new Routine("uid1", ExerciseType.FLEXIONES, 12);

        assertThat(routine.getUserId()).isEqualTo("uid1");
        assertThat(routine.getExercise()).isEqualTo(ExerciseType.FLEXIONES);
        assertThat(routine.getRepetitions()).isEqualTo(12);
        // Con el constructor corto no hay nombre guardado
        assertThat(routine.getExerciseName()).isNull();
    }

    @Test
    public void constructor_EjercicioDesconocido_GuardaElNombreTalCual() {
        // Un ejercicio que esta versión no conoce llega con exercise null y su nombre
        Routine routine = new Routine("uid1", null, "Abdominales", 20);

        assertThat(routine.getExercise()).isNull();
        assertThat(routine.getExerciseName()).isEqualTo("Abdominales");
    }
}
