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
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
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

public class PauseScreen implements Screen {

    private static final String BG = "ui/game_screen.png";

    private final MainGame game;
    private final Screen   previousScreen;
    private Stage    stage;
    private StretchViewport viewport;
    private ShapeRenderer sr;

    public PauseScreen(MainGame game, Screen previousScreen) {
        this.game           = game;
        this.previousScreen = previousScreen;
        OrthographicCamera camera = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage = new Stage(viewport, game.batch);
        sr = new ShapeRenderer();
        buildUi();
        registerInput();
    }

    private void buildUi() {
        TextButton.TextButtonStyle rectStyle = UiFactory.makeRectStyle(game.manager, game.fontBody);

        // "PAUSED" title
        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontTitle, Color.valueOf(Constants.COLOR_ELECTRIC_LIME));
        Label title = new Label("PAUSED", titleStyle);
        title.setSize(320f, 80f);
        title.setPosition((Constants.WORLD_WIDTH - 320f) / 2f, 560f);
        title.setAlignment(Align.center);
        stage.addActor(title);

        // RESUME (center)
        TextButton resumeBtn = UiFactory.makeButton("RESUME", rectStyle, Constants.BTN_W_MAIN, Constants.BTN_H_MAIN);
        resumeBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_MAIN) / 2f, 450f);
        resumeBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        resumeBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        resumeBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                playClick();
                game.setScreen(previousScreen);
            }
        });
        stage.addActor(resumeBtn);

        // RESTART
        TextButton restartBtn = UiFactory.makeButton("RESTART", rectStyle, Constants.BTN_W_MAIN, Constants.BTN_H_SECONDARY);
        restartBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_MAIN) / 2f, 374f);
        restartBtn.setColor(Color.valueOf(Constants.COLOR_SIGNAL_TEAL));
        restartBtn.getLabel().setColor(Color.WHITE);
        restartBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                playClick();
                game.setScreen(new GameScreen(game));
            }
        });
        stage.addActor(restartBtn);

        // MAIN MENU
        TextButton menuBtn = UiFactory.makeButton("MAIN MENU", rectStyle, Constants.BTN_W_MAIN, Constants.BTN_H_SECONDARY);
        menuBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_MAIN) / 2f, 306f);
        menuBtn.setColor(Color.valueOf(Constants.COLOR_ACCENT));
        menuBtn.getLabel().setColor(Color.WHITE);
        menuBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                playClick();
                game.setScreen(new MainMenuScreen(game));
            }
        });
        stage.addActor(menuBtn);
    }

    private void registerInput() {
        Gdx.input.setInputProcessor(new InputMultiplexer(stage, new InputAdapter() {
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK) {
                    game.setScreen(previousScreen);
                    return true;
                }
                return false;
            }
        }));
    }

    private void playClick() {
        if (game.sfxEnabled) game.manager.get("sounds/sfx/sfx_button_click.ogg", Sound.class).play(1f);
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

        // Draw game background dimmed
        game.batch.setColor(0.4f, 0.4f, 0.4f, 1f);
        game.batch.begin();
        game.batch.draw(game.manager.get(BG, Texture.class),
                0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.batch.end();
        game.batch.setColor(Color.WHITE);

        // Dark overlay
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0f, 0f, 0f, 0.55f);
        sr.rect(0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        sr.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void dispose() {
        stage.dispose();
        sr.dispose();
    }
}
