package com.hopstreet000897.app5818;

public class Constants {

    // ── Viewport ──────────────────────────────────────────────────────────────
    public static final float WORLD_WIDTH  = 480f;
    public static final float WORLD_HEIGHT = 854f;

    // ── Color palette (Hop Street) ────────────────────────────────────────────
    public static final String COLOR_SUBURB_AMBER   = "#F4A025";
    public static final String COLOR_ASPHALT        = "#1A1E2E";
    public static final String COLOR_SIGNAL_TEAL    = "#2ECFC4";
    public static final String COLOR_DANGER_CRIMSON = "#E8334A";
    public static final String COLOR_ELECTRIC_LIME  = "#C8F021";
    public static final String COLOR_SOFT_IVORY     = "#F5F0E8";

    // Aliases for UiFactory tinting
    public static final String COLOR_PRIMARY = COLOR_SUBURB_AMBER;
    public static final String COLOR_ACCENT  = COLOR_DANGER_CRIMSON;
    public static final String COLOR_BG      = COLOR_ASPHALT;

    // ── Gameplay ───────────────────────────────────────────────────────────────
    public static final float  PLAYER_SIZE          = 48f;      // world units
    public static final float  TILE_SIZE            = 80f;      // world units per lane tile
    public static final float  LANE_HEIGHT          = 80f;      // vertical size of one lane
    public static final float  SCROLL_SPEED_BASE    = 60f;      // pixels/sec base lane scroll
    public static final float  SCROLL_SPEED_INC     = 2f;       // extra per zone level
    public static final int    LIVES_START          = 3;
    public static final float  INVINCIBLE_DURATION  = 2f;       // sec after hit
    public static final float  COIN_COLLECT_RADIUS  = 30f;      // magnet pickup radius
    public static final float  HOP_DURATION         = 0.18f;    // sec per hop animation

    // ── Zones ─────────────────────────────────────────────────────────────────
    public static final int    ZONE_SUBURBS         = 0;
    public static final int    ZONE_HIGHWAY         = 1;
    public static final int    ZONE_RIVER           = 2;
    public static final int    ZONE_TRAINYARD       = 3;
    public static final int    ZONE_COUNT           = 4;
    public static final int    TILES_PER_ZONE       = 20;       // tiles before zone transition

    // ── Scoring ───────────────────────────────────────────────────────────────
    public static final int    SCORE_PER_TILE       = 10;
    public static final int    SCORE_COIN_VALUE     = 5;        // score added per coin (no shop variant)
    public static final int    COIN_VALUE           = 1;        // coins banked per coin collectible
    public static final int    SCORE_MULTIPLIER_2X  = 2;

    // ── Shop item prices ──────────────────────────────────────────────────────
    public static final int    SHOP_PRICE_SHIELD    = 20;
    public static final int    SHOP_PRICE_MAGNET    = 30;
    public static final int    SHOP_PRICE_2X_SCORE  = 50;
    public static final int    SHOP_PRICE_SKIN_2    = 100;
    public static final int    SHOP_PRICE_SKIN_3    = 150;

    // Power-up durations
    public static final float  POWERUP_SHIELD_DURATION = 5f;
    public static final float  POWERUP_MAGNET_DURATION = 10f;

    // ── Leaderboard ───────────────────────────────────────────────────────────
    public static final int    LEADERBOARD_SIZE     = 10;

    // ── Achievements ─────────────────────────────────────────────────────────
    public static final int    ACH_FIRST_HOP_TILES  = 1;
    public static final int    ACH_10_TILES         = 10;
    public static final int    ACH_50_TILES         = 50;
    public static final int    ACH_100_TILES        = 100;
    public static final int    ACH_SCORE_500        = 500;
    public static final int    ACH_SCORE_1000       = 1000;
    public static final int    ACH_ALL_ZONES        = ZONE_COUNT;
    public static final int    ACH_COINS_50         = 50;
    public static final int    ACH_COINS_200        = 200;

    // ── SharedPreferences keys ────────────────────────────────────────────────
    public static final String PREFS_NAME           = "GamePrefs";
    public static final String PREF_HIGH_SCORE      = "highScore";
    public static final String PREF_TOTAL_TILES     = "totalTiles";
    public static final String PREF_COIN_BALANCE    = "coinBalance";
    public static final String PREF_MUSIC           = "musicEnabled";
    public static final String PREF_SFX             = "sfxEnabled";
    public static final String PREF_VIBRATION       = "vibrationEnabled";
    public static final String PREF_SKIN            = "selectedSkin";
    public static final String PREF_SHIELD_OWNED    = "shieldOwned";
    public static final String PREF_MAGNET_OWNED    = "magnetOwned";
    public static final String PREF_2X_OWNED        = "doubleScoreOwned";
    public static final String PREF_ACH_PREFIX      = "ach_";
    public static final String PREF_MAX_ZONE        = "maxZoneReached";

    // Leaderboard score keys  (score_0 .. score_9)
    public static final String PREF_SCORE_PREFIX    = "score_";

    // ── UI button sizes (world units) ─────────────────────────────────────────
    public static final float  BTN_W_MAIN           = 280f;
    public static final float  BTN_H_MAIN           = 64f;
    public static final float  BTN_W_SECONDARY      = 280f;
    public static final float  BTN_H_SECONDARY      = 52f;
    public static final float  BTN_W_SMALL          = 120f;
    public static final float  BTN_H_SMALL          = 44f;
    public static final float  BTN_ROUND_SIZE       = 52f;
}
