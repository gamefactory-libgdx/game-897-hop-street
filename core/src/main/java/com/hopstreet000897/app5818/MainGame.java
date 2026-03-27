package com.hopstreet000897.app5818;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.Texture;
import com.hopstreet000897.app5818.screens.MainMenuScreen;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;

public class MainGame extends Game {

    public SpriteBatch  batch;
    public AssetManager manager;

    // Fonts (generated once, shared across all screens)
    public BitmapFont fontTitle;   // GaliverSans — headlines, zone names
    public BitmapFont fontBody;    // YosterIsland — buttons, HUD labels
    public BitmapFont fontSmall;   // YosterIsland small — leaderboard rows
    public BitmapFont fontScore;   // GaliverSans large — score display

    // Audio state
    public boolean musicEnabled    = true;
    public boolean sfxEnabled      = true;
    public boolean vibrationEnabled = true;
    public Music   currentMusic    = null;

    @Override
    public void create() {
        batch   = new SpriteBatch();
        manager = new AssetManager();

        generateFonts();
        loadCoreAssets();
        manager.finishLoading();

        setScreen(new MainMenuScreen(this));
    }

    // ── Font generation ───────────────────────────────────────────────────────

    private void generateFonts() {
        FreeTypeFontGenerator titleGen = new FreeTypeFontGenerator(
                Gdx.files.internal("fonts/GaliverSans.ttf"));
        FreeTypeFontGenerator bodyGen  = new FreeTypeFontGenerator(
                Gdx.files.internal("fonts/YosterIsland.ttf"));

        FreeTypeFontParameter param = new FreeTypeFontParameter();

        // fontBody — 28px
        param.size        = 28;
        param.borderWidth = 2;
        param.borderColor = new Color(0f, 0f, 0f, 0.85f);
        fontBody = bodyGen.generateFont(param);

        // fontSmall — 18px
        param.size        = 18;
        param.borderWidth = 1;
        fontSmall = bodyGen.generateFont(param);

        // fontTitle — 52px
        param.size        = 52;
        param.borderWidth = 3;
        param.borderColor = new Color(0f, 0f, 0f, 0.85f);
        fontTitle = titleGen.generateFont(param);

        // fontScore — 64px
        param.size        = 64;
        param.borderWidth = 3;
        fontScore = titleGen.generateFont(param);

        titleGen.dispose();
        bodyGen.dispose();
    }

    // ── Core asset loading (UI chrome always needed) ──────────────────────────

    private void loadCoreAssets() {
        // Button sprites
        manager.load("ui/buttons/button_rectangle_depth_gradient.png", Texture.class);
        manager.load("ui/buttons/button_rectangle_depth_flat.png",     Texture.class);
        manager.load("ui/buttons/button_round_depth_gradient.png",     Texture.class);
        manager.load("ui/buttons/button_round_depth_flat.png",         Texture.class);
        manager.load("ui/buttons/star.png",                            Texture.class);
        manager.load("ui/buttons/star_outline.png",                    Texture.class);

        // Settings gear icon
        manager.load("ui/icons/settings_gear.png",                     Texture.class);

        // UI screen backgrounds
        manager.load("ui/main_menu.png",         Texture.class);
        manager.load("ui/character_select.png",  Texture.class);
        manager.load("ui/game_screen.png",       Texture.class);
        manager.load("ui/zone_transition.png",   Texture.class);
        manager.load("ui/game_over.png",         Texture.class);
        manager.load("ui/leaderboard.png",       Texture.class);
        manager.load("ui/achievements.png",      Texture.class);
        manager.load("ui/shop.png",              Texture.class);
        manager.load("ui/settings.png",          Texture.class);
        manager.load("ui/how_to_play.png",       Texture.class);

        // Music
        manager.load("sounds/music/music_menu.ogg",      Music.class);
        manager.load("sounds/music/music_gameplay.ogg",  Music.class);
        manager.load("sounds/music/music_game_over.ogg", Music.class);

        // SFX
        manager.load("sounds/sfx/sfx_button_click.ogg",   Sound.class);
        manager.load("sounds/sfx/sfx_button_back.ogg",    Sound.class);
        manager.load("sounds/sfx/sfx_toggle.ogg",         Sound.class);
        manager.load("sounds/sfx/sfx_coin.ogg",           Sound.class);
        manager.load("sounds/sfx/sfx_jump.ogg",           Sound.class);
        manager.load("sounds/sfx/sfx_hit.ogg",            Sound.class);
        manager.load("sounds/sfx/sfx_game_over.ogg",      Sound.class);
        manager.load("sounds/sfx/sfx_level_complete.ogg", Sound.class);
        manager.load("sounds/sfx/sfx_power_up.ogg",       Sound.class);
        manager.load("sounds/sfx/sfx_collect.ogg",        Sound.class);
    }

    // ── Music helpers ─────────────────────────────────────────────────────────

    public void playMusic(String path) {
        Music requested = manager.get(path, Music.class);
        if (requested == currentMusic && currentMusic.isPlaying()) return;
        if (currentMusic != null) currentMusic.stop();
        currentMusic = requested;
        currentMusic.setLooping(true);
        currentMusic.setVolume(0.7f);
        if (musicEnabled) currentMusic.play();
    }

    public void playMusicOnce(String path) {
        if (currentMusic != null) currentMusic.stop();
        currentMusic = manager.get(path, Music.class);
        currentMusic.setLooping(false);
        currentMusic.setVolume(0.7f);
        if (musicEnabled) currentMusic.play();
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    @Override
    public void render() {
        super.render();
    }

    @Override
    public void dispose() {
        super.dispose();
        batch.dispose();
        manager.dispose();
        fontTitle.dispose();
        fontBody.dispose();
        fontSmall.dispose();
        fontScore.dispose();
    }
}
