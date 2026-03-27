# Figma AI Design Brief — Hop Street

---

## 1. Art Style & Color Palette

Hop Street uses a **stylized low-poly pixel-art hybrid** aesthetic — chunky outlines, bold flat fills with subtle cel-shaded gradients, and a vibrant Saturday-morning-cartoon energy grounded by gritty urban textures. Each of the four zones has its own temperature shift (warm suburb amber → cold neon highway → cool river teal → industrial train-yard rust), but all zones share the same graphic boldness so the UI feels unified. Typography leans into chunky rounded sans — playful but legible at small sizes on mobile. Ambient particle effects (dust motes, rain, sparks) add life without obscuring gameplay.

| Role | Hex | Usage |
|---|---|---|
| Primary — Suburb Amber | `#F4A025` | Zone 1 sky, primary buttons, icon bg |
| Primary — Midnight Asphalt | `#1A1E2E` | Global UI chrome, backgrounds |
| Primary — Signal Teal | `#2ECFC4` | River zone, highlights, safe tiles |
| Primary — Danger Crimson | `#E8334A` | Hazard indicators, game-over flash |
| Accent — Electric Lime | `#C8F021` | Score text, milestone bursts |
| Accent — Soft Ivory | `#F5F0E8` | Panel fills, card outlines |

**Font mood:** Rounded pixel display face (e.g., PressStart2P or Cairovixel) for headlines; clean rounded sans (e.g., Exo2 or YosterIsland) for body/HUD.

---

## 2. App Icon — icon_512.png (512×512px)

**Background:** A deep radial gradient from `#F4A025` (center-warm amber) bleeding outward to `#1A1E2E` (dark navy edge), evoking a streetlight halo at dusk.

**Central symbol:** A single bold cartoon frog mid-leap — viewed from a ¾ front angle, legs tucked, eyes wide — silhouetted against a glowing crosswalk tile square. The tile is white with a fat rounded corner, emitting a soft electric-lime (`#C8F021`) inner glow.

**Glow / shadow:** A two-layer drop shadow behind the frog (first pass: `#E8334A` at 60% opacity, offset 4px; second pass: black at 30% opacity, offset 8px) gives dimensional pop. A radial bloom of Electric Lime pulses outward from the tile beneath the frog.

**Mood:** Energetic, approachable, instantly readable at 48×48px — the frog and glowing tile read as a single iconic shape at any size.

---

## 3. UI Screens (480×854 portrait)

---

### MainMenuScreen

**A) BACKGROUND IMAGE**
A painted dusk suburban street recedes into the horizon in classic vanishing-point perspective, power lines strung overhead, warm amber streetlights beginning to glow. Four stylized zone silhouettes stack the background like layered paper cutouts — suburb rooftops at bottom, highway overpasses mid, river bridge top-mid, train gantry at the horizon. The sky transitions from `#F4A025` near the horizon to `#1A1E2E` at the top. A decorative blank rounded-rectangle panel frame (ivory `#F5F0E8`, 8px border, no fill) sits centered at roughly y=340–520 for the title zone — completely empty inside. Ambient firefly particles drift upward.

**B) BUTTON LAYOUT**
```
PLAY          | top-Y=440px | x=centered        | size=280x64
CHARACTERS    | top-Y=524px | x=centered        | size=280x52
LEADERBOARD   | top-Y=590px | x=centered        | size=280x52
SHOP          | top-Y=656px | x=centered        | size=280x52
SETTINGS      | top-Y=20px  | x=right@20px      | size=52x52
SOUND TOGGLE  | top-Y=20px  | x=right@84px      | size=52x52
TITLE LABEL   | top-Y=180px | x=centered        | size=380x120
```

---

### CharacterSelectScreen

**A) BACKGROUND IMAGE**
A wide low-angle suburban sidewalk tile fills the lower third in warm honey tones. Above it, a sky-gradient background fades `#F4A025` → `#1A1E2E`. Three blank decorative character-card frames (ivory, rounded 16px, inset shadow, no content) are arranged side-by-side at y=280–620, each 130×200px, with faint question-mark watermarks debossed in the frame surface only. A horizontal banner shape (asphalt dark, 12px rounded bar) spans the full width at y=260 — blank, for a header label. Subtle cobblestone texture overlays the lower strip.

**B) BUTTON LAYOUT**
```
BACK          | top-Y=20px  | x=left@20px       | size=120x44
SCREEN TITLE  | top-Y=22px  | x=centered        | size=240x40
← PREV        | top-Y=390px | x=left@12px       | size=52x52
NEXT →        | top-Y=390px | x=right@12px      | size=52x52
SELECT        | top-Y=670px | x=centered        | size=260x60
CHAR NAME     | top-Y=632px | x=centered        | size=220x36
UNLOCK COST   | top-Y=240px | x=centered        | size=180x36
```

---

### GameScreen

**A) BACKGROUND IMAGE**
Zone-adaptive parallax background — for the base export, show the Suburbs zone: a warm amber sky with soft cloud bands in the upper 40%, and a receding low-poly grid of grass-and-sidewalk tiles filling the lower 60% with a gentle top-down tilt perspective. Hazard decorations (parked cars, garden fences) are visible as static environmental art but contain no interactive markers. A blank semi-transparent horizontal HUD strip (`#1A1E2E` at 55% opacity, 854px wide × 80px tall) sits at y=0 for the score area. A second blank strip at y=774 (80px tall) anchors a pause/swipe zone decorative bar.

**B) BUTTON LAYOUT**
```
SCORE LABEL   | top-Y=18px  | x=centered        | size=200x44
ZONE BADGE    | top-Y=18px  | x=left@16px       | size=110x44
LIVES ROW     | top-Y=18px  | x=right@16px      | size=130x44
PAUSE         | top-Y=790px | x=right@20px      | size=52x44
```

---

### ZoneTransitionScreen

**A) BACKGROUND IMAGE**
Full-bleed cinematic wipe composition: the left half shows the departing zone (warm amber suburb tiles fading out), the right half bleeds into the arriving zone (cold midnight highway neon). A diagonal slash line divides them at roughly 35°, edged with a glowing Electric Lime `#C8F021` streak. A large blank decorative badge shape — a hexagonal frame with a thick `#F4A025` stroke, center empty — sits centered at y=300–520 to hold zone announcement text. Motion-blur streaks radiate outward from the center, reinforcing speed.

**B) BUTTON LAYOUT**
```
ZONE NAME     | top-Y=330px | x=centered        | size=320x64
ZONE SUBTITLE | top-Y=406px | x=centered        | size=260x36
CONTINUE TAP  | top-Y=700px | x=centered        | size=300x52
```

---

### GameOverScreen

**A) BACKGROUND IMAGE**
A cracked, scorched version of the active zone tile surface fills the lower half, tiles shattered with red-orange glow (`#E8334A`) bleeding through the cracks. The upper half is a dark vignette `#1A1E2E` with a faint rain or smoke particle system drifting diagonally. A large blank rounded-rectangle panel (ivory `#F5F0E8`, 420×320px, heavy drop shadow in crimson) sits centered at y=260–580 — completely empty, ready for score content. Two smaller blank badge shapes (80×80px each) flank it at y=480 for stat icons.

**B) BUTTON LAYOUT**
```
GAME OVER HDR | top-Y=200px | x=centered        | size=340x70
SCORE DISPLAY | top-Y=290px | x=centered        | size=280x60
BEST DISPLAY  | top-Y=360px | x=centered        | size=220x44
TILES STAT    | top-Y=430px | x=left@90px       | size=120x56
COINS STAT    | top-Y=430px | x=right@90px      | size=120x56
RETRY         | top-Y=610px | x=centered        | size=280x64
MENU          | top-Y=690px | x=centered        | size=280x52
SHARE         | top-Y=754px | x=centered        | size=200x44
```

---

### LeaderboardScreen

**A) BACKGROUND IMAGE**
A stylized trophy podium scene: first, second, third pedestals rendered in low-poly asphalt-and-gold tones occupy the lower 40%, empty on top (no figures). The background sky is `#1A1E2E` with gold star-burst particles drifting down. A tall decorative list-panel frame (dark `#1A1E2E` with `#F4A025` left-edge accent stripe, 440×520px, rounded 12px) sits at y=200 — blank rows inside with subtle alternating-band shading but zero content. A blank banner strip at y=148 spans full width for the screen title area.

**B) BUTTON LAYOUT**
```
BACK          | top-Y=20px  | x=left@20px       | size=120x44
SCREEN TITLE  | top-Y=22px  | x=centered        | size=240x40
TAB GLOBAL    | top-Y=152px | x=left@40px       | size=180x40
TAB FRIENDS   | top-Y=152px | x=right@40px      | size=180x40
ROW 1–10      | top-Y=212px | x=centered        | size=440x46  (×10, 48px stride)
MY RANK ROW   | top-Y=740px | x=centered        | size=440x52
```

---

### AchievementsScreen

**A) BACKGROUND IMAGE**
A star-field background with faint constellation lines in deep navy `#1A1E2E`. A decorative grid of 9 blank achievement-badge frames (hexagonal, 120×120px each, asphalt fill with `#C8F021` border, arranged 3×3) occupies y=200–680 — each frame has a subtle inner emboss but is completely empty. A horizontal banner shape at y=148 (full width, 48px, asphalt dark) anchors the header. Faint golden starburst rays radiate from center-screen behind the grid at low opacity.

**B) BUTTON LAYOUT**
```
BACK          | top-Y=20px  | x=left@20px       | size=120x44
SCREEN TITLE  | top-Y=22px  | x=centered        | size=240x40
BADGE 1–9     | top-Y=200px | x=grid 3×3        | size=120x120 (×9)
BADGE LABEL   | below each badge                | size=100x28
PROGRESS BAR  | top-Y=712px | x=centered        | size=380x28
```

---

### ShopScreen

**A) BACKGROUND IMAGE**
A cozy neon-lit corner-store storefront at night: a flat-illustrated shop counter fills the lower 30% in warm amber and cream tones, neon sign glow (`#2ECFC4`) bouncing off dark asphalt. The upper 70% is deep night sky `#1A1E2E` with subtle bokeh circles. Three blank item-card frames (ivory, rounded 12px, 130×180px each) are arranged side-by-side at y=260–440 — empty inside, with faint price-tag ribbon shapes attached at top-right of each card but blank. A coin-balance decorative strip (asphalt, full width, 52px) sits at y=90.

**B) BUTTON LAYOUT**
```
BACK          | top-Y=20px  | x=left@20px       | size=120x44
COIN BALANCE  | top-Y=20px  | x=right@20px      | size=160x44
SCREEN TITLE  | top-Y=22px  | x=centered        | size=200x40
TAB SKINS     | top-Y=100px | x=left@20px       | size=140x40
TAB POWERUPS  | top-Y=100px | x=centered        | size=140x40
TAB REMOVE ADS| top-Y=100px | x=right@20px      | size=140x40
ITEM 1–3 NAME | top-Y=448px | x=per card        | size=120x32
ITEM 1–3 BUY  | top-Y=488px | x=per card        | size=120x44
RESTORE       | top-Y=800px | x=centered        | size=220x40
```

---

### SettingsScreen

**A) BACKGROUND IMAGE**
A clean dark-mode UI backdrop: `#1A1E2E` base with a subtle diagonal crosshatch texture at 8% opacity in asphalt grey. A large blank settings-panel frame (rounded 16px, ivory border 2px, dark fill, 440×580px) sits centered at y=140 — it contains blank horizontal divider rules at regular 64px intervals but zero content. Soft Electric Lime `#C8F021` ambient glow bleeds from the bottom-center as a gradient fog layer. Corner decorations are small gear-cog outlines (decorative only, not interactive icons).

**B) BUTTON LAYOUT**
```
BACK          | top-Y=20px  | x=left@20px       | size=120x44
SCREEN TITLE  | top-Y=22px  | x=centered        | size=240x40
MUSIC TOGGLE  | top-Y=172px | x=right@40px      | size=80x40
SFX TOGGLE    | top-Y=236px | x=right@40px      | size=80x40
VIBRATION TOG | top-Y=300px | x=right@40px      | size=80x40
NOTIF TOGGLE  | top-Y=364px | x=right@40px      | size=80x40
LANGUAGE SEL  | top-Y=428px | x=right@40px      | size=140x40
PRIVACY POLICY| top-Y=510px | x=centered        | size=260x44
RATE US       | top-Y=564px | x=centered        | size=260x44
ROW LABELS    | top-Y=per row | x=left@60px     | size=200x40
```

---

### HowToPlayScreen

**A) BACKGROUND IMAGE**
A bright instructional scene: a top-down isometric Suburbs street grid occupies the lower 60% in warm amber and cream tones, clearly showing four lane types (grass, road, river, rail) as distinct color bands — but all empty, no characters or hazards. The upper 40% is a warm `#F4A025` sky. Four blank decorative instruction-card frames (ivory, 200×100px each, stacked vertically at x=center, y=180–560, separated by 16px gaps) provide placeholder panels. Swipe-arrow silhouettes (directional chevrons, `#C8F021`) are baked into the art around the mini-map as decorative guides.

**B) BUTTON LAYOUT**
```
BACK          | top-Y=20px  | x=left@20px       | size=120x44
SCREEN TITLE  | top-Y=22px  | x=centered        | size=240x40
STEP 1 LABEL  | top-Y=188px | x=centered        | size=360x36
STEP 2 LABEL  | top-Y=304px | x=centered        | size=360x36
STEP 3 LABEL  | top-Y=420px | x=centered        | size=360x36
STEP 4 LABEL  | top-Y=536px | x=centered        | size=360x36
GOT IT        | top-Y=720px | x=centered        | size=280x60
```

---

## 4. Export Checklist

```
- icon_512.png (512x512)
- ui/main_menu.png (480x854)
- ui/character_select.png (480x854)
- ui/game_screen.png (480x854)
- ui/zone_transition.png (480x854)
- ui/game_over.png (480x854)
- ui/leaderboard.png (480x854)
- ui/achievements.png (480x854)
- ui/shop.png (480x854)
- ui/settings.png (480x854)
- ui/how_to_play.png (480x854)
- feature_banner.png (1024x500)
```

---

## 5. Feature Banner — feature_banner.png (1024×500 landscape)

A wide cinematic street-crossing scene rendered in the same stylized low-poly cartoon style. The environment shows all four zones compressed into a single heroic composition: Suburbs on the far left (amber warmth, white picket fences), Highway cutting diagonally through the center (neon-lit asphalt, blurred headlights), River flowing in the mid-right (teal water, lily pads), and Train Yard glimpsed on the far right (industrial rust and steam). The main character — the bold cartoon frog — stands center-foreground on a glowing crosswalk tile, mid-leap pose, facing the viewer at a slight ¾ angle, framed by a radial Electric Lime `#C8F021` halo. The game title **"HOP STREET"** is rendered in a thick rounded pixel-display font, left-center-aligned, starting at approximately x=60 y=140, with each letter filled `#F5F0E8` ivory and outlined in `#1A1E2E` 6px stroke, underscored by a bold `#E8334A` slash. A tagline "How far can you hop?" sits beneath in a smaller Exo2 italic, `#F4A025`. The overall mood is energetic, colorful, and instantly communicates an urban obstacle-hopping arcade experience. Full bleed, no device frame, no rounded corners.