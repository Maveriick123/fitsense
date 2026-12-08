package es.udc.psi_2025_26.FitSense.domain.usecase;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.Before;
import org.junit.Test;

import es.udc.psi_2025_26.FitSense.domain.repository.RoutineRepository;

// Tests de WatchRoutineHistoryUseCase: engancha o suelta el listener del historial
public class WatchRoutineHistoryUseCaseTest {

    private RoutineRepository routineRepository;
    private WatchRoutineHistoryUseCase useCase;

    @Before
    public void setUp() {
        routineRepository = mock(RoutineRepository.class);
        useCase = new WatchRoutineHistoryUseCase(routineRepository);
    }

    @Test
    public void execute_ConListener_SeLoPasaAlRepositorio() {
        RoutineRepository.Listener listener = mock(RoutineRepository.Listener.class);

        useCase.execute(listener);

        verify(routineRepository).setListener(listener);
    }

    @Test
    public void execute_ConNull_DejaDeEscuchar() {
        useCase.execute(null);

        verify(routineRepository).setListener(null);
    }
}
