package es.udc.psi_2025_26.FitSense.domain.usecase;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.Before;
import org.junit.Test;

import es.udc.psi_2025_26.FitSense.domain.exception.AuthException;
import es.udc.psi_2025_26.FitSense.domain.repository.AuthRepository;

// Tests de RegisterUseCase con el puerto AuthRepository simulado
public class RegisterUseCaseTest {

    private AuthRepository authRepository;
    private RegisterUseCase useCase;

    @Before
    public void setUp() {
        authRepository = mock(AuthRepository.class);
        useCase = new RegisterUseCase(authRepository);
    }

    @Test
    public void execute_DatosValidos_RetornaElIdDelUsuarioCreado() throws Exception {
        when(authRepository.register("nuevo@udc.es", "abcdef")).thenReturn("uid2");

        assertThat(useCase.execute(" nuevo@udc.es", "abcdef ")).isEqualTo("uid2");
    }

    @Test
    public void execute_CamposVacios_LanzaIllegalArgumentExceptionSinLlamarAFirebase() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> useCase.execute("", ""));
        verify(authRepository, never()).register(anyString(), anyString());
    }

    @Test
    public void execute_UsuarioYaExiste_PropagaLaAuthException() throws Exception {
        when(authRepository.register(anyString(), anyString()))
                .thenThrow(new AuthException("ya existe"));

        assertThrows(AuthException.class, () -> useCase.execute("ana@udc.es", "123456"));
    }
}
