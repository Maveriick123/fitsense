package es.udc.psi_2025_26.FitSense.data.mapper;

import static com.google.common.truth.Truth.assertThat;

import org.junit.Test;

import java.util.Map;

import es.udc.psi_2025_26.FitSense.data.dto.RoutineDto;
import es.udc.psi_2025_26.FitSense.domain.model.ExerciseType;
import es.udc.psi_2025_26.FitSense.domain.model.Routine;

// Tests del traductor entre Routine (dominio) y RoutineDto (Firebase)
public class RoutineDtoMapperTest {

    @Test
    public void toDto_Rutina_PasaElEjercicioAlNombreDeLaBaseDeDatos() {
        RoutineDto dto = RoutineDtoMapper.toDto(new Routine("uid1", ExerciseType.PASOS, 230));

        assertThat(dto.userId).isEqualTo("uid1");
        assertThat(dto.exercise).isEqualTo("Pasos");
        assertThat(dto.reps).isEqualTo(230L);
    }

    @Test
    public void toEntity_RegistroCompleto_RetornaLaRutina() {
        Routine routine = RoutineDtoMapper.toEntity(new RoutineDto("uid1", "Flexiones", 12L));

        assertThat(routine.getUserId()).isEqualTo("uid1");
        assertThat(routine.getExercise()).isEqualTo(ExerciseType.FLEXIONES);
        assertThat(routine.getExerciseName()).isEqualTo("Flexiones");
        assertThat(routine.getRepetitions()).isEqualTo(12);
    }

    @Test
    public void toEntity_EjercicioDesconocido_LoMantieneConSuNombre() {
        Routine routine = RoutineDtoMapper.toEntity(new RoutineDto("uid1", "Abdominales", 20L));

        assertThat(routine.getExercise()).isNull();
        assertThat(routine.getExerciseName()).isEqualTo("Abdominales");
    }

    @Test
    public void toEntity_SinEjercicio_RetornaNull() {
        assertThat(RoutineDtoMapper.toEntity(new RoutineDto("uid1", null, 5L))).isNull();
    }

    @Test
    public void toEntity_SinRepeticiones_RetornaNull() {
        assertThat(RoutineDtoMapper.toEntity(new RoutineDto("uid1", "Saltos", null))).isNull();
    }

    @Test
    public void toEntity_DtoNull_RetornaNull() {
        assertThat(RoutineDtoMapper.toEntity(null)).isNull();
    }

    @Test
    public void toMap_Dto_UsaLasClavesDeFirebase() {
        Map<String, Object> values = RoutineDtoMapper.toMap(new RoutineDto("uid1", "Saltos", 40L));

        assertThat(values).containsExactly(
                "USER_ID", "uid1",
                "EXERCISE_CAMBER", "Saltos",
                "REPS_CAMBER", 40L);
    }
}
