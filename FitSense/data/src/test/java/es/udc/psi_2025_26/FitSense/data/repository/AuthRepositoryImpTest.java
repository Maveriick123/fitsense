package es.udc.psi_2025_26.FitSense.data.repository;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.junit.Before;
import org.junit.Test;

// Tests de AuthRepositoryImp con FirebaseAuth simulado
// signIn y register no se prueban aquí: Tasks.await comprueba que no se esté en el hilo
// principal usando el Looper de Android, que en un test de unidad no existe. Eso queda
// para un test instrumentado (androidTest) en el móvil
public class AuthRepositoryImpTest {

    private FirebaseAuth auth;
    private AuthRepositoryImp repository;

    @Before
    public void setUp() {
        auth = mock(FirebaseAuth.class);
        repository = new AuthRepositoryImp(auth);
    }

    @Test
    public void getCurrentUserId_ConSesion_RetornaElUidDeFirebase() {
        FirebaseUser user = mock(FirebaseUser.class);
        when(user.getUid()).thenReturn("uid1");
        when(auth.getCurrentUser()).thenReturn(user);

        assertThat(repository.getCurrentUserId()).isEqualTo("uid1");
    }

    @Test
    public void getCurrentUserId_SinSesion_RetornaNull() {
        when(auth.getCurrentUser()).thenReturn(null);

        assertThat(repository.getCurrentUserId()).isNull();
    }

    @Test
    public void signOut_Siempre_CierraLaSesionEnFirebase() {
        repository.signOut();

        verify(auth).signOut();
    }
}
