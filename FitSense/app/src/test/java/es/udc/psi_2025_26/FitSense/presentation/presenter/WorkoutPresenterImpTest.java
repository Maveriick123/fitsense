package es.udc.psi_2025_26.FitSense.presentation.presenter;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import es.udc.psi_2025_26.FitSense.domain.exception.SessionRequiredException;
import es.udc.psi_2025_26.FitSense.domain.exception.WorkoutInProgressException;
import es.udc.psi_2025_26.FitSense.domain.model.ExerciseType;
import es.udc.psi_2025_26.FitSense.domain.model.WorkoutCounts;
import es.udc.psi_2025_26.FitSense.domain.repository.WorkoutTracker;
import es.udc.psi_2025_26.FitSense.domain.usecase.ListCalibrationsUseCase;
import es.udc.psi_2025_26.FitSense.domain.usecase.SaveWorkoutUseCase;
import es.udc.psi_2025_26.FitSense.domain.usecase.StartExerciseUseCase;
import es.udc.psi_2025_26.FitSense.domain.usecase.WatchWorkoutUseCase;
import es.udc.psi_2025_26.FitSense.presentation.uimodel.CounterUiModel;

// Tests de WorkoutPresenterImp: contadores, guardar la rutina y elegir qué calibrar
public class WorkoutPresenterImpTest {

    private WorkoutView view;
    private StartExerciseUseCase startExercise;
    private WatchWorkoutUseCase watchWorkout;
    private SaveWorkoutUseCase saveWorkout;
    private ListCalibrationsUseCase listCalibrations;
    private WorkoutPresenterImp presenter;

    @Before
    public void setUp() {
        view = mock(WorkoutView.class);
        startExercise = mock(StartExerciseUseCase.class);
        watchWorkout = mock(WatchWorkoutUseCase.class);
        saveWorkout = mock(SaveWorkoutUseCase.class);
        listCalibrations = mock(ListCalibrationsUseCase.class);
        presenter = new WorkoutPresenterImp(view, startExercise, watchWorkout, saveWorkout, listCalibrations);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void onResume_AlVerseLaPantalla_PintaLosContadoresActuales() {
        when(watchWorkout.execute(any())).thenReturn(new WorkoutCounts(new int[]{7, 0, 0, 0}));

        presenter.onResume();

        ArgumentCaptor<List<CounterUiModel>> captor = ArgumentCaptor.forClass(List.class);
        verify(view).showCounters(captor.capture());
        assertThat(captor.getValue().get(0).count).isEqualTo(7);
    }

    @Test
    public void onResume_CambiaUnContador_ElListenerVuelveAPintar() {
        ArgumentCaptor<WorkoutTracker.Listener> captor = ArgumentCaptor.forClass(WorkoutTracker.Listener.class);
        when(watchWorkout.execute(captor.capture())).thenReturn(WorkoutCounts.empty());
        presenter.onResume();

        // El servicio avisa de un contador nuevo
        captor.getValue().onCountsChanged(new WorkoutCounts(new int[]{8, 0, 0, 0}));

        verify(view, times(2)).showCounters(anyList());
    }

    @Test
    public void onPause_AlDejarDeVerse_DejaDeSeguirLosContadores() {
        presenter.onPause();

        verify(watchWorkout).execute(null);
    }

    @Test
    public void onClickStart_Ejercicio_LoArranca() {
        presenter.onClickStart(ExerciseType.FLEXIONES);

        verify(startExercise).execute(ExerciseType.FLEXIONES);
    }

    @Test
    public void onClickSaveRoutine_ConSesion_AvisaYPoneLosContadoresA0() throws Exception {
        presenter.onClickSaveRoutine();

        verify(saveWorkout).execute();
        verify(view).showRoutineSaved();
        verify(view).showCounters(anyList());
    }

    @Test
    public void onClickSaveRoutine_SinSesion_PideIniciarSesion() throws Exception {
        when(saveWorkout.execute()).thenThrow(new SessionRequiredException());

        presenter.onClickSaveRoutine();

        verify(view).showSessionRequired();
        verify(view, never()).showRoutineSaved();
    }

    @Test
    public void onClickCalibrate_ConRutinaEnCurso_AvisaYNoMuestraElSelector() throws Exception {
        when(listCalibrations.execute()).thenThrow(new WorkoutInProgressException());

        presenter.onClickCalibrate();

        verify(view).showWorkoutInProgress();
        verify(view, never()).showCalibrationChooser(anyList());
    }
}
