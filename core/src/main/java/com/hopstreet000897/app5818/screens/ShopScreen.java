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
import com.badlogic.gdx.scenes.scene2d.Group;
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

public class ShopScreen implements Screen {

    private static final String BG = "ui/shop.png";

    // Tab indices
    private static final int TAB_SKINS    = 0;
    private static final int TAB_POWERUPS = 1;

    private final MainGame game;
    private Stage stage;
    private StretchViewport viewport;

    private int coinBalance;
    private Label balanceLabel;
    private Group skinsGroup;
    private Group powerUpsGroup;
    private int activeTab = TAB_POWERUPS;

    // Power-up buy buttons (so we can update them after purchase)
    private TextButton shieldBtn;
    private TextButton magnetBtn;
    private TextButton dblBtn;

    public ShopScreen(MainGame game) {
        this.game = game;
        OrthographicCamera camera = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage = new Stage(viewport, game.batch);

        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        coinBalance = prefs.getInteger(Constants.PREF_COIN_BALANCE, 0);

        buildUi();
        showTab(TAB_POWERUPS);
        registerInput();
        game.playMusic("sounds/music/music_menu.ogg");
    }

    private void buildUi() {
        TextButton.TextButtonStyle rectStyle  = UiFactory.makeRectStyle(game.manager, game.fontBody);
        TextButton.TextButtonStyle smallStyle = UiFactory.makeRectStyle(game.manager, game.fontSmall);

        // BACK (top-Y=20, h=44 → libgdxY=790)
        TextButton backBtn = UiFactory.makeButton("BACK", smallStyle, 120f, 44f);
        backBtn.setPosition(20f, 790f);
        backBtn.setColor(Color.valueOf(Constants.COLOR_SIGNAL_TEAL));
        backBtn.getLabel().setColor(Color.WHITE);
        backBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                if (game.sfxEnabled) game.manager.get("sounds/sfx/sfx_button_back.ogg", Sound.class).play(1f);
                game.setScreen(new MainMenuScreen(game));
            }
        });
        stage.addActor(backBtn);

        // Screen title (top-Y=22, h=40 → libgdxY=792)
        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontBody, Color.valueOf(Constants.COLOR_ELECTRIC_LIME));
        Label title = new Label("SHOP", titleStyle);
        title.setSize(200f, 40f);
        title.setPosition((Constants.WORLD_WIDTH - 200f) / 2f, 792f);
        title.setAlignment(Align.center);
        stage.addActor(title);

        // Coin balance (top-Y=20, x=right@20 → libgdxY=790)
        Image starIcon = new Image(game.manager.get("ui/buttons/star.png", Texture.class));
        starIcon.setSize(26f, 26f);
        starIcon.setPosition(Constants.WORLD_WIDTH - 160f, 796f);
        stage.addActor(starIcon);
        Label.LabelStyle balStyle = new Label.LabelStyle(game.fontSmall, Color.valueOf(Constants.COLOR_ELECTRIC_LIME));
        balanceLabel = new Label(String.valueOf(coinBalance), balStyle);
        balanceLabel.setPosition(Constants.WORLD_WIDTH - 130f, 794f);
        stage.addActor(balanceLabel);

        // Tabs (top-Y=100, h=40 → libgdxY=714)
        // TAB SKINS: x=left@20, w=140
        TextButton tabSkinsBtn = UiFactory.makeButton("SKINS", rectStyle, 140f, 40f);
        tabSkinsBtn.setPosition(20f, 714f);
        tabSkinsBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                playClick();
                showTab(TAB_SKINS);
            }
        });
        stage.addActor(tabSkinsBtn);

        // TAB POWERUPS: x=center, w=140
        TextButton tabPowerBtn = UiFactory.makeButton("POWER-UPS", rectStyle, 200f, 40f);
        tabPowerBtn.setPosition((Constants.WORLD_WIDTH - 200f) / 2f, 714f);
        tabPowerBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                playClick();
                showTab(TAB_POWERUPS);
            }
        });
        stage.addActor(tabPowerBtn);

        // Build skins group
        skinsGroup = buildSkinsGroup();
        stage.addActor(skinsGroup);

        // Build power-ups group
        powerUpsGroup = buildPowerUpsGroup();
        stage.addActor(powerUpsGroup);
    }

    private Group buildSkinsGroup() {
        Group g = new Group();
        TextButton.TextButtonStyle buyStyle = UiFactory.makeRectStyle(game.manager, game.fontSmall);
        Label.LabelStyle nameStyle = new Label.LabelStyle(game.fontSmall, Color.valueOf(Constants.COLOR_SOFT_IVORY));

        String[] skinNames   = { "Adventurer", "Chicken", "Cow" };
        String[] skinPaths   = {
            "sprites/character/Basic-Charakter-Spritesheet.png",
            "sprites/character/Free-Chicken-Sprites.png",
            "sprites/character/Free-Cow-Sprites.png"
        };
        int[] skinPrices = { 0, Constants.SHOP_PRICE_SKIN_2, Constants.SHOP_PRICE_SKIN_3 };

        // Three cards side-by-side: each 130x180, total 390+2*10=410, start x=(480-410)/2=35
        float cardW = 130f, cardH = 180f;
        float startX = (Constants.WORLD_WIDTH - (3 * cardW + 2 * 10f)) / 2f;
        float cardY = 854f - 260f - cardH; // top-Y=260 → libgdxY=414

        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);

        for (int i = 0; i < 3; i++) {
            final int idx = i;
            float x = startX + i * (cardW + 10f);

            // Skin preview image
            if (game.manager.isLoaded(skinPaths[i])) {
                Image img = new Image(game.manager.get(skinPaths[i], Texture.class));
                img.setSize(80f, 80f);
                img.setPosition(x + (cardW - 80f) / 2f, cardY + 80f);
                g.addActor(img);
            }

            // Name label (top-Y=448 → libgdxY=374)
            Label nameLbl = new Label(skinNames[i], nameStyle);
            nameLbl.setSize(cardW, 32f);
            nameLbl.setPosition(x, 374f);
            nameLbl.setAlignment(Align.center);
            g.addActor(nameLbl);

            // Buy / equip button (top-Y=488 → libgdxY=322)
            boolean isOwned = (skinPrices[i] == 0)
                    || prefs.getBoolean("skin_owned_" + i, i == 0);
            int equippedSkin = prefs.getInteger(Constants.PREF_SKIN, 0);
            String btnLabel = (i == equippedSkin) ? "EQUIPPED"
                    : isOwned ? "EQUIP"
                    : skinPrices[i] + " \u2605";
            TextButton buyBtn = UiFactory.makeButton(btnLabel, buyStyle, cardW, 44f);
            buyBtn.setPosition(x, 322f);
            buyBtn.setColor(isOwned ? Color.valueOf(Constants.COLOR_PRIMARY) : Color.valueOf(Constants.COLOR_ACCENT));
            buyBtn.getLabel().setColor(Color.WHITE);
            buyBtn.addListener(new ChangeListener() {
                @Override public void changed(ChangeEvent e, Actor a) {
                    Preferences p = Gdx.app.getPreferences(Constants.PREFS_NAME);
                    boolean owned = (skinPrices[idx] == 0) || p.getBoolean("skin_owned_" + idx, idx == 0);
                    if (owned) {
                        p.putInteger(Constants.PREF_SKIN, idx);
                        p.flush();
                        playClick();
                    } else if (coinBalance >= skinPrices[idx]) {
                        coinBalance -= skinPrices[idx];
                        p.putInteger(Constants.PREF_COIN_BALANCE, coinBalance);
                        p.putBoolean("skin_owned_" + idx, true);
                        p.putInteger(Constants.PREF_SKIN, idx);
                        p.flush();
                        balanceLabel.setText(String.valueOf(coinBalance));
                        if (game.sfxEnabled)
                            game.manager.get("sounds/sfx/sfx_power_up.ogg", Sound.class).play(1f);
                        ((TextButton) a).setText("EQUIPPED");
                        ((TextButton) a).setColor(Color.valueOf(Constants.COLOR_PRIMARY));
                    }
                }
            });
            g.addActor(buyBtn);
        }
        return g;
    }

    private Group buildPowerUpsGroup() {
        Group g = new Group();
        TextButton.TextButtonStyle buyStyle = UiFactory.makeRectStyle(game.manager, game.fontSmall);
        Label.LabelStyle nameStyle  = new Label.LabelStyle(game.fontSmall, Color.valueOf(Constants.COLOR_SOFT_IVORY));
        Label.LabelStyle descStyle  = new Label.LabelStyle(game.fontSmall, Color.valueOf(Constants.COLOR_SIGNAL_TEAL));

        String[] puNames = { "Shield", "Coin Magnet", "2x Score" };
        String[] puDescs = {
            "5 sec invincibility",
            "Auto-collect coins 10s",
            "Double points next run"
        };
        String[] puPrefKeys = {
            Constants.PREF_SHIELD_OWNED,
            Constants.PREF_MAGNET_OWNED,
            Constants.PREF_2X_OWNED
        };
        int[] puPrices = {
            Constants.SHOP_PRICE_SHIELD,
            Constants.SHOP_PRICE_MAGNET,
            Constants.SHOP_PRICE_2X_SCORE
        };

        // Stack vertically: first card top-Y=260 → libgdxY=594 (h=80)
        float cardH = 80f, gap = 10f;
        float startY = 594f;

        for (int i = 0; i < 3; i++) {
            final int idx = i;
            float y = startY - i * (cardH + gap);

            Label nameLbl = new Label(puNames[i], nameStyle);
            nameLbl.setPosition(20f, y + 40f);
            g.addActor(nameLbl);

            Label descLbl = new Label(puDescs[i], descStyle);
            descLbl.setPosition(20f, y + 12f);
            g.addActor(descLbl);

            final TextButton buyBtn = UiFactory.makeButton(
                    puPrices[i] + " \u2605", buyStyle, 140f, 44f);
            buyBtn.setPosition(Constants.WORLD_WIDTH - 160f, y + 18f);
            refreshPuButton(buyBtn, puPrefKeys[i], puPrices[i]);
            buyBtn.addListener(new ChangeListener() {
                @Override public void changed(ChangeEvent e, Actor a) {
                    Preferences p = Gdx.app.getPreferences(Constants.PREFS_NAME);
                    boolean alreadyOwned = p.getBoolean(puPrefKeys[idx], false);
                    if (!alreadyOwned && coinBalance >= puPrices[idx]) {
                        coinBalance -= puPrices[idx];
                        p.putInteger(Constants.PREF_COIN_BALANCE, coinBalance);
                        p.putBoolean(puPrefKeys[idx], true);
                        p.flush();
                        balanceLabel.setText(String.valueOf(coinBalance));
                        refreshPuButton(buyBtn, puPrefKeys[idx], puPrices[idx]);
                        if (game.sfxEnabled)
                            game.manager.get("sounds/sfx/sfx_power_up.ogg", Sound.class).play(1f);
                    }
                }
            });
            g.addActor(buyBtn);

            // Horizontal divider
            if (i < 2) {
                Label divider = new Label("─────────────────────────────────", descStyle);
                divider.setPosition(0, y - 4f);
                g.addActor(divider);
            }
        }
        return g;
    }

    private void refreshPuButton(TextButton btn, String prefKey, int price) {
        Preferences p = Gdx.app.getPreferences(Constants.PREFS_NAME);
        boolean owned = p.getBoolean(prefKey, false);
        if (owned) {
            btn.setText("READY");
            btn.setColor(Color.valueOf(Constants.COLOR_ELECTRIC_LIME));
            btn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        } else {
            btn.setText(price + " \u2605");
            btn.setColor(coinBalance >= price
                    ? Color.valueOf(Constants.COLOR_ACCENT)
                    : new Color(0.35f, 0.35f, 0.35f, 1f));
            btn.getLabel().setColor(Color.WHITE);
        }
    }

    private void showTab(int tab) {
        activeTab = tab;
        skinsGroup.setVisible(tab == TAB_SKINS);
        powerUpsGroup.setVisible(tab == TAB_POWERUPS);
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
