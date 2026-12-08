package es.udc.psi_2025_26.FitSense.presentation.presenter;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InOrder;

import es.udc.psi_2025_26.FitSense.domain.exception.AuthException;
import es.udc.psi_2025_26.FitSense.domain.usecase.RegisterUseCase;
import es.udc.psi_2025_26.FitSense.domain.usecase.SignInUseCase;
import es.udc.psi_2025_26.FitSense.presentation.common.TaskRunner;

// Tests de LoginPresenterImp. La vista (la Activity) y los casos de uso se simulan con Mockito
// El TaskRunner lleva Runnable::run en los dos Executor, así todo pasa al momento en el test
public class LoginPresenterImpTest {

    private LoginView view;
    private SignInUseCase signIn;
    private RegisterUseCase register;
    private LoginPresenterImp presenter;

    @Before
    public void setUp() {
        view = mock(LoginView.class);
        signIn = mock(SignInUseCase.class);
        register = mock(RegisterUseCase.class);
        presenter = new LoginPresenterImp(view, signIn, register,
                new TaskRunner(Runnable::run, Runnable::run));
    }

    @Test
    public void onLogin_CredencialesCorrectas_MuestraCargandoBienvenidaYVaAlHistorial() throws Exception {
        when(signIn.execute("ana@udc.es", "123456")).thenReturn("uid1");

        presenter.onLogin("ana@udc.es", "123456");

        InOrder order = inOrder(view);
        order.verify(view).showLoading(true);
        order.verify(view).showLoading(false);
        order.verify(view).showWelcome();
        order.verify(view).navigateToRoutines();
    }

    @Test
    public void onLogin_FirebaseFalla_MuestraElErrorConSuMensaje() throws Exception {
        when(signIn.execute(anyString(), anyString())).thenThrow(new AuthException("contraseña incorrecta"));

        presenter.onLogin("ana@udc.es", "mal");

        verify(view).showLoading(false);
        verify(view).showLoginError("contraseña incorrecta");
        verify(view, never()).navigateToRoutines();
    }

    @Test
    public void onLogin_CamposVacios_AvisaYNoLlamaAFirebase() {
        presenter.onLogin(" ", "");

        verify(view).showMissingCredentials();
        verify(view, never()).showLoading(true);
        verifyNoInteractions(signIn);
    }

    @Test
    public void onRegister_DatosValidos_UsaElCasoDeUsoDeRegistro() throws Exception {
        when(register.execute("nuevo@udc.es", "abcdef")).thenReturn("uid2");

        presenter.onRegister("nuevo@udc.es", "abcdef");

        verify(register).execute("nuevo@udc.es", "abcdef");
        verifyNoInteractions(signIn);
        verify(view).navigateToRoutines();
    }

    @Test
    public void onRegister_UsuarioYaExiste_MuestraElErrorDeRegistro() throws Exception {
        when(register.execute(anyString(), anyString())).thenThrow(new AuthException("ya existe"));

        presenter.onRegister("ana@udc.es", "123456");

        verify(view).showRegisterError("ya existe");
        verify(view, never()).showLoginError(anyString());
    }

    @Test
    public void onDestroy_RespuestaLlegaTarde_NoTocaLaVista() throws Exception {
        // Firebase responde cuando la pantalla ya está cerrada: se simula guardando la entrega
        // del resultado en vez de hacerla al momento
        Runnable[] pending = new Runnable[1];
        presenter = new LoginPresenterImp(view, signIn, register,
                new TaskRunner(Runnable::run, r -> pending[0] = r));
        when(signIn.execute(anyString(), anyString())).thenReturn("uid1");

        presenter.onLogin("ana@udc.es", "123456");
        presenter.onDestroy();
        pending[0].run();

        verify(view, never()).navigateToRoutines();
    }
}
