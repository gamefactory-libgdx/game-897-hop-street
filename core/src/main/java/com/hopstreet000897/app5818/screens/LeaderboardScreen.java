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

public class LeaderboardScreen implements Screen {

    private final MainGame game;
    private Stage    stage;
    private Viewport viewport;
    private OrthographicCamera camera;

    private static final String BG = "ui/leaderboard.png";

    // ── Static helper — called by GameOverScreen ──────────────────────────────

    /**
     * Inserts {@code score} into the top-10 leaderboard stored in SharedPreferences.
     * Scores are kept in descending order at keys score_0 … score_9.
     */
    public static void addScore(int score) {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int[] scores = new int[Constants.LEADERBOARD_SIZE];
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            scores[i] = prefs.getInteger(Constants.PREF_SCORE_PREFIX + i, 0);
        }

        // Find insertion point (descending order)
        int pos = Constants.LEADERBOARD_SIZE; // default: doesn't make the board
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            if (score > scores[i]) {
                pos = i;
                break;
            }
        }
        if (pos < Constants.LEADERBOARD_SIZE) {
            // Shift lower scores down by one
            for (int i = Constants.LEADERBOARD_SIZE - 1; i > pos; i--) {
                prefs.putInteger(Constants.PREF_SCORE_PREFIX + i, scores[i - 1]);
            }
            prefs.putInteger(Constants.PREF_SCORE_PREFIX + pos, score);
            prefs.flush();
        }
    }

    // ── Constructor ───────────────────────────────────────────────────────────

    public LeaderboardScreen(MainGame game) {
        this.game = game;
        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);

        game.playMusic("sounds/music/music_menu.ogg");

        buildUi();
        registerInput();
    }

    private void buildUi() {
        TextButton.TextButtonStyle rectStyle = UiFactory.makeRectStyle(game.manager, game.fontBody);

        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontTitle,
                Color.valueOf(Constants.COLOR_PRIMARY));
        Label.LabelStyle rowStyle   = new Label.LabelStyle(game.fontSmall,
                Color.valueOf(Constants.COLOR_SOFT_IVORY));
        Label.LabelStyle goldStyle  = new Label.LabelStyle(game.fontSmall,
                Color.valueOf(Constants.COLOR_ELECTRIC_LIME));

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
        Label screenTitle = new Label("LEADERBOARD", titleStyle);
        screenTitle.setSize(240f, 40f);
        screenTitle.setPosition((Constants.WORLD_WIDTH - 240f) / 2f, 792f);
        screenTitle.setAlignment(Align.center);
        stage.addActor(screenTitle);

        // ── Score rows 1-10 ──────────────────────────────────────────────────
        // Row 1: top-Y=212, h=46 → libgdxY=596; each row strides 48px downward
        // Row centre x = (480-440)/2 = 20, width = 440
        Preferences prefs     = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int         myBest    = prefs.getInteger(Constants.PREF_HIGH_SCORE, 0);
        float       rowStartY = 596f;
        float       rowStride = 48f;

        // Alternating row tint colors
        Color[] rowTints = {
            new Color(1f, 1f, 1f, 0.08f),
            new Color(0f, 0f, 0f, 0.0f)
        };

        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            int sc = prefs.getInteger(Constants.PREF_SCORE_PREFIX + i, 0);
            float rowY = rowStartY - i * rowStride;

            // Pick gold color for rank 1, normal for others; highlight player's best
            Label.LabelStyle style = (i == 0 || sc == myBest && sc > 0) ? goldStyle : rowStyle;

            String rankStr  = String.format("%2d.", i + 1);
            String scoreStr = sc > 0 ? String.valueOf(sc) : "---";

            Label rankLabel  = new Label(rankStr, style);
            Label scoreLabel = new Label(scoreStr, style);

            rankLabel.setPosition(30f, rowY);
            scoreLabel.setSize(380f, 40f);
            scoreLabel.setPosition(60f, rowY);
            scoreLabel.setAlignment(Align.left);

            stage.addActor(rankLabel);
            stage.addActor(scoreLabel);
        }

        // ── MY RANK row  (top-Y=740, h=52 → libgdxY=62) ─────────────────────
        Label.LabelStyle myStyle = new Label.LabelStyle(game.fontSmall,
                Color.valueOf(Constants.COLOR_ELECTRIC_LIME));
        Label myRankLabel = new Label("YOUR BEST: " + myBest, myStyle);
        myRankLabel.setSize(440f, 52f);
        myRankLabel.setPosition(20f, 62f);
        myRankLabel.setAlignment(Align.center);
        stage.addActor(myRankLabel);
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
