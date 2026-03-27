package com.hopstreet000897.app5818.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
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
import com.hopstreet000897.app5818.Constants;
import com.hopstreet000897.app5818.MainGame;
import com.hopstreet000897.app5818.UiFactory;

public class ZoneTransitionScreen implements Screen {

    private static final String BG = "ui/zone_transition.png";

    private static final String[] ZONE_NAMES = {
        "SUBURBS", "HIGHWAY", "RIVER CROSSING", "TRAIN YARD"
    };
    private static final String[] ZONE_SUBTITLES = {
        "Zone 1 — Watch for fences!",
        "Zone 2 — High-speed traffic ahead!",
        "Zone 3 — Don't fall in the water!",
        "Zone 4 — Dodge the trains!"
    };

    private final MainGame game;
    private final Screen   returnScreen;
    private final int      newZone;
    private Stage stage;
    private StretchViewport viewport;

    /** @param newZone  0-indexed zone index now active */
    public ZoneTransitionScreen(MainGame game, int newZone, Screen returnScreen) {
        this.game         = game;
        this.newZone      = Math.min(newZone, Constants.ZONE_COUNT - 1);
        this.returnScreen = returnScreen;

        OrthographicCamera camera = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage = new Stage(viewport, game.batch);

        buildUi();
        registerInput();

        if (game.sfxEnabled)
            game.manager.get("sounds/sfx/sfx_level_complete.ogg", Sound.class).play(1f);
    }

    private void buildUi() {
        TextButton.TextButtonStyle rectStyle = UiFactory.makeRectStyle(game.manager, game.fontBody);

        // Zone name (top-Y=330, h=64 → libgdxY=460)
        Label.LabelStyle nameStyle = new Label.LabelStyle(game.fontTitle, Color.valueOf(Constants.COLOR_ELECTRIC_LIME));
        Label zoneName = new Label(ZONE_NAMES[newZone], nameStyle);
        zoneName.setSize(320f, 64f);
        zoneName.setPosition((Constants.WORLD_WIDTH - 320f) / 2f, 460f);
        zoneName.setAlignment(Align.center);
        stage.addActor(zoneName);

        // Zone subtitle (top-Y=406, h=36 → libgdxY=412)
        Label.LabelStyle subStyle = new Label.LabelStyle(game.fontBody, Color.valueOf(Constants.COLOR_SOFT_IVORY));
        Label sub = new Label(ZONE_SUBTITLES[newZone], subStyle);
        sub.setSize(260f, 36f);
        sub.setPosition((Constants.WORLD_WIDTH - 260f) / 2f, 412f);
        sub.setAlignment(Align.center);
        sub.setWrap(true);
        stage.addActor(sub);

        // Zone number label
        Label.LabelStyle zoneNumStyle = new Label.LabelStyle(game.fontBody, Color.valueOf(Constants.COLOR_PRIMARY));
        Label zoneNum = new Label("ZONE " + (newZone + 1) + " OF " + Constants.ZONE_COUNT, zoneNumStyle);
        zoneNum.setSize(240f, 36f);
        zoneNum.setPosition((Constants.WORLD_WIDTH - 240f) / 2f, 510f);
        zoneNum.setAlignment(Align.center);
        stage.addActor(zoneNum);

        // CONTINUE TAP button (top-Y=700, h=52 → libgdxY=102)
        TextButton continueBtn = UiFactory.makeButton("TAP TO CONTINUE", rectStyle, 300f, 52f);
        continueBtn.setPosition((Constants.WORLD_WIDTH - 300f) / 2f, 102f);
        continueBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        continueBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        continueBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                if (game.sfxEnabled)
                    game.manager.get("sounds/sfx/sfx_button_click.ogg", Sound.class).play(1f);
                game.setScreen(returnScreen);
            }
        });
        stage.addActor(continueBtn);
    }

    private void registerInput() {
        Gdx.input.setInputProcessor(new InputMultiplexer(stage, new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                game.setScreen(returnScreen);
                return true;
            }
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK) {
                    game.setScreen(new MainMenuScreen(game));
                    return true;
                }
                return false;
            }
        }));
    }

    @Override public void show()   { registerInput(); }
    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}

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

    @Override public void dispose() { stage.dispose(); }
}
