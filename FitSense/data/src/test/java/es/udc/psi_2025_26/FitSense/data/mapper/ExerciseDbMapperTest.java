package es.udc.psi_2025_26.FitSense.data.mapper;

import static com.google.common.truth.Truth.assertThat;

import org.junit.Test;

import es.udc.psi_2025_26.FitSense.domain.model.ExerciseType;

// Tests del nombre con el que se guarda cada ejercicio en Firebase
// Si cambiase alguno se perderían las rutinas ya guardadas, por eso se fijan aquí
public class ExerciseDbMapperTest {

    @Test
    public void toDbName_CadaEjercicio_RetornaElNombreDeLaBaseDeDatos() {
        assertThat(ExerciseDbMapper.toDbName(ExerciseType.SALTOS)).isEqualTo("Saltos");
        assertThat(ExerciseDbMapper.toDbName(ExerciseType.FLEXIONES)).isEqualTo("Flexiones");
        assertThat(ExerciseDbMapper.toDbName(ExerciseType.PASOS)).isEqualTo("Pasos");
        assertThat(ExerciseDbMapper.toDbName(ExerciseType.DOMINADAS)).isEqualTo("Dominadas");
    }

    @Test
    public void fromDbName_IdaYVuelta_RetornaElMismoEjercicio() {
        for (ExerciseType type : ExerciseType.values()) {
            assertThat(ExerciseDbMapper.fromDbName(ExerciseDbMapper.toDbName(type))).isEqualTo(type);
        }
    }

    @Test
    public void fromDbName_NombreDesconocido_RetornaNull() {
        assertThat(ExerciseDbMapper.fromDbName("Abdominales")).isNull();
    }

    @Test
    public void fromDbName_NombreDelEnum_RetornaNull() {
        // En la base de datos va "Saltos", no "SALTOS"
        assertThat(ExerciseDbMapper.fromDbName("SALTOS")).isNull();
    }

    @Test
    public void fromDbName_Null_RetornaNull() {
        assertThat(ExerciseDbMapper.fromDbName(null)).isNull();
    }
}
