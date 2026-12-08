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

// Tests de SignInUseCase. El puerto AuthRepository se simula con Mockito, así no hace falta
// Firebase ni que la interfaz esté implementada
public class SignInUseCaseTest {

    private AuthRepository authRepository;
    private SignInUseCase useCase;

    // Antes de cada test se crea todo de nuevo, así los tests no se afectan entre ellos
    @Before
    public void setUp() {
        authRepository = mock(AuthRepository.class);
        useCase = new SignInUseCase(authRepository);
    }

    @Test
    public void execute_CredencialesCorrectas_RetornaElIdDelUsuario() throws Exception {
        when(authRepository.signIn("ana@udc.es", "123456")).thenReturn("uid1");

        assertThat(useCase.execute("ana@udc.es", "123456")).isEqualTo("uid1");
    }

    @Test
    public void execute_ConEspacios_LlamaAlRepositorioSinEllos() throws Exception {
        when(authRepository.signIn("ana@udc.es", "123456")).thenReturn("uid1");

        useCase.execute("  ana@udc.es ", " 123456  ");

        verify(authRepository).signIn("ana@udc.es", "123456");
    }

    @Test
    public void execute_EmailVacio_LanzaIllegalArgumentExceptionSinLlamarAFirebase() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> useCase.execute("   ", "123456"));
        verify(authRepository, never()).signIn(anyString(), anyString());
    }

    @Test
    public void execute_PasswordNull_LanzaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> useCase.execute("ana@udc.es", null));
    }

    @Test
    public void execute_RepositorioFalla_PropagaLaAuthException() throws Exception {
        when(authRepository.signIn(anyString(), anyString()))
                .thenThrow(new AuthException("contraseña incorrecta"));

        AuthException e = assertThrows(AuthException.class,
                () -> useCase.execute("ana@udc.es", "mal"));
        assertThat(e).hasMessageThat().isEqualTo("contraseña incorrecta");
    }
}
