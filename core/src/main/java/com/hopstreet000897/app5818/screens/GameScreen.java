package com.hopstreet000897.app5818.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.hopstreet000897.app5818.Constants;
import com.hopstreet000897.app5818.MainGame;
import com.hopstreet000897.app5818.UiFactory;

public class GameScreen implements Screen {

    // ── Lane types ───────────────────────────────────────────────────────────
    private static final int LANE_GRASS = 0;
    private static final int LANE_ROAD  = 1;
    private static final int LANE_RIVER = 2;
    private static final int LANE_TRAIN = 3;

    private static final int  GRID_COLS     = 6;   // 480 / 80 = 6 tiles wide
    private static final int  LANES_AHEAD   = 24;  // keep this many lanes generated above player
    private static final int  LANES_BEHIND  = 4;   // keep this many behind (for camera)
    private static final float COIN_SIZE    = 30f;
    private static final float PLAYER_DRAW_SIZE = 56f;
    private static final float OBS_H        = 56f; // obstacle draw height

    // ── Inner classes ─────────────────────────────────────────────────────────
    static class Lane {
        int     type;
        int     gridY;          // row index (0 = start)
        float   worldY;         // world Y of bottom of this lane
        float   scrollSpeed;    // world units / sec
        boolean goRight;
        Array<ObstacleObj> obstacles = new Array<>();
        Array<CoinObj>     coins     = new Array<>();
    }

    static class ObstacleObj {
        float x;       // world X (left edge)
        float width;
        Rectangle rect = new Rectangle();
    }

    static class CoinObj {
        float   x, y;
        boolean collected;
        Rectangle rect = new Rectangle();
    }

    // ── Fields ────────────────────────────────────────────────────────────────
    private final MainGame game;

    // Cameras / viewports
    private OrthographicCamera worldCam;
    private OrthographicCamera hudCam;
    private StretchViewport    worldVp;
    private StretchViewport    hudVp;
    private Stage              hudStage;

    // Rendering

    // Textures (loaded from AssetManager)
    private Texture playerTex;
    private Texture grassTex;
    private Texture roadTex;
    private Texture waterTex;  // reuse land as water tint
    private Texture obsTex0;   // zone 0 obstacle
    private Texture obsTex1;   // zone 1 obstacle
    private Texture obsTex2;   // zone 2 obstacle
    private Texture obsTex3;   // zone 3 obstacle
    private Texture coinTex;
    private Texture bgTex;

    // Player state
    private float   playerWorldX;
    private float   playerWorldY;
    private int     playerGridX;
    private int     playerGridY;
    private int     highestGridY;
    private boolean hopping;
    private float   hopTimer;
    private float   hopFromX, hopFromY, hopToX, hopToY;
    private float   invincibleTimer;
    private boolean facingRight;

    // Game state
    private int     score;
    private int     lives;
    private int     coinsCollected;
    private int     currentZone;
    private int     tilesThisZone;
    private boolean gameOver;
    private boolean transitioning;

    // Power-ups
    private boolean shieldActive;
    private float   shieldTimer;
    private boolean magnetActive;
    private float   magnetTimer;
    private boolean doubleScore;

    // Lanes
    private Array<Lane> lanes;
    private int         nextLaneGridY;

    // HUD refs
    private Label scoreLabel;
    private Label livesLabel;
    private Label zoneLabel;

    // Touch / swipe
    private float touchDownX, touchDownY;
    private boolean touchDown;

    // Random seed for lane generation
    private long rngSeed = 42;

    // ── Constructor ───────────────────────────────────────────────────────────

    public GameScreen(MainGame game) {
        this.game = game;
        initCameras();
        loadAssets();
        initState();
        buildHud();
        registerInput();
        game.playMusic("sounds/music/music_gameplay.ogg");
    }

    // ── Initialisation ────────────────────────────────────────────────────────

    private void initCameras() {
        worldCam = new OrthographicCamera();
        worldVp  = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, worldCam);
        hudCam   = new OrthographicCamera();
        hudVp    = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, hudCam);
        hudStage = new Stage(hudVp, game.batch);
    }

    private void loadAssets() {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int skin = prefs.getInteger(Constants.PREF_SKIN, 0);
        String[] skinPaths = {
            "sprites/character/Basic-Charakter-Spritesheet.png",
            "sprites/character/Free-Chicken-Sprites.png",
            "sprites/character/Free-Cow-Sprites.png"
        };
        String[] obsPaths = {
            "sprites/tileset/decor_1.png",
            "sprites/tileset/decor_5.png",
            "sprites/tileset/decor_10.png",
            "sprites/tileset/decor_15.png"
        };
        String[] needed = {
            skinPaths[skin],
            "sprites/tileset/land_1.png",
            "sprites/tileset/road_1.png",
            obsPaths[0], obsPaths[1], obsPaths[2], obsPaths[3],
            "backgrounds/game/1.png"
        };
        for (String p : needed) {
            if (!game.manager.isLoaded(p)) game.manager.load(p, Texture.class);
        }
        game.manager.finishLoading();

        playerTex = game.manager.get(skinPaths[skin], Texture.class);
        grassTex  = game.manager.get("sprites/tileset/land_1.png",  Texture.class);
        roadTex   = game.manager.get("sprites/tileset/road_1.png",  Texture.class);
        waterTex  = grassTex; // reuse — will be tinted blue
        obsTex0   = game.manager.get(obsPaths[0], Texture.class);
        obsTex1   = game.manager.get(obsPaths[1], Texture.class);
        obsTex2   = game.manager.get(obsPaths[2], Texture.class);
        obsTex3   = game.manager.get(obsPaths[3], Texture.class);
        coinTex   = game.manager.get("ui/buttons/star.png", Texture.class);
        bgTex     = game.manager.get("backgrounds/game/1.png",      Texture.class);
    }

    private void initState() {
        lives          = Constants.LIVES_START;
        score          = 0;
        coinsCollected = 0;
        currentZone    = 0;
        tilesThisZone  = 0;
        gameOver       = false;
        transitioning  = false;
        hopping        = false;
        invincibleTimer = 0f;
        facingRight     = true;

        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        game.musicEnabled    = prefs.getBoolean(Constants.PREF_MUSIC,     true);
        game.sfxEnabled      = prefs.getBoolean(Constants.PREF_SFX,       true);
        game.vibrationEnabled = prefs.getBoolean(Constants.PREF_VIBRATION, true);

        // Consume power-ups purchased in shop
        shieldActive = prefs.getBoolean(Constants.PREF_SHIELD_OWNED, false);
        shieldTimer  = shieldActive ? Constants.POWERUP_SHIELD_DURATION : 0f;
        magnetActive = prefs.getBoolean(Constants.PREF_MAGNET_OWNED,  false);
        magnetTimer  = magnetActive ? Constants.POWERUP_MAGNET_DURATION : 0f;
        doubleScore  = prefs.getBoolean(Constants.PREF_2X_OWNED,      false);
        prefs.putBoolean(Constants.PREF_SHIELD_OWNED, false);
        prefs.putBoolean(Constants.PREF_MAGNET_OWNED,  false);
        prefs.putBoolean(Constants.PREF_2X_OWNED,      false);
        prefs.flush();

        // Player start: center column, row 1 (row 0 is the very first safe lane)
        playerGridX  = GRID_COLS / 2;
        playerGridY  = 1;
        highestGridY = 1;
        playerWorldX = playerGridX * Constants.TILE_SIZE;
        playerWorldY = playerGridY * Constants.LANE_HEIGHT;

        // Camera
        worldCam.position.set(Constants.WORLD_WIDTH / 2f,
                playerWorldY + Constants.WORLD_HEIGHT / 3f, 0);
        worldCam.update();

        // Generate lanes
        lanes        = new Array<>();
        nextLaneGridY = 0;
        // Always start with safe grass
        for (int i = 0; i < 3; i++) addGrassLane();
        // Fill buffer ahead
        while (nextLaneGridY < playerGridY + LANES_AHEAD) addNextLane();
    }

    // ── Lane generation ───────────────────────────────────────────────────────

    private long nextRand() {
        rngSeed = rngSeed * 6364136223846793005L + 1442695040888963407L;
        return rngSeed;
    }
    private int randInt(int bound) { return (int) (Math.abs(nextRand()) % bound); }
    private float randFloat()      { return Math.abs(nextRand()) / (float) Long.MAX_VALUE; }

    private void addGrassLane() {
        Lane l = new Lane();
        l.type   = LANE_GRASS;
        l.gridY  = nextLaneGridY++;
        l.worldY = l.gridY * Constants.LANE_HEIGHT;
        // 0-2 coins per grass lane
        int coinCount = randInt(3);
        for (int c = 0; c < coinCount; c++) {
            CoinObj coin = new CoinObj();
            coin.x = randInt(GRID_COLS) * Constants.TILE_SIZE + (Constants.TILE_SIZE - COIN_SIZE) / 2f;
            coin.y = l.worldY + (Constants.LANE_HEIGHT - COIN_SIZE) / 2f;
            coin.rect.set(coin.x, coin.y, COIN_SIZE, COIN_SIZE);
            l.coins.add(coin);
        }
        lanes.add(l);
    }

    private void addRoadLane() {
        Lane l = new Lane();
        l.type       = LANE_ROAD;
        l.gridY      = nextLaneGridY++;
        l.worldY     = l.gridY * Constants.LANE_HEIGHT;
        l.goRight    = (nextRand() & 1) == 0;
        float zoneBonus = currentZone * Constants.SCROLL_SPEED_INC * 10f;
        l.scrollSpeed = Constants.SCROLL_SPEED_BASE + zoneBonus + randFloat() * 40f;

        // 2-4 obstacles
        int count = 2 + randInt(3);
        float spacing = (GRID_COLS * Constants.TILE_SIZE + 200f) / count;
        for (int i = 0; i < count; i++) {
            ObstacleObj obs = new ObstacleObj();
            obs.width = Constants.TILE_SIZE + randFloat() * Constants.TILE_SIZE;
            obs.x = i * spacing + randFloat() * 20f;
            obs.rect.set(obs.x + 4f, l.worldY + 4f, obs.width - 8f, OBS_H - 8f);
            l.obstacles.add(obs);
        }
        lanes.add(l);
    }

    private void addRiverLane() {
        Lane l = new Lane();
        l.type       = LANE_RIVER;
        l.gridY      = nextLaneGridY++;
        l.worldY     = l.gridY * Constants.LANE_HEIGHT;
        l.goRight    = (nextRand() & 1) == 0;
        l.scrollSpeed = 50f + currentZone * 8f + randFloat() * 30f;

        // 3-5 logs (safe platforms, player must be on them)
        int count = 3 + randInt(3);
        float spacing = (GRID_COLS * Constants.TILE_SIZE + 300f) / count;
        for (int i = 0; i < count; i++) {
            ObstacleObj log = new ObstacleObj();
            log.width = Constants.TILE_SIZE * 1.5f + randFloat() * Constants.TILE_SIZE;
            log.x     = i * spacing + randFloat() * 30f;
            log.rect.set(log.x + 4f, l.worldY + 4f, log.width - 8f, OBS_H - 8f);
            l.obstacles.add(log);
        }
        lanes.add(l);
    }

    private void addTrainLane() {
        Lane l = new Lane();
        l.type       = LANE_TRAIN;
        l.gridY      = nextLaneGridY++;
        l.worldY     = l.gridY * Constants.LANE_HEIGHT;
        l.goRight    = (nextRand() & 1) == 0;
        l.scrollSpeed = 220f + currentZone * 30f;

        // 1-2 trains (very wide)
        int count = 1 + randInt(2);
        float spacing = GRID_COLS * Constants.TILE_SIZE * 1.5f / count;
        for (int i = 0; i < count; i++) {
            ObstacleObj train = new ObstacleObj();
            train.width = Constants.TILE_SIZE * 3f;
            train.x     = i * spacing;
            train.rect.set(train.x + 2f, l.worldY + 2f, train.width - 4f, OBS_H - 4f);
            l.obstacles.add(train);
        }
        lanes.add(l);
    }

    private void addNextLane() {
        // Pattern based on zone
        int row = nextLaneGridY;
        // Safe grass every ~5 lanes
        int mod = row % 5;
        if (mod == 0 || mod == 4) {
            addGrassLane();
            return;
        }
        // Choose hazard type by zone
        int type;
        switch (currentZone) {
            case 0: type = LANE_ROAD; break;
            case 1: type = (mod == 1 || mod == 2) ? LANE_ROAD : LANE_ROAD; break;
            case 2: type = (mod == 2) ? LANE_RIVER : LANE_ROAD; break;
            case 3: type = (mod == 1 || mod == 3) ? LANE_TRAIN : LANE_ROAD; break;
            default: type = LANE_ROAD; break;
        }
        if (type == LANE_ROAD)  addRoadLane();
        else if (type == LANE_RIVER) addRiverLane();
        else addTrainLane();
    }

    // ── HUD ───────────────────────────────────────────────────────────────────

    private void buildHud() {
        TextButton.TextButtonStyle roundStyle = UiFactory.makeRoundStyle(game.manager, game.fontSmall);

        // Score (center top, top-Y=18, h=44 → libgdxY=792)
        Label.LabelStyle scoreStyle = new Label.LabelStyle(game.fontBody, Color.valueOf(Constants.COLOR_ELECTRIC_LIME));
        scoreLabel = new Label("0", scoreStyle);
        scoreLabel.setSize(200f, 44f);
        scoreLabel.setPosition((Constants.WORLD_WIDTH - 200f) / 2f, 792f);
        scoreLabel.setAlignment(Align.center);
        hudStage.addActor(scoreLabel);

        // Zone badge (top-Y=18, x=left@16 → libgdxY=792)
        Label.LabelStyle zoneStyle = new Label.LabelStyle(game.fontSmall, Color.valueOf(Constants.COLOR_PRIMARY));
        zoneLabel = new Label("ZONE 1", zoneStyle);
        zoneLabel.setSize(110f, 44f);
        zoneLabel.setPosition(16f, 792f);
        zoneLabel.setAlignment(Align.left);
        hudStage.addActor(zoneLabel);

        // Lives row (top-Y=18, x=right@16 → libgdxY=792)
        Label.LabelStyle livesStyle = new Label.LabelStyle(game.fontSmall, Color.valueOf(Constants.COLOR_DANGER_CRIMSON));
        livesLabel = new Label("♥ ♥ ♥", livesStyle);
        livesLabel.setSize(130f, 44f);
        livesLabel.setPosition(Constants.WORLD_WIDTH - 146f, 792f);
        livesLabel.setAlignment(Align.right);
        hudStage.addActor(livesLabel);

        // Pause button (top-Y=790, h=44 → libgdxY=20, x=right@20 → x=408)
        TextButton pauseBtn = UiFactory.makeButton("II", roundStyle, 52f, 44f);
        pauseBtn.setPosition(408f, 20f);
        pauseBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        pauseBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        pauseBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                if (!gameOver) game.setScreen(new PauseScreen(game, GameScreen.this));
            }
        });
        hudStage.addActor(pauseBtn);
    }

    private void updateHud() {
        scoreLabel.setText(String.valueOf(score));
        zoneLabel.setText("ZONE " + (currentZone + 1));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lives; i++) sb.append('\u2665').append(' ');
        livesLabel.setText(sb.toString().trim());
    }

    // ── Input ─────────────────────────────────────────────────────────────────

    private void registerInput() {
        Gdx.input.setInputProcessor(new InputMultiplexer(hudStage, new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                touchDownX = screenX;
                touchDownY = screenY;
                touchDown  = true;
                return true;
            }
            @Override
            public boolean touchUp(int screenX, int screenY, int pointer, int button) {
                if (!touchDown) return false;
                touchDown = false;
                if (gameOver) return false;
                float dx = screenX - touchDownX;
                float dy = screenY - touchDownY; // screen Y: up is negative
                float dist = (float) Math.sqrt(dx * dx + dy * dy);
                if (dist < 20f) {
                    // Tap = hop forward
                    tryHop(0, 1);
                } else {
                    // Swipe
                    if (Math.abs(dx) > Math.abs(dy)) {
                        if (dx > 0) tryHop(1, 0); else tryHop(-1, 0);
                    } else {
                        if (dy < 0) tryHop(0, 1); else tryHop(0, -1);
                    }
                }
                return true;
            }
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK) {
                    game.setScreen(new MainMenuScreen(game));
                    return true;
                }
                if (!gameOver && !hopping) {
                    if (keycode == Input.Keys.UP)    tryHop(0,  1);
                    if (keycode == Input.Keys.DOWN)  tryHop(0, -1);
                    if (keycode == Input.Keys.LEFT)  tryHop(-1, 0);
                    if (keycode == Input.Keys.RIGHT) tryHop(1,  0);
                }
                return false;
            }
        }));
    }

    private void tryHop(int dCol, int dRow) {
        if (hopping || gameOver || transitioning) return;
        int newCol = playerGridX + dCol;
        int newRow = playerGridY + dRow;
        if (newCol < 0 || newCol >= GRID_COLS) return;
        if (newRow < 0) return; // can't go below start

        hopFromX = playerWorldX;
        hopFromY = playerWorldY;
        hopToX   = newCol * Constants.TILE_SIZE;
        hopToY   = newRow * Constants.LANE_HEIGHT;
        playerGridX = newCol;
        playerGridY = newRow;
        hopping   = true;
        hopTimer  = 0f;
        if (dCol > 0) facingRight = true;
        else if (dCol < 0) facingRight = false;

        if (game.sfxEnabled) game.manager.get("sounds/sfx/sfx_jump.ogg", Sound.class).play(0.6f);

        // Update score if moving forward
        if (dRow > 0 && playerGridY > highestGridY) {
            highestGridY = playerGridY;
            int addScore = Constants.SCORE_PER_TILE * (doubleScore ? Constants.SCORE_MULTIPLIER_2X : 1);
            score += addScore;
            tilesThisZone++;

            // Ensure lanes are generated ahead
            while (nextLaneGridY < playerGridY + LANES_AHEAD) addNextLane();

            // Prune lanes far behind
            while (lanes.size > 0 && lanes.first().gridY < playerGridY - LANES_BEHIND) {
                lanes.removeIndex(0);
            }

            // Zone transition?
            if (tilesThisZone >= Constants.TILES_PER_ZONE && currentZone < Constants.ZONE_COUNT - 1) {
                tilesThisZone = 0;
                currentZone++;
                transitioning = true;
            }
        }
    }

    // ── Update ────────────────────────────────────────────────────────────────

    private void update(float delta) {
        if (gameOver || transitioning) return;

        // Power-up timers
        if (shieldActive) {
            shieldTimer -= delta;
            if (shieldTimer <= 0) shieldActive = false;
        }
        if (magnetActive) {
            magnetTimer -= delta;
            if (magnetTimer <= 0) magnetActive = false;
        }

        invincibleTimer -= delta;

        // Move obstacles
        for (Lane lane : lanes) {
            if (lane.type == LANE_GRASS) continue;
            float move = lane.scrollSpeed * delta * (lane.goRight ? 1 : -1);
            float worldW = GRID_COLS * Constants.TILE_SIZE;
            for (ObstacleObj obs : lane.obstacles) {
                obs.x += move;
                // Wrap around
                if (lane.goRight && obs.x > worldW + 100f) obs.x = -obs.width - 100f;
                if (!lane.goRight && obs.x < -obs.width - 100f) obs.x = worldW + 100f;
                obs.rect.set(obs.x + 4f, lane.worldY + 4f, obs.width - 8f, OBS_H - 8f);
            }
        }

        // Hop animation
        if (hopping) {
            hopTimer += delta;
            float t = Math.min(hopTimer / Constants.HOP_DURATION, 1f);
            playerWorldX = MathUtils.lerp(hopFromX, hopToX, t);
            playerWorldY = MathUtils.lerp(hopFromY, hopToY, t);
            if (t >= 1f) {
                playerWorldX = hopToX;
                playerWorldY = hopToY;
                hopping = false;
                onLanded();
            }
        }

        // Magnet: auto-collect nearby coins
        if (magnetActive) {
            for (Lane lane : lanes) {
                for (CoinObj coin : lane.coins) {
                    if (!coin.collected) {
                        float ddx = (playerWorldX + PLAYER_DRAW_SIZE / 2f) - (coin.x + COIN_SIZE / 2f);
                        float ddy = (playerWorldY + PLAYER_DRAW_SIZE / 2f) - (coin.y + COIN_SIZE / 2f);
                        float dist = (float) Math.sqrt(ddx * ddx + ddy * ddy);
                        if (dist <= Constants.COIN_COLLECT_RADIUS * 2f) {
                            collectCoin(coin);
                        }
                    }
                }
            }
        }

        // Camera follow
        float targetY = playerWorldY + Constants.WORLD_HEIGHT / 3f;
        worldCam.position.y = MathUtils.lerp(worldCam.position.y, targetY, 8f * delta);
        worldCam.update();

        updateHud();
    }

    private void onLanded() {
        // Find the lane the player is on
        Lane currentLane = getLaneAt(playerGridY);
        if (currentLane == null) return;

        Rectangle playerRect = new Rectangle(
                playerWorldX + 8f, playerWorldY + 8f,
                PLAYER_DRAW_SIZE - 16f, PLAYER_DRAW_SIZE - 16f);

        if (currentLane.type == LANE_RIVER) {
            // Player must be on a log to survive
            boolean onLog = false;
            for (ObstacleObj log : currentLane.obstacles) {
                if (log.rect.overlaps(playerRect)) { onLog = true; break; }
            }
            if (!onLog) {
                hitPlayer();
                return;
            }
        }

        // Check collision with road / train obstacles
        if (currentLane.type == LANE_ROAD || currentLane.type == LANE_TRAIN) {
            for (ObstacleObj obs : currentLane.obstacles) {
                if (obs.rect.overlaps(playerRect)) {
                    hitPlayer();
                    return;
                }
            }
        }

        // Collect coins in grass lanes
        if (currentLane.type == LANE_GRASS) {
            for (CoinObj coin : currentLane.coins) {
                if (!coin.collected && coin.rect.overlaps(playerRect)) {
                    collectCoin(coin);
                }
            }
        }

        // Zone transition — show screen after landing safely
        if (transitioning) {
            game.setScreen(new ZoneTransitionScreen(game, currentZone, GameScreen.this));
        }
    }

    private void checkContinuousCollision() {
        if (hopping || invincibleTimer > 0 || gameOver) return;
        Lane currentLane = getLaneAt(playerGridY);
        if (currentLane == null) return;
        if (currentLane.type != LANE_ROAD && currentLane.type != LANE_TRAIN) return;

        Rectangle playerRect = new Rectangle(
                playerWorldX + 10f, playerWorldY + 10f,
                PLAYER_DRAW_SIZE - 20f, PLAYER_DRAW_SIZE - 20f);
        for (ObstacleObj obs : currentLane.obstacles) {
            if (obs.rect.overlaps(playerRect)) {
                hitPlayer();
                return;
            }
        }
    }

    private Lane getLaneAt(int gridY) {
        for (Lane l : lanes) if (l.gridY == gridY) return l;
        return null;
    }

    private void hitPlayer() {
        if (shieldActive || invincibleTimer > 0) return;
        lives--;
        invincibleTimer = Constants.INVINCIBLE_DURATION;
        if (game.sfxEnabled) game.manager.get("sounds/sfx/sfx_hit.ogg", Sound.class).play(1f);
        if (game.vibrationEnabled) {
            try { Gdx.input.vibrate(60); } catch (Exception ignored) {}
        }
        if (lives <= 0) triggerGameOver();
    }

    private void collectCoin(CoinObj coin) {
        coin.collected = true;
        coinsCollected++;
        if (game.sfxEnabled) game.manager.get("sounds/sfx/sfx_coin.ogg", Sound.class).play(1f);
    }

    private void triggerGameOver() {
        gameOver = true;
        // Save coin balance (coinsCollected this run added to persistent balance)
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int totalCoins = prefs.getInteger(Constants.PREF_COIN_BALANCE, 0) + coinsCollected;
        prefs.putInteger(Constants.PREF_COIN_BALANCE, totalCoins);
        int maxZone = prefs.getInteger(Constants.PREF_MAX_ZONE, 0);
        if (currentZone > maxZone) prefs.putInteger(Constants.PREF_MAX_ZONE, currentZone);
        int totalTiles = prefs.getInteger(Constants.PREF_TOTAL_TILES, 0);
        checkAchievements(prefs, totalTiles + highestGridY, score, totalCoins, currentZone);
        prefs.flush();

        // GameOverScreen handles: high score, leaderboard, totalTiles, music, sfx
        game.setScreen(new GameOverScreen(game, score, highestGridY));
    }

    private void checkAchievements(Preferences prefs, int tiles, int sc, int coins, int zone) {
        if (tiles >= Constants.ACH_FIRST_HOP_TILES) prefs.putBoolean("ach_first_hop", true);
        if (tiles >= Constants.ACH_10_TILES)        prefs.putBoolean("ach_10_tiles",  true);
        if (tiles >= Constants.ACH_50_TILES)        prefs.putBoolean("ach_50_tiles",  true);
        if (tiles >= Constants.ACH_100_TILES)       prefs.putBoolean("ach_100_tiles", true);
        if (sc    >= Constants.ACH_SCORE_500)        prefs.putBoolean("ach_score_500",  true);
        if (sc    >= Constants.ACH_SCORE_1000)       prefs.putBoolean("ach_score_1000", true);
        if (coins >= Constants.ACH_COINS_50)         prefs.putBoolean("ach_coins_50",  true);
        if (coins >= Constants.ACH_COINS_200)        prefs.putBoolean("ach_coins_200", true);
        if (zone  >= Constants.ZONE_COUNT - 1)       prefs.putBoolean("ach_all_zones", true);
    }

    // ── Rendering ─────────────────────────────────────────────────────────────

    private Texture obsTexForZone(int zone) {
        switch (zone) {
            case 1: return obsTex1;
            case 2: return obsTex2;
            case 3: return obsTex3;
            default: return obsTex0;
        }
    }

    @Override
    public void render(float delta) {
        if (!gameOver && !transitioning) {
            update(delta);
            if (!hopping) checkContinuousCollision();
        }

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // ── World draw ──────────────────────────────────────────────────────
        game.batch.setProjectionMatrix(worldCam.combined);
        game.batch.setColor(Color.WHITE);
        game.batch.begin();

        // Background image: draw a large repeating bg tile behind everything
        float camLeft = worldCam.position.x - Constants.WORLD_WIDTH / 2f;
        float camBottom = worldCam.position.y - Constants.WORLD_HEIGHT / 2f;
        // Draw bg behind visible area
        game.batch.draw(bgTex, camLeft, camBottom, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);

        // Draw lanes (tiles + objects)
        for (Lane lane : lanes) {
            float laneTop = lane.worldY + Constants.LANE_HEIGHT;
            // Skip if out of camera view
            if (laneTop < camBottom - Constants.LANE_HEIGHT) continue;
            if (lane.worldY > camBottom + Constants.WORLD_HEIGHT + Constants.LANE_HEIGHT) continue;

            // Lane tile row
            Texture tileTex;
            Color tileColor;
            if (lane.type == LANE_GRASS) {
                tileTex = grassTex; tileColor = Color.WHITE;
            } else if (lane.type == LANE_RIVER) {
                tileTex = waterTex; tileColor = new Color(0.3f, 0.5f, 1f, 1f);
            } else {
                tileTex = roadTex; tileColor = Color.WHITE;
            }
            game.batch.setColor(tileColor);
            for (int c = 0; c < GRID_COLS; c++) {
                game.batch.draw(tileTex,
                        c * Constants.TILE_SIZE, lane.worldY,
                        Constants.TILE_SIZE, Constants.LANE_HEIGHT);
            }
            game.batch.setColor(Color.WHITE);

            // Coins
            for (CoinObj coin : lane.coins) {
                if (!coin.collected) {
                    game.batch.draw(coinTex, coin.x, coin.y, COIN_SIZE, COIN_SIZE);
                }
            }

            // Obstacles
            if (lane.type != LANE_GRASS) {
                Texture obsTex = (lane.type == LANE_RIVER) ? obsTex2 : obsTexForZone(currentZone);
                for (ObstacleObj obs : lane.obstacles) {
                    game.batch.draw(obsTex,
                            obs.x, lane.worldY + (Constants.LANE_HEIGHT - OBS_H) / 2f,
                            obs.width, OBS_H);
                }
            }
        }

        // Draw player (blink when invincible)
        boolean drawPlayer = !(invincibleTimer > 0 && ((int)(invincibleTimer * 8)) % 2 == 0);
        if (drawPlayer) {
            // Shield glow
            if (shieldActive) {
                game.batch.setColor(0.3f, 0.8f, 1f, 0.5f);
                game.batch.draw(playerTex,
                        playerWorldX - 8f, playerWorldY - 8f,
                        PLAYER_DRAW_SIZE + 16f, PLAYER_DRAW_SIZE + 16f);
            }
            game.batch.setColor(Color.WHITE);
            // Flip horizontally when facing left using TextureRegion
            TextureRegion region = new TextureRegion(playerTex);
            if (!facingRight) region.flip(true, false);
            game.batch.draw(region, playerWorldX, playerWorldY, PLAYER_DRAW_SIZE, PLAYER_DRAW_SIZE);
        }

        game.batch.end();

        // ── HUD draw ────────────────────────────────────────────────────────
        hudStage.act(delta);
        hudStage.draw();
    }

    // ── Screen lifecycle ──────────────────────────────────────────────────────

    @Override
    public void show() {
        transitioning = false;
        registerInput();
    }

    @Override
    public void resize(int width, int height) {
        worldVp.update(width, height, false);
        hudVp.update(width, height, true);
    }

    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}

    @Override
    public void dispose() {
        hudStage.dispose();
    }
}
