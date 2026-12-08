package es.udc.psi_2025_26.FitSense.domain.usecase;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

import es.udc.psi_2025_26.FitSense.domain.detection.DetectorParams;
import es.udc.psi_2025_26.FitSense.domain.exception.WorkoutInProgressException;
import es.udc.psi_2025_26.FitSense.domain.model.Calibration;
import es.udc.psi_2025_26.FitSense.domain.model.ExerciseType;
import es.udc.psi_2025_26.FitSense.domain.model.WorkoutCounts;
import es.udc.psi_2025_26.FitSense.domain.repository.WorkoutTracker;

// Tests de los casos de uso del entrenamiento: StartExercise, WatchWorkout y ListCalibrations
// GetCalibrationUseCase es una clase, no una interfaz, pero Mockito también la puede simular
public class WorkoutUseCasesTest {

    private GetCalibrationUseCase getCalibration;
    private WorkoutTracker workoutTracker;

    @Before
    public void setUp() {
        getCalibration = mock(GetCalibrationUseCase.class);
        workoutTracker = mock(WorkoutTracker.class);
    }

    @Test
    public void startExercise_Ejercicio_ArrancaElContadorConLaCalibracionDelUsuario() {
        DetectorParams params = new DetectorParams(3f, 500);
        when(getCalibration.execute(ExerciseType.PASOS))
                .thenReturn(new Calibration(ExerciseType.PASOS, params, true));

        new StartExerciseUseCase(getCalibration, workoutTracker).execute(ExerciseType.PASOS);

        verify(workoutTracker).start(ExerciseType.PASOS, params);
    }

    @Test
    public void watchWorkout_ConListener_LoEnganchaYRetornaLosContadoresActuales() {
        WorkoutTracker.Listener listener = mock(WorkoutTracker.Listener.class);
        WorkoutCounts counts = new WorkoutCounts(new int[]{3, 0, 0, 0});
        when(workoutTracker.getCounts()).thenReturn(counts);

        WorkoutCounts result = new WatchWorkoutUseCase(workoutTracker).execute(listener);

        verify(workoutTracker).setListener(listener);
        assertThat(result).isSameInstanceAs(counts);
    }

    @Test
    public void listCalibrations_SinRutinaEnCurso_RetornaUnaPorEjercicioEnOrden() throws Exception {
        when(workoutTracker.isRunning()).thenReturn(false);
        for (ExerciseType type : ExerciseType.values()) {
            when(getCalibration.execute(type)).thenReturn(Calibration.defaults(type));
        }

        List<Calibration> list = new ListCalibrationsUseCase(getCalibration, workoutTracker).execute();

        assertThat(list).hasSize(ExerciseType.values().length);
        assertThat(list.get(0).getExercise()).isEqualTo(ExerciseType.SALTOS);
        assertThat(list.get(3).getExercise()).isEqualTo(ExerciseType.DOMINADAS);
    }

    @Test
    public void listCalibrations_ConRutinaEnCurso_LanzaWorkoutInProgressException() {
        when(workoutTracker.isRunning()).thenReturn(true);

        assertThrows(WorkoutInProgressException.class,
                () -> new ListCalibrationsUseCase(getCalibration, workoutTracker).execute());
        // No se llega ni a leer las calibraciones
        verify(getCalibration, never()).execute(any());
    }
}
