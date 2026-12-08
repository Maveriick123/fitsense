# 20 - Tests de unidad del dominio

Primer paso de las pruebas, siguiendo el tema 4.3 (Testing and Profiling). Se empieza por el
dominio porque es Java puro: sus tests se ejecutan en el ordenador, sin emulador ni Firebase.

## Herramientas

Se añaden al catálogo `gradle/libs.versions.toml` y como `testImplementation` en `:domain`:

- **JUnit 4** (`org.junit.Test`): la herramienta de las diapositivas para los tests de unidad.
- **Truth** (`assertThat(...)`): las comprobaciones, como en el ejemplo `SumaTest`.
- **Mockito**: datos falsos para pruebas. Simula los puertos (`AuthRepository`,
  `RoutineRepository`...), así que no hace falta Firebase ni que las interfaces estén
  implementadas. Se usa la versión 5.20, la primera que funciona con el Java 25 que usa Gradle.

## Reglas que se siguen

- **Nombre:** `metodo_Escenario_ResultadoEsperado`, como `suma_CorrectResult_ReturnsTrue` en las
  diapositivas. Por ejemplo, `execute_SinSesion_LanzaSessionRequiredExceptionYNoBorraLosContadores`.
- **Independientes:** todo se crea de nuevo en un `@Before`, así el resultado de un test no
  afecta a los demás y cada uno se puede ejecutar suelto desde Android Studio.
- **Qué se prueba** (diapositiva 8): que admite los parámetros adecuados, que devuelve el tipo y
  el resultado correctos y que lanza las excepciones en el momento adecuado.

## Qué se prueba

| Clase | Casos |
|---|---|
| `ExerciseType` | `fromName` con nombre válido, `null`, desconocido y en minúsculas |
| `WorkoutCounts` | vacío, por ejercicio, array `null`, corto, largo y copia defensiva |
| `Routine`, `Calibration` | datos guardados, ejercicio desconocido, calibración de fábrica |
| `DetectorParams` | parámetros válidos, excepciones con umbral ≤ 0 o intervalo < 0, `equals` |
| `SignIn`, `Register`, `SignOut` | quita espacios, campos vacíos sin llamar a Firebase, propaga `AuthException` |
| `WatchRoutineHistory` | engancha el listener y lo suelta con `null` |
| `SaveWorkout` | sus cuatro reglas: para antes de guardar (`InOrder`), no guarda lo que tiene 0, sin sesión no guarda ni borra, y resetea después |
| `Get`, `Save`, `ResetCalibration` | de fábrica si no hay, la del usuario si la hay, guardar y borrar |
| `StartExercise`, `WatchWorkout`, `ListCalibrations` | arranca con la calibración del usuario, devuelve los contadores, no deja calibrar con una rutina en curso |

El algoritmo de detección (`RepetitionDetector`, `CalibrationEngine`...) y los casos de uso de
la captura de calibración quedan para la parte de sensores.

## Ejecutarlos

```
./gradlew :domain:test
```

O desde Android Studio: botón derecho sobre `domain/src/test` o sobre una clase o un método.
