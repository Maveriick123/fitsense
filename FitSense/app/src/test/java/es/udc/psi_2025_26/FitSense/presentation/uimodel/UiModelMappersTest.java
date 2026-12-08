package es.udc.psi_2025_26.FitSense.presentation.uimodel;

import static com.google.common.truth.Truth.assertThat;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import es.udc.psi_2025_26.FitSense.R;
import es.udc.psi_2025_26.FitSense.domain.model.Calibration;
import es.udc.psi_2025_26.FitSense.domain.model.ExerciseType;
import es.udc.psi_2025_26.FitSense.domain.model.Routine;
import es.udc.psi_2025_26.FitSense.domain.model.WorkoutCounts;

// Tests de los mappers que preparan los datos del dominio para pintarlos
public class UiModelMappersTest {

    @Test
    public void exerciseMap_CadaEjercicio_RetornaSusTextos() {
        assertThat(ExerciseUiModelMapper.map(ExerciseType.SALTOS).nameRes).isEqualTo(R.string.ex_saltos);
        assertThat(ExerciseUiModelMapper.map(ExerciseType.FLEXIONES).nameRes).isEqualTo(R.string.ex_flexiones);
        assertThat(ExerciseUiModelMapper.map(ExerciseType.PASOS).nameRes).isEqualTo(R.string.ex_pasos);
        assertThat(ExerciseUiModelMapper.map(ExerciseType.DOMINADAS).nameRes).isEqualTo(R.string.ex_dominadas);
    }

    @Test
    public void routineMap_EjercicioConocido_UsaElTextoDeRecursos() {
        RoutineUiModel ui = RoutineUiModelMapper.map(
                new Routine("uid1", ExerciseType.FLEXIONES, "Flexiones", 12));

        assertThat(ui.exerciseNameRes).isEqualTo(R.string.ex_flexiones);
        assertThat(ui.repetitions).isEqualTo(12);
    }

    @Test
    public void routineMap_EjercicioDesconocido_RecursoA0YNombreTalCual() {
        RoutineUiModel ui = RoutineUiModelMapper.map(new Routine("uid1", null, "Abdominales", 20));

        assertThat(ui.exerciseNameRes).isEqualTo(0);
        assertThat(ui.exerciseName).isEqualTo("Abdominales");
    }

    @Test
    public void mapCounters_Contadores_UnoPorEjercicioEnOrden() {
        List<CounterUiModel> counters =
                WorkoutUiModelMapper.mapCounters(new WorkoutCounts(new int[]{5, 0, 120, 3}));

        assertThat(counters).hasSize(4);
        assertThat(counters.get(0).type).isEqualTo(ExerciseType.SALTOS);
        assertThat(counters.get(0).count).isEqualTo(5);
        assertThat(counters.get(2).count).isEqualTo(120);
        assertThat(counters.get(3).formatRes).isEqualTo(R.string.tv_dominadas_default);
    }

    @Test
    public void mapCalibrations_Calibraciones_MarcaLasPropias() {
        List<CalibrationItemUiModel> items = WorkoutUiModelMapper.mapCalibrations(Arrays.asList(
                Calibration.defaults(ExerciseType.SALTOS),
                new Calibration(ExerciseType.PASOS, ExerciseType.PASOS.defaultParams, true)));

        assertThat(items).hasSize(2);
        assertThat(items.get(0).calibrated).isFalse();
        assertThat(items.get(1).calibrated).isTrue();
    }
}
