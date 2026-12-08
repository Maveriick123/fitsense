# 22 - Tests de unidad de la presentación

Último paso de las pruebas de unidad: la capa de presentación (`:app`). Gracias a MVP, los
Presenters no tocan Android: hablan con la vista a través de una interfaz (`LoginView`,
`RoutinesView`...) y con los casos de uso. Las dos cosas se simulan con **Mockito**, así que se
prueban en el ordenador sin emulador. Se añaden Truth y Mockito como `testImplementation` en
`app/build.gradle.kts`. JUnit ya estaba.

## TaskRunner

Los dos `Executor` llegan por el constructor justo para poder probarlo:

- Con **colas** como `Executor` se ve el recorrido asíncrono paso a paso: al llamar a `execute` no
  pasa nada todavía; al vaciar la cola de segundo plano se hace la tarea; y el resultado espera
  en la cola del hilo principal hasta que esta se vacía.
- Con **`Runnable::run`** en los dos, todo pasa al momento. Es lo que usan los tests de los
  Presenters.

## Presenters

| Presenter | Casos |
|---|---|
| `LoginPresenterImp` | login correcto (orden: cargando, bienvenida, historial), error de Firebase con su mensaje, campos vacíos sin llamar a Firebase, registro, error de registro, y que una respuesta que llega con la pantalla ya cerrada no toca la vista |
| `RoutinesPresenterImp` | se suscribe como listener al abrir, cada rutina que llega se añade a la lista, los errores se muestran, al cerrar deja de escuchar y no pinta nada más, cerrar sesión |
| `WorkoutPresenterImp` | pinta los contadores al verse, vuelve a pintar cuando el servicio avisa, deja de seguirlos al ocultarse, guardar con sesión y sin ella, no deja calibrar con una rutina en curso |

`RoutinesPresenterImp` se prueba como **observador**: el test llama a `onRoutineAdded` y a
`onError` como lo haría el repositorio cuando Firebase avisa.

## Mappers de UiModels

El texto de cada ejercicio, el nombre tal cual si el ejercicio es desconocido, un contador por
ejercicio en orden y las calibraciones propias marcadas.

## Resumen de las tres capas

| Módulo | Tests | Comando |
|---|---|---|
| `:domain` | 47 | `./gradlew :domain:test` |
| `:data` | 28 | `./gradlew :data:testDebugUnitTest` |
| `:app` | 28 (más el `ExampleUnitTest` de la plantilla) | `./gradlew :app:testDebugUnitTest` |

Todos a la vez: `./gradlew test`. Las Activities, el servicio de sensores y el login real con
Firebase necesitan Android: eso son tests instrumentados (`androidTest`), con Espresso o
Robolectric, y quedan fuera de los tests de unidad.
