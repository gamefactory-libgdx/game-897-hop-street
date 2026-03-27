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
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.hopstreet000897.app5818.Constants;
import com.hopstreet000897.app5818.MainGame;
import com.hopstreet000897.app5818.UiFactory;

public class CharacterSelectScreen implements Screen {

    private static final String BG = "ui/character_select.png";

    private static final String[] SKIN_PATHS = {
        "sprites/character/Basic-Charakter-Spritesheet.png",
        "sprites/character/Free-Chicken-Sprites.png",
        "sprites/character/Free-Cow-Sprites.png"
    };
    private static final String[] SKIN_NAMES  = { "Adventurer", "Chicken", "Cow" };
    private static final int[]    SKIN_PRICES  = { 0, 100, 150 };

    private final MainGame game;
    private Stage    stage;
    private StretchViewport viewport;

    private int selectedIndex;
    private Label nameLabel;
    private Label costLabel;
    private Image charImage;
    private TextButton selectBtn;
    private Texture[] skinTextures;
    private int coinBalance;

    public CharacterSelectScreen(MainGame game) {
        this.game = game;
        OrthographicCamera camera = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage = new Stage(viewport, game.batch);

        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        selectedIndex = prefs.getInteger(Constants.PREF_SKIN, 0);
        coinBalance   = prefs.getInteger(Constants.PREF_COIN_BALANCE, 0);

        loadSkinTextures();
        buildUi();
        refreshDisplay();
        registerInput();
    }

    private void loadSkinTextures() {
        skinTextures = new Texture[SKIN_PATHS.length];
        for (int i = 0; i < SKIN_PATHS.length; i++) {
            if (!game.manager.isLoaded(SKIN_PATHS[i])) {
                game.manager.load(SKIN_PATHS[i], Texture.class);
            }
        }
        game.manager.finishLoading();
        for (int i = 0; i < SKIN_PATHS.length; i++) {
            skinTextures[i] = game.manager.get(SKIN_PATHS[i], Texture.class);
        }
    }

    private void buildUi() {
        TextButton.TextButtonStyle rectStyle  = UiFactory.makeRectStyle(game.manager, game.fontBody);
        TextButton.TextButtonStyle smallStyle = UiFactory.makeRectStyle(game.manager, game.fontSmall);
        TextButton.TextButtonStyle roundStyle = UiFactory.makeRoundStyle(game.manager, game.fontBody);

        // BACK (top-Y=20, h=44, x=left@20 → libgdxY=790)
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

        // Screen title (top-Y=22, h=40 → libgdxY=792)
        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontBody, Color.valueOf(Constants.COLOR_ELECTRIC_LIME));
        Label title = new Label("CHARACTERS", titleStyle);
        title.setSize(240f, 40f);
        title.setPosition((Constants.WORLD_WIDTH - 240f) / 2f, 792f);
        title.setAlignment(Align.center);
        stage.addActor(title);

        // Character image preview (center, y≈380–580)
        charImage = new Image(skinTextures[selectedIndex]);
        charImage.setSize(160f, 160f);
        charImage.setPosition((Constants.WORLD_WIDTH - 160f) / 2f, 400f);
        stage.addActor(charImage);

        // PREV button (top-Y=390, h=52, x=left@12 → libgdxY=412)
        TextButton prevBtn = UiFactory.makeButton("<", roundStyle, Constants.BTN_ROUND_SIZE, Constants.BTN_ROUND_SIZE);
        prevBtn.setPosition(12f, 412f);
        prevBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        prevBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        prevBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                playClick();
                selectedIndex = (selectedIndex - 1 + SKIN_PATHS.length) % SKIN_PATHS.length;
                refreshDisplay();
            }
        });
        stage.addActor(prevBtn);

        // NEXT button (top-Y=390, h=52, x=right@12 → libgdxY=412)
        TextButton nextBtn = UiFactory.makeButton(">", roundStyle, Constants.BTN_ROUND_SIZE, Constants.BTN_ROUND_SIZE);
        nextBtn.setPosition(Constants.WORLD_WIDTH - Constants.BTN_ROUND_SIZE - 12f, 412f);
        nextBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        nextBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        nextBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                playClick();
                selectedIndex = (selectedIndex + 1) % SKIN_PATHS.length;
                refreshDisplay();
            }
        });
        stage.addActor(nextBtn);

        // Char name label (top-Y=632, h=36 → libgdxY=186)
        Label.LabelStyle nameStyle = new Label.LabelStyle(game.fontBody, Color.valueOf(Constants.COLOR_SOFT_IVORY));
        nameLabel = new Label("", nameStyle);
        nameLabel.setSize(220f, 36f);
        nameLabel.setPosition((Constants.WORLD_WIDTH - 220f) / 2f, 186f);
        nameLabel.setAlignment(Align.center);
        stage.addActor(nameLabel);

        // Unlock cost label (top-Y=240, h=36 → libgdxY=578)
        Label.LabelStyle costLblStyle = new Label.LabelStyle(game.fontSmall, Color.valueOf(Constants.COLOR_ELECTRIC_LIME));
        costLabel = new Label("", costLblStyle);
        costLabel.setSize(180f, 36f);
        costLabel.setPosition((Constants.WORLD_WIDTH - 180f) / 2f, 578f);
        costLabel.setAlignment(Align.center);
        stage.addActor(costLabel);

        // Coin balance display
        Image starIcon = new Image(game.manager.get("ui/buttons/star.png", Texture.class));
        starIcon.setSize(26f, 26f);
        starIcon.setPosition(Constants.WORLD_WIDTH - 130f, 796f);
        stage.addActor(starIcon);
        Label.LabelStyle balanceStyle = new Label.LabelStyle(game.fontSmall, Color.valueOf(Constants.COLOR_ELECTRIC_LIME));
        Label balanceLbl = new Label(String.valueOf(coinBalance), balanceStyle);
        balanceLbl.setPosition(Constants.WORLD_WIDTH - 100f, 796f);
        stage.addActor(balanceLbl);

        // SELECT button (top-Y=670, h=60 → libgdxY=124)
        selectBtn = UiFactory.makeButton("SELECT", rectStyle, 260f, 60f);
        selectBtn.setPosition((Constants.WORLD_WIDTH - 260f) / 2f, 124f);
        selectBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                onSelectPressed();
            }
        });
        stage.addActor(selectBtn);
    }

    private void refreshDisplay() {
        // Update character image
        charImage.setDrawable(new TextureRegionDrawable(new TextureRegion(skinTextures[selectedIndex])));

        // Name
        nameLabel.setText(SKIN_NAMES[selectedIndex]);

        // Cost / owned state
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int savedSkin = prefs.getInteger(Constants.PREF_SKIN, 0);
        boolean isOwned = (SKIN_PRICES[selectedIndex] == 0)
                || prefs.getBoolean("skin_owned_" + selectedIndex, selectedIndex == 0);

        if (selectedIndex == savedSkin) {
            costLabel.setText("EQUIPPED");
            costLabel.setColor(Color.valueOf(Constants.COLOR_ELECTRIC_LIME));
            selectBtn.setText("EQUIPPED");
            selectBtn.setColor(new Color(0.35f, 0.35f, 0.35f, 1f));
            selectBtn.getLabel().setColor(Color.WHITE);
        } else if (isOwned) {
            costLabel.setText("OWNED");
            costLabel.setColor(Color.valueOf(Constants.COLOR_SIGNAL_TEAL));
            selectBtn.setText("EQUIP");
            selectBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
            selectBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        } else {
            costLabel.setText(SKIN_PRICES[selectedIndex] + " STARS");
            costLabel.setColor(Color.valueOf(Constants.COLOR_ELECTRIC_LIME));
            selectBtn.setText("BUY (" + SKIN_PRICES[selectedIndex] + ")");
            selectBtn.setColor(coinBalance >= SKIN_PRICES[selectedIndex]
                    ? Color.valueOf(Constants.COLOR_ACCENT)
                    : new Color(0.35f, 0.35f, 0.35f, 1f));
            selectBtn.getLabel().setColor(Color.WHITE);
        }
    }

    private void onSelectPressed() {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int savedSkin = prefs.getInteger(Constants.PREF_SKIN, 0);
        boolean isOwned = (SKIN_PRICES[selectedIndex] == 0)
                || prefs.getBoolean("skin_owned_" + selectedIndex, selectedIndex == 0);

        if (selectedIndex == savedSkin) return;

        if (isOwned) {
            // Equip
            prefs.putInteger(Constants.PREF_SKIN, selectedIndex);
            prefs.flush();
            playClick();
            refreshDisplay();
        } else {
            // Try to buy
            if (coinBalance >= SKIN_PRICES[selectedIndex]) {
                coinBalance -= SKIN_PRICES[selectedIndex];
                prefs.putInteger(Constants.PREF_COIN_BALANCE, coinBalance);
                prefs.putBoolean("skin_owned_" + selectedIndex, true);
                prefs.putInteger(Constants.PREF_SKIN, selectedIndex);
                prefs.flush();
                if (game.sfxEnabled)
                    game.manager.get("sounds/sfx/sfx_power_up.ogg", Sound.class).play(1f);
                refreshDisplay();
            }
        }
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
