package es.udc.psi_2025_26.FitSense.domain.usecase;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.Test;

import es.udc.psi_2025_26.FitSense.domain.repository.AuthRepository;

// Tests de SignOutUseCase
public class SignOutUseCaseTest {

    @Test
    public void execute_Siempre_CierraLaSesionEnElRepositorio() {
        AuthRepository authRepository = mock(AuthRepository.class);

        new SignOutUseCase(authRepository).execute();

        verify(authRepository).signOut();
    }
}
