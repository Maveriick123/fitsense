# 21 - Tests de unidad de la capa de datos

Segundo paso de las pruebas: la capa de datos. Aquí está Firebase, pero los tests siguen siendo
de unidad. No se conectan a Firebase: se simula con **Mockito**, igual que en el dominio. Se
añaden JUnit, Truth y Mockito como `testImplementation` en `data/build.gradle.kts`.

## Mappers (Java puro)

| Clase | Casos |
|---|---|
| `ExerciseDbMapper` | nombre de cada ejercicio en Firebase, ida y vuelta, nombre desconocido, nombre del enum y `null` |
| `RoutineDtoMapper` | `toDto`, `toEntity` completo, ejercicio desconocido, sin ejercicio, sin repeticiones, `null`, y las claves de `toMap` |

Fijan los nombres de la base de datos (`"Saltos"`, `USER_ID`, `EXERCISE_CAMBER`,
`REPS_CAMBER`): si alguien los cambiase, se perderían las rutinas ya guardadas. Funcionan como
tests de regresión.

## Repositorios con Firebase y SharedPreferences simulados

- **`CalibrationRepositoryImp`**: `SharedPreferences` y su `Editor` son interfaces y se simulan.
  Se prueba que la clave es `<uid>_<EJERCICIO>_<campo>` y que sin sesión se usa el prefijo
  `sin_sesion`. También se prueba que guardar y borrar tocan las dos claves y hacen `apply()`, y
  que un valor corrupto devuelve `null` sin lanzar ninguna excepción.
- **`RoutineRepositoryImp`**: se simulan `FirebaseDatabase`, `DatabaseReference` y
  `DataSnapshot`.
  - Guardar: se comprueba que hace `push()` y que `setValue` recibe los tres campos.
  - Escuchar: con un `ArgumentCaptor` se recoge el `ChildEventListener` que el repositorio deja
    en Firebase y se llama a mano a `onChildAdded` y `onCancelled`, como si Firebase avisase.
    Así se prueba el patrón observador: llega una `Routine` al listener del dominio, una rutina
    incompleta no llega, y un error se convierte en `DataUnavailableException`. También se prueba
    darse de baja con `null` y que solo quede un listener activo.
- **`AuthRepositoryImp`**: `getCurrentUserId` con sesión y sin ella, y `signOut`.

## Lo que no es un test de unidad

`signIn` y `register` esperan a Firebase con `Tasks.await`, y `Tasks.await` comprueba que no se
esté en el hilo principal con el `Looper` de Android. En un test de unidad no hay Android:
falla con `Method getMainLooper in android.os.Looper not mocked`. Probarlo es trabajo de un
test instrumentado (`androidTest`, en el móvil) o de Robolectric, y es más bien un test de
integración con Firebase.

## Ejecutarlos

```
./gradlew :data:testDebugUnitTest
```
