package com.websus.websuscraft;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String TAG = "WebsusCraftActions";

    private GLSurfaceView glView;
    private GLES20Renderer renderer;
    private TextView infoText;
    private Button seedButton, pauseButton, jumpButton, destroyButton, placeButton, inventoryButton;
    private SharedPreferences prefs;
    private float dragSensitivity = 0.005f;
    private int soundPercent = 70;
    private int musicPercent = 70;
    private boolean musicOn = true;
    private final ImageButton[] hotbarButtons = new ImageButton[9];
    private final int[] HOTBAR = {
        Blocks.GRASS, Blocks.DIRT, Blocks.STONE, Blocks.COBBLE, Blocks.PLANKS,
        Blocks.LOG, Blocks.LEAVES, Blocks.SAND, Blocks.BRICK
    };
    /** Hotbar slot that the next pick from the inventory fills. */
    private int hotbarSlot = 0;

    private final Handler saveHandler = new Handler(Looper.getMainLooper());
    private final Runnable autoSave = new Runnable() {
        @Override public void run() {
            saveGame(false);
            saveHandler.postDelayed(this, 30000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Saves live in the app folder: /data/data/com.websus.websuscraft/files/WebsusCraft/saves
        SaveGame.root = new java.io.File(getFilesDir(), "WebsusCraft");
        // Restore the saved hotbar and selected slot before the buttons are built.
        try {
            if (SaveGame.exists(GLES20Renderer.WORLD_NAME)) {
                SaveGame.Data d = SaveGame.readLevel(GLES20Renderer.WORLD_NAME);
                for (int i = 0; i < 9; i++) {
                    int id = i < d.hotbar.length ? d.hotbar[i] : 0;
                    if (id > 0 && id < Blocks.COUNT) HOTBAR[i] = id;
                }
                hotbarSlot = Math.max(0, Math.min(8, d.slot));
            }
        } catch (Exception ignored) {
        }

        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        renderer = new GLES20Renderer();
        loadPrefs();
        glView = new GLSurfaceView(this);
        glView.setEGLContextClientVersion(2);
        glView.setRenderer(renderer);
        glView.setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);

        FrameLayout root = new FrameLayout(this);
        root.addView(glView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Title at top center
        TextView txt = new TextView(this);
        txt.setText("WebsusCraft");
        txt.setTextSize(18);
        txt.setTextColor(0xFFFFFFFF);
        FrameLayout.LayoutParams titleLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        root.addView(txt, titleLp);

        // Small indicator: fps, seed, biome and selected block
        TextView infoText = new TextView(this);
        infoText.setText("FPS: -- / Seed: -- / Biom: --");
        infoText.setTextSize(14);
        infoText.setTextColor(0xFFFFFFFF);
        FrameLayout.LayoutParams infoLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        infoLp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        infoLp.topMargin = dp(32);
        root.addView(infoText, infoLp);
        this.infoText = infoText;

        // Seed button (top left): type a seed and start that world.
        seedButton = new Button(this);
        seedButton.setText("Seed");
        seedButton.setTextSize(14);
        seedButton.setMinWidth(dp(64));
        seedButton.setMinHeight(dp(40));
        FrameLayout.LayoutParams seedLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        seedLp.gravity = Gravity.TOP | Gravity.LEFT;
        seedLp.setMargins(dp(12), dp(8), 0, 0);
        seedButton.setOnClickListener(v -> showSeedDialog());
        root.addView(seedButton, seedLp);

        // Pause button (top right): opens the large pause menu.
        pauseButton = new Button(this);
        pauseButton.setText("II");
        pauseButton.setTextSize(20);
        pauseButton.setMinWidth(dp(64));
        pauseButton.setMinHeight(dp(48));
        FrameLayout.LayoutParams pauseLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pauseLp.gravity = Gravity.TOP | Gravity.RIGHT;
        pauseLp.setMargins(0, dp(8), dp(12), 0);
        pauseButton.setOnClickListener(v -> showPauseMenu());
        root.addView(pauseButton, pauseLp);

        // Update info text periodically (every 500ms) from renderer state
        final Handler handler = new Handler(Looper.getMainLooper());
        final Runnable updateInfo = new Runnable() {
            @Override public void run() {
                if (renderer != null && renderer.player != null && renderer.world != null) {
                    int f = (int) renderer.fpsEma;
                    int b = renderer.selectedBlock;
                    String blockName = b >= 0 && b < Blocks.COUNT ? Lang.block(b) : "--";
                    int biome = renderer.world.biomeAt(
                            (int) Math.floor(renderer.player.x), (int) Math.floor(renderer.player.z));
                    String biomeName = biome >= 0 && biome < World.BIOME_COUNT
                            ? World.BIOME_NAMES[Lang.current][biome] : "--";
                    infoText.setText("FPS: " + f + " / Seed: " + renderer.seed
                            + " / Biom: " + biomeName + " / " + blockName);
                }
                handler.postDelayed(this, 500);
            }
        };
        handler.post(updateInfo);
        saveHandler.postDelayed(autoSave, 30000);

        // Joystick (bottom-left): custom view writes renderer.joyX/joyY
        JoystickView joy = new JoystickView(this, renderer);
        int joySize = dp(140);
        FrameLayout.LayoutParams joyLp = new FrameLayout.LayoutParams(joySize, joySize);
        joyLp.gravity = Gravity.BOTTOM | Gravity.LEFT;
        joyLp.setMargins(dp(16), 0, 0, dp(16));
        root.addView(joy, joyLp);

        // Jump button (bottom-right, large)
        jumpButton = new Button(this);
        Button jump = jumpButton;
        jump.setText(Lang.t(Lang.JUMP));
        jump.setTextSize(18);
        jump.setMinimumWidth(dp(110));
        jump.setMinimumHeight(dp(56));
        FrameLayout.LayoutParams jumpLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        jumpLp.gravity = Gravity.BOTTOM | Gravity.RIGHT;
        jumpLp.setMargins(0, 0, dp(24), dp(40));
        jump.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getActionMasked() == MotionEvent.ACTION_DOWN) renderer.jumpHeld = true;
                else if (e.getActionMasked() == MotionEvent.ACTION_UP
                        || e.getActionMasked() == MotionEvent.ACTION_CANCEL) renderer.jumpHeld = false;
                return true;
            }
        });
        root.addView(jump, jumpLp);

        // Destroy button (bottom-right, above jump)
        destroyButton = new Button(this);
        Button destroy = destroyButton;
        destroy.setText(Lang.t(Lang.DESTROY));
        destroy.setTextSize(18);
        destroy.setMinimumWidth(dp(110));
        destroy.setMinimumHeight(dp(56));
        FrameLayout.LayoutParams destroyLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        destroyLp.gravity = Gravity.BOTTOM | Gravity.RIGHT;
        destroyLp.setMargins(0, 0, dp(24), dp(128));
        destroy.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getActionMasked() == MotionEvent.ACTION_DOWN) renderer.destroyHeld = true;
                else if (e.getActionMasked() == MotionEvent.ACTION_UP
                        || e.getActionMasked() == MotionEvent.ACTION_CANCEL) renderer.destroyHeld = false;
                return true;
            }
        });
        root.addView(destroy, destroyLp);

        // Place button (bottom-right, above destroy)
        placeButton = new Button(this);
        Button place = placeButton;
        place.setText(Lang.t(Lang.PLACE));
        place.setTextSize(18);
        place.setMinimumWidth(dp(110));
        place.setMinimumHeight(dp(56));
        FrameLayout.LayoutParams placeLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        placeLp.gravity = Gravity.BOTTOM | Gravity.RIGHT;
        placeLp.setMargins(0, 0, dp(24), dp(216));
        place.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getActionMasked() == MotionEvent.ACTION_DOWN) renderer.placeHeld = true;
                else if (e.getActionMasked() == MotionEvent.ACTION_UP
                        || e.getActionMasked() == MotionEvent.ACTION_CANCEL) renderer.placeHeld = false;
                return true;
            }
        });
        root.addView(place, placeLp);

        // Hotbar (bottom center): block icons loaded from the PNG textures
        // that ship inside the APK (res/drawable-nodpi/block_<id>.png).
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        int cell = dp(46);
        for (int i = 0; i < HOTBAR.length; i++) {
            final int index = i;
            ImageButton b = new ImageButton(this);
            b.setPadding(dp(4), dp(4), dp(4), dp(4));
            b.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
            int rid = getResources().getIdentifier("block_" + HOTBAR[i], "drawable", getPackageName());
            if (rid != 0) b.setImageResource(rid);
            b.setBackgroundColor(0x66000000);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(cell, cell);
            lp.setMargins(dp(3), 0, dp(3), 0);
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> {
                hotbarSlot = index;
                renderer.buildBlock = HOTBAR[index];
                Toast.makeText(this, Lang.t(Lang.BLOCK_PREFIX) + Lang.block(HOTBAR[index]), Toast.LENGTH_SHORT).show();
                highlight(index);
            });
            hotbarButtons[i] = b;
            bar.addView(b);
        }
        FrameLayout.LayoutParams barLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        barLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        barLp.bottomMargin = dp(10);
        root.addView(bar, barLp);
        highlight(hotbarSlot);

        // Inventory button (above the hotbar, left of center): the full block
        // list, one touch picks a block for the marked hotbar slot.
        inventoryButton = new Button(this);
        Button inv = inventoryButton;
        inv.setText(Lang.t(Lang.INVENTORY));
        inv.setTextSize(15);
        inv.setMinWidth(dp(96));
        inv.setMinHeight(dp(44));
        inv.setOnClickListener(v -> {
            Sound.play("open");
            showInventoryDialog();
        });
        FrameLayout.LayoutParams invLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        invLp.gravity = Gravity.BOTTOM | Gravity.LEFT;
        invLp.setMargins(dp(16), 0, 0, dp(170));
        root.addView(inv, invLp);
        inv.bringToFront();

        // Camera drag on the GL view. Buttons, joystick and hotbar sit above
        // it and receive their own touches first, so this listener only
        // handles drags that start on the world.
        glView.setOnTouchListener(new View.OnTouchListener() {
            float lastX, lastY;
            boolean down;
            @Override public boolean onTouch(View v, MotionEvent e) {
                int action = e.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    lastX = e.getX(); lastY = e.getY(); down = true; return true;
                }
                if (action == MotionEvent.ACTION_MOVE && down && renderer.player != null) {
                    float dx = e.getX() - lastX;
                    float dy = e.getY() - lastY;
                    renderer.player.yaw += dx * dragSensitivity;
                    renderer.player.pitch = clampPitch(renderer.player.pitch - dy * dragSensitivity);
                    lastX = e.getX(); lastY = e.getY();
                    return true;
                }
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    down = false;
                }
                return true;
            }
        });

        // Ensure overlay views are above GL surface and clickable
        root.setOnClickListener(null);
        txt.bringToFront();
        infoText.bringToFront();
        seedButton.bringToFront();
        pauseButton.bringToFront();
        joy.bringToFront();
        jump.bringToFront();
        destroy.bringToFront();
        place.bringToFront();
        bar.bringToFront();

        setContentView(root);
        updateTexts();
    }

    /** Reads the saved Android settings and applies them. */
    private void loadPrefs() {
        prefs = getSharedPreferences("wsc_settings", MODE_PRIVATE);
        renderer.setRenderDistChunks(prefs.getInt("dist", 4));
        renderer.setFov(prefs.getFloat("fov", 75f));
        dragSensitivity = prefs.getFloat("sens", 0.005f);
        soundPercent = prefs.getInt("sound", 70);
        musicPercent = prefs.getInt("music", 70);
        musicOn = prefs.getInt("musicOn", 1) == 1;
        Lang.current = prefs.getInt("lang", Lang.LOTIN);
        if (Lang.current < 0 || Lang.current > 3) Lang.current = Lang.LOTIN;
        Sound.init(this);
        applySound();
    }

    /** Pushes the sound and music settings to the Android sound engine. */
    private void applySound() {
        Sound.configure(this, musicPercent / 100f, soundPercent / 100f, soundPercent / 100f, musicOn);
    }

    /** Refreshes the texts of the always-visible buttons after a language change. */
    private void updateTexts() {
        if (jumpButton != null) jumpButton.setText(Lang.t(Lang.JUMP));
        if (destroyButton != null) destroyButton.setText(Lang.t(Lang.DESTROY));
        if (placeButton != null) placeButton.setText(Lang.t(Lang.PLACE));
        if (inventoryButton != null) inventoryButton.setText(Lang.t(Lang.INVENTORY));
    }

    /** Writes the world at once. */
    private void saveGame(boolean tell) {
        if (renderer == null) return;
        boolean ok = renderer.saveWorld(HOTBAR, hotbarSlot);
        if (tell) {
            Toast.makeText(this, ok ? "Saqlandi" : "Saqlanmadi", Toast.LENGTH_SHORT).show();
        }
    }

    /** Minecraft-like pause menu with big touch buttons. */
    private void showPauseMenu() {
        saveGame(false);
        glView.setRenderMode(GLSurfaceView.RENDERMODE_WHEN_DIRTY);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(16), dp(20), dp(16));

        TextView title = new TextView(this);
        title.setText(Lang.t(Lang.PAUSE_TITLE));
        title.setTextSize(22);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, dp(12));
        box.addView(title);

        final AlertDialog[] holder = new AlertDialog[1];
        String[] labels = {Lang.t(Lang.RESUME), Lang.t(Lang.SAVE_BUTTON),
                Lang.t(Lang.SETTINGS_TITLE), Lang.t(Lang.NEW_WORLD), Lang.t(Lang.QUIT)};
        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            Button b = new Button(this);
            b.setText(labels[i]);
            b.setTextSize(18);
            b.setMinHeight(dp(56));
            b.setOnClickListener(v -> {
                if (index == 0) {
                    holder[0].dismiss();
                } else if (index == 1) {
                    saveGame(true);
                } else if (index == 2) {
                    holder[0].dismiss();
                    showSettingsDialog(this::showPauseMenu);
                } else if (index == 3) {
                    holder[0].dismiss();
                    showSeedDialog();
                } else {
                    saveGame(false);
                    holder[0].dismiss();
                    finish();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, dp(4), 0, dp(4));
            box.addView(b, lp);
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(box)
                .setCancelable(false)
                .create();
        holder[0] = dialog;
        dialog.setOnDismissListener(d -> glView.setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY));
        dialog.show();
    }

    /** Settings window with large touch buttons: distance, FOV, sound, sensitivity, language. */
    private void showSettingsDialog(Runnable onBack) {
        glView.setRenderMode(GLSurfaceView.RENDERMODE_WHEN_DIRTY);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(16), dp(20), dp(16));

        TextView title = new TextView(this);
        title.setText(Lang.t(Lang.SETTINGS_TITLE));
        title.setTextSize(22);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, dp(12));
        box.addView(title);

        final AlertDialog[] holder = new AlertDialog[1];

        // Render distance
        final int[] dist = {renderer.clampDist()};
        final TextView[] distVal = new TextView[1];
        stepperRow(box, Lang.t(Lang.DIST), dist[0] + " " + Lang.t(Lang.CHUNK_UNIT), distVal,
                v -> {
                    dist[0] = Math.max(2, dist[0] - 1);
                    renderer.setRenderDistChunks(dist[0]);
                    prefs.edit().putInt("dist", dist[0]).apply();
                    distVal[0].setText(dist[0] + " " + Lang.t(Lang.CHUNK_UNIT));
                },
                v -> {
                    dist[0] = Math.min(8, dist[0] + 1);
                    renderer.setRenderDistChunks(dist[0]);
                    prefs.edit().putInt("dist", dist[0]).apply();
                    distVal[0].setText(dist[0] + " " + Lang.t(Lang.CHUNK_UNIT));
                });

        // Field of view 60..110
        final float[] fovV = {Math.max(60f, Math.min(110f, renderer.fov))};
        final TextView[] fovVal = new TextView[1];
        stepperRow(box, Lang.t(Lang.FOV), ((int) fovV[0]) + "°", fovVal,
                v -> {
                    fovV[0] = Math.max(60f, fovV[0] - 5f);
                    renderer.setFov(fovV[0]);
                    prefs.edit().putFloat("fov", fovV[0]).apply();
                    fovVal[0].setText(((int) fovV[0]) + "°");
                },
                v -> {
                    fovV[0] = Math.min(110f, fovV[0] + 5f);
                    renderer.setFov(fovV[0]);
                    prefs.edit().putFloat("fov", fovV[0]).apply();
                    fovVal[0].setText(((int) fovV[0]) + "°");
                });

        // Sound (music stream volume)
        final int[] snd = {soundPercent};
        final TextView[] sndVal = new TextView[1];
        stepperRow(box, Lang.t(Lang.SOUND), snd[0] + "%", sndVal,
                v -> {
                    snd[0] = Math.max(0, snd[0] - 10);
                    soundPercent = snd[0];
                    applySound();
                    prefs.edit().putInt("sound", snd[0]).apply();
                    sndVal[0].setText(snd[0] + "%");
                },
                v -> {
                    snd[0] = Math.min(100, snd[0] + 10);
                    soundPercent = snd[0];
                    applySound();
                    Sound.play("click");
                    prefs.edit().putInt("sound", snd[0]).apply();
                    sndVal[0].setText(snd[0] + "%");
                });

        // Music volume 0..100
        final int[] mus = {musicPercent};
        final TextView[] musVal = new TextView[1];
        stepperRow(box, Lang.t(Lang.SND_MUSIC), mus[0] + "%", musVal,
                v -> {
                    mus[0] = Math.max(0, mus[0] - 10);
                    musicPercent = mus[0];
                    applySound();
                    prefs.edit().putInt("music", mus[0]).apply();
                    musVal[0].setText(mus[0] + "%");
                },
                v -> {
                    mus[0] = Math.min(100, mus[0] + 10);
                    musicPercent = mus[0];
                    applySound();
                    prefs.edit().putInt("music", mus[0]).apply();
                    musVal[0].setText(mus[0] + "%");
                });

        // Music on/off button
        Button musicBtn = new Button(this);
        musicBtn.setText(Lang.t(Lang.SND_MUSIC) + ": " + Lang.t(musicOn ? Lang.ON : Lang.OFF));
        musicBtn.setTextSize(18);
        musicBtn.setAllCaps(false);
        musicBtn.setMinHeight(dp(52));
        musicBtn.setOnClickListener(v -> {
            musicOn = !musicOn;
            prefs.edit().putInt("musicOn", musicOn ? 1 : 0).apply();
            applySound();
            musicBtn.setText(Lang.t(Lang.SND_MUSIC) + ": " + Lang.t(musicOn ? Lang.ON : Lang.OFF));
        });
        LinearLayout.LayoutParams mbp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mbp.setMargins(0, dp(6), 0, dp(4));
        box.addView(musicBtn, mbp);

        // Controls sensitivity 0.002..0.010
        final float[] sensV = {dragSensitivity};
        final TextView[] sensVal = new TextView[1];
        stepperRow(box, Lang.t(Lang.SENS), String.format(java.util.Locale.US, "%.1f", sensV[0] * 1000f), sensVal,
                v -> {
                    sensV[0] = Math.max(0.002f, sensV[0] - 0.001f);
                    dragSensitivity = sensV[0];
                    prefs.edit().putFloat("sens", sensV[0]).apply();
                    sensVal[0].setText(String.format(java.util.Locale.US, "%.1f", sensV[0] * 1000f));
                },
                v -> {
                    sensV[0] = Math.min(0.010f, sensV[0] + 0.001f);
                    dragSensitivity = sensV[0];
                    prefs.edit().putFloat("sens", sensV[0]).apply();
                    sensVal[0].setText(String.format(java.util.Locale.US, "%.1f", sensV[0] * 1000f));
                });

        // Language: one big button that cycles through the four languages.
        Button langBtn = new Button(this);
        langBtn.setText(Lang.t(Lang.TITLE_LANG) + ": " + Lang.LANGS[Lang.current]);
        langBtn.setTextSize(18);
        langBtn.setAllCaps(false);
        langBtn.setMinHeight(dp(56));
        langBtn.setOnClickListener(v -> {
            Lang.current = (Lang.current + 1) % 4;
            prefs.edit().putInt("lang", Lang.current).apply();
            updateTexts();
            holder[0].dismiss();
            showSettingsDialog(onBack);
        });
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.setMargins(0, dp(8), 0, dp(4));
        box.addView(langBtn, llp);

        Button back = new Button(this);
        back.setText(Lang.t(Lang.BACK));
        back.setTextSize(18);
        back.setAllCaps(false);
        back.setMinHeight(dp(56));
        back.setOnClickListener(v -> {
            holder[0].dismiss();
            if (onBack != null) onBack.run();
        });
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.setMargins(0, dp(10), 0, 0);
        box.addView(back, blp);

        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        scroll.addView(box);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(scroll)
                .setCancelable(false)
                .create();
        holder[0] = dialog;
        dialog.show();
    }

    /** One settings row: label, minus button, value, plus button. */
    private void stepperRow(LinearLayout box, String label, String valueText, TextView[] valueOut,
                            View.OnClickListener dec, View.OnClickListener inc) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(4), 0, dp(4));
        TextView name = new TextView(this);
        name.setText(label);
        name.setTextSize(16);
        name.setTextColor(0xFFFFFFFF);
        row.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Button minus = new Button(this);
        minus.setText("<");
        minus.setTextSize(20);
        minus.setAllCaps(false);
        minus.setMinWidth(dp(56));
        minus.setMinimumWidth(dp(56));
        minus.setMinHeight(dp(52));
        minus.setMinimumHeight(dp(52));
        minus.setOnClickListener(dec);
        row.addView(minus);
        TextView val = new TextView(this);
        val.setText(valueText);
        val.setTextSize(16);
        val.setTextColor(0xFFFFFF88);
        val.setGravity(Gravity.CENTER);
        row.addView(val, new LinearLayout.LayoutParams(dp(96), ViewGroup.LayoutParams.WRAP_CONTENT));
        valueOut[0] = val;
        Button plus = new Button(this);
        plus.setText(">");
        plus.setTextSize(20);
        plus.setAllCaps(false);
        plus.setMinWidth(dp(56));
        plus.setMinimumWidth(dp(56));
        plus.setMinHeight(dp(52));
        plus.setMinimumHeight(dp(52));
        plus.setOnClickListener(inc);
        row.addView(plus);
        box.addView(row);
    }

    /** Marks the chosen hotbar slot. */
    private void highlight(int index) {
        for (int i = 0; i < hotbarButtons.length; i++) {
            if (hotbarButtons[i] == null) continue;
            hotbarButtons[i].setBackgroundColor(i == index ? 0xCCFFFFFF : 0x66000000);
        }
    }

    /** All blocks with their Uzbek names, as a touch grid. A pick fills the
     *  marked hotbar slot. */
    /** Block list grouped by category, as a touch grid. A pick fills the
     *  marked hotbar slot. Items show here too, but only blocks can be placed. */
    private void showInventoryDialog() {
        android.util.Log.i(TAG, "inventory dialog open, slot=" + (hotbarSlot + 1));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        final LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        android.widget.HorizontalScrollView tabScroll = new android.widget.HorizontalScrollView(this);
        tabScroll.addView(tabs);
        root.addView(tabScroll);

        final android.widget.GridLayout grid = new android.widget.GridLayout(this);
        grid.setColumnCount(4);
        grid.setPadding(dp(8), dp(8), dp(8), dp(8));
        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        scroll.addView(grid);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(Lang.t(Lang.INV_TITLE) + " - " + (hotbarSlot + 1))
                .setView(root)
                .setNegativeButton(Lang.t(Lang.INV_CLOSE), null)
                .create();

        final String[] catNames = {Lang.t(Lang.INV_TAB_ALL), Lang.t(Lang.INV_TAB_NATURAL),
                Lang.t(Lang.INV_TAB_WOOD), Lang.t(Lang.INV_TAB_ORE),
                Lang.t(Lang.INV_TAB_BUILD), Lang.t(Lang.INV_TAB_WOOL), Lang.t(Lang.INV_TAB_ITEM)};
        final Button[] tabButtons = new Button[catNames.length];
        for (int c = 0; c < catNames.length; c++) {
            final int cat = c;
            Button b = new Button(this);
            b.setText(catNames[c]);
            b.setTextSize(11);
            b.setAllCaps(false);
            b.setMinWidth(0);
            b.setMinimumWidth(0);
            b.setMinHeight(0);
            b.setMinimumHeight(0);
            b.setPadding(dp(8), dp(2), dp(8), dp(2));
            b.setOnClickListener(v -> {
                fillInventoryGrid(grid, cat, dialog);
                for (int k = 0; k < tabButtons.length; k++) {
                    if (tabButtons[k] != null) {
                        tabButtons[k].setBackgroundColor(k == cat ? 0xCCFFFFFF : 0x22000000);
                    }
                }
            });
            tabButtons[c] = b;
            tabs.addView(b);
        }
        tabButtons[0].setBackgroundColor(0xCCFFFFFF);
        fillInventoryGrid(grid, 0, dialog);
        dialog.show();
    }

    /** Fills the inventory grid with one category: 0 is all. */
    private void fillInventoryGrid(android.widget.GridLayout grid, int cat, AlertDialog dialog) {
        grid.removeAllViews();
        for (int id = 1; id < Blocks.COUNT; id++) {
            if (cat != 0 && Blocks.CAT_OF[id] != cat) continue;
            final int blockId = id;
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setPadding(dp(4), dp(4), dp(4), dp(6));
            ImageButton icon = new ImageButton(this);
            icon.setPadding(dp(3), dp(3), dp(3), dp(3));
            icon.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
            icon.setBackgroundColor(0x22000000);
            int rid = getResources().getIdentifier("block_" + blockId, "drawable", getPackageName());
            if (rid != 0) icon.setImageResource(rid);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(56), dp(56));
            icon.setLayoutParams(ilp);
            TextView name = new TextView(this);
            name.setText(Lang.block(blockId));
            name.setTextSize(9);
            name.setTextColor(0xFFFFFFFF);
            name.setGravity(Gravity.CENTER);
            name.setMaxWidth(dp(64));
            cell.addView(icon);
            cell.addView(name);
            View.OnClickListener pick = v -> {
                if (!Blocks.placeable(blockId)) {
                    Toast.makeText(this, Lang.t(Lang.INV_NOT_PLACE), Toast.LENGTH_SHORT).show();
                    return;
                }
                HOTBAR[hotbarSlot] = blockId;
                ImageButton hb = hotbarButtons[hotbarSlot];
                if (hb != null) {
                    int hr = getResources().getIdentifier("block_" + blockId, "drawable", getPackageName());
                    if (hr != 0) hb.setImageResource(hr);
                }
                renderer.buildBlock = blockId;
                highlight(hotbarSlot);
                android.util.Log.i(TAG, "hotbar " + (hotbarSlot + 1) + " = " + blockId
                        + " (" + Lang.block(blockId) + ")");
                Toast.makeText(this, Lang.t(Lang.BLOCK_PREFIX) + Lang.block(blockId), Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            };
            cell.setOnClickListener(pick);
            icon.setOnClickListener(pick);
            grid.addView(cell, new android.widget.GridLayout.LayoutParams());
        }
    }

    /** Asks for a seed and starts that world. Same seed, same world. */
    private void showSeedDialog() {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setText(Long.toString(renderer.seed));
        new AlertDialog.Builder(this)
                .setTitle(Lang.t(Lang.SEED_TITLE))
                .setMessage(Lang.t(Lang.SEED_MSG))
                .setView(input)
                .setPositiveButton(Lang.t(Lang.START), (d, w) -> {
                    String t = input.getText().toString().trim();
                    long s;
                    if (t.isEmpty()) {
                        s = System.nanoTime();
                    } else {
                        try {
                            s = Long.parseLong(t);
                        } catch (NumberFormatException ex) {
                            s = t.hashCode();
                        }
                    }
                    renderer.requestNewWorld(s);
                    Toast.makeText(this, Lang.t(Lang.TITLE_NEW) + ", seed: " + s, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(Lang.t(Lang.CANCEL), null)
                .show();
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private static double clampPitch(double p) {
        double max = Math.PI / 2 - 0.01;
        if (p > max) return max;
        if (p < -max) return -max;
        return p;
    }

    @Override
    protected void onPause() {
        saveGame(false);
        Sound.release();
        super.onPause();
        glView.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        glView.onResume();
        applySound();
    }

    /** Simple analog joystick: drag the thumb, release to stop. */
    static class JoystickView extends View {
        private final GLES20Renderer r;
        private float cx, cy;
        private float thumbX, thumbY;
        private boolean active;

        JoystickView(android.content.Context ctx, GLES20Renderer r) {
            super(ctx);
            this.r = r;
            setBackground(null);
        }

        @Override
        protected void onSizeChanged(int w, int h, int ow, int oh) {
            super.onSizeChanged(w, h, ow, oh);
            cx = w / 2f; cy = h / 2f;
            thumbX = cx; thumbY = cy;
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            float maxR = Math.min(cx, cy) * 0.85f;
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                case MotionEvent.ACTION_MOVE: {
                    float dx = e.getX() - cx;
                    float dy = e.getY() - cy;
                    float len = (float) Math.hypot(dx, dy);
                    if (len > maxR && len > 0) { dx *= maxR / len; dy *= maxR / len; }
                    thumbX = cx + dx; thumbY = cy + dy;
                    active = true;
                    r.joyX = maxR == 0 ? 0 : dx / maxR;
                    r.joyY = maxR == 0 ? 0 : dy / maxR;
                    invalidate();
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    active = false;
                    thumbX = cx; thumbY = cy;
                    r.joyX = 0; r.joyY = 0;
                    invalidate();
                    return true;
            }
            return super.onTouchEvent(e);
        }

        @Override
        protected void onDraw(android.graphics.Canvas c) {
            super.onDraw(c);
            float baseR = Math.min(cx, cy) * 0.9f;
            float thumbR = baseR * 0.42f;
            android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            p.setColor(0x55000000);
            c.drawCircle(cx, cy, baseR, p);
            p.setColor(active ? 0xCCFFFFFF : 0x99FFFFFF);
            c.drawCircle(thumbX, thumbY, thumbR, p);
        }
    }
}
