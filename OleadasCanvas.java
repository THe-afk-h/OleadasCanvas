package com.vtxr.oleadascanvas;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;
import com.google.appinventor.components.annotations.*;
import com.google.appinventor.components.common.ComponentCategory;
import com.google.appinventor.components.runtime.*;
import com.google.appinventor.components.runtime.util.MediaUtil;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

@DesignerComponent(
    version = 7,
    description = "Gestor de oleadas, IA, defensa, boss, sonidos y fisica/animacion del jugador",
    category = ComponentCategory.EXTENSION,
    nonVisible = true,
    iconName = "icon.png"
)
@SimpleObject(external = true)
public class OleadasCanvas extends AndroidNonvisibleComponent {

  private static class EntitySlot {
    ImageSprite sprite;
    boolean isBoss;
    int hp;
    int maxHp;
    double velX;
    double velY;
    boolean facingRight;
    boolean dead;
    int deadTimer;
    boolean attacking;
    int attackTimer;
    int attackCooldown;
    boolean defending;
    int defendTimer;
    int defendCooldown;
    int idleTimer;
    int hitFlashTimer;
    String currentPictureKey;
  }

  private final Context context;
  private final Form form;
  private Canvas canvas;
  private final List<EntitySlot> entities = new ArrayList<>();
  private final Random rng = new Random();
  private final Map<String, String> soundAssets = new HashMap<>();
  private final Map<String, Long> lastPlayMs = new HashMap<>();
  private static final long SOUND_MIN_INTERVAL_MS = 140L;

  // Jugador vinculado
  private ImageSprite playerSprite;
  private double playerVelX = 0;
  private double playerVelY = 0;
  private double gravity = 1.2;
  private int floorY = 110;
  private boolean playerJumping = false;
  private boolean playerFacingLeft = false;
  private boolean playerAttacking = false;
  private int playerAttackTimer = 0;
  private int playerAttackDuration = 30;
  private boolean playerDead = false;
  private int playerDeadTimer = 0;
  private int playerDeadDuration = 40;
  private boolean playerDefending = false;
  private int playerDefendTimer = 0;
  private int playerStamina = 100;
  private int playerMaxStamina = 100;
  private int lastDirX = 1;
  private int lastDirY = 0;
  private int playerAttackCooldown = 0;
  private String playerPictureKey = null;

  // Assets jugador (GIFs)
  private String pIdleRight = "JugadorIdle.gif";
  private String pIdleLeft = "JugadorIdle-rotate.gif";
  private String pWalkRight = "";
  private String pWalkLeft = "";
  private String pAttackRight = "JugadorAttack.gif";
  private String pAttackLeft = "JugadorAttack-rotate.gif";
  private String pDefendRight = "JugadorDefend.gif";
  private String pDefendLeft = "JugadorDefend-rotate.gif";
  private String pDeadRight = "JugadorDead.gif";
  private String pDeadLeft = "JugadorDead-rotate.gif";

  private int wave = 1;
  private int pendingSpawn = 3;
  private int spawnCooldown = 0;
  private boolean bossSpawnedThisWave = false;
  private int bossSpawnAtRemaining = 1;

  private int groundY = 340;
  private int minY = 180;
  private int maxY = 420;
  private int spriteWidth = 0;
  private int spriteHeight = 0;
  private int bossWidth = 0;
  private int bossHeight = 0;

  // Dificultad: 0=peaceful, 1=easy, 2=normal, 3=hard, 4=hell
  private int difficulty = 2;
  private double difficultySpeedMult = 1.0;
  private double difficultyDamageMult = 1.0;
  private double difficultyEnemyDefendChance = 0.10;
  private double difficultySpawnRateMult = 1.0;
  private int difficultyEnemyHp = 1;
  private boolean enemiesCanAttack = true;

  private double baseSpeed = 4.0;
  private double waveSpeedStep = 0.4;
  private int hitRange = 68;
  private int attackRange = 52;
  private int spawnInterval = 45;
  private int minSpawnJitter = 12;
  private int maxSpawnJitter = 36;
  private int deadDuration = 45;
  private int maxWaveEnemies = 10;
  private int attackCooldownMax = 38;
  private int bossEveryWaves = 3;
  private int bossBaseHp = 8;

  private boolean alternateSides = true;
  private boolean spawnFromLeftNext = false;
  private int leftChancePercent = 50;
  private int forcedSide = -1;

  // Assets enemigos normales
  private String moveAsset = "SkeletonWalk.gif";
  private String moveAssetLeft = "SkeletonWalkLeft.gif";
  private String moveAssetRight = "SkeletonWalkRight.gif";
  private String idleAsset = "SkeletonIdle.gif";
  private String idleAssetLeft = "SkeletonIdleLeft.gif";
  private String idleAssetRight = "SkeletonIdleRight.gif";
  private String attackAsset = "SkeletonAttack.gif";
  private String attackAssetLeft = "SkeletonAttackLeft.gif";
  private String attackAssetRight = "SkeletonAttackRight.gif";
  private String defendAsset = "SkeletonDefend.gif";
  private String defendAssetLeft = "SkeletonDefendLeft.gif";
  private String defendAssetRight = "SkeletonDefendRight.gif";
  private String deadAsset = "SkeletonDead.gif";
  private String deadAssetLeft = "SkeletonDeadLeft.gif";
  private String deadAssetRight = "SkeletonDeadRight.gif";

  // Assets Boss
  private String bossMoveLeft = "BossWalkLeft.gif";
  private String bossMoveRight = "BossWalkRight.gif";
  private String bossIdleLeft = "BossIdleLeft.gif";
  private String bossIdleRight = "BossIdleRight.gif";
  private String bossAttackLeft = "BossAttackLeft.gif";
  private String bossAttackRight = "BossAttackRight.gif";
  private String bossDefendLeft = "BossDefendLeft.gif";
  private String bossDefendRight = "BossDefendRight.gif";
  private String bossDeadLeft = "BossDeadLeft.gif";
  private String bossDeadRight = "BossDeadRight.gif";

  // Sonidos internos via SoundPool + respaldo MediaPlayer
  private SoundPool soundPool;
  private final Map<String, Integer> soundIds = new HashMap<>();
  private final Set<Integer> loadedSoundIds = new HashSet<>();
  private boolean soundEnabled = true;
  private float soundVolume = 0.85f;

  public OleadasCanvas(ComponentContainer container) {
    super(container.$form());
    this.form = container.$form();
    this.context = container.$context();
    initSoundPool();
    applyDifficultyPreset(2);
  }

  private void initSoundPool() {
    AudioAttributes attrs = new AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build();
    soundPool = new SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(attrs)
        .build();
    soundPool.setOnLoadCompleteListener(new SoundPool.OnLoadCompleteListener() {
      @Override
      public void onLoadComplete(SoundPool pool, int sampleId, int status) {
        if (status == 0) {
          loadedSoundIds.add(sampleId);
        }
      }
    });
  }

  @SimpleFunction(description = "Vincula el sprite del jugador, gravedad y Y del suelo")
  public void BindPlayer(ImageSprite player, double gravity, int floorY) {
    this.playerSprite = player;
    this.gravity = gravity;
    this.floorY = floorY;
    this.playerVelX = 0;
    this.playerVelY = 0;
    this.playerJumping = false;
    this.playerDead = false;
    this.playerDeadTimer = 0;
    this.playerAttacking = false;
    this.playerAttackTimer = 0;
    this.playerPictureKey = null;
    applyPlayerPicture("idle");
  }

  @SimpleFunction(description = "Configura GIFs del jugador (idle, attack, defend, dead para der/izq)")
  public void SetPlayerAssets(
      String idleRight, String idleLeft,
      String attackRight, String attackLeft,
      String defendRight, String defendLeft,
      String deadRight, String deadLeft
  ) {
    if (!empty(idleRight)) pIdleRight = idleRight;
    if (!empty(idleLeft)) pIdleLeft = idleLeft;
    if (!empty(attackRight)) pAttackRight = attackRight;
    if (!empty(attackLeft)) pAttackLeft = attackLeft;
    if (!empty(defendRight)) pDefendRight = defendRight;
    if (!empty(defendLeft)) pDefendLeft = defendLeft;
    if (!empty(deadRight)) pDeadRight = deadRight;
    if (!empty(deadLeft)) pDeadLeft = deadLeft;
    playerPictureKey = null;
    applyPlayerPicture(playerDead ? "dead" : (playerAttacking ? "attack" : (playerDefending ? "defend" : "idle")));
  }

  @SimpleFunction(description = "Configura GIFs de caminata del jugador (derecha/izquierda)")
  public void SetPlayerWalkGif(String walkRight, String walkLeft) {
    if (!empty(walkRight)) pWalkRight = walkRight.trim();
    if (!empty(walkLeft)) pWalkLeft = walkLeft.trim();
    playerPictureKey = null;
    applyPlayerPicture(playerDead ? "dead" : (playerAttacking ? "attack" : (playerDefending ? "defend" : "idle")));
  }

  @SimpleFunction(description = "Configura duraciones en ticks para ataque y muerte del jugador")
  public void SetPlayerTimers(int attackDurationTicks, int deadDurationTicks) {
    this.playerAttackDuration = Math.max(1, attackDurationTicks);
    this.playerDeadDuration = Math.max(1, deadDurationTicks);
  }

  @SimpleFunction(description = "Velocidad horizontal del jugador (ej. -6 izq, 6 der, 0 parar)")
  public void SetPlayerVelX(double vx) {
    if (playerDead) return;
    this.playerVelX = vx;
    if (vx < 0) {
      playerFacingLeft = true;
      lastDirX = -1;
      lastDirY = 0;
    } else if (vx > 0) {
      playerFacingLeft = false;
      lastDirX = 1;
      lastDirY = 0;
    }
  }

  @SimpleFunction(description = "Salto / impulso vertical del jugador (ej. -14)")
  public void PlayerJump(double impulseY) {
    if (playerDead || playerJumping) return;
    this.playerVelY = impulseY;
    this.playerJumping = true;
    this.lastDirX = 0;
    this.lastDirY = -1;
  }

  @SimpleFunction(description = "Activa el ataque del jugador por N ticks (0 = usar duracion configurada)")
  public void TriggerPlayerAttack(int durationTicks) {
    if (playerDead) return;
    this.playerAttacking = true;
    this.playerAttackTimer = 0;
    if (durationTicks > 0) {
      this.playerAttackDuration = durationTicks;
    }
    this.playerAttackCooldown = 12;
    playSound("player_attack");
    applyPlayerPicture("attack");
  }

  @SimpleFunction(description = "Inicia la animacion de muerte del jugador y programa Game Over")
  public void KillPlayer() {
    if (playerDead) return;
    this.playerDead = true;
    this.playerDeadTimer = 0;
    this.playerAttacking = false;
    this.playerDefending = false;
    this.playerVelX = 0;
    this.playerVelY = 0;
    applyPlayerPicture("dead");
  }

  @SimpleFunction(description = "Revive o reinicia estado del jugador para reintentar")
  public void ResetPlayer() {
    this.playerDead = false;
    this.playerDeadTimer = 0;
    this.playerAttacking = false;
    this.playerAttackTimer = 0;
    this.playerDefending = false;
    this.playerDefendTimer = 0;
    this.playerVelX = 0;
    this.playerVelY = 0;
    this.playerJumping = false;
    this.playerStamina = playerMaxStamina;
    this.playerPictureKey = null;
    if (playerSprite != null) {
      playerSprite.Y(floorY);
    }
    applyPlayerPicture("idle");
  }

  @SimpleProperty(description = "True si el jugador esta atacando")
  public boolean PlayerAttacking() {
    return playerAttacking;
  }

  @SimpleProperty(description = "True si el jugador esta en animacion de muerte")
  public boolean PlayerDead() {
    return playerDead;
  }

  @SimpleProperty(description = "True si el jugador esta saltando")
  public boolean PlayerJumping() {
    return playerJumping;
  }

  @SimpleProperty(description = "True si el jugador esta mirando a la izquierda")
  public boolean PlayerFacingLeft() {
    return playerFacingLeft;
  }

  private void applyPlayerPicture(String state) {
    if (playerSprite == null) return;
    String asset;
    if ("dead".equals(state)) {
      asset = playerFacingLeft ? pDeadLeft : pDeadRight;
    } else if ("attack".equals(state)) {
      asset = playerFacingLeft ? pAttackLeft : pAttackRight;
    } else if ("defend".equals(state)) {
      asset = playerFacingLeft ? pDefendLeft : pDefendRight;
    } else if ("walk".equals(state)) {
      String walkAsset = playerFacingLeft ? pWalkLeft : pWalkRight;
      asset = !empty(walkAsset) ? walkAsset : (playerFacingLeft ? pIdleLeft : pIdleRight);
    } else {
      asset = playerFacingLeft ? pIdleLeft : pIdleRight;
    }
    if (empty(asset)) return;
    String key = "P:" + state + ":" + (playerFacingLeft ? "L" : "R") + ":" + asset;
    if (!key.equals(playerPictureKey)) {
      playerPictureKey = key;
      playerSprite.Picture(asset);
    }
  }

  private void updatePlayer(boolean gameOver) {
    if (playerDead) {
      playerDeadTimer++;
      applyPlayerPicture("dead");
      if (playerDeadTimer >= playerDeadDuration) {
        playerDead = false;
        playerDeadTimer = 0;
        PlayerDeathFinished();
      }
      return;
    }

    if (gameOver || playerSprite == null) return;

    if (playerVelX != 0) {
      double nextX = playerSprite.X() + playerVelX;
      if (canvas != null) {
        nextX = Math.max(0, Math.min(canvas.Width() - playerSprite.Width(), nextX));
      }
      playerSprite.X(nextX);
    }

    playerVelY += gravity;
    double nextY = playerSprite.Y() + playerVelY;
    if (nextY >= floorY) {
      nextY = floorY;
      playerVelY = 0;
      playerJumping = false;
    }
    playerSprite.Y(nextY);

    if (playerAttacking) {
      playerAttackTimer++;
      applyPlayerPicture("attack");
      if (playerAttackTimer >= playerAttackDuration) {
        playerAttacking = false;
        playerAttackTimer = 0;
        applyPlayerPicture(playerDefending ? "defend" : "idle");
      }
    } else if (playerDefending) {
      applyPlayerPicture("defend");
    } else if (playerVelX != 0 && !playerJumping) {
      applyPlayerPicture("walk");
    } else {
      applyPlayerPicture("idle");
    }
  }

  @SimpleFunction(description = "Vincula el Canvas, piso Y y sprites base")
  public void Initialize(Canvas canvas, int groundY, String moveAsset, String deadAsset, String attackAsset) {
    this.canvas = canvas;
    this.groundY = groundY;
    this.minY = Math.max(40, groundY - 120);
    this.maxY = groundY + 80;
    this.moveAsset = moveAsset;
    this.moveAssetLeft = moveAsset;
    this.moveAssetRight = moveAsset;
    this.idleAsset = moveAsset;
    this.idleAssetLeft = moveAsset;
    this.idleAssetRight = moveAsset;
    this.attackAsset = attackAsset;
    this.attackAssetLeft = attackAsset;
    this.attackAssetRight = attackAsset;
    this.defendAsset = attackAsset;
    this.defendAssetLeft = attackAsset;
    this.defendAssetRight = attackAsset;
    this.deadAsset = deadAsset;
    this.deadAssetLeft = deadAsset;
    this.deadAssetRight = deadAsset;
    ResetWaves();
  }

  @SimpleFunction(description = "Configura limites verticales para movimiento con 4 botones")
  public void SetVerticalBounds(int minY, int maxY) {
    this.minY = Math.min(minY, maxY);
    this.maxY = Math.max(minY, maxY);
  }

  @SimpleFunction(description = "Selecciona dificultad: peaceful, easy, normal, hard, hell")
  public void SetDifficulty(String mode) {
    if (mode == null) return;
    String m = mode.trim().toLowerCase();
    if ("peaceful".equals(m) || "pacifico".equals(m)) {
      applyDifficultyPreset(0);
    } else if ("easy".equals(m) || "facil".equals(m)) {
      applyDifficultyPreset(1);
    } else if ("hard".equals(m) || "dificil".equals(m)) {
      applyDifficultyPreset(3);
    } else if ("hell".equals(m) || "infierno".equals(m)) {
      applyDifficultyPreset(4);
    } else {
      applyDifficultyPreset(2);
    }
  }

  private void applyDifficultyPreset(int level) {
    this.difficulty = level;
    switch (level) {
      case 0:
        enemiesCanAttack = false;
        difficultySpeedMult = 0.65;
        difficultyDamageMult = 0.0;
        difficultyEnemyDefendChance = 0.0;
        difficultySpawnRateMult = 0.7;
        difficultyEnemyHp = 1;
        break;
      case 1:
        enemiesCanAttack = true;
        difficultySpeedMult = 0.85;
        difficultyDamageMult = 0.6;
        difficultyEnemyDefendChance = 0.05;
        difficultySpawnRateMult = 0.85;
        difficultyEnemyHp = 1;
        break;
      case 3:
        enemiesCanAttack = true;
        difficultySpeedMult = 1.25;
        difficultyDamageMult = 1.45;
        difficultyEnemyDefendChance = 0.22;
        difficultySpawnRateMult = 1.2;
        difficultyEnemyHp = 2;
        break;
      case 4:
        enemiesCanAttack = true;
        difficultySpeedMult = 1.55;
        difficultyDamageMult = 2.0;
        difficultyEnemyDefendChance = 0.35;
        difficultySpawnRateMult = 1.45;
        difficultyEnemyHp = 3;
        break;
      default:
        enemiesCanAttack = true;
        difficultySpeedMult = 1.0;
        difficultyDamageMult = 1.0;
        difficultyEnemyDefendChance = 0.10;
        difficultySpawnRateMult = 1.0;
        difficultyEnemyHp = 1;
        break;
    }
  }

  @SimpleFunction(description = "Activa o desactiva defensa del jugador")
  public void SetPlayerDefending(boolean defending) {
    if (playerDead) return;
    if (defending && playerStamina >= 10) {
      if (!this.playerDefending) {
        playSound("player_defend");
      }
      this.playerDefending = true;
      this.playerDefendTimer = 28;
      playerPictureKey = null;
      applyPlayerPicture("defend");
    } else if (!defending) {
      this.playerDefending = false;
      playerPictureKey = null;
      applyPlayerPicture(playerAttacking ? "attack" : "idle");
    }
  }

  @SimpleFunction(description = "Registra la ultima direccion de los 4 botones (dx, dy en -1, 0, 1)")
  public void SetMoveDirection(int dx, int dy) {
    if (dx != 0 || dy != 0) {
      this.lastDirX = dx;
      this.lastDirY = dy;
      if (dx < 0) playerFacingLeft = true;
      else if (dx > 0) playerFacingLeft = false;
    }
  }

  @SimpleFunction(description = "Configura sonidos internos via SoundPool con respaldo MediaPlayer")
  public void LoadSound(String key, String assetFileName) {
    if (key == null || assetFileName == null || assetFileName.trim().isEmpty()) {
      AudioDebug("LoadSound vacio para key=" + key);
      return;
    }
    String clean = assetFileName.trim();
    soundAssets.put(key, clean);

    try {
      AssetFileDescriptor afd = openAssetFd(clean);
      if (afd != null) {
        int id = soundPool.load(afd, 1);
        if (id > 0) {
          soundIds.put(key, id);
        }
        afd.close();
        return;
      }
    } catch (Exception ignored) {
    }

    File outFile = new File(context.getCacheDir(), "sfx_v4_" + clean.replace('/', '_'));
    if (outFile.exists() && outFile.length() == 0) {
      outFile.delete();
    }

    if (!outFile.exists()) {
      InputStream in = openAssetStream(clean);
      if (in == null) {
        AudioDebug("No se encontro asset: " + clean);
        return;
      }
      FileOutputStream out = null;
      try {
        out = new FileOutputStream(outFile);
        byte[] buf = new byte[4096];
        int len;
        while ((len = in.read(buf)) > 0) {
          out.write(buf, 0, len);
        }
        out.flush();
      } catch (Exception e) {
        AudioDebug("Error copiando " + clean + ": " + e.getMessage());
        return;
      } finally {
        try { in.close(); } catch (Exception ignored) {}
        if (out != null) {
          try { out.close(); } catch (Exception ignored) {}
        }
      }
    }

    if (outFile.length() == 0) {
      outFile.delete();
      AudioDebug("Archivo 0 bytes: " + clean);
      return;
    }

    try {
      int id = soundPool.load(outFile.getAbsolutePath(), 1);
      if (id > 0) {
        soundIds.put(key, id);
      } else {
        AudioDebug("SoundPool devolvio id<=0 para " + clean);
      }
    } catch (Exception e) {
      AudioDebug("SoundPool.load fallo en " + clean + ": " + e.getMessage());
    }
  }

  private AssetFileDescriptor openAssetFd(String name) {
    try {
      return context.getAssets().openFd(name);
    } catch (Exception ignored) {
    }
    try {
      File temp = MediaUtil.copyMediaToTempFile(form, name);
      if (temp != null && temp.exists()) {
        ParcelFileDescriptor pfd = ParcelFileDescriptor.open(temp, ParcelFileDescriptor.MODE_READ_ONLY);
        return new AssetFileDescriptor(pfd, 0, AssetFileDescriptor.UNKNOWN_LENGTH);
      }
    } catch (Exception ignored) {
    }
    return null;
  }

  private InputStream openAssetStream(String name) {
    try {
      return context.getAssets().open(name);
    } catch (Exception ignored) {
    }
    try {
      return MediaUtil.openMedia(form, name);
    } catch (Exception ignored) {
      return null;
    }
  }

  @SimpleFunction(description = "Activa/desactiva sonidos y ajusta volumen (0.0 a 1.0)")
  public void SetSoundConfig(boolean enabled, float volume) {
    this.soundEnabled = enabled;
    this.soundVolume = Math.max(0f, Math.min(1f, volume));
  }

  private void playSound(String key) {
    if (!soundEnabled) {
      AudioDebug("Audio desactivado en SetSoundConfig");
      return;
    }
    long now = SystemClock.elapsedRealtime();
    Long prev = lastPlayMs.get(key);
    if (prev != null && (now - prev) < SOUND_MIN_INTERVAL_MS) return;
    lastPlayMs.put(key, now);

    Integer id = soundIds.get(key);
    if (soundPool != null && id != null && id > 0 && loadedSoundIds.contains(id)) {
      int streamId = soundPool.play(id, soundVolume, soundVolume, 1, 0, 1.0f);
      if (streamId > 0) return;
    }

    String asset = soundAssets.get(key);
    if (empty(asset)) {
      AudioDebug("Sin asset registrado para key=" + key);
      return;
    }

    MediaPlayer mp = null;
    try {
      mp = new MediaPlayer();
      mp.setAudioStreamType(AudioManager.STREAM_MUSIC);
      AssetFileDescriptor afd = openAssetFd(asset);
      if (afd != null) {
        mp.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
        afd.close();
      } else {
        File cached = new File(context.getCacheDir(), "sfx_v4_" + asset.replace('/', '_'));
        if (!cached.exists() || cached.length() == 0) {
          AudioDebug("Cache faltante para " + asset);
          mp.release();
          return;
        }
        mp.setDataSource(cached.getAbsolutePath());
      }
      mp.setVolume(soundVolume, soundVolume);
      mp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
        @Override
        public void onCompletion(MediaPlayer player) {
          player.release();
        }
      });
      mp.prepare();
      mp.start();
    } catch (Exception e) {
      if (mp != null) {
        try { mp.release(); } catch (Exception ignored) {}
      }
      AudioDebug("MediaPlayer fallo en " + asset + ": " + e.getMessage());
    }
  }

  @SimpleFunction(description = "Configura aparicion del boss entre enemigos (cada N oleadas y HP base)")
  public void SetBossConfig(int everyWaves, int baseHp, int width, int height) {
    this.bossEveryWaves = Math.max(1, everyWaves);
    this.bossBaseHp = Math.max(2, baseHp);
    this.bossWidth = Math.max(0, width);
    this.bossHeight = Math.max(0, height);
  }

  @SimpleFunction(description = "Configura GIFs del boss")
  public void SetBossAssets(
      String idleLeft, String idleRight,
      String moveLeft, String moveRight,
      String attackLeft, String attackRight,
      String defendLeft, String defendRight,
      String deadLeft, String deadRight
  ) {
    if (!empty(idleLeft)) bossIdleLeft = idleLeft;
    if (!empty(idleRight)) bossIdleRight = idleRight;
    if (!empty(moveLeft)) bossMoveLeft = moveLeft;
    if (!empty(moveRight)) bossMoveRight = moveRight;
    if (!empty(attackLeft)) bossAttackLeft = attackLeft;
    if (!empty(attackRight)) bossAttackRight = attackRight;
    if (!empty(defendLeft)) bossDefendLeft = defendLeft;
    if (!empty(defendRight)) bossDefendRight = defendRight;
    if (!empty(deadLeft)) bossDeadLeft = deadLeft;
    if (!empty(deadRight)) bossDeadRight = deadRight;
  }

  @SimpleFunction(description = "Configura todos los GIFs direccionales de enemigos normales")
  public void SetAllDirectionalAssets(
      String idleLeft, String idleRight,
      String moveLeft, String moveRight,
      String attackLeft, String attackRight,
      String deadLeft, String deadRight
  ) {
    if (!empty(idleLeft)) idleAssetLeft = idleLeft;
    if (!empty(idleRight)) idleAssetRight = idleRight;
    if (!empty(moveLeft)) moveAssetLeft = moveLeft;
    if (!empty(moveRight)) moveAssetRight = moveRight;
    if (!empty(attackLeft)) attackAssetLeft = attackLeft;
    if (!empty(attackRight)) attackAssetRight = attackRight;
    if (!empty(deadLeft)) deadAssetLeft = deadLeft;
    if (!empty(deadRight)) deadAssetRight = deadRight;
  }

  @SimpleFunction(description = "Configura GIFs de defensa para enemigos normales")
  public void SetEnemyDefendAssets(String leftAsset, String rightAsset) {
    if (!empty(leftAsset)) defendAssetLeft = leftAsset;
    if (!empty(rightAsset)) defendAssetRight = rightAsset;
  }

  @SimpleFunction(description = "Configura variacion aleatoria de distancia/tiempo entre spawns")
  public void SetSpawnJitter(int minExtraTicks, int maxExtraTicks) {
    this.minSpawnJitter = Math.max(0, minExtraTicks);
    this.maxSpawnJitter = Math.max(this.minSpawnJitter, maxExtraTicks);
  }

  @SimpleFunction(description = "Ajusta ancho y alto por defecto de enemigos normales")
  public void SetSpriteSize(int width, int height) {
    this.spriteWidth = Math.max(0, width);
    this.spriteHeight = Math.max(0, height);
  }

  @SimpleFunction(description = "Configura velocidades, rangos y tiempos del ciclo")
  public void SetCombatConfig(
      double baseSpeed,
      double waveSpeedStep,
      int hitRange,
      int attackRange,
      int spawnInterval,
      int deadDuration,
      int maxWaveEnemies
  ) {
    this.baseSpeed = baseSpeed;
    this.waveSpeedStep = waveSpeedStep;
    this.hitRange = hitRange;
    this.attackRange = attackRange;
    this.spawnInterval = Math.max(1, spawnInterval);
    this.deadDuration = Math.max(1, deadDuration);
    this.maxWaveEnemies = Math.max(1, maxWaveEnemies);
  }

  @SimpleFunction(description = "Configura cooldown entre ataques enemigos")
  public void SetAttackCooldown(int ticks) {
    this.attackCooldownMax = Math.max(1, ticks);
  }

  @SimpleFunction(description = "Fuerza el proximo spawn: 0=izquierda, 1=derecha, -1=automatico")
  public void SetNextSpawnSide(int side) {
    this.forcedSide = (side == 0 || side == 1) ? side : -1;
  }

  @SimpleFunction(description = "Alterna estrictamente entre izquierda y derecha")
  public void SetAlternateSides(boolean alternate) {
    this.alternateSides = alternate;
  }

  @SimpleFunction(description = "Probabilidad (0-100) de spawn por izquierda sin alternar")
  public void SetSpawnSideChance(int leftPercent) {
    this.leftChancePercent = Math.max(0, Math.min(100, leftPercent));
  }

  @SimpleFunction(description = "Reinicia oleadas y estado del jugador")
  public void ResetWaves() {
    for (EntitySlot e : entities) {
      e.sprite.Visible(false);
    }
    entities.clear();
    wave = 1;
    pendingSpawn = 3;
    spawnCooldown = 0;
    bossSpawnedThisWave = false;
    bossSpawnAtRemaining = 1;
    spawnFromLeftNext = false;
    forcedSide = -1;
    playerAttackCooldown = 0;
    ResetPlayer();
    WaveStarted(wave, pendingSpawn);
    playSound("wave_start");
  }

  @SimpleFunction(description = "Tick principal recomendado: controla jugador (si esta vinculado) y oleadas")
  public void Tick(boolean gameOver) {
    updatePlayer(gameOver);
    if (canvas == null || gameOver || playerDead) return;

    int px = playerSprite != null ? (int) playerSprite.X() : 0;
    int py = playerSprite != null ? (int) playerSprite.Y() : groundY;
    runWavesTick(px, py, playerAttacking);
  }

  @SimpleFunction(description = "Compatibilidad: ejecuta un tick pasando coordenadas manuales")
  public void Update(int playerX, int playerY, boolean playerAttacking, boolean gameOver, boolean playerDead) {
    if (playerDead && !this.playerDead) {
      KillPlayer();
    }
    updatePlayer(gameOver);
    if (canvas == null || gameOver || this.playerDead) return;
    runWavesTick(playerX, playerY, playerAttacking || this.playerAttacking);
  }

  private void runWavesTick(int playerX, int playerY, boolean activeAttack) {
    if (playerDefending) {
      playerDefendTimer--;
      playerStamina = Math.max(0, playerStamina - 1);
      if (playerDefendTimer <= 0 || playerStamina <= 0) {
        playerDefending = false;
      }
    } else {
      playerStamina = Math.min(playerMaxStamina, playerStamina + 1);
    }

    if (activeAttack && playerAttackCooldown == 0) {
      playerAttackCooldown = 12;
      playSound("player_attack");
    } else if (playerAttackCooldown > 0) {
      playerAttackCooldown--;
    }

    if (pendingSpawn > 0) {
      spawnCooldown++;
      int effectiveInterval = Math.max(8, (int) (spawnInterval / difficultySpawnRateMult));
      if (spawnCooldown >= effectiveInterval) {
        spawnCooldown = -randomJitter();
        boolean shouldSpawnBoss = !bossSpawnedThisWave
            && (wave % bossEveryWaves == 0)
            && pendingSpawn <= bossSpawnAtRemaining;
        spawnEntity(shouldSpawnBoss);
        if (shouldSpawnBoss) {
          bossSpawnedThisWave = true;
          EntitySlot last = entities.get(entities.size() - 1);
          BossSpawned(wave, (int) last.sprite.X(), (int) last.sprite.Y());
          playSound("boss_spawn");
        }
        pendingSpawn--;
      }
    }

    int alive = 0;
    for (int i = 0; i < entities.size(); i++) {
      EntitySlot e = entities.get(i);
      if (!e.sprite.Visible()) continue;

      if (!e.dead) {
        double ex = e.sprite.X();
        int ew = Math.max(50, e.isBoss ? bossWidth : spriteWidth);
        if (ex < -ew - 30 || ex > canvas.Width() + 30) {
          recycleSlot(e);
          continue;
        }

        alive++;
        if (e.attackCooldown > 0) e.attackCooldown--;
        if (e.defendCooldown > 0) e.defendCooldown--;
        if (e.hitFlashTimer > 0) e.hitFlashTimer--;

        if (activeAttack
            && e.hitFlashTimer == 0
            && Math.abs(playerX - e.sprite.X()) < hitRange + (e.isBoss ? 24 : 0)
            && Math.abs(playerY - e.sprite.Y()) < hitRange + (e.isBoss ? 24 : 0)) {
          e.hitFlashTimer = 10;

          boolean enemyBlocks = e.defending || (e.defendCooldown == 0 && rng.nextDouble() < difficultyEnemyDefendChance);
          if (enemyBlocks && !e.isBoss) {
            e.defending = true;
            e.defendTimer = 12;
            e.defendCooldown = 120;
            applyStatePicture(e, "defend");
            playSound("enemy_defend");
            EnemyDefended(i + 1, (int) e.sprite.X(), (int) e.sprite.Y());
          } else {
            int dmg = (enemyBlocks && e.isBoss) ? 1 : 2;
            if (enemyBlocks) {
              playSound("enemy_defend");
              EnemyDefended(i + 1, (int) e.sprite.X(), (int) e.sprite.Y());
            }
            e.hp -= dmg;
            playSound("enemy_hit");
            if (e.hp <= 0) {
              e.hp = 0;
              e.dead = true;
              e.deadTimer = 0;
              e.velX = 0;
              e.velY = 0;
              e.attacking = false;
              e.defending = false;
              e.hitFlashTimer = 0;
              applyStatePicture(e, "dead");
              playSound("enemy_die");
              EnemyDied(i + 1, (int) e.sprite.X(), (int) e.sprite.Y());
              continue;
            }
          }
        }

        if (e.defending) {
          e.defendTimer--;
          applyStatePicture(e, "defend");
          if (e.defendTimer <= 0) {
            e.defending = false;
          }
          continue;
        }

        double dx = playerX - e.sprite.X();
        double dy = playerY - e.sprite.Y();
        int effectiveAttackRange = attackRange + (e.isBoss ? 20 : 0);
        boolean inAttackRange = Math.abs(dx) < effectiveAttackRange && Math.abs(dy) < effectiveAttackRange;

        if (inAttackRange && enemiesCanAttack) {
          boolean nextFacingRight = dx >= 0;
          if (!e.attacking || nextFacingRight != e.facingRight) {
            e.attacking = true;
            e.facingRight = nextFacingRight;
            applyStatePicture(e, "attack");
          }
          if (e.attackCooldown == 0) {
            e.attackCooldown = e.isBoss ? Math.max(16, attackCooldownMax - 10) : attackCooldownMax;
            if (playerDefending) {
              playerStamina = Math.max(0, playerStamina - 18);
              playSound("player_block");
              PlayerBlocked(i + 1, (int) e.sprite.X(), (int) e.sprite.Y());
            } else {
              int damage = Math.max(1, (int) Math.round((e.isBoss ? 2 : 1) * difficultyDamageMult));
              PlayerHit(i + 1, (int) e.sprite.X(), (int) e.sprite.Y(), damage);
            }
          }
        } else {
          boolean nextFacingRight = e.velX >= 0;
          if (e.attacking || nextFacingRight != e.facingRight) {
            e.attacking = false;
            e.facingRight = nextFacingRight;
            applyStatePicture(e, "move");
          }
          e.idleTimer++;
          if (e.idleTimer % 95 == 0 && rng.nextInt(100) < 20) {
            applyStatePicture(e, "idle");
          } else if (e.idleTimer % 95 == 25) {
            applyStatePicture(e, "move");
          }
          e.sprite.X(e.sprite.X() + e.velX);
          e.sprite.Y(groundY);
        }
      } else {
        e.deadTimer++;
        if (e.deadTimer >= (e.isBoss ? deadDuration + 25 : deadDuration)) {
          recycleSlot(e);
        }
      }
    }

    if (pendingSpawn == 0 && alive == 0) {
      wave++;
      pendingSpawn = Math.min(maxWaveEnemies, 2 + wave);
      bossSpawnedThisWave = false;
      bossSpawnAtRemaining = Math.max(1, pendingSpawn / 2);
      spawnCooldown = 20;
      WaveStarted(wave, pendingSpawn);
      playSound("wave_start");
    }
  }

  private int randomJitter() {
    if (maxSpawnJitter <= minSpawnJitter) return minSpawnJitter;
    return minSpawnJitter + rng.nextInt(maxSpawnJitter - minSpawnJitter + 1);
  }

  private void recycleSlot(EntitySlot slot) {
    slot.sprite.Visible(false);
    slot.isBoss = false;
    slot.hp = 1;
    slot.maxHp = 1;
    slot.dead = false;
    slot.deadTimer = 0;
    slot.attacking = false;
    slot.defending = false;
    slot.defendTimer = 0;
    slot.attackCooldown = 0;
    slot.hitFlashTimer = 0;
    slot.idleTimer = 0;
    slot.currentPictureKey = null;
  }

  private void spawnEntity(boolean asBoss) {
    EntitySlot slot = null;
    for (EntitySlot e : entities) {
      if (!e.sprite.Visible() && !e.dead) {
        slot = e;
        break;
      }
    }
    if (slot == null) {
      slot = new EntitySlot();
      slot.sprite = new ImageSprite(canvas);
      entities.add(slot);
    }

    recycleSlot(slot);
    slot.isBoss = asBoss;
    slot.maxHp = asBoss ? bossBaseHp + wave : difficultyEnemyHp;
    slot.hp = slot.maxHp;
    slot.sprite.Visible(true);

    boolean fromLeft;
    if (forcedSide == 0) {
      fromLeft = true;
      forcedSide = -1;
    } else if (forcedSide == 1) {
      fromLeft = false;
      forcedSide = -1;
    } else if (alternateSides) {
      fromLeft = spawnFromLeftNext;
      spawnFromLeftNext = !spawnFromLeftNext;
    } else {
      fromLeft = rng.nextInt(100) < leftChancePercent;
    }

    double speedJitter = 0.8 + (rng.nextDouble() * 0.5);
    double speed = (baseSpeed + (wave * waveSpeedStep)) * difficultySpeedMult * speedJitter;
    if (asBoss) speed *= 0.72;

    slot.facingRight = fromLeft;
    slot.sprite.Y(groundY);
    slot.velY = 0;

    if (fromLeft) {
      slot.sprite.X(-Math.max(60, asBoss ? bossWidth : spriteWidth));
      slot.velX = speed;
    } else {
      slot.sprite.X(canvas.Width());
      slot.velX = -speed;
    }

    applyStatePicture(slot, "move");
  }

  private String pickAsset(EntitySlot slot, String state) {
    boolean r = slot.facingRight;
    if (slot.isBoss) {
      if ("idle".equals(state)) return fallback(r ? bossIdleRight : bossIdleLeft, moveAsset);
      if ("attack".equals(state)) return fallback(r ? bossAttackRight : bossAttackLeft, moveAsset);
      if ("defend".equals(state)) return fallback(r ? bossDefendRight : bossDefendLeft, moveAsset);
      if ("dead".equals(state)) return fallback(r ? bossDeadRight : bossDeadLeft, moveAsset);
      return fallback(r ? bossMoveRight : bossMoveLeft, moveAsset);
    }
    if ("idle".equals(state)) return fallback(r ? idleAssetRight : idleAssetLeft, idleAsset);
    if ("attack".equals(state)) return fallback(r ? attackAssetRight : attackAssetLeft, attackAsset);
    if ("defend".equals(state)) return fallback(r ? defendAssetRight : defendAssetLeft, defendAsset);
    if ("dead".equals(state)) return fallback(r ? deadAssetRight : deadAssetLeft, deadAsset);
    return fallback(r ? moveAssetRight : moveAssetLeft, moveAsset);
  }

  private void applyStatePicture(EntitySlot slot, String state) {
    String asset = pickAsset(slot, state);
    if (empty(asset)) return;
    String key = (slot.isBoss ? "B:" : "E:") + state + ":" + (slot.facingRight ? "R" : "L") + ":" + asset;
    if (!key.equals(slot.currentPictureKey)) {
      slot.currentPictureKey = key;
      slot.sprite.Picture(asset);
      int w = slot.isBoss ? bossWidth : spriteWidth;
      int h = slot.isBoss ? bossHeight : spriteHeight;
      if (w > 0) slot.sprite.Width(w);
      if (h > 0) slot.sprite.Height(h);
    }
  }

  private boolean empty(String s) {
    return s == null || s.isEmpty();
  }

  private String fallback(String primary, String alt) {
    return !empty(primary) ? primary : (!empty(alt) ? alt : moveAsset);
  }

  @SimpleEvent(description = "Muestra el estado o error al cargar/reproducir audio")
  public void AudioDebug(String message) {
    EventDispatcher.dispatchEvent(this, "AudioDebug", message);
  }

  @SimpleEvent(description = "Se dispara al terminar la animacion de muerte del jugador")
  public void PlayerDeathFinished() {
    EventDispatcher.dispatchEvent(this, "PlayerDeathFinished");
  }

  @SimpleEvent(description = "Se dispara al iniciar una oleada")
  public void WaveStarted(int waveNumber, int totalEnemies) {
    EventDispatcher.dispatchEvent(this, "WaveStarted", waveNumber, totalEnemies);
  }

  @SimpleEvent(description = "Se dispara cuando aparece el boss entre los enemigos")
  public void BossSpawned(int waveNumber, int x, int y) {
    EventDispatcher.dispatchEvent(this, "BossSpawned", waveNumber, x, y);
  }

  @SimpleEvent(description = "Se dispara cuando un enemigo bloquea el ataque")
  public void EnemyDefended(int index, int x, int y) {
    EventDispatcher.dispatchEvent(this, "EnemyDefended", index, x, y);
  }

  @SimpleEvent(description = "Se dispara al eliminar un enemigo o boss")
  public void EnemyDied(int index, int x, int y) {
    EventDispatcher.dispatchEvent(this, "EnemyDied", index, x, y);
  }

  @SimpleEvent(description = "Se dispara cuando el jugador bloquea un ataque")
  public void PlayerBlocked(int index, int x, int y) {
    EventDispatcher.dispatchEvent(this, "PlayerBlocked", index, x, y);
  }

  @SimpleEvent(description = "Se dispara cuando un enemigo golpea al jugador")
  public void PlayerHit(int index, int x, int y, int damage) {
    EventDispatcher.dispatchEvent(this, "PlayerHit", index, x, y, damage);
  }
}
