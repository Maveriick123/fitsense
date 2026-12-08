package es.udc.psi_2025_26.FitSense.domain.usecase;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.Before;
import org.junit.Test;

import es.udc.psi_2025_26.FitSense.domain.detection.DetectorParams;
import es.udc.psi_2025_26.FitSense.domain.model.Calibration;
import es.udc.psi_2025_26.FitSense.domain.model.ExerciseType;
import es.udc.psi_2025_26.FitSense.domain.repository.AuthRepository;
import es.udc.psi_2025_26.FitSense.domain.repository.CalibrationRepository;

// Tests de los casos de uso de la calibración guardada: Get, Save y Reset
// Los tres piden el usuario actual a AuthRepository y trabajan con CalibrationRepository
public class CalibrationUseCasesTest {

    private static final DetectorParams PARAMS = new DetectorParams(4.2f, 800);

    private AuthRepository authRepository;
    private CalibrationRepository calibrationRepository;

    @Before
    public void setUp() {
        authRepository = mock(AuthRepository.class);
        calibrationRepository = mock(CalibrationRepository.class);
        when(authRepository.getCurrentUserId()).thenReturn("uid1");
    }

    @Test
    public void get_SinCalibracionGuardada_RetornaLaDeFabrica() {
        when(calibrationRepository.find("uid1", ExerciseType.SALTOS)).thenReturn(null);

        Calibration calibration = new GetCalibrationUseCase(authRepository, calibrationRepository)
                .execute(ExerciseType.SALTOS);

        assertThat(calibration.isCustom()).isFalse();
        assertThat(calibration.getParams()).isEqualTo(ExerciseType.SALTOS.defaultParams);
    }

    @Test
    public void get_ConCalibracionGuardada_RetornaLaDelUsuario() {
        when(calibrationRepository.find("uid1", ExerciseType.PASOS)).thenReturn(PARAMS);

        Calibration calibration = new GetCalibrationUseCase(authRepository, calibrationRepository)
                .execute(ExerciseType.PASOS);

        assertThat(calibration.isCustom()).isTrue();
        assertThat(calibration.getParams()).isEqualTo(PARAMS);
        assertThat(calibration.getExercise()).isEqualTo(ExerciseType.PASOS);
    }

    @Test
    public void save_Parametros_LosGuardaParaElUsuarioActualYRetornaUnaPropia() {
        Calibration calibration = new SaveCalibrationUseCase(authRepository, calibrationRepository)
                .execute(ExerciseType.FLEXIONES, PARAMS);

        verify(calibrationRepository).save("uid1", ExerciseType.FLEXIONES, PARAMS);
        assertThat(calibration.isCustom()).isTrue();
        assertThat(calibration.getParams()).isEqualTo(PARAMS);
    }

    @Test
    public void reset_Ejercicio_LaBorraYRetornaLaDeFabrica() {
        Calibration calibration = new ResetCalibrationUseCase(authRepository, calibrationRepository)
                .execute(ExerciseType.DOMINADAS);

        verify(calibrationRepository).delete("uid1", ExerciseType.DOMINADAS);
        assertThat(calibration.isCustom()).isFalse();
        assertThat(calibration.getParams()).isEqualTo(ExerciseType.DOMINADAS.defaultParams);
    }

    @Test
    public void get_SinSesion_BuscaConUsuarioNull() {
        // Sin sesión el repositorio recibe null y él decide qué prefijo usar
        when(authRepository.getCurrentUserId()).thenReturn(null);

        new GetCalibrationUseCase(authRepository, calibrationRepository).execute(ExerciseType.SALTOS);

        verify(calibrationRepository).find(null, ExerciseType.SALTOS);
    }
}
