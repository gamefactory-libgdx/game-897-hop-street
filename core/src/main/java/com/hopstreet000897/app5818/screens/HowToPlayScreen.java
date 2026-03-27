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

public class HowToPlayScreen implements Screen {

    private static final String BG = "ui/how_to_play.png";

    private final MainGame game;
    private Stage    stage;
    private StretchViewport viewport;
    private OrthographicCamera camera;

    public HowToPlayScreen(MainGame game) {
        this.game = game;
        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);
        buildUi();
        registerInput();
    }

    private void buildUi() {
        TextButton.TextButtonStyle rectStyle  = UiFactory.makeRectStyle(game.manager, game.fontBody);
        TextButton.TextButtonStyle smallStyle = UiFactory.makeRectStyle(game.manager, game.fontSmall);

        // Title label  (top-Y=22, h=40 → libgdxY=792)
        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontBody, Color.valueOf(Constants.COLOR_ELECTRIC_LIME));
        Label title = new Label("HOW TO PLAY", titleStyle);
        title.setSize(240f, 40f);
        title.setPosition((Constants.WORLD_WIDTH - 240f) / 2f, 792f);
        title.setAlignment(Align.center);
        stage.addActor(title);

        // Step labels (top-Y=188/304/420/536, h=36 → libgdxY=630/514/398/282)
        Label.LabelStyle stepStyle = new Label.LabelStyle(game.fontSmall, Color.valueOf(Constants.COLOR_SOFT_IVORY));

        String[] steps = {
            "Swipe UP to hop forward across lanes",
            "Dodge cars, logs and trains to survive",
            "Collect stars to buy power-ups in the Shop",
            "Reach new zones for higher scores!"
        };
        float[] stepY = { 630f, 514f, 398f, 282f };

        for (int i = 0; i < steps.length; i++) {
            Label lbl = new Label((i + 1) + ". " + steps[i], stepStyle);
            lbl.setSize(360f, 36f);
            lbl.setPosition((Constants.WORLD_WIDTH - 360f) / 2f, stepY[i]);
            lbl.setAlignment(Align.center);
            lbl.setWrap(true);
            stage.addActor(lbl);
        }

        // GOT IT button (top-Y=720, h=60 → libgdxY=74)
        TextButton gotItBtn = UiFactory.makeButton("GOT IT!", rectStyle, 280f, 60f);
        gotItBtn.setPosition((Constants.WORLD_WIDTH - 280f) / 2f, 74f);
        gotItBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        gotItBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        gotItBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                playClick();
                game.setScreen(new MainMenuScreen(game));
            }
        });
        stage.addActor(gotItBtn);

        // BACK button (top-Y=20, h=44, x=left@20 → libgdxY=790)
        TextButton backBtn = UiFactory.makeButton("BACK", smallStyle, 120f, 44f);
        backBtn.setPosition(20f, 790f);
        backBtn.setColor(Color.valueOf(Constants.COLOR_SIGNAL_TEAL));
        backBtn.getLabel().setColor(Color.WHITE);
        backBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                playBack();
                game.setScreen(new MainMenuScreen(game));
            }
        });
        stage.addActor(backBtn);
    }

    private void registerInput() {
        Gdx.input.setInputProcessor(new InputMultiplexer(stage, new InputAdapter() {
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK) {
                    game.setScreen(new MainMenuScreen(game));
                    return true;
                }
                return false;
            }
        }));
    }

    private void playClick() {
        if (game.sfxEnabled) game.manager.get("sounds/sfx/sfx_button_click.ogg", Sound.class).play(1f);
    }
    private void playBack() {
        if (game.sfxEnabled) game.manager.get("sounds/sfx/sfx_button_back.ogg", Sound.class).play(1f);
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
