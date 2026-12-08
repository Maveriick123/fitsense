package es.udc.psi_2025_26.FitSense.data.repository;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.SharedPreferences;

import org.junit.Before;
import org.junit.Test;

import es.udc.psi_2025_26.FitSense.domain.detection.DetectorParams;
import es.udc.psi_2025_26.FitSense.domain.model.ExerciseType;

// Tests de CalibrationRepositoryImp. SharedPreferences es una interfaz de Android, así que se
// simula con Mockito y no hace falta un móvil ni Robolectric
public class CalibrationRepositoryImpTest {

    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;
    private CalibrationRepositoryImp repository;

    @Before
    public void setUp() {
        prefs = mock(SharedPreferences.class);
        editor = mock(SharedPreferences.Editor.class);
        when(prefs.edit()).thenReturn(editor);
        // Cada método del editor retorna el propio editor para poder encadenarlos...
        when(editor.putFloat(anyString(), anyFloat())).thenReturn(editor);
        when(editor.putLong(anyString(), anyLong())).thenReturn(editor);
        when(editor.remove(anyString())).thenReturn(editor);
        repository = new CalibrationRepositoryImp(prefs);
    }

    @Test
    public void find_SinNadaGuardado_RetornaNull() {
        when(prefs.contains("uid1_SALTOS_threshold")).thenReturn(false);

        assertThat(repository.find("uid1", ExerciseType.SALTOS)).isNull();
    }

    @Test
    public void find_ConCalibracionGuardada_RetornaSusParametros() {
        when(prefs.contains("uid1_PASOS_threshold")).thenReturn(true);
        when(prefs.getFloat("uid1_PASOS_threshold", ExerciseType.PASOS.defaultParams.threshold))
                .thenReturn(3.5f);
        when(prefs.getLong("uid1_PASOS_min_interval_ms", ExerciseType.PASOS.defaultParams.minIntervalMs))
                .thenReturn(420L);

        assertThat(repository.find("uid1", ExerciseType.PASOS)).isEqualTo(new DetectorParams(3.5f, 420));
    }

    @Test
    public void find_ValoresCorruptos_RetornaNullSinLanzarExcepcion() {
        // Un umbral de 0 no es válido: DetectorParams lanzaría la excepción y aquí se recoge
        when(prefs.contains("uid1_SALTOS_threshold")).thenReturn(true);
        when(prefs.getFloat(anyString(), anyFloat())).thenReturn(0f);
        when(prefs.getLong(anyString(), anyLong())).thenReturn(500L);

        assertThat(repository.find("uid1", ExerciseType.SALTOS)).isNull();
    }

    @Test
    public void find_SinSesion_UsaElPrefijoSinSesion() {
        repository.find(null, ExerciseType.DOMINADAS);

        verify(prefs).contains("sin_sesion_DOMINADAS_threshold");
    }

    @Test
    public void save_Parametros_GuardaLasDosClavesDelUsuarioYAplica() {
        repository.save("uid1", ExerciseType.FLEXIONES, new DetectorParams(2.8f, 1500));

        verify(editor).putFloat("uid1_FLEXIONES_threshold", 2.8f);
        verify(editor).putLong("uid1_FLEXIONES_min_interval_ms", 1500L);
        verify(editor).apply();
    }

    @Test
    public void delete_Ejercicio_BorraLasDosClavesDelUsuarioYAplica() {
        repository.delete("uid1", ExerciseType.FLEXIONES);

        verify(editor).remove("uid1_FLEXIONES_threshold");
        verify(editor).remove("uid1_FLEXIONES_min_interval_ms");
        verify(editor).apply();
    }
}
