package es.udc.psi_2025_26.FitSense.presentation.presenter;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import es.udc.psi_2025_26.FitSense.domain.exception.DataUnavailableException;
import es.udc.psi_2025_26.FitSense.domain.model.ExerciseType;
import es.udc.psi_2025_26.FitSense.domain.model.Routine;
import es.udc.psi_2025_26.FitSense.domain.usecase.SignOutUseCase;
import es.udc.psi_2025_26.FitSense.domain.usecase.WatchRoutineHistoryUseCase;
import es.udc.psi_2025_26.FitSense.presentation.uimodel.RoutineUiModel;

// Tests de RoutinesPresenterImp, el observador del historial en tiempo real
// Se le llama a onRoutineAdded / onError a mano, como lo haría el repositorio cuando Firebase avisa
public class RoutinesPresenterImpTest {

    private RoutinesView view;
    private WatchRoutineHistoryUseCase watchHistory;
    private SignOutUseCase signOut;
    private RoutinesPresenterImp presenter;

    @Before
    public void setUp() {
        view = mock(RoutinesView.class);
        watchHistory = mock(WatchRoutineHistoryUseCase.class);
        signOut = mock(SignOutUseCase.class);
        presenter = new RoutinesPresenterImp(view, watchHistory, signOut);
    }

    @Test
    public void onCreate_AlAbrirLaPantalla_SeSuscribeComoListener() {
        presenter.onCreate();

        // El listener es el propio Presenter
        verify(watchHistory).execute(presenter);
    }

    @Test
    public void onRoutineAdded_RutinaNueva_LaAnadeALaLista() {
        presenter.onRoutineAdded(new Routine("uid2", ExerciseType.SALTOS, "Saltos", 40));

        ArgumentCaptor<RoutineUiModel> captor = ArgumentCaptor.forClass(RoutineUiModel.class);
        verify(view).addRoutine(captor.capture());
        assertThat(captor.getValue().repetitions).isEqualTo(40);
    }

    @Test
    public void onError_FirebaseCancela_MuestraElError() {
        presenter.onError(new DataUnavailableException("Permission denied"));

        verify(view).showError("Permission denied");
    }

    @Test
    public void onDestroy_AlCerrar_DejaDeEscucharYNoPintaLoQueLlegueDespues() {
        presenter.onDestroy();
        presenter.onRoutineAdded(new Routine("uid2", ExerciseType.PASOS, "Pasos", 10));

        verify(watchHistory).execute(null);
        verify(view, never()).addRoutine(any());
    }

    @Test
    public void onClickLogout_Siempre_CierraSesionYVuelveAlLogin() {
        presenter.onClickLogout();

        verify(signOut).execute();
        verify(view).showLoggedOut();
        verify(view).navigateToLogin();
    }

    @Test
    public void onClickNewRoutine_Siempre_VaALaPantallaDeEntrenamiento() {
        presenter.onClickNewRoutine();

        verify(view).navigateToWorkout();
    }
}
