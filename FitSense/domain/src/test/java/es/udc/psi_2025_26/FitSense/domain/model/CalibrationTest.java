package es.udc.psi_2025_26.FitSense.domain.model;

import static com.google.common.truth.Truth.assertThat;

import org.junit.Test;

import es.udc.psi_2025_26.FitSense.domain.detection.DetectorParams;

// Tests de Calibration, los parámetros con los que se detecta un ejercicio
public class CalibrationTest {

    @Test
    public void defaults_CualquierEjercicio_UsaLosValoresDeFabricaYNoEsPropia() {
        for (ExerciseType type : ExerciseType.values()) {
            Calibration calibration = Calibration.defaults(type);

            assertThat(calibration.getExercise()).isEqualTo(type);
            assertThat(calibration.getParams()).isEqualTo(type.defaultParams);
            assertThat(calibration.isCustom()).isFalse();
        }
    }

    @Test
    public void constructor_ParametrosDelUsuario_EsPropia() {
        DetectorParams params = new DetectorParams(4.0f, 900);
        Calibration calibration = new Calibration(ExerciseType.PASOS, params, true);

        assertThat(calibration.getParams()).isEqualTo(params);
        assertThat(calibration.isCustom()).isTrue();
    }
}
