# OleadasCanvas

Extensión no visible para **MIT App Inventor** que administra un sistema de combate 2D sobre `Canvas` e `ImageSprite`.  
Controla al jugador, enemigos normales, jefes, oleadas progresivas, dificultad, animaciones direccionales y efectos de sonido.

> **Estado de la documentación:** elaborada a partir del archivo `OleadasCanvas.java`. La estructura completa del proyecto de compilación y la configuración de la aplicación anfitriona no fueron proporcionadas; esos datos se marcan como **[POR CONFIRMAR]**.

## Índice

- [Características](#características)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Requisitos](#requisitos)
- [Instalación y compilación](#instalación-y-compilación)
- [Integración en MIT App Inventor](#integración-en-mit-app-inventor)
- [Flujo principal](#flujo-principal)
- [API pública](#api-pública)
- [Eventos](#eventos)
- [Recursos multimedia](#recursos-multimedia)
- [Explicación por módulo](#explicación-por-módulo)
- [Notas / Riesgos](#notas--riesgos)

## Características

- Movimiento horizontal y salto del jugador con gravedad configurable.
- Estados de jugador: quieto, caminar, atacar, defender y morir.
- Enemigos con movimiento hacia el jugador, ataque, defensa y muerte.
- Oleadas progresivas con cantidad de enemigos configurable.
- Aparición periódica de jefes con vida y tamaño configurables.
- Cinco niveles de dificultad: `peaceful`, `easy`, `normal`, `hard` y `hell`.
- Aparición desde izquierda/derecha: alternada, aleatoria o forzada.
- Animaciones GIF diferentes según estado y dirección.
- Efectos de sonido mediante `SoundPool`, con respaldo de `MediaPlayer`.
- Eventos para informar al proyecto anfitrión sobre golpes, bloqueos, muertes y oleadas.

## Estructura del proyecto

La única fuente entregada es el archivo Java. La ruta de paquete que corresponde a su declaración `package` es:

```text
OleadasCanvas/
└── src/
    └── com/
        └── vtxr/
            └── oleadascanvas/
                └── OleadasCanvas.java
```

Estructura habitual de un proyecto de extensión, **no verificada con los archivos entregados**:

```text
OleadasCanvas/
├── src/                       # Código fuente Java
│   └── com/vtxr/oleadascanvas/
│       └── OleadasCanvas.java # Componente principal
├── assets/                    # [POR CONFIRMAR] GIF, audio e icono
├── build.xml                  # [POR CONFIRMAR] configuración de Apache Ant
├── AndroidManifest.xml        # [POR CONFIRMAR] si el proyecto de compilación lo requiere
└── README.md                  # Documentación del proyecto
```

- `OleadasCanvas.java`: contiene el componente, el estado del jugador y de las entidades, la lógica de oleadas, la configuración de dificultad, la carga de audio y los eventos.
- `assets/`: ubicación lógica esperada para recursos multimedia; la ruta real de importación depende del proyecto de extensión y de cómo MIT App Inventor resuelva los medios. **[POR CONFIRMAR]**
- `build.xml`: archivo de construcción de Ant. **[POR CONFIRMAR]**

## Requisitos

### Identificados en el código

- Android, por el uso de `Context`, `SoundPool`, `MediaPlayer`, `Canvas` e `ImageSprite`.
- Bibliotecas de componentes de MIT App Inventor:
  - `com.google.appinventor.components.annotations`
  - `com.google.appinventor.components.common`
  - `com.google.appinventor.components.runtime`
  - `com.google.appinventor.components.runtime.util.MediaUtil`

### Pendientes de confirmar

- Versión de Java/JDK compatible con el entorno de compilación: **[POR CONFIRMAR]**.
- Versión o rama del código fuente de MIT App Inventor usada para compilar: **[POR CONFIRMAR]**.
- Versión de Android mínima y objetivo: **[POR CONFIRMAR]**.
- Versión de Apache Ant y configuración exacta del SDK: **[POR CONFIRMAR]**.
- Herramienta o script que empaqueta la extensión como `.aix`: **[POR CONFIRMAR]**.

## Instalación y compilación

No se proporcionó `build.xml`, el script de construcción ni el repositorio del SDK de App Inventor. Por eso no es posible afirmar un comando de compilación exacto sin inventar rutas o parámetros.

1. Coloca `OleadasCanvas.java` en la ruta que corresponda al paquete:
   `src/com/vtxr/oleadascanvas/OleadasCanvas.java`.
2. Configura el proyecto de extensión con las bibliotecas y anotaciones de MIT App Inventor.
3. Añade el icono declarado como `icon.png` en la ubicación de recursos que espere el empaquetador. **[POR CONFIRMAR]**
4. Incorpora los GIF y archivos de audio utilizados por la aplicación.
5. Ejecuta el proceso de compilación definido por el proyecto de extensión. **[POR CONFIRMAR: comando y carpeta de salida]**
6. Importa el `.aix` generado en MIT App Inventor.

## Integración en MIT App Inventor

### Componentes requeridos

- Un `Canvas` que actúe como escenario.
- Un `ImageSprite` para el jugador.
- Un mecanismo periódico, normalmente un `Clock`, que invoque `Tick`.
- Controles de interfaz que llamen a los métodos de movimiento, salto, ataque y defensa.

La extensión crea internamente los `ImageSprite` de los enemigos y los añade al `Canvas` recibido en `Initialize`.

### Secuencia mínima de inicialización

Ejemplo conceptual de orden de llamadas (los nombres representan métodos de la extensión, no bloques generados automáticamente):

```text
Initialize(Canvas, groundY, moveAsset, deadAsset, attackAsset)
BindPlayer(ImageSpriteJugador, gravity, floorY)
SetPlayerAssets(...)
SetPlayerWalkGif(...)
SetDifficulty("normal")
LoadSound("wave_start", "nombre_archivo_de_audio")
LoadSound("player_attack", "nombre_archivo_de_audio")
Tick(gameOver)  // repetir periódicamente
```

Los nombres reales de los archivos multimedia y los valores de coordenadas deben adaptarse al proyecto anfitrión. **[POR CONFIRMAR]**

### Controles durante el juego

```text
Al mantener derecha: SetPlayerVelX(velocidad positiva)
Al mantener izquierda: SetPlayerVelX(velocidad negativa)
Al soltar movimiento: SetPlayerVelX(0)
Al pulsar salto: PlayerJump(impulso negativo)
Al atacar: TriggerPlayerAttack(0)
Al mantener defensa: SetPlayerDefending(true)
Al soltar defensa: SetPlayerDefending(false)
En cada Clock.Timer: Tick(gameOver)
```

El signo y magnitud de velocidad e impulso deben ajustarse al tamaño del Canvas y a la frecuencia del temporizador.

## Flujo principal

1. **Inicialización:** `Initialize` asocia el Canvas, define el suelo y configura los recursos base.
2. **Vinculación del jugador:** `BindPlayer` asocia el `ImageSprite` del jugador y establece gravedad y altura del suelo.
3. **Configuración:** se establecen GIF, dificultad, tamaños, parámetros de combate y sonidos.
4. **Actualización periódica:** `Tick` actualiza al jugador y delega la simulación de enemigos y oleadas.
5. **Aparición:** cuando corresponde, `spawnEntity` reutiliza un slot libre o crea un `ImageSprite`.
6. **Combate:** los enemigos se acercan, atacan o defienden; los ataques del jugador pueden reducir su vida.
7. **Muerte y reciclaje:** las entidades muertas muestran su animación y después se ocultan para reutilizarse.
8. **Siguiente oleada:** cuando ya no quedan enemigos activos ni apariciones pendientes, aumenta el número de oleada y se programa la siguiente.

## API pública

Los parámetros se muestran en el mismo orden que en las firmas del código.

### Jugador

| Método / propiedad | Parámetros | Responsabilidad |
|---|---|---|
| `BindPlayer` | `ImageSprite player`, `double gravity`, `int floorY` | Vincula al jugador y configura gravedad/suelo. |
| `SetPlayerAssets` | 8 nombres de GIF | Configura quieto, ataque, defensa y muerte hacia ambos lados. |
| `SetPlayerWalkGif` | `String walkRight`, `String walkLeft` | Configura GIF de caminata. |
| `SetPlayerTimers` | `int attackDurationTicks`, `int deadDurationTicks` | Define duración de ataque y muerte en ticks. |
| `SetPlayerVelX` | `double vx` | Establece velocidad horizontal. |
| `PlayerJump` | `double impulseY` | Aplica impulso vertical si el jugador no está saltando ni muerto. |
| `TriggerPlayerAttack` | `int durationTicks` | Activa el estado de ataque. `0` usa la duración configurada. |
| `KillPlayer` | — | Inicia la animación de muerte. |
| `ResetPlayer` | — | Restablece el estado del jugador y su posición vertical. |
| `SetPlayerDefending` | `boolean defending` | Activa o desactiva defensa. |
| `SetMoveDirection` | `int dx`, `int dy` | Registra la última dirección indicada por controles de cuatro direcciones. |
| `PlayerAttacking` | — | Devuelve si está atacando. |
| `PlayerDead` | — | Devuelve si está en animación de muerte. |
| `PlayerJumping` | — | Devuelve si está saltando. |
| `PlayerFacingLeft` | — | Devuelve si mira hacia la izquierda. |

### Escenario, oleadas y dificultad

| Método | Parámetros | Responsabilidad |
|---|---|---|
| `Initialize` | `Canvas`, `groundY`, `moveAsset`, `deadAsset`, `attackAsset` | Inicializa escenario y recursos base. |
| `SetVerticalBounds` | `int minY`, `int maxY` | Configura límites verticales almacenados por la extensión. |
| `SetDifficulty` | `String mode` | Selecciona dificultad por nombre. |
| `ResetWaves` | — | Reinicia oleadas y estado del jugador. |
| `Tick` | `boolean gameOver` | Actualiza jugador y simulación. |
| `Update` | `int playerX`, `int playerY`, `boolean playerAttacking`, `boolean gameOver`, `boolean playerDead` | Variante compatible que recibe coordenadas manuales. |

### Enemigos y jefes

| Método | Parámetros | Responsabilidad |
|---|---|---|
| `SetBossConfig` | `int everyWaves`, `int baseHp`, `int width`, `int height` | Configura frecuencia, vida base y tamaño del jefe. |
| `SetBossAssets` | 10 nombres de GIF | Configura GIF direccionales del jefe. |
| `SetAllDirectionalAssets` | 8 nombres de GIF | Configura estados direccionales de enemigos normales. |
| `SetEnemyDefendAssets` | `String leftAsset`, `String rightAsset` | Configura GIF de defensa de enemigos. |
| `SetSpriteSize` | `int width`, `int height` | Define tamaño de enemigos normales. |
| `SetCombatConfig` | `double baseSpeed`, `double waveSpeedStep`, `int hitRange`, `int attackRange`, `int spawnInterval`, `int deadDuration`, `int maxWaveEnemies` | Configura parámetros generales de combate y oleadas. |
| `SetAttackCooldown` | `int ticks` | Configura enfriamiento de ataques enemigos. |
| `SetSpawnJitter` | `int minExtraTicks`, `int maxExtraTicks` | Añade variación aleatoria al intervalo de aparición. |
| `SetNextSpawnSide` | `int side` | Fuerza la próxima aparición: `0` izquierda, `1` derecha, otro valor automático. |
| `SetAlternateSides` | `boolean alternate` | Activa o desactiva la alternancia de lados. |
| `SetSpawnSideChance` | `int leftPercent` | Define probabilidad de aparición por la izquierda cuando no se alterna. |

### Audio

| Método | Parámetros | Responsabilidad |
|---|---|---|
| `LoadSound` | `String key`, `String assetFileName` | Registra y carga un efecto de sonido. |
| `SetSoundConfig` | `boolean enabled`, `float volume` | Activa/desactiva audio y limita volumen al rango 0–1. |

## Eventos

| Evento | Parámetros | Cuándo se dispara |
|---|---|---|
| `AudioDebug` | `String message` | Informa problemas o estados de carga/reproducción de audio. |
| `PlayerDeathFinished` | — | Termina el temporizador de animación de muerte del jugador. |
| `WaveStarted` | `int waveNumber`, `int totalEnemies` | Comienza una oleada. |
| `BossSpawned` | `int waveNumber`, `int x`, `int y` | Aparece un jefe. |
| `EnemyDefended` | `int index`, `int x`, `int y` | Un enemigo bloquea un ataque. |
| `EnemyDied` | `int index`, `int x`, `int y` | Muere un enemigo o jefe. |
| `PlayerBlocked` | `int index`, `int x`, `int y` | El jugador bloquea un ataque enemigo. |
| `PlayerHit` | `int index`, `int x`, `int y`, `int damage` | Un enemigo alcanza al jugador; comunica el daño calculado. |

## Recursos multimedia

El código declara estos nombres predeterminados:

### Jugador

- `JugadorIdle.gif`, `JugadorIdle-rotate.gif`
- `JugadorAttack.gif`, `JugadorAttack-rotate.gif`
- `JugadorDefend.gif`, `JugadorDefend-rotate.gif`
- `JugadorDead.gif`, `JugadorDead-rotate.gif`
- Los GIF de caminata comienzan vacíos y deben configurarse si se desea una animación específica.

### Enemigos normales

- `SkeletonWalk.gif`, `SkeletonWalkLeft.gif`, `SkeletonWalkRight.gif`
- `SkeletonIdle.gif`, `SkeletonIdleLeft.gif`, `SkeletonIdleRight.gif`
- `SkeletonAttack.gif`, `SkeletonAttackLeft.gif`, `SkeletonAttackRight.gif`
- `SkeletonDefend.gif`, `SkeletonDefendLeft.gif`, `SkeletonDefendRight.gif`
- `SkeletonDead.gif`, `SkeletonDeadLeft.gif`, `SkeletonDeadRight.gif`

### Jefe

- `BossWalkLeft.gif`, `BossWalkRight.gif`
- `BossIdleLeft.gif`, `BossIdleRight.gif`
- `BossAttackLeft.gif`, `BossAttackRight.gif`
- `BossDefendLeft.gif`, `BossDefendRight.gif`
- `BossDeadLeft.gif`, `BossDeadRight.gif`

Los nombres de audio no están codificados como una lista fija: se registran mediante `LoadSound(key, assetFileName)`. El código utiliza claves como `wave_start`, `player_attack`, `player_defend`, `boss_spawn`, `enemy_defend`, `enemy_hit`, `enemy_die` y `player_block`.

**[POR CONFIRMAR]**: archivos de audio concretos, formatos admitidos por el proyecto, ubicación final de los recursos y correspondencia entre cada clave y su archivo.

## Explicación por archivo/módulo

### `OleadasCanvas.java`

- **Responsabilidad:** implementar toda la extensión. No está separada en varios archivos en la entrega.
- **Entradas:** componentes `Canvas` e `ImageSprite`, parámetros de configuración, coordenadas/estados enviados por bloques y nombres de recursos multimedia.
- **Salidas:** cambios de posición, tamaño, visibilidad e imagen de sprites; reproducción de efectos; propiedades consultables y eventos de App Inventor.
- **Dependencias clave:** Android SDK (`Context`, audio, archivos y reloj del sistema) y runtime de MIT App Inventor (`Canvas`, `ImageSprite`, `AndroidNonvisibleComponent`, anotaciones y `MediaUtil`).

Internamente se organiza en estas áreas:

1. `EntitySlot` y colecciones: estado de cada enemigo/jefe y reutilización de sprites.
2. Estado del jugador: velocidad, gravedad, salto, ataque, defensa, resistencia y animación.
3. Recursos gráficos: selección de GIF por estado y dirección.
4. Oleadas y dificultad: temporizadores, cantidad de apariciones, velocidad y vida.
5. Combate: rangos de ataque, daño, defensa, enfriamientos y muerte.
6. Audio: carga, caché, limitación de frecuencia y reproducción de efectos.
7. Eventos: comunicación de sucesos al proyecto de App Inventor.

## Notas / Riesgos

- `Tick` debe ejecutarse periódicamente. Si no se llama, no avanzan la física, los temporizadores ni las oleadas.
- `Initialize` debe recibir un `Canvas` válido antes de iniciar la simulación.
- `BindPlayer` debe recibir el `ImageSprite` del jugador. La extensión no crea ese sprite.
- `SetVerticalBounds` guarda `minY` y `maxY`, pero en el código entregado esos límites no se aplican dentro de `updatePlayer`; el movimiento vertical del jugador se limita mediante `floorY`.
- `PlayerDeathFinished` se dispara al terminar el temporizador y el código cambia `playerDead` a `false`; el proyecto anfitrión debe gestionar su estado de Game Over por separado.
- La propiedad `playerMaxStamina` inicia en 100 y `ResetPlayer` restaura la resistencia a ese máximo. No hay un método público para cambiar el máximo.
- `SoundPool` se inicializa en el constructor. En el archivo entregado no aparece un método de liberación (`release`) asociado al ciclo de vida de la pantalla. Conviene confirmar cómo se destruye la extensión en la aplicación anfitriona.
- `SetPlayerAssets`, `SetBossAssets` y los métodos de recursos no comprueban anticipadamente que todos los archivos existan; los nombres deben coincidir con los medios importados.
- `Initialize` asigna los assets base a varios estados de enemigos. Para animaciones diferenciadas hay que llamar después a `SetAllDirectionalAssets`, `SetEnemyDefendAssets` y `SetBossAssets`.
- La extensión informa `PlayerHit`, pero no resta directamente una variable de vida del jugador; el proyecto anfitrión debe aplicar ese daño y decidir cuándo llamar a `KillPlayer`.
- **[POR CONFIRMAR]**: frecuencia exacta del `Clock`, escala de coordenadas, valores recomendados de gravedad/velocidad, estructura de assets, versión del SDK y procedimiento de empaquetado `.aix`.

## Licencia

**[POR CONFIRMAR]**. No se proporcionó información de licencia o titularidad del código y recursos.
