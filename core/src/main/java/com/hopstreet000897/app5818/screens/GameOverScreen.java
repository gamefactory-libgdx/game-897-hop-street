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
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.hopstreet000897.app5818.Constants;
import com.hopstreet000897.app5818.MainGame;
import com.hopstreet000897.app5818.UiFactory;

public class GameOverScreen implements Screen {

    private final MainGame game;
    private final int score;
    private final int tilesExtra;   // tiles travelled this run

    private Stage    stage;
    private Viewport viewport;
    private OrthographicCamera camera;

    private static final String BG = "ui/game_over.png";

    /**
     * @param game      shared game instance
     * @param score     final score of the run
     * @param extra     tiles travelled this run (shown as TILES stat)
     */
    public GameOverScreen(MainGame game, int score, int extra) {
        this.game       = game;
        this.score      = score;
        this.tilesExtra = extra;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);

        // Persist high score + leaderboard
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int best = prefs.getInteger(Constants.PREF_HIGH_SCORE, 0);
        if (score > best) {
            prefs.putInteger(Constants.PREF_HIGH_SCORE, score);
            prefs.flush();
            best = score;
        }
        LeaderboardScreen.addScore(score);

        // Accumulate total tiles
        int totalTiles = prefs.getInteger(Constants.PREF_TOTAL_TILES, 0) + tilesExtra;
        prefs.putInteger(Constants.PREF_TOTAL_TILES, totalTiles);
        prefs.flush();

        game.playMusicOnce("sounds/music/music_game_over.ogg");
        if (game.sfxEnabled)
            game.manager.get("sounds/sfx/sfx_game_over.ogg", Sound.class).play(1.0f);

        buildUi(best);
        registerInput();
    }

    private void buildUi(int best) {
        TextButton.TextButtonStyle rectStyle = UiFactory.makeRectStyle(game.manager, game.fontBody);

        Label.LabelStyle headerStyle = new Label.LabelStyle(game.fontTitle,
                Color.valueOf(Constants.COLOR_DANGER_CRIMSON));
        Label.LabelStyle scoreStyle  = new Label.LabelStyle(game.fontScore,
                Color.valueOf(Constants.COLOR_ELECTRIC_LIME));
        Label.LabelStyle bodyStyle   = new Label.LabelStyle(game.fontBody,
                Color.valueOf(Constants.COLOR_SOFT_IVORY));
        Label.LabelStyle smallStyle  = new Label.LabelStyle(game.fontSmall,
                Color.valueOf(Constants.COLOR_SOFT_IVORY));

        // ── GAME OVER header  (top-Y=200, h=70 → libgdxY=584) ───────────────
        Label headerLabel = new Label("GAME OVER", headerStyle);
        headerLabel.setSize(340f, 70f);
        headerLabel.setPosition((Constants.WORLD_WIDTH - 340f) / 2f, 584f);
        headerLabel.setAlignment(Align.center);
        stage.addActor(headerLabel);

        // ── SCORE  (top-Y=290, h=60 → libgdxY=504) ──────────────────────────
        Label scoreLabel = new Label(String.valueOf(score), scoreStyle);
        scoreLabel.setSize(280f, 60f);
        scoreLabel.setPosition((Constants.WORLD_WIDTH - 280f) / 2f, 504f);
        scoreLabel.setAlignment(Align.center);
        stage.addActor(scoreLabel);

        // ── BEST  (top-Y=360, h=44 → libgdxY=450) ───────────────────────────
        Label bestLabel = new Label("BEST: " + best, bodyStyle);
        bestLabel.setSize(220f, 44f);
        bestLabel.setPosition((Constants.WORLD_WIDTH - 220f) / 2f, 450f);
        bestLabel.setAlignment(Align.center);
        stage.addActor(bestLabel);

        // ── TILES STAT  (top-Y=430, x=left@90, h=56 → libgdxY=368, x=90) ───
        Label tilesLabel = new Label("TILES\n" + tilesExtra, smallStyle);
        tilesLabel.setSize(120f, 56f);
        tilesLabel.setPosition(90f, 368f);
        tilesLabel.setAlignment(Align.center);
        stage.addActor(tilesLabel);

        // ── COINS STAT  (top-Y=430, x=right@90, h=56 → libgdxY=368, x=270) ─
        Preferences prefs   = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int coinBalance = prefs.getInteger(Constants.PREF_COIN_BALANCE, 0);
        Label coinsLabel = new Label("COINS\n" + coinBalance, smallStyle);
        coinsLabel.setSize(120f, 56f);
        coinsLabel.setPosition(270f, 368f);
        coinsLabel.setAlignment(Align.center);
        stage.addActor(coinsLabel);

        // ── RETRY  (top-Y=610, h=64 → libgdxY=180) ──────────────────────────
        TextButton retryBtn = UiFactory.makeButton("RETRY", rectStyle,
                Constants.BTN_W_MAIN, Constants.BTN_H_MAIN);
        retryBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_MAIN) / 2f, 180f);
        retryBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        retryBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        retryBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                playClick();
                game.setScreen(new GameScreen(game));   // NEW instance — resets all state
            }
        });
        stage.addActor(retryBtn);

        // ── MENU  (top-Y=690, h=52 → libgdxY=112) ───────────────────────────
        TextButton menuBtn = UiFactory.makeButton("MAIN MENU", rectStyle,
                Constants.BTN_W_MAIN, Constants.BTN_H_SECONDARY);
        menuBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_MAIN) / 2f, 112f);
        menuBtn.setColor(Color.valueOf(Constants.COLOR_ACCENT));
        menuBtn.getLabel().setColor(Color.WHITE);
        menuBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                playBack();
                game.setScreen(new MainMenuScreen(game));
            }
        });
        stage.addActor(menuBtn);
    }

    private void playClick() {
        if (game.sfxEnabled)
            game.manager.get("sounds/sfx/sfx_button_click.ogg", Sound.class).play(1.0f);
    }

    private void playBack() {
        if (game.sfxEnabled)
            game.manager.get("sounds/sfx/sfx_button_back.ogg", Sound.class).play(1.0f);
    }

    private void registerInput() {
        Gdx.input.setInputProcessor(new InputMultiplexer(stage,
                new InputAdapter() {
                    @Override public boolean keyDown(int keycode) {
                        if (keycode == Input.Keys.BACK) {
                            playBack();
                            game.setScreen(new MainMenuScreen(game));
                            return true;
                        }
                        return false;
                    }
                }));
    }

    // ── Screen lifecycle ──────────────────────────────────────────────────────

    @Override
    public void show() {
        registerInput();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.batch.setColor(Color.WHITE);
        game.batch.begin();
        game.batch.draw(game.manager.get(BG, Texture.class),
                0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.batch.end();

        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int width, int height) { viewport.update(width, height, true); }
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}

    @Override
    public void dispose() {
        stage.dispose();
    }
}
