package es.udc.psi_2025_26.FitSense.domain.usecase;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import java.util.List;

import es.udc.psi_2025_26.FitSense.domain.exception.SessionRequiredException;
import es.udc.psi_2025_26.FitSense.domain.model.ExerciseType;
import es.udc.psi_2025_26.FitSense.domain.model.Routine;
import es.udc.psi_2025_26.FitSense.domain.model.WorkoutCounts;
import es.udc.psi_2025_26.FitSense.domain.repository.AuthRepository;
import es.udc.psi_2025_26.FitSense.domain.repository.RoutineRepository;
import es.udc.psi_2025_26.FitSense.domain.repository.WorkoutTracker;

// Tests de SaveWorkoutUseCase, que guarda la rutina al pulsar el botón
// Se comprueban sus 4 reglas: parar antes de guardar, no guardar lo que tiene 0 repeticiones,
// no guardar sin sesión y poner los contadores a 0 después
public class SaveWorkoutUseCaseTest {

    private AuthRepository authRepository;
    private RoutineRepository routineRepository;
    private WorkoutTracker workoutTracker;
    private SaveWorkoutUseCase useCase;

    @Before
    public void setUp() {
        authRepository = mock(AuthRepository.class);
        routineRepository = mock(RoutineRepository.class);
        workoutTracker = mock(WorkoutTracker.class);
        useCase = new SaveWorkoutUseCase(authRepository, routineRepository, workoutTracker);
    }

    @Test
    public void execute_ConSesionYRepeticiones_GuardaUnaRutinaPorEjercicioHecho() throws Exception {
        when(authRepository.getCurrentUserId()).thenReturn("uid1");
        // SALTOS 30, FLEXIONES 0, PASOS 0, DOMINADAS 5
        when(workoutTracker.getCounts()).thenReturn(new WorkoutCounts(new int[]{30, 0, 0, 5}));

        int saved = useCase.execute();

        assertThat(saved).isEqualTo(2);
        // El ArgumentCaptor recoge las rutinas que le llegaron al repositorio para revisarlas
        ArgumentCaptor<Routine> captor = ArgumentCaptor.forClass(Routine.class);
        verify(routineRepository, times(2)).saveRoutine(captor.capture());
        List<Routine> routines = captor.getAllValues();
        assertThat(routines.get(0).getUserId()).isEqualTo("uid1");
        assertThat(routines.get(0).getExercise()).isEqualTo(ExerciseType.SALTOS);
        assertThat(routines.get(0).getRepetitions()).isEqualTo(30);
        assertThat(routines.get(1).getExercise()).isEqualTo(ExerciseType.DOMINADAS);
        assertThat(routines.get(1).getRepetitions()).isEqualTo(5);
    }

    @Test
    public void execute_ConSesion_ParaAntesDeGuardarYResetea() throws Exception {
        when(authRepository.getCurrentUserId()).thenReturn("uid1");
        when(workoutTracker.getCounts()).thenReturn(new WorkoutCounts(new int[]{1, 0, 0, 0}));

        useCase.execute();

        // El orden importa: si no se para antes, podría contar algo mientras se guarda
        InOrder order = inOrder(workoutTracker, routineRepository);
        order.verify(workoutTracker).stop();
        order.verify(routineRepository).saveRoutine(any(Routine.class));
        order.verify(workoutTracker).resetCounts();
    }

    @Test
    public void execute_TodoA0_NoGuardaNadaYRetorna0() throws Exception {
        when(authRepository.getCurrentUserId()).thenReturn("uid1");
        when(workoutTracker.getCounts()).thenReturn(WorkoutCounts.empty());

        assertThat(useCase.execute()).isEqualTo(0);
        verify(routineRepository, never()).saveRoutine(any());
    }

    @Test
    public void execute_SinSesion_LanzaSessionRequiredExceptionYNoBorraLosContadores() {
        when(authRepository.getCurrentUserId()).thenReturn(null);

        assertThrows(SessionRequiredException.class, () -> useCase.execute());

        verify(workoutTracker).stop();
        verify(routineRepository, never()).saveRoutine(any());
        // Los contadores se mantienen para poder guardar después de iniciar sesión
        verify(workoutTracker, never()).resetCounts();
    }
}
