package es.udc.psi_2025_26.FitSense.domain.model;

import static com.google.common.truth.Truth.assertThat;

import org.junit.Test;

// Tests de ExerciseType.fromName, que pasa un texto (p. ej. un extra del Intent) a ejercicio
// Nombre de los tests: metodo_Escenario_ResultadoEsperado, como en las diapositivas
public class ExerciseTypeTest {

    @Test
    public void fromName_NombreValido_RetornaEseEjercicio() {
        assertThat(ExerciseType.fromName("FLEXIONES", ExerciseType.SALTOS))
                .isEqualTo(ExerciseType.FLEXIONES);
    }

    @Test
    public void fromName_TodosLosEjercicios_RetornaCadaUno() {
        // Cada ejercicio tiene que volver a salir a partir de su propio nombre
        for (ExerciseType type : ExerciseType.values()) {
            assertThat(ExerciseType.fromName(type.name(), null)).isEqualTo(type);
        }
    }

    @Test
    public void fromName_Null_RetornaElDeReserva() {
        assertThat(ExerciseType.fromName(null, ExerciseType.PASOS)).isEqualTo(ExerciseType.PASOS);
    }

    @Test
    public void fromName_NombreDesconocido_RetornaElDeReservaSinLanzarExcepcion() {
        assertThat(ExerciseType.fromName("ABDOMINALES", ExerciseType.SALTOS))
                .isEqualTo(ExerciseType.SALTOS);
    }

    @Test
    public void fromName_MinusculasNoValen_RetornaElDeReserva() {
        // valueOf distingue mayúsculas, "saltos" no es un nombre válido
        assertThat(ExerciseType.fromName("saltos", ExerciseType.DOMINADAS))
                .isEqualTo(ExerciseType.DOMINADAS);
    }
}
