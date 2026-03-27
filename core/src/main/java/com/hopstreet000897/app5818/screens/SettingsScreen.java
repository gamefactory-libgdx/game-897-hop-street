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

public class SettingsScreen implements Screen {

    private final MainGame game;
    private Stage    stage;
    private Viewport viewport;
    private OrthographicCamera camera;

    private static final String BG = "ui/settings.png";

    // Toggle buttons (held as fields so we can update their color/text)
    private TextButton musicBtn;
    private TextButton sfxBtn;
    private TextButton vibrationBtn;

    public SettingsScreen(MainGame game) {
        this.game = game;
        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);

        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        game.musicEnabled     = prefs.getBoolean(Constants.PREF_MUSIC,      true);
        game.sfxEnabled       = prefs.getBoolean(Constants.PREF_SFX,        true);
        game.vibrationEnabled = prefs.getBoolean(Constants.PREF_VIBRATION,  true);

        buildUi();
        registerInput();
    }

    private void buildUi() {
        TextButton.TextButtonStyle rectStyle  = UiFactory.makeRectStyle(game.manager,  game.fontBody);
        TextButton.TextButtonStyle roundStyle = UiFactory.makeRoundStyle(game.manager, game.fontSmall);

        Label.LabelStyle bodyStyle  = new Label.LabelStyle(game.fontBody,  Color.valueOf(Constants.COLOR_SOFT_IVORY));
        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontTitle, Color.valueOf(Constants.COLOR_PRIMARY));

        // ── BACK  (top-Y=20, left@20, h=44 → libgdxY=790, x=20) ────────────
        TextButton backBtn = UiFactory.makeButton("BACK", rectStyle,
                Constants.BTN_W_SMALL, Constants.BTN_H_SMALL);
        backBtn.setPosition(20f, 790f);
        backBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        backBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        backBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                playBack();
                game.setScreen(new MainMenuScreen(game));
            }
        });
        stage.addActor(backBtn);

        // ── Screen title  (top-Y=22, h=40 → libgdxY=792, x=120) ────────────
        Label screenTitle = new Label("SETTINGS", titleStyle);
        screenTitle.setSize(240f, 40f);
        screenTitle.setPosition((Constants.WORLD_WIDTH - 240f) / 2f, 792f);
        screenTitle.setAlignment(Align.center);
        stage.addActor(screenTitle);

        // ── Row label helper positions ───────────────────────────────────────
        // Each toggle row: label x=60, toggle x=360 (right@40 = 480-40-80=360)
        // Music:     top-Y=172, h=40 → libgdxY=642
        // SFX:       top-Y=236, h=40 → libgdxY=578
        // Vibration: top-Y=300, h=40 → libgdxY=514

        // ── MUSIC row ────────────────────────────────────────────────────────
        Label musicLabel = new Label("MUSIC", bodyStyle);
        musicLabel.setPosition(60f, 642f);
        stage.addActor(musicLabel);

        musicBtn = UiFactory.makeButton(game.musicEnabled ? "ON" : "OFF", roundStyle, 80f, 40f);
        musicBtn.setPosition(360f, 642f);
        applyToggleColor(musicBtn, game.musicEnabled);
        musicBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                game.musicEnabled = !game.musicEnabled;
                savePrefs();
                musicBtn.setText(game.musicEnabled ? "ON" : "OFF");
                applyToggleColor(musicBtn, game.musicEnabled);
                if (game.currentMusic != null) {
                    if (game.musicEnabled) game.currentMusic.play();
                    else game.currentMusic.pause();
                }
                playToggle();
            }
        });
        stage.addActor(musicBtn);

        // ── SFX row ───────────────────────────────────────────────────────────
        Label sfxLabel = new Label("SFX", bodyStyle);
        sfxLabel.setPosition(60f, 578f);
        stage.addActor(sfxLabel);

        sfxBtn = UiFactory.makeButton(game.sfxEnabled ? "ON" : "OFF", roundStyle, 80f, 40f);
        sfxBtn.setPosition(360f, 578f);
        applyToggleColor(sfxBtn, game.sfxEnabled);
        sfxBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                game.sfxEnabled = !game.sfxEnabled;
                savePrefs();
                sfxBtn.setText(game.sfxEnabled ? "ON" : "OFF");
                applyToggleColor(sfxBtn, game.sfxEnabled);
                // Play toggle only if sfx is now enabled
                if (game.sfxEnabled)
                    game.manager.get("sounds/sfx/sfx_toggle.ogg", Sound.class).play(0.5f);
            }
        });
        stage.addActor(sfxBtn);

        // ── VIBRATION row ─────────────────────────────────────────────────────
        Label vibLabel = new Label("VIBRATION", bodyStyle);
        vibLabel.setPosition(60f, 514f);
        stage.addActor(vibLabel);

        vibrationBtn = UiFactory.makeButton(game.vibrationEnabled ? "ON" : "OFF", roundStyle, 80f, 40f);
        vibrationBtn.setPosition(360f, 514f);
        applyToggleColor(vibrationBtn, game.vibrationEnabled);
        vibrationBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                game.vibrationEnabled = !game.vibrationEnabled;
                savePrefs();
                vibrationBtn.setText(game.vibrationEnabled ? "ON" : "OFF");
                applyToggleColor(vibrationBtn, game.vibrationEnabled);
                playToggle();
            }
        });
        stage.addActor(vibrationBtn);
    }

    private void applyToggleColor(TextButton btn, boolean on) {
        btn.setColor(on
                ? Color.valueOf(Constants.COLOR_PRIMARY)
                : new Color(0.35f, 0.35f, 0.35f, 1f));
        btn.getLabel().setColor(on
                ? Color.valueOf(Constants.COLOR_BG)
                : Color.LIGHT_GRAY);
    }

    private void savePrefs() {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        prefs.putBoolean(Constants.PREF_MUSIC,     game.musicEnabled);
        prefs.putBoolean(Constants.PREF_SFX,       game.sfxEnabled);
        prefs.putBoolean(Constants.PREF_VIBRATION, game.vibrationEnabled);
        prefs.flush();
    }

    private void playToggle() {
        if (game.sfxEnabled)
            game.manager.get("sounds/sfx/sfx_toggle.ogg", Sound.class).play(0.5f);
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
