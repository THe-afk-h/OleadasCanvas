# OleadasCanvas – Documentación de bloques

Extensión para **MIT App Inventor** que permite controlar al jugador, gestionar enemigos y jefes, configurar oleadas, reproducir sonidos y detectar eventos de combate.

Esta documentación explica únicamente los bloques públicos que aparecen en el editor de bloques de App Inventor.

## 1. Configuración inicial

| Bloque | Parámetros | Descripción |
|---|---|---|
| `Initialize` | `Canvas`, `groundY`, `moveAsset`, `deadAsset`, `attackAsset` | Conecta el Canvas, establece la altura del suelo y configura las imágenes básicas de los enemigos. |
| `BindPlayer` | `player`, `gravity`, `floorY` | Vincula el `ImageSprite` del jugador y configura su gravedad y posición del suelo. |
| `SetVerticalBounds` | `minY`, `maxY` | Establece los límites verticales para el movimiento. |
| `SetDifficulty` | `mode` | Selecciona la dificultad: `peaceful`, `easy`, `normal`, `hard` o `hell`. |

## 2. Control del jugador

| Bloque | Parámetros | Descripción |
|---|---|---|
| `SetPlayerVelX` | `vx` | Establece la velocidad horizontal. Un valor negativo mueve a la izquierda, uno positivo a la derecha y cero detiene el movimiento. |
| `PlayerJump` | `impulseY` | Hace que el jugador salte aplicando un impulso vertical. |
| `SetMoveDirection` | `dx`, `dy` | Registra la dirección del movimiento mediante valores de -1, 0 y 1. |
| `SetPlayerDefending` | `defending` | Activa o desactiva la defensa del jugador. |
| `TriggerPlayerAttack` | `durationTicks` | Activa la animación de ataque durante una cantidad determinada de ticks. Si se indica 0, utiliza la duración configurada. |
| `SetPlayerTimers` | `attackDurationTicks`, `deadDurationTicks` | Configura la duración de las animaciones de ataque y muerte. |
| `KillPlayer` | Ninguno | Inicia la animación de muerte del jugador. |
| `ResetPlayer` | Ninguno | Reinicia el estado del jugador para volver a jugar. |
| `SetPlayerAssets` | `idleRight`, `idleLeft`, `attackRight`, `attackLeft`, `defendRight`, `defendLeft`, `deadRight`, `deadLeft` | Configura los GIF de reposo, ataque, defensa y muerte para ambas direcciones. |
| `SetPlayerWalkGif` | `walkRight`, `walkLeft` | Configura los GIF de caminata del jugador para derecha e izquierda. |

## 3. Configuración de enemigos y jefe

| Bloque | Parámetros | Descripción |
|---|---|---|
| `SetAllDirectionalAssets` | `idleLeft`, `idleRight`, `moveLeft`, `moveRight`, `attackLeft`, `attackRight`, `deadLeft`, `deadRight` | Configura los GIF de reposo, movimiento, ataque y muerte de los enemigos normales, diferenciando izquierda y derecha. |
| `SetEnemyDefendAssets` | `leftAsset`, `rightAsset` | Establece las animaciones de defensa de los enemigos normales. |
| `SetBossAssets` | `idleLeft`, `idleRight`, `moveLeft`, `moveRight`, `attackLeft`, `attackRight`, `defendLeft`, `defendRight`, `deadLeft`, `deadRight` | Configura las animaciones del jefe para reposo, movimiento, ataque, defensa y muerte, en ambas direcciones. |
| `SetBossConfig` | `everyWaves`, `baseHp`, `width`, `height` | Configura cada cuántas oleadas aparece el jefe, su vida base y sus dimensiones. |
| `SetSpriteSize` | `width`, `height` | Establece el ancho y alto predeterminados de los enemigos normales. |

## 4. Configuración de oleadas y combate

| Bloque | Parámetros | Descripción |
|---|---|---|
| `SetCombatConfig` | `baseSpeed`, `waveSpeedStep`, `hitRange`, `attackRange`, `spawnInterval`, `deadDuration`, `maxWaveEnemies` | Configura la velocidad de los enemigos, los rangos de combate, los tiempos de aparición y la cantidad máxima de enemigos por oleada. |
| `SetAttackCooldown` | `ticks` | Establece el tiempo de espera entre ataques de los enemigos. |
| `SetSpawnJitter` | `minExtraTicks`, `maxExtraTicks` | Añade variación aleatoria al tiempo entre apariciones de enemigos. |
| `SetNextSpawnSide` | `side` | Fuerza el próximo punto de aparición: `0` izquierda, `1` derecha y `-1` automático. |
| `SetAlternateSides` | `alternate` | Activa o desactiva la alternancia entre los lados de aparición. |
| `SetSpawnSideChance` | `leftPercent` | Establece la probabilidad, de 0 a 100, de que un enemigo aparezca por la izquierda cuando no se utiliza la alternancia. |
| `ResetWaves` | Ninguno | Reinicia las oleadas, oculta y reinicia los enemigos activos y reinicia el estado del jugador. |

## 5. Sonidos

| Bloque | Parámetros | Descripción |
|---|---|---|
| `LoadSound` | `key`, `assetFileName` | Carga un sonido y lo registra con una clave para utilizarlo posteriormente. |
| `SetSoundConfig` | `enabled`, `volume` | Activa o desactiva los sonidos y establece su volumen entre `0.0` y `1.0`. |

## 6. Actualización del juego

| Bloque | Parámetros | Descripción |
|---|---|---|
| `Tick` | `gameOver` | Actualiza el movimiento del jugador y el funcionamiento de las oleadas. Debe ejecutarse periódicamente mediante un componente `Clock`. |
| `Update` | `playerX`, `playerY`, `playerAttacking`, `gameOver`, `playerDead` | Actualiza el sistema utilizando las coordenadas y estados del jugador proporcionados manualmente. Es una alternativa a `Tick`. |

**Importante:** utiliza `Tick` como actualización principal si ya vinculaste al jugador con `BindPlayer`. No ejecutes simultáneamente `Tick` y `Update` para actualizar el mismo juego.

## 7. Propiedades del jugador

Estos bloques permiten consultar el estado del jugador y devuelven un valor booleano (`true` o `false`).

| Bloque | Valor devuelto | Descripción |
|---|---|---|
| `PlayerAttacking` | Booleano | Indica si el jugador está atacando. |
| `PlayerDead` | Booleano | Indica si el jugador está en su animación de muerte. |
| `PlayerJumping` | Booleano | Indica si el jugador está saltando. |
| `PlayerFacingLeft` | Booleano | Indica si el jugador está mirando hacia la izquierda. |

## 8. Eventos

Los eventos se ejecutan automáticamente cuando sucede una situación específica dentro del juego.

| Evento | Parámetros | Descripción |
|---|---|---|
| `AudioDebug` | `message` | Se ejecuta cuando ocurre un problema o se informa sobre el funcionamiento del audio. |
| `PlayerDeathFinished` | Ninguno | Se ejecuta cuando termina la animación de muerte del jugador. |
| `WaveStarted` | `waveNumber`, `totalEnemies` | Se ejecuta cuando comienza una nueva oleada. |
| `BossSpawned` | `waveNumber`, `x`, `y` | Se ejecuta cuando aparece el jefe. |
| `EnemyDefended` | `index`, `x`, `y` | Se ejecuta cuando un enemigo bloquea un ataque del jugador. |
| `EnemyDied` | `index`, `x`, `y` | Se ejecuta cuando un enemigo o jefe es eliminado. |
| `PlayerBlocked` | `index`, `x`, `y` | Se ejecuta cuando el jugador bloquea un ataque enemigo. |
| `PlayerHit` | `index`, `x`, `y`, `damage` | Se ejecuta cuando un enemigo golpea al jugador. |

## 9. Significado de los parámetros

- **Canvas:** componente Canvas donde se gestionan los enemigos.
- **ImageSprite / player:** sprite que representa al jugador.
- **groundY / floorY:** coordenada vertical que representa el suelo.
- **gravity:** fuerza de gravedad aplicada al jugador.
- **ticks:** unidades de actualización del juego. Su duración real depende de la frecuencia con la que se llame a `Tick` o `Update`.
- **GIF / asset:** nombre del archivo multimedia que debe estar disponible en los recursos de la aplicación.
- **x, y:** coordenadas del objeto.
- **index:** posición identificadora del enemigo dentro de la lista interna de entidades; comienza en 1 en los eventos.
- **damage:** cantidad de daño indicada por el ataque enemigo.

## 10. Consideraciones de uso

1. Añade un componente `Canvas` y un `ImageSprite` para el jugador.
2. Llama a `Initialize` para conectar el Canvas y configurar los recursos básicos de los enemigos.
3. Llama a `BindPlayer` para vincular el sprite del jugador.
4. Configura los GIF, dificultad, sonidos y parámetros de combate que necesites.
5. Usa un componente `Clock` para llamar periódicamente a `Tick`.
6. Utiliza los eventos para actualizar etiquetas, vidas, puntuaciones o pantallas del juego desde los bloques de App Inventor.

**Nota sobre la vida del jugador:** el evento `PlayerHit` informa el daño recibido, pero la aplicación anfitriona debe encargarse de descontar la vida del jugador y decidir cuándo llamar a `KillPlayer`.

**Nota sobre el Game Over:** `PlayerDeathFinished` avisa cuando termina la animación de muerte. La aplicación anfitriona debe gestionar la pantalla o el estado final de la partida.

---

La documentación describe los bloques públicos declarados en `OleadasCanvas.java`; no incluye métodos internos ni código que no aparezca en el editor de bloques de MIT App Inventor.
