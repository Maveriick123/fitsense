package es.udc.psi_2025_26.FitSense.data.repository;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.Map;

import es.udc.psi_2025_26.FitSense.domain.exception.DataUnavailableException;
import es.udc.psi_2025_26.FitSense.domain.model.ExerciseType;
import es.udc.psi_2025_26.FitSense.domain.model.Routine;
import es.udc.psi_2025_26.FitSense.domain.repository.RoutineRepository;

// Tests de RoutineRepositoryImp con Firebase Realtime Database simulado con Mockito
// Se captura el ChildEventListener que el repositorio deja en Firebase y se llama a mano,
// como si Firebase avisase de una rutina nueva
public class RoutineRepositoryImpTest {

    private DatabaseReference routinesRef;
    private RoutineRepository.Listener listener;
    private RoutineRepositoryImp repository;

    @Before
    public void setUp() {
        FirebaseDatabase database = mock(FirebaseDatabase.class);
        routinesRef = mock(DatabaseReference.class);
        when(database.getReference("ROUTINES")).thenReturn(routinesRef);
        listener = mock(RoutineRepository.Listener.class);
        repository = new RoutineRepositoryImp(database);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void saveRoutine_Rutina_HacePushYEscribeSusCampos() {
        DatabaseReference newNode = mock(DatabaseReference.class);
        when(routinesRef.push()).thenReturn(newNode);

        repository.saveRoutine(new Routine("uid1", ExerciseType.SALTOS, 40));

        // .push() -> crea un nodo con clave única y .setValue() escribe la rutina en él
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(newNode).setValue(captor.capture());
        Map<String, Object> values = (Map<String, Object>) captor.getValue();
        assertThat(values).containsEntry("USER_ID", "uid1");
        assertThat(values).containsEntry("EXERCISE_CAMBER", "Saltos");
        assertThat(values).containsEntry("REPS_CAMBER", 40L);
    }

    @Test
    public void setListener_Listener_SeSuscribeAlNodoDeRutinas() {
        repository.setListener(listener);

        verify(routinesRef).addChildEventListener(any(ChildEventListener.class));
    }

    @Test
    public void onChildAdded_RutinaCompleta_AvisaAlListenerConLaRutina() {
        ChildEventListener firebaseListener = subscribe();

        firebaseListener.onChildAdded(snapshot("uid2", "Dominadas", 8L), null);

        ArgumentCaptor<Routine> captor = ArgumentCaptor.forClass(Routine.class);
        verify(listener).onRoutineAdded(captor.capture());
        assertThat(captor.getValue().getUserId()).isEqualTo("uid2");
        assertThat(captor.getValue().getExercise()).isEqualTo(ExerciseType.DOMINADAS);
        assertThat(captor.getValue().getRepetitions()).isEqualTo(8);
    }

    @Test
    public void onChildAdded_RutinaSinRepeticiones_NoAvisaAlListener() {
        ChildEventListener firebaseListener = subscribe();

        firebaseListener.onChildAdded(snapshot("uid2", "Saltos", null), null);

        verify(listener, never()).onRoutineAdded(any());
    }

    @Test
    public void onCancelled_ErrorDeFirebase_AvisaConDataUnavailableException() {
        ChildEventListener firebaseListener = subscribe();
        DatabaseError error = mock(DatabaseError.class);
        when(error.getMessage()).thenReturn("Permission denied");

        firebaseListener.onCancelled(error);

        ArgumentCaptor<DataUnavailableException> captor =
                ArgumentCaptor.forClass(DataUnavailableException.class);
        verify(listener).onError(captor.capture());
        assertThat(captor.getValue()).hasMessageThat().isEqualTo("Permission denied");
    }

    @Test
    public void setListener_Null_QuitaElListenerDeFirebase() {
        ChildEventListener firebaseListener = subscribe();

        repository.setListener(null);

        verify(routinesRef).removeEventListener(firebaseListener);
    }

    @Test
    public void setListener_DosVeces_QuitaElAnteriorYSoloQuedaUno() {
        ChildEventListener first = subscribe();

        repository.setListener(mock(RoutineRepository.Listener.class));

        verify(routinesRef).removeEventListener(first);
    }

    // Se suscribe y retorna el ChildEventListener que el repositorio le dio a Firebase
    private ChildEventListener subscribe() {
        repository.setListener(listener);
        ArgumentCaptor<ChildEventListener> captor = ArgumentCaptor.forClass(ChildEventListener.class);
        verify(routinesRef).addChildEventListener(captor.capture());
        return captor.getValue();
    }

    // Nodo falso de Firebase con los tres campos de una rutina
    private static DataSnapshot snapshot(String userId, String exercise, Long reps) {
        DataSnapshot node = mock(DataSnapshot.class);
        DataSnapshot userNode = mock(DataSnapshot.class);
        DataSnapshot exerciseNode = mock(DataSnapshot.class);
        DataSnapshot repsNode = mock(DataSnapshot.class);
        when(node.child("USER_ID")).thenReturn(userNode);
        when(node.child("EXERCISE_CAMBER")).thenReturn(exerciseNode);
        when(node.child("REPS_CAMBER")).thenReturn(repsNode);
        when(userNode.getValue(String.class)).thenReturn(userId);
        when(exerciseNode.getValue(String.class)).thenReturn(exercise);
        when(repsNode.getValue(Long.class)).thenReturn(reps);
        return node;
    }
}
