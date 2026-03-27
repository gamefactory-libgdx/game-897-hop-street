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
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.hopstreet000897.app5818.Constants;
import com.hopstreet000897.app5818.MainGame;
import com.hopstreet000897.app5818.UiFactory;

public class AchievementsScreen implements Screen {

    private static final String BG = "ui/achievements.png";

    // 9 achievements: name, pref key, threshold description
    private static final String[] ACH_NAMES = {
        "First Hop",  "10 Tiles",  "50 Tiles",
        "100 Tiles",  "Score 500", "Score 1000",
        "Coin 50",    "Coin 200",  "All Zones"
    };
    private static final String[] ACH_KEYS = {
        "ach_first_hop", "ach_10_tiles", "ach_50_tiles",
        "ach_100_tiles", "ach_score_500", "ach_score_1000",
        "ach_coins_50", "ach_coins_200", "ach_all_zones"
    };

    private final MainGame game;
    private Stage    stage;
    private StretchViewport viewport;

    // Progress: totalTiles and coinBalance used for bar
    private int totalTiles;
    private int totalCoins;

    public AchievementsScreen(MainGame game) {
        this.game = game;
        OrthographicCamera camera = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage = new Stage(viewport, game.batch);

        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        totalTiles = prefs.getInteger(Constants.PREF_TOTAL_TILES, 0);
        totalCoins = prefs.getInteger(Constants.PREF_COIN_BALANCE, 0);

        buildUi(prefs);
        registerInput();
    }

    private void buildUi(Preferences prefs) {
        TextButton.TextButtonStyle smallStyle = UiFactory.makeRectStyle(game.manager, game.fontSmall);

        // Screen title (top-Y=22, h=40 → libgdxY=792)
        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontBody, Color.valueOf(Constants.COLOR_ELECTRIC_LIME));
        Label title = new Label("ACHIEVEMENTS", titleStyle);
        title.setSize(240f, 40f);
        title.setPosition((Constants.WORLD_WIDTH - 240f) / 2f, 792f);
        title.setAlignment(Align.center);
        stage.addActor(title);

        // BACK button (top-Y=20, h=44, x=left@20 → libgdxY=790)
        TextButton backBtn = UiFactory.makeButton("BACK", smallStyle, 120f, 44f);
        backBtn.setPosition(20f, 790f);
        backBtn.setColor(Color.valueOf(Constants.COLOR_SIGNAL_TEAL));
        backBtn.getLabel().setColor(Color.WHITE);
        backBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                if (game.sfxEnabled)
                    game.manager.get("sounds/sfx/sfx_button_back.ogg", Sound.class).play(1f);
                game.setScreen(new MainMenuScreen(game));
            }
        });
        stage.addActor(backBtn);

        // 3x3 badge grid (top-Y=200 → libgdxY=654 for top-left badge)
        // Each badge: 120x120, 3 cols, spacing ~10px
        // Grid area: 3*120 + 2*10 = 380 wide, centered in 480 → x start = 50
        float badgeW = 120f, badgeH = 120f;
        float gapX = 10f, gapY = 10f;
        float gridStartX = (Constants.WORLD_WIDTH - (3 * badgeW + 2 * gapX)) / 2f;
        // top-Y=200, so first badge bottom in libgdx = 854 - 200 - 120 = 534
        float firstBadgeY = 854f - 200f - badgeH; // 534

        Texture starTex = game.manager.get("ui/buttons/star.png", Texture.class);
        Texture starOutlineTex = game.manager.get("ui/buttons/star_outline.png", Texture.class);

        Label.LabelStyle badgeLabelStyle = new Label.LabelStyle(game.fontSmall, Color.valueOf(Constants.COLOR_SOFT_IVORY));
        Label.LabelStyle lockedStyle     = new Label.LabelStyle(game.fontSmall, new Color(0.4f, 0.4f, 0.4f, 1f));

        for (int i = 0; i < 9; i++) {
            int col = i % 3;
            int row = i / 3;
            float x = gridStartX + col * (badgeW + gapX);
            float y = firstBadgeY - row * (badgeH + gapY + 24f); // 24 for label below

            boolean unlocked = prefs.getBoolean(ACH_KEYS[i], false);

            // Badge icon (star if unlocked, star_outline if locked)
            Image icon = new Image(unlocked ? starTex : starOutlineTex);
            icon.setSize(60f, 60f);
            icon.setPosition(x + (badgeW - 60f) / 2f, y + (badgeH - 60f) / 2f);
            icon.setColor(unlocked
                    ? Color.valueOf(Constants.COLOR_ELECTRIC_LIME)
                    : new Color(0.4f, 0.4f, 0.4f, 1f));
            stage.addActor(icon);

            // Label below badge
            Label lbl = new Label(ACH_NAMES[i], unlocked ? badgeLabelStyle : lockedStyle);
            lbl.setSize(badgeW, 24f);
            lbl.setPosition(x, y - 26f);
            lbl.setAlignment(Align.center);
            stage.addActor(lbl);
        }

        // Progress bar (top-Y=712, h=28 → libgdxY=114)
        int unlockCount = 0;
        for (String key : ACH_KEYS) {
            if (prefs.getBoolean(key, false)) unlockCount++;
        }
        float pct = unlockCount / (float) ACH_KEYS.length;

        Label.LabelStyle progressStyle = new Label.LabelStyle(game.fontSmall, Color.valueOf(Constants.COLOR_SOFT_IVORY));
        Label progressLbl = new Label("Achievements: " + unlockCount + " / " + ACH_KEYS.length, progressStyle);
        progressLbl.setSize(380f, 28f);
        progressLbl.setPosition((Constants.WORLD_WIDTH - 380f) / 2f, 114f);
        progressLbl.setAlignment(Align.center);
        stage.addActor(progressLbl);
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
