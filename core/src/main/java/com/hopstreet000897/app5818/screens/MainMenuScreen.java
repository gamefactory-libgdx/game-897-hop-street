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
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.hopstreet000897.app5818.Constants;
import com.hopstreet000897.app5818.MainGame;
import com.hopstreet000897.app5818.UiFactory;

public class MainMenuScreen implements Screen {

    private final MainGame game;
    private Stage    stage;
    private Viewport viewport;
    private OrthographicCamera camera;

    private static final String BG = "ui/main_menu.png";

    private TextButton soundToggleBtn;

    public MainMenuScreen(MainGame game) {
        this.game = game;
        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);

        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        game.musicEnabled = prefs.getBoolean(Constants.PREF_MUSIC, true);
        game.sfxEnabled   = prefs.getBoolean(Constants.PREF_SFX,   true);

        game.playMusic("sounds/music/music_menu.ogg");

        buildUi();
        registerInput();
    }

    private void buildUi() {
        TextButton.TextButtonStyle rectStyle  = UiFactory.makeRectStyle(game.manager,  game.fontBody);
        TextButton.TextButtonStyle roundStyle = UiFactory.makeRoundStyle(game.manager, game.fontBody);

        // ── Title label  (top-Y=180, h=120 → libgdxY=554) ──────────────────
        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontTitle,
                Color.valueOf(Constants.COLOR_ELECTRIC_LIME));
        Label title = new Label("HOP STREET", titleStyle);
        title.setSize(380f, 120f);
        title.setPosition((Constants.WORLD_WIDTH - 380f) / 2f, 554f);
        title.setAlignment(Align.center);
        stage.addActor(title);

        // ── PLAY  (top-Y=440, h=64 → libgdxY=350) ──────────────────────────
        TextButton playBtn = UiFactory.makeButton("PLAY", rectStyle,
                Constants.BTN_W_MAIN, Constants.BTN_H_MAIN);
        playBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_MAIN) / 2f, 350f);
        playBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        playBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        playBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                playClick();
                game.setScreen(new GameScreen(game));
            }
        });
        stage.addActor(playBtn);

        // ── CHARACTERS  (top-Y=524, h=52 → libgdxY=278) ────────────────────
        TextButton charsBtn = UiFactory.makeButton("CHARACTERS", rectStyle,
                Constants.BTN_W_SECONDARY, Constants.BTN_H_SECONDARY);
        charsBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_SECONDARY) / 2f, 278f);
        charsBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        charsBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        charsBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                playClick();
                game.setScreen(new CharacterSelectScreen(game));
            }
        });
        stage.addActor(charsBtn);

        // ── LEADERBOARD  (top-Y=590, h=52 → libgdxY=212) ───────────────────
        TextButton lbBtn = UiFactory.makeButton("LEADERBOARD", rectStyle,
                Constants.BTN_W_SECONDARY, Constants.BTN_H_SECONDARY);
        lbBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_SECONDARY) / 2f, 212f);
        lbBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        lbBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        lbBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                playClick();
                game.setScreen(new LeaderboardScreen(game));
            }
        });
        stage.addActor(lbBtn);

        // ── SHOP  (top-Y=656, h=52 → libgdxY=146) ──────────────────────────
        TextButton shopBtn = UiFactory.makeButton("SHOP", rectStyle,
                Constants.BTN_W_SECONDARY, Constants.BTN_H_SECONDARY);
        shopBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_SECONDARY) / 2f, 146f);
        shopBtn.setColor(Color.valueOf(Constants.COLOR_ACCENT));
        shopBtn.getLabel().setColor(Color.WHITE);
        shopBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                playClick();
                game.setScreen(new ShopScreen(game));
            }
        });
        stage.addActor(shopBtn);

        // ── SETTINGS gear icon  (top-Y=20, right@20 → libgdxY=782, x=408) ──
        Texture gearTex = game.manager.get("ui/icons/settings_gear.png", Texture.class);
        ImageButton settingsBtn = new ImageButton(
                new TextureRegionDrawable(new TextureRegion(gearTex)));
        settingsBtn.setSize(52f, 52f);
        settingsBtn.setPosition(408f, 782f);
        settingsBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                playClick();
                game.setScreen(new SettingsScreen(game));
            }
        });
        stage.addActor(settingsBtn);

        // ── SOUND TOGGLE  (top-Y=20, right@84 → libgdxY=782, x=344) ────────
        soundToggleBtn = UiFactory.makeButton(game.musicEnabled ? "ON" : "OFF",
                roundStyle, 52f, 52f);
        soundToggleBtn.setPosition(344f, 782f);
        updateSoundBtnColor();
        soundToggleBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                game.musicEnabled = !game.musicEnabled;
                Preferences p = Gdx.app.getPreferences(Constants.PREFS_NAME);
                p.putBoolean(Constants.PREF_MUSIC, game.musicEnabled);
                p.flush();
                if (game.currentMusic != null) {
                    if (game.musicEnabled) game.currentMusic.play();
                    else game.currentMusic.pause();
                }
                soundToggleBtn.setText(game.musicEnabled ? "ON" : "OFF");
                updateSoundBtnColor();
                if (game.sfxEnabled)
                    game.manager.get("sounds/sfx/sfx_toggle.ogg", Sound.class).play(0.5f);
            }
        });
        stage.addActor(soundToggleBtn);
    }

    private void updateSoundBtnColor() {
        soundToggleBtn.setColor(game.musicEnabled
                ? Color.valueOf(Constants.COLOR_PRIMARY)
                : new Color(0.35f, 0.35f, 0.35f, 1f));
    }

    private void registerInput() {
        Gdx.input.setInputProcessor(new InputMultiplexer(stage,
                new InputAdapter() {
                    @Override public boolean keyDown(int keycode) {
                        if (keycode == Input.Keys.BACK) {
                            Gdx.app.exit();
                            return true;
                        }
                        return false;
                    }
                }));
    }

    private void playClick() {
        if (game.sfxEnabled)
            game.manager.get("sounds/sfx/sfx_button_click.ogg", Sound.class).play(1.0f);
    }

    // ── Screen lifecycle ──────────────────────────────────────────────────────

    @Override
    public void show() {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        game.musicEnabled = prefs.getBoolean(Constants.PREF_MUSIC, true);
        game.sfxEnabled   = prefs.getBoolean(Constants.PREF_SFX,   true);
        game.playMusic("sounds/music/music_menu.ogg");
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
