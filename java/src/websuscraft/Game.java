package websuscraft;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Robot;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** The game: intro, languages, settings, endless world, chat and LAN. */
public final class Game extends JPanel implements ActionListener, KeyListener, MouseListener,
        MouseMotionListener, MouseWheelListener {

    public static final int INTRO = 0, LANG = 1, TITLE = 2, MODE = 3, MULTIPLAYER = 4,
            SETTINGS = 5, PLAY = 6, PAUSE = 7, INVENTORY = 8, DEAD = 9;

    public static final int SURVIVAL = 0, CREATIVE = 1, HARDCORE = 2;
    public static final int[] MODE_KEY = {Lang.MODE_SURVIVAL, Lang.MODE_CREATIVE, Lang.MODE_HARDCORE};

    public static final int RW = 800, RH = 450, PORT = 25565;
    public static final String VERSION = "3.5.0";

    public int state = INTRO;
    public int mode = SURVIVAL;
    public long seed = 20251210L;

    public World world;
    public final Player player = new Player();
    public Renderer renderer;
    public Net net;
    public final Map<String, double[]> others = new HashMap<>();

    public double fov = 70;
    private double baseFov = 70;
    private double zoom = 1;
    public int renderDistChunks = 8;
    public double brightness = 0.5;
    public double dayTime = 0.35;
    public double sensitivity = 0.0026;
    public boolean debug = false;
    public boolean lowQuality = false;
    public int qualityLevel = 1; // 0=Past, 1=Orta, 2=Yuqori
    public boolean vsync = true;
    public int fpsCap = 0;
    public int particles = 1;
    public double soundVolume = 0.7;
    public boolean flying = false;

    public int health = 20, hunger = 20;
    public double air = 20;

    public String playerName = "O'yinchi";
    private String ipText = "127.0.0.1";
    private String seedText = "20251210";
    public String status = "";

    // Modlar
    public List<Mod> mods = new ArrayList<>();
    public boolean modsEnabled = true;
    private int selectedMod = -1;
    private boolean modError = false;
    private String modErrorMsg = "";

    // Shaderlar
    public List<ShaderData> shaders = new ArrayList<>();
    public String activeShader = "default";

    // Sozlamalar
    public boolean fullscreen = false;
    public int graphicsQuality = 1; // 0=Past, 1=Orta, 2=Yuqori
    public int renderDist = 8;
    public int guiScale = 1; // 1 or 2
    public boolean fog = true;
    public boolean clouds = true;
    public double masterVolume = 0.7;
    public double musicVolume = 0.7;
    public double blockVolume = 0.7;
    /** Music on/off switch in the Sound settings page. */
    public boolean soundEnabled = true;
    public double mouseSensitivity = 0.0026;
    public boolean mouseInvertY = false;
    public String language = "uz";
    // Controls
    public int[] keyBindings = {
        KeyEvent.VK_W, KeyEvent.VK_S, KeyEvent.VK_A, KeyEvent.VK_D, KeyEvent.VK_CONTROL,
        KeyEvent.VK_SPACE, KeyEvent.VK_E, MouseEvent.BUTTON3, MouseEvent.BUTTON1,
        KeyEvent.VK_T, KeyEvent.VK_ESCAPE, KeyEvent.VK_G, KeyEvent.VK_X
    };
    private boolean sprintToggled = false;
    private boolean crouchToggled = false;
    // 0=forward, 1=back, 2=left, 3=right, 4=sprint, 5=jump, 6=inventory, 7=place, 8=break, 9=chat, 10=pause, 11=toggle sprint, 12=toggle crouch
    private int keyBindingIndex = -1;
    private String keyBindingLabel = "";
    private int sectionSelected = -1;
    private MouseEvent lastClick = null;
    private boolean inSectionList = false;

    private final int[] hotbar = {
        Blocks.GRASS, Blocks.DIRT, Blocks.STONE, Blocks.COBBLE, Blocks.PLANKS,
        Blocks.LOG, Blocks.LEAVES, Blocks.SAND, Blocks.BRICK
    };
    private final int[] counts = {64, 64, 64, 64, 64, 64, 64, 64, 64};
    private int slot = 0;
    private double nameTimer = 0;

    private final List<String> chatLines = new ArrayList<>();
    private final List<Double> chatAges = new ArrayList<>();
    private boolean chatOpen = false;
    private String chatText = "";

    private final List<int[]> editLog = new ArrayList<>();
    private int editCursor = 0;

    private final List<double[]> parts = new ArrayList<>();

    private int editField = 0; // 0 none, 1 seed, 2 name, 3 IP

    private final int[] target = new int[6];
    private boolean haveTarget = false;

    private boolean leftDown = false, rightDown = false;
    private int breakX = Integer.MIN_VALUE, breakY = 0, breakZ = 0;
    private double breakTime = 0;

    private double hungerTimer = 0, regenTimer = 0, damageTimer = 0, posTimer = 0;
    private double hurtFlash = 0, introT = 0, moveDist = 0, evictTimer = 0;
    private double stepSoundDist = 0;
    private boolean wasInWater = false;

    /** Folder name of the single player save. */
    public static final String WORLD_NAME = "dunyo";
    private static final double AUTO_SAVE_SECONDS = 30;
    private double autoSaveTimer = 0, savedToast = 0;
    private boolean inGame = false;
    private boolean saving = false;
    /** Shot tool: show the Continue button as enabled. */
    public boolean forceContinue = false;
    /** Shot and bench tools: do not read the player's save. */
    public static boolean skipAutoLoad = false;

    private final BufferedImage frame = new BufferedImage(RW, RH, BufferedImage.TYPE_INT_RGB);
    private BufferedImage dirtBg;

    private final Rectangle[] titleB = new Rectangle[5];
    private final Rectangle[] modeB = new Rectangle[3];
    private final Rectangle seedR = new Rectangle(270, 272, 260, 26);
    private final Rectangle startR = new Rectangle(270, 310, 260, 32);
    private final Rectangle modeBackR = new Rectangle(270, 352, 260, 28);
    private final Rectangle nameR = new Rectangle(270, 140, 260, 26);
    private final Rectangle ipR = new Rectangle(270, 182, 260, 26);
    private final Rectangle hostR = new Rectangle(270, 224, 260, 30);
    private final Rectangle joinR = new Rectangle(270, 260, 260, 30);
    private final Rectangle mpBackR = new Rectangle(270, 300, 260, 28);
    private final Rectangle[] setRows = new Rectangle[32];
    private final Rectangle fullB = new Rectangle(270, 360, 260, 28);
    private final Rectangle settingsBackR = new Rectangle(270, 396, 260, 28);
    private final Rectangle setPrevR = new Rectangle(250, 66, 28, 24);
    private final Rectangle setNextR = new Rectangle(522, 66, 28, 24);
    private final Rectangle[] pauseB = new Rectangle[5];
    private final Rectangle invCloseR = new Rectangle(320, 390, 160, 26);
    private final int invX = 213, invY = 142, invCell = 34;
    private static final int INV_COLS = 11, INV_ROWS = 6;
    private final Rectangle invHotR = new Rectangle(247, 352, 306, 34);
    private final Rectangle[] invTabR = new Rectangle[Blocks.CAT_COUNT];
    private final Rectangle invPrevR = new Rectangle(252, 390, 30, 26);
    private final Rectangle invNextR = new Rectangle(518, 390, 30, 26);
    private int invTab = 0, invPage = 0;
    private long lastSpaceTap = 0;
    private final Rectangle[] deadB = new Rectangle[2];
    private final Rectangle[] langB = new Rectangle[4];
    private final Rectangle langBack = new Rectangle(270, 366, 260, 26);

    private int langBackTo = TITLE;
    private int settingsBack = TITLE;
    private int stateBeforeSettings = TITLE;

    public Runnable fullscreenAction;

    private Robot robot;
    private boolean grabbed = false;
    private boolean movingMouse = false;
    private boolean running = false;
    private long lastNanos = System.nanoTime();
    private double fps = 60;

    private int mouseX = -100, mouseY = -100;
    private int gx = -100, gy = -100;
    /** Where the 800x450 frame sits inside the window (letterbox, same aspect). */
    private int viewX, viewY, viewW = RW, viewH = RH;
    private final Set<Integer> keys = new HashSet<>();
    private int dragSlider = -1;

    public Game() {
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);
        addMouseWheelListener(this);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                computeView(getWidth(), getHeight());
                if (isDisplayable()) requestFocusInWindow();
                if (grabbed) centerMouse();
            }
        });
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                computeView(getWidth(), getHeight());
            }
        });
        for (int i = 0; i < titleB.length; i++) titleB[i] = new Rectangle(270, 186 + i * 34, 260, 30);
        for (int i = 0; i < modeB.length; i++) modeB[i] = new Rectangle(270, 140 + i * 35, 260, 30);
        for (int i = 0; i < setRows.length; i++) setRows[i] = new Rectangle(210, 92 + i * 22, 380, 20);
        for (int i = 0; i < pauseB.length; i++) pauseB[i] = new Rectangle(270, 120 + i * 40, 260, 32);
        for (int i = 0; i < deadB.length; i++) deadB[i] = new Rectangle(270, 220 + i * 45, 260, 34);
        for (int i = 0; i < langB.length; i++) langB[i] = new Rectangle(270, 150 + i * 40, 260, 32);
        for (int i = 0; i < invTabR.length; i++) invTabR[i] = new Rectangle(198 + i * 58, 108, 56, 22);
        loadConfig();
        loadMods();
        loadShaders();
        loadSettings();
        makeRenderer();
        Sounds.configure(masterVolume, musicVolume, soundVolume, blockVolume, soundEnabled);
        if (skipAutoLoad || !loadSavedWorld()) newWorld(seed);
        state = firstRun ? INTRO : TITLE;
        if (state == TITLE) startMusic();
        if (!skipAutoLoad) {
            Runtime.getRuntime().addShutdownHook(new Thread(this::saveOnExit, "wsc-save"));
        }
    }

    private boolean firstRun = true;

        private void loadMods() {
        mods.clear();
        modsEnabled = true;
        modError = false;
        modErrorMsg = "";
        File modDir = new File("mods");
        if (!modDir.isDirectory()) {
            modDir.mkdirs();
            return;
        }
        File[] modFolders = modDir.listFiles(File::isDirectory);
        if (modFolders == null) return;
        for (File modFolder : modFolders) {
            File modJson = new File(modFolder, "mod.json");
            if (!modJson.isFile()) continue;
            try {
                String json = new String(Files.readAllBytes(modJson.toPath()), StandardCharsets.UTF_8);
                String id = extractJsonString(json, "id");
                String name = extractJsonString(json, "name");
                String version = extractJsonString(json, "version");
                if (id == null || id.isEmpty()) continue;
                Mod mod = new Mod(id, name, version);
                List<String> blocks = extractJsonArray(json, "blocks");
                for (String blockJson : blocks) {
                    String bid = extractJsonString(blockJson, "id");
                    String bname = extractJsonString(blockJson, "name");
                    String btexture = extractJsonString(blockJson, "texture");
                    Boolean solid = extractJsonBoolean(blockJson, "solid");
                    if (bid != null) {
                        mod.blocks.put(bid, new BlockData(bid, bname, btexture, solid != null && solid));
                    }
                }
                List<String> items = extractJsonArray(json, "items");
                for (String itemJson : items) {
                    String iid = extractJsonString(itemJson, "id");
                    String iname = extractJsonString(itemJson, "name");
                    String itype = extractJsonString(itemJson, "type");
                    String ittexture = extractJsonString(itemJson, "texture");
                    if (iid != null) {
                        mod.items.put(iid, new ItemData(iid, iname, itype, ittexture));
                    }
                }
                List<String> recipes = extractJsonArray(json, "recipes");
                for (String recipeJson : recipes) {
                    String rid = extractJsonString(recipeJson, "id");
                    String rcraft = extractJsonString(recipeJson, "craft");
                    List<String> ingredients = extractJsonArray(recipeJson, "ingredients");
                    String result = extractJsonString(recipeJson, "result");
                    if (rid != null) {
                        mod.recipes.put(rid, new RecipeData(rid, rcraft, ingredients, result));
                    }
                }
                mods.add(mod);
            } catch (Exception e) {
                modError = true;
                modErrorMsg = "Mod yuklanmadi: " + modJson.getPath();
                System.err.println(modErrorMsg + " - " + e.getMessage());
            }
        }
    }

    private String extractJsonString(String json, String key) {
        String pattern = "\"" + key + "\":\"";
        int idx = json.indexOf(pattern);
        if (idx < 0) return null;
        int start = idx + pattern.length();
        int end = json.indexOf('"', start);
        if (end < 0) return null;
        return json.substring(start, end);
    }

    private List<String> extractJsonArray(String json, String key) {
        List<String> result = new ArrayList<>();
        String pattern = "\"" + key + "\": [";
        int idx = json.indexOf(pattern);
        if (idx < 0) return result;
        int start = idx + pattern.length();
        int brace = json.indexOf(']', start);
        if (brace < 0) return result;
        String arr = json.substring(start, brace);
        String[] items = arr.split("}, {");
        for (String item : items) {
            item = item.trim().replace("}", "").replace("{", "").trim();
            result.add(item);
        }
        return result;
    }

    private void loadShaders() {
        shaders.clear();
        activeShader = "default";
        File shaderDir = new File("shaders");
        if (!shaderDir.isDirectory()) {
            shaderDir.mkdirs();
            return;
        }
        File[] shaderFolders = shaderDir.listFiles(File::isDirectory);
        if (shaderFolders == null) return;
        for (File shaderFolder : shaderFolders) {
            File shaderJson = new File(shaderFolder, "shader.json");
            if (!shaderJson.isFile()) continue;
            try {
                String json = new String(Files.readAllBytes(shaderJson.toPath()), StandardCharsets.UTF_8);
                ShaderData sd = new ShaderData();
                sd.id = extractJsonString(json, "id");
                sd.name = extractJsonString(json, "name");
                sd.tint = parseFloat3(json, "tint");
                sd.saturation = extractJsonFloat(json, "saturation");
                sd.brightness = extractJsonFloat(json, "brightness");
                sd.fog = parseFloat3(json, "fog");
                sd.fogStart = extractJsonFloat(json, "fogStart");
                sd.waterWave = extractJsonFloat(json, "waterWave");
                sd.vignette = extractJsonFloat(json, "vignette");
                sd.shadows = extractJsonBoolean(json, "shadows");
                if (sd.id != null) {
                    shaders.add(sd);
                    if (sd.id.equals(activeShader)) activeShader = sd.id;
                }
            } catch (Exception e) {
                System.err.println("Shader yuklanmadi: " + shaderJson.getPath() + " - " + e.getMessage());
            }
        }
    }

    private void loadSettings() {
        File cfg = new File("options.txt");
        if (!cfg.isFile()) return;
        try {
            for (String line : Files.readAllLines(cfg.toPath(), StandardCharsets.UTF_8)) {
                int eq = line.indexOf('=');
                if (eq < 0) continue;
                String k = line.substring(0, eq).trim();
                String v = line.substring(eq + 1).trim();
                switch (k) {
                    case "fullscreen": fullscreen = v.equals("1"); break;
                    case "graphicsQuality": graphicsQuality = clampInt(Integer.parseInt(v), 0, 2); break;
                    case "renderDist":
                        renderDistChunks = clampInt(Integer.parseInt(v), 2, 16);
                        renderDist = renderDistChunks;
                        break;
                    case "fov": baseFov = clampD(Double.parseDouble(v), 60, 110); break;
                    case "guiScale": guiScale = clampInt(Integer.parseInt(v), 1, 2); break;
                    case "fog": fog = v.equals("1"); break;
                    case "clouds": clouds = v.equals("1"); break;
                    case "fpsCap": fpsCap = Integer.parseInt(v); break;
                    case "quality": qualityLevel = clampInt(Integer.parseInt(v), 0, 2); lowQuality = qualityLevel == 0; break;
                    case "masterVolume": masterVolume = clampD(Float.parseFloat(v), 0, 1); break;
                    case "musicVolume": musicVolume = clampD(Float.parseFloat(v), 0, 1); break;
                    case "soundVolume": soundVolume = clampD(Float.parseFloat(v), 0, 1); break;
                    case "blockVolume": blockVolume = clampD(Float.parseFloat(v), 0, 1); break; case "soundEnabled": soundEnabled = v.equals("1"); break;
                    case "mouseSensitivity": mouseSensitivity = clampD(Float.parseFloat(v), 0.001, 0.01); sensitivity = mouseSensitivity; break;
                    case "mouseInvertY": mouseInvertY = v.equals("1"); break;
                    case "language": language = v; break;
                    // Controls - key codes
                    case "key0": keyBindings[0] = Integer.parseInt(v); break;
                    case "key1": keyBindings[1] = Integer.parseInt(v); break;
                    case "key2": keyBindings[2] = Integer.parseInt(v); break;
                    case "key3": keyBindings[3] = Integer.parseInt(v); break;
                    case "key4": keyBindings[4] = Integer.parseInt(v); break;
                    case "key5": keyBindings[5] = Integer.parseInt(v); break;
                    case "key6": keyBindings[6] = Integer.parseInt(v); break;
                    case "key7": keyBindings[7] = Integer.parseInt(v); break;
                    case "key8": keyBindings[8] = Integer.parseInt(v); break;
                    case "key9": keyBindings[9] = Integer.parseInt(v); break;
                    case "key10": keyBindings[10] = Integer.parseInt(v); break;
                case "key11": keyBindings[11] = Integer.parseInt(v); break;
                case "key12": keyBindings[12] = Integer.parseInt(v); break;
                }
            }
        } catch (Exception e) {
            System.err.println("Sozlamalar yuklanmadi: " + cfg.getPath());
        }
    }

    private void saveSettings() {
        File cfg = new File("options.txt");
        cfg.getParentFile().mkdirs();
        StringBuilder sb = new StringBuilder();
        sb.append("fullscreen=").append(fullscreen ? 1 : 0).append('\n');
        sb.append("graphicsQuality=").append(graphicsQuality).append('\n');
        sb.append("renderDist=").append(renderDistChunks).append('\n');
        sb.append("fov=").append((int) Math.round(baseFov)).append('\n');
        sb.append("guiScale=").append(guiScale).append('\n');
        sb.append("fog=").append(fog ? 1 : 0).append('\n');
        sb.append("clouds=").append(clouds ? 1 : 0).append('\n');
        sb.append("fpsCap=").append(fpsCap).append('\n');
        sb.append("quality=").append(qualityLevel).append('\n');
        sb.append("masterVolume=").append(masterVolume).append('\n');
        sb.append("musicVolume=").append(musicVolume).append('\n');
        sb.append("soundVolume=").append(soundVolume).append('\n');
        sb.append("blockVolume=").append(blockVolume).append('\n');sb.append("soundEnabled=").append(soundEnabled ? 1 : 0).append('\n');
        sb.append("mouseSensitivity=").append(mouseSensitivity).append('\n');
        sb.append("mouseInvertY=").append(mouseInvertY ? 1 : 0).append('\n');
        sb.append("language=").append(language).append('\n');
        sb.append("key0=").append(keyBindings[0]).append('\n');
        sb.append("key1=").append(keyBindings[1]).append('\n');
        sb.append("key2=").append(keyBindings[2]).append('\n');
        sb.append("key3=").append(keyBindings[3]).append('\n');
        sb.append("key4=").append(keyBindings[4]).append('\n');
        sb.append("key5=").append(keyBindings[5]).append('\n');
        sb.append("key6=").append(keyBindings[6]).append('\n');
        sb.append("key7=").append(keyBindings[7]).append('\n');
        sb.append("key8=").append(keyBindings[8]).append('\n');
        sb.append("key9=").append(keyBindings[9]).append('\n');
        sb.append("key10=").append(keyBindings[10]).append('\n');
        sb.append("key11=").append(keyBindings[11]).append('\n');
        sb.append("key12=").append(keyBindings[12]).append('\n');
        try {
            Files.write(cfg.toPath(), sb.toString().getBytes(StandardCharsets.UTF_8));
        } catch (IOException ignored) {
        }
    }

    private float[] parseFloat3(String json, String key) {
        String pattern = "\"" + key + "\": [";
        int idx = json.indexOf(pattern);
        if (idx < 0) return new float[]{1.0f, 1.0f, 1.0f};
        int start = idx + pattern.length();
        int bracket = json.indexOf(']', start);
        if (bracket < 0) return new float[]{1.0f, 1.0f, 1.0f};
        String arr = json.substring(start, bracket);
        String[] parts = arr.split(",");
        float r = 1.0f, g = 1.0f, b = 1.0f;
        try { r = Float.parseFloat(parts[0].trim()); } catch (Exception ignored) {}
        try { g = Float.parseFloat(parts[1].trim()); } catch (Exception ignored) {}
        try { b = Float.parseFloat(parts[2].trim()); } catch (Exception ignored) {}
        return new float[]{r, g, b};
    }

    private float extractJsonFloat(String json, String key) {
        String pattern = "\"" + key + "\": ";
        int idx = json.indexOf(pattern);
        if (idx < 0) return 1.0f;
        int start = idx + pattern.length();
        int end = json.indexOf(',', start);
        if (end < 0) end = json.indexOf('}', start);
        if (end < 0) return 1.0f;
        try { return Float.parseFloat(json.substring(start, end).trim()); } catch (Exception ignored) { return 1.0f; }
    }

    private Boolean extractJsonBoolean(String json, String key) {
        String pattern = "\"" + key + "\": ";
        int idx = json.indexOf(pattern);
        if (idx < 0) return null;
        int start = idx + pattern.length();
        if (json.substring(start).startsWith("true")) return true;
        if (json.substring(start).startsWith("false")) return false;
        return null;
    }

    public static class ShaderData {
        public String id;
        public String name;
        public float[] tint = {1.0f, 1.0f, 1.0f};
        public float saturation = 1.0f;
        public float brightness = 1.0f;
        public float[] fog = {0.7f, 0.8f, 0.9f};
        public float fogStart = 0.4f;
        public float waterWave = 0.3f;
        public float vignette = 0.2f;
        public Boolean shadows = false;
        public ShaderData() {}
    }

    public static class Mod {
        public String id;
        public String name;
        public String version;
        public Map<String, BlockData> blocks = new HashMap<>();
        public Map<String, ItemData> items = new HashMap<>();
        public Map<String, RecipeData> recipes = new HashMap<>();

        public Mod(String id, String name, String version) {
            this.id = id;
            this.name = name;
            this.version = version;
        }
    }

    public static class BlockData {
        public String id;
        public String name;
        public String texture;
        public boolean solid;

        public BlockData(String id, String name, String texture, boolean solid) {
            this.id = id;
            this.name = name;
            this.texture = texture;
            this.solid = solid;
        }
    }

    public static class ItemData {
        public String id;
        public String name;
        public String type;
        public String texture;

        public ItemData(String id, String name, String type, String texture) {
            this.id = id;
            this.name = name;
            this.type = type;
            this.texture = texture;
        }
    }

    public static class RecipeData {
        public String id;
        public String craft;
        public List<String> ingredients = new ArrayList<>();
        public String result;

        public RecipeData(String id, String craft, List<String> ingredients, String result) {
            this.id = id;
            this.craft = craft;
            this.ingredients = ingredients;
            this.result = result;
        }
    }

    /** Low quality draws the world at half size, then scales it up. */
    private void makeRenderer() {
        int q = lowQuality ? 0 : qualityLevel;
        renderer = q == 0 ? new Renderer(RW / 2, RH / 2) : q == 1 ? new Renderer(RW * 4 / 5, RH * 4 / 5) : new Renderer(RW, RH);
    }

    // ---------------------------------------------------------------- config

    private static File cfgFile() {
        return new File(System.getProperty("user.home"), ".websuscraft/config.txt");
    }

    private void loadConfig() {
        try {
            File f = cfgFile();
            if (!f.isFile()) return;
            for (String line : Files.readAllLines(f.toPath(), StandardCharsets.UTF_8)) {
                int eq = line.indexOf('=');
                if (eq < 0) continue;
                String k = line.substring(0, eq).trim();
                String v = line.substring(eq + 1).trim();
                switch (k) {
                    case "lang": Lang.current = clampInt(Integer.parseInt(v), 0, 3); break;
                    case "name": if (!v.isEmpty()) playerName = v; break;
                    case "fov": baseFov = clampD(Double.parseDouble(v), 60, 110); break;
                    case "dist":
                        renderDistChunks = clampInt(Integer.parseInt(v), 2, 16);
                        renderDist = renderDistChunks;
                        break;
                    case "vsync": vsync = v.equals("1"); break;
                    case "fps": fpsCap = Integer.parseInt(v); break;
                    case "particles": particles = clampInt(Integer.parseInt(v), 0, 2); break;
                    case "bright": brightness = clampD(Double.parseDouble(v), 0, 1); break;
                    case "sound": soundVolume = clampD(Double.parseDouble(v), 0, 1); break;
                    case "quality": lowQuality = v.equals("0"); qualityLevel = v.equals("0") ? 0 : v.equals("1") ? 1 : 2; break;
                    case "sens": sensitivity = clampD(Double.parseDouble(v), 0.001, 0.01); mouseSensitivity = sensitivity; break;
                    default: break;
                }
            }
            firstRun = false;
        } catch (Exception ignored) {
        }
        fov = baseFov;
    }

    private void saveConfig() {
        StringBuilder sb = new StringBuilder();
        sb.append("lang=").append(Lang.current).append('\n');
        sb.append("name=").append(playerName).append('\n');
        sb.append("fov=").append(baseFov).append('\n');
        sb.append("dist=").append(renderDistChunks).append('\n');
        sb.append("vsync=").append(vsync ? 1 : 0).append('\n');
        sb.append("fps=").append(fpsCap).append('\n');
        sb.append("particles=").append(particles).append('\n');
        sb.append("bright=").append(brightness).append('\n');
        sb.append("sound=").append(soundVolume).append('\n');
        sb.append("quality=").append(qualityLevel).append('\n');
        sb.append("sens=").append(mouseSensitivity).append('\n');
        try {
            File f = cfgFile();
            File dir = f.getParentFile();
            if (dir != null) dir.mkdirs();
            Files.write(f.toPath(), sb.toString().getBytes(StandardCharsets.UTF_8));
        } catch (IOException ignored) {
        }
    }

    private static int clampInt(int v, int min, int max) {
        return v < min ? min : v > max ? max : v;
    }

    private static double clampD(double v, double min, double max) {
        return v < min ? min : v > max ? max : v;
    }

    /** Sets the base field of view, clamped to 60..110 degrees. */
    public void setBaseFov(double v) {
        baseFov = clampD(v, 60, 110);
        fov = baseFov * zoom;
    }

    // ---------------------------------------------------------------- world

    public void newWorld(long s) {
        seed = s;
        seedText = Long.toString(s);
        world = new World(seed);
        others.clear();
        editLog.clear();
        parts.clear();
        resetInventory();
        health = 20;
        hunger = 20;
        air = 20;
        flying = false;
        dayTime = 0.35;
        player.vy = 0;
        spawnPlayer();
        // Only the chunk under the player now; the rest streams in one per frame.
        world.ensureAround(player.x, player.z, 1, 3);
        world.buildVis(2);
    }

    /**
     * Picks dry land for the player from the terrain function itself, so the
     * search does not generate a lot of chunks. Then the chunks near the
     * chosen point are loaded.
     */
    private void spawnPlayer() {
        int bx = 0, bz = 0, best = -1;
        for (int r = 0; r <= 600 && best < 0; r += 4) {
            for (int dz = -r; dz <= r && best < 0; dz += 2) {
                for (int dx = -r; dx <= r; dx += 2) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    int h = world.heightAt(dx, dz);
                    if (h <= World.SEA + 4 || h >= World.H - 20) continue;
                    // Stay away from the coast so the player starts on land.
                    if (world.heightAt(dx + 24, dz) <= World.SEA + 2) continue;
                    if (world.heightAt(dx - 24, dz) <= World.SEA + 2) continue;
                    if (world.heightAt(dx, dz + 24) <= World.SEA + 2) continue;
                    if (world.heightAt(dx, dz - 24) <= World.SEA + 2) continue;
                    if (world.biomeAt(dx, dz) == World.OCEAN) continue;
                    bx = dx;
                    bz = dz;
                    best = h;
                    break;
                }
            }
        }
        if (best < 0) {
            bx = 0;
            bz = 0;
            best = Math.max(World.SEA + 1, world.heightAt(0, 0));
        }
        // Do not start inside a tree: find a clear column near the spot.
        int[] sp = world.findSpawn(bx, bz);
        bx = sp[0];
        best = sp[1];
        bz = sp[2];
        player.x = bx + 0.5;
        player.z = bz + 0.5;
        player.y = best + 1.0;
        player.vy = 0;
        player.pitch = -0.08;
        player.yaw = -Math.PI / 2;
    }

    private void resetInventory() {
        int[] b = {Blocks.GRASS, Blocks.DIRT, Blocks.STONE, Blocks.COBBLE, Blocks.PLANKS,
            Blocks.LOG, Blocks.LEAVES, Blocks.SAND, Blocks.BRICK};
        System.arraycopy(b, 0, hotbar, 0, 9);
        for (int i = 0; i < 9; i++) counts[i] = mode == CREATIVE ? 0 : 64;
        slot = 0;
    }

    // ---------------------------------------------------------------- loop

    public void start() {
        if (running) return;
        running = true;
        lastNanos = System.nanoTime();
        new Timer(16, this).start();
        requestFocusInWindow();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        long now = System.nanoTime();
        double dt = (now - lastNanos) / 1e9;
        int cap = vsync ? 60 : fpsCap;
        if (cap > 0 && dt < 1.0 / cap * 0.9) return;
        lastNanos = now;
        if (dt > 0.1) dt = 0.1;
        if (dt > 0) fps = fps * 0.9 + 0.1 / dt;
        update(dt);
        repaint();
    }

    private void update(double dt) {
        tickChat(dt);
        handleNet();
        updateParticles(dt);
        if (savedToast > 0) savedToast -= dt;
        if (inGame && (state == PLAY || state == PAUSE || state == INVENTORY)) {
            autoSaveTimer += dt;
            if (autoSaveTimer >= AUTO_SAVE_SECONDS) {
                autoSaveTimer = 0;
                saveWorld();
            }
        }
        if (state == INTRO) {
            introT += dt;
            if (introT > 3.0) afterIntro();
            return;
        }
        if (state == PLAY) play(dt);
    }

    private void afterIntro() {
        state = firstRun ? LANG : TITLE;
        langBackTo = TITLE;
        if (state == TITLE) startMusic();
    }

    private void startMusic() {
        applySoundSettings();
        int track = (int) (Math.abs(seed * 31 + 7) % 48) + 1;
        Sounds.loop("music" + track);
    }

    /** Pushes the sound settings to the sound engine (music can be off at volume 0). */
    private void applySoundSettings() {
        Sounds.configure(masterVolume, musicVolume, soundVolume, blockVolume, soundEnabled);
    }

    private void tickChat(double dt) {
        for (int i = chatAges.size() - 1; i >= 0; i--) {
            double a = chatAges.get(i) - dt;
            if (a <= 0) {
                chatAges.remove(i);
                chatLines.remove(i);
            } else {
                chatAges.set(i, a);
            }
        }
        if (nameTimer > 0) nameTimer -= dt;
        if (hurtFlash > 0) hurtFlash -= dt;
    }

    private void play(double dt) {
        dayTime += dt / 600.0;
        if (dayTime >= 1) dayTime -= 1;

        // chunk loading and clearing
        // One chunk build and one visibility pass per frame: no loading spike.
        world.ensureAround(player.x, player.z, renderDistChunks + 1, 1);
        world.buildVis(1);
        evictTimer += dt;
        if (evictTimer > 2.0) {
            evictTimer = 0;
            world.evict(player.x, player.z, renderDistChunks + 1);
        }

        boolean creative = mode == CREATIVE;
        if (!creative && flying) {
            // Safety net: no mode switch or command may leave survival flying.
            flying = false;
            addChat(Lang.t(Lang.C_FLY_SURVIVAL));
        }
        double speed = creative && flying ? 9.0 : 4.4;
        boolean sneak = keysHeld(keyBindings[12]) || crouchToggled || keysHeld(KeyEvent.VK_SHIFT);
        double forward = (keysHeld(keyBindings[0]) ? 1 : 0) - (keysHeld(keyBindings[1]) ? 1 : 0);
        double strafe = (keysHeld(keyBindings[3]) ? 1 : 0) - (keysHeld(keyBindings[2]) ? 1 : 0);
        if (keysHeld(keyBindings[4]) || sprintToggled) speed *= 1.45;
        boolean jump = keysHeld(keyBindings[5]);

        double prevVy = player.vy;
        player.step(world, dt, forward, strafe, jump, sneak, flying && creative, speed);
        if (flying && creative && player.onGround) {
            // Touch down (shift down to the floor) turns flight off.
            flying = false;
            addChat(Lang.t(Lang.C_FLY_OFF));
        }
        moveDist += Math.abs(forward) + Math.abs(strafe);

        // Footsteps on the ground and splashes in water.
        boolean moving = forward != 0 || strafe != 0;
        if (player.inWater) {
            if (!wasInWater) Sounds.play("splash");
            stepSoundDist += dt * 3.0;
            if (moving && stepSoundDist > 1.6) {
                stepSoundDist = 0;
                Sounds.play("splash");
            }
        } else if (player.onGround && moving && !flying) {
            stepSoundDist += dt * speed;
            if (stepSoundDist > 1.9) {
                stepSoundDist = 0;
                Sounds.playBlock("step");
            }
        } else {
            stepSoundDist = 2.0;
        }
        wasInWater = player.inWater;

        // zoom (C)
        double zTarget = keysHeld(KeyEvent.VK_C) && !chatOpen ? 0.28 : 1.0;
        zoom += (zTarget - zoom) * Math.min(1, dt * 10);
        fov = baseFov * zoom;

        pickTarget();
        if (leftDown) mine(dt);
        else breakTime = 0;

        if (player.onGround && prevVy < -13) {
            hurt((-prevVy - 13) / 2.0 + 1, Lang.C_FELL);
        }

        int hx = (int) Math.floor(player.x), hz = (int) Math.floor(player.z);
        int hy = (int) Math.floor(player.y + Player.EYE);
        if (world.isWater(hx, hy, hz)) {
            air -= dt * 3.0;
            if (air <= 0) {
                air = 0;
                hurt(dt * 3.0, Lang.C_DROWN);
            }
        } else if (air < 20) {
            air = Math.min(20, air + dt * 12.0);
        }

        hungerTimer += dt;
        double step = Math.abs(forward) + Math.abs(strafe);
        if (hungerTimer > (step > 0 ? 22 : 45)) {
            hungerTimer = 0;
            if (mode != CREATIVE && hunger > 0) hunger--;
        }
        regenTimer += dt;
        if (regenTimer > 3.0) {
            regenTimer = 0;
            if (hunger >= 18 && health < 20) health++;
            else if (hunger <= 0 && mode != CREATIVE && health > 0) hurt(1, Lang.C_STARVE);
        }
        if (damageTimer > 0) damageTimer -= dt;

        posTimer += dt;
        if (posTimer > 0.15) {
            posTimer = 0;
            if (net != null && net.active) {
                net.send("POS " + playerName + " " + fmt(player.x) + " " + fmt(player.y)
                        + " " + fmt(player.z));
            }
        }
        if (health <= 0) die();
    }

    private static String fmt(double v) {
        return String.valueOf(Math.round(v * 100.0) / 100.0);
    }

    private void hurt(double amount, int cause) {
        if (mode == CREATIVE) return;
        if (damageTimer > 0 && amount < 5) return;
        health -= (int) Math.max(1, Math.round(amount));
        if (health < 0) health = 0;
        damageTimer = 0.6;
        hurtFlash = 0.25;
        Sounds.play("hurt");
        if (health <= 0) die();
    }

    private void die() {
        if (state != PLAY) return;
        health = 0;
        state = DEAD;
        release();
        addChat(mode == HARDCORE ? Lang.t(Lang.C_HARDCORE_DEAD) : Lang.t(Lang.C_DIED));
    }

    // ---------------------------------------------------------------- net

    private void handleNet() {
        if (net == null) return;
        String line;
        while ((line = net.poll()) != null) {
            boolean relay = handleLine(line);
            if (net.host && relay) net.send(line);
        }
    }

    private boolean handleLine(String line) {
        String[] p = line.split(" ", 4);
        if (p.length == 0) return false;
        try {
            switch (p[0]) {
                case "JOINED":
                    if (net != null && net.host) {
                        net.sendToLast("SEED " + seed);
                        net.sendToLast("MODE " + mode);
                        synchronized (editLog) {
                            for (int[] e : editLog) {
                                net.sendToLast("BLOCK " + e[0] + " " + e[1] + " " + e[2] + " " + e[3]);
                            }
                        }
                        net.sendToLast("CHAT " + playerName + ": " + Lang.t(Lang.C_WELCOME));
                    }
                    return false;
                case "SEED":
                    if (p.length >= 2) {
                        long s = Long.parseLong(p[1]);
                        if (world == null || world.seed != s) newWorld(s);
                    }
                    return false;
                case "MODE":
                    if (p.length >= 2) mode = clampInt(Integer.parseInt(p[1]), 0, 2);
                    return false;
                case "POS": {
                    String[] q = line.split(" ");
                    if (q.length >= 5) {
                        double[] o = others.get(q[1]);
                        if (o == null) {
                            o = new double[3];
                            others.put(q[1], o);
                        }
                        o[0] = Double.parseDouble(q[2]);
                        o[1] = Double.parseDouble(q[3]);
                        o[2] = Double.parseDouble(q[4]);
                    }
                    return true;
                }
                case "BLOCK": {
                    String[] q = line.split(" ");
                    if (q.length >= 5 && world != null) {
                        world.set(Integer.parseInt(q[1]), Integer.parseInt(q[2]),
                                Integer.parseInt(q[3]), Integer.parseInt(q[4]));
                    }
                    return true;
                }
                case "CHAT": {
                    String[] q = line.split(" ", 3);
                    if (q.length >= 2) addChat(q.length >= 3 ? q[1] + ": " + q[2] : q[1]);
                    return true;
                }
                case "LEFT":
                    return false;
                default:
                    return false;
            }
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    private void hostGame() {
        try {
            net = new Net();
            net.host(PORT);
            playerName = playerName.trim().isEmpty() ? "Host" : playerName.trim();
            saveConfig();
            state = PLAY;
            release();
            grab();
            addChat(Lang.t(Lang.C_SERVER_OPENED) + PORT);
            status = Lang.t(Lang.SERVER_OPEN) + PORT;
        } catch (Exception ex) {
            status = Lang.t(Lang.SERVER_FAIL) + ex.getMessage();
        }
    }

    private void joinGame() {
        try {
            net = new Net();
            net.join(ipText.trim(), PORT);
            playerName = playerName.trim().isEmpty() ? "O'yinchi" : playerName.trim();
            saveConfig();
            state = PLAY;
            release();
            grab();
            addChat(Lang.t(Lang.C_JOINED_SERVER) + ipText.trim());
            status = Lang.t(Lang.SERVER_JOINED);
        } catch (Exception ex) {
            status = Lang.t(Lang.JOIN_FAIL) + ex.getMessage();
            net = null;
        }
    }

    // ---------------------------------------------------------------- paint

    @Override
    protected void paintComponent(java.awt.Graphics g0) {
        paintScaled((Graphics2D) g0, getWidth(), getHeight());
    }

    /** Computes the letterboxed frame rectangle for the window size. */
    private void computeView(int cw, int ch) {
        if (cw <= 0 || ch <= 0) {
            viewX = 0;
            viewY = 0;
            viewW = RW;
            viewH = RH;
            return;
        }
        double s = Math.min(cw / (double) RW, ch / (double) RH);
        viewW = Math.max(1, (int) Math.round(RW * s));
        viewH = Math.max(1, (int) Math.round(RH * s));
        viewX = (cw - viewW) / 2;
        viewY = (ch - viewH) / 2;
    }

    /** Draws the frame into a panel of this size, keeping the 16:9 aspect. */
    public void paintScaled(Graphics2D out, int cw, int ch) {
        computeView(cw, ch);
        Graphics2D g = frame.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        renderFrame(g);
        g.dispose();
        out.setColor(Color.BLACK);
        out.fillRect(0, 0, cw, ch);
        out.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        out.drawImage(frame, viewX, viewY, viewW, viewH, null);
    }

    public void renderFrame(Graphics2D g) {
        if (state == INTRO) {
            drawIntro(g);
            return;
        }
        if (state == TITLE) {
            drawDirt(g);
            drawTitle(g);
        } else if (state == LANG) {
            drawDirt(g);
            drawLang(g);
        } else if (state == MODE) {
            drawDirt(g);
            drawMode(g);
        } else if (state == MULTIPLAYER) {
            drawDirt(g);
            drawMultiplayer(g);
        } else if (state == SETTINGS) {
            drawDirt(g);
            drawSettings(g);
        } else {
            if (world != null) {
                Graphics2D gg = (Graphics2D) g.create();
                gg.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                gg.drawImage(renderer.render(this), 0, 0, RW, RH, null);
                gg.dispose();
            }
            if (state == PLAY) drawHud(g);
            if (state == PLAY) {
                drawParticles(g);
                drawChat(g);
            }
            if (state == PAUSE) drawPause(g);
            if (state == INVENTORY) drawInventory(g);
            if (state == DEAD) drawDead(g);
        }
        if (hurtFlash > 0) {
            g.setColor(new Color(160, 0, 0, (int) (120 * Math.min(1, hurtFlash * 4))));
            g.fillRect(0, 0, RW, RH);
        }
    }

    private void drawIntro(Graphics2D g) {
        g.setColor(new Color(0x08090F));
        g.fillRect(0, 0, RW, RH);
        double t = introT;
        double alpha = t < 0.8 ? t / 0.8 : t > 2.4 ? Math.max(0, (3.0 - t) / 0.6) : 1.0;
        alpha = Math.max(0, Math.min(1, alpha));
        int c = 235;
        int rgb = ((int) (c * alpha) << 16) | ((int) (c * alpha) << 8) | (int) (235 * alpha);
        Graphics2D gg = (Graphics2D) g.create();
        gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int cx = RW / 2, cy = RH / 2 - 26;
        int size = 46;
        gg.setFont(new Font("Consolas", Font.BOLD, size));
        String s = "Websus Studio";
        int w = gg.getFontMetrics().stringWidth(s);
        gg.setColor(new Color(rgb));
        gg.drawString(s, cx - w / 2, cy);
        // a small glowing cube as the logo mark
        int cs = 26;
        int by = cy - 92;
        gg.setColor(new Color(120, 170, 255, (int) (alpha * 210)));
        gg.fillPolygon(new int[]{cx, cx + cs, cx, cx - cs}, new int[]{by - cs / 2, by, by + cs / 2, by},
                4);
        gg.setColor(new Color(70, 110, 200, (int) (alpha * 210)));
        gg.fillPolygon(new int[]{cx - cs, cx, cx, cx - cs},
                new int[]{by, by + cs / 2, by + cs, by + cs / 2}, 4);
        gg.setColor(new Color(160, 205, 255, (int) (alpha * 200)));
        gg.fillPolygon(new int[]{cx, cx + cs, cx + cs, cx},
                new int[]{by + cs / 2, by, by + cs / 2, by + cs}, 4);
        gg.setFont(font(13));
        String hint = Lang.t(Lang.INTRO_HINT);
        int hw = gg.getFontMetrics().stringWidth(hint);
        gg.setColor(new Color(170, 170, 185, (int) (alpha * 200)));
        gg.drawString(hint, cx - hw / 2, RH - 40);
        gg.dispose();
    }

    private void drawDirt(Graphics2D g) {
        if (dirtBg == null) {
            dirtBg = new BufferedImage(RW, RH, BufferedImage.TYPE_INT_RGB);
            int[] tex = Blocks.SIDE[Blocks.DIRT];
            for (int ty = 0; ty < RH; ty++) {
                for (int tx = 0; tx < RW; tx++) {
                    int c = tex[((ty / 5) % 32) * 32 + ((tx / 5) % 32)];
                    int r = ((c >> 16) & 255) * 42 / 100;
                    int gg = ((c >> 8) & 255) * 42 / 100;
                    int b = (c & 255) * 42 / 100;
                    dirtBg.setRGB(tx, ty, 0xFF000000 | (r << 16) | (gg << 8) | b);
                }
            }
        }
        g.drawImage(dirtBg, 0, 0, null);
        g.setColor(new Color(0, 0, 0, 90));
        g.fillRect(0, 0, RW, RH);
    }

    private static Font font(int size) {
        return new Font("Consolas", Font.BOLD, size);
    }

    private void text(Graphics2D g, String s, int x, int y, int size, int rgb, boolean centered) {
        g.setFont(font(size));
        int w = g.getFontMetrics().stringWidth(s);
        int dx = centered ? x - w / 2 : x;
        g.setColor(new Color(0x202020));
        g.drawString(s, dx + 1, y + 1);
        g.setColor(new Color(rgb));
        g.drawString(s, dx, y);
    }

    private void button(Graphics2D g, Rectangle r, String label, boolean hover) {
        button(g, r, label, hover, false);
    }

    private void button(Graphics2D g, Rectangle r, String label, boolean hover, boolean active) {
        int top = active ? 0x7FA86F : hover ? 0x8E9ED8 : 0x8A8A8A;
        int bottom = active ? 0x5A7C4C : hover ? 0x6B79B0 : 0x5E5E5E;
        for (int y = 0; y < r.height; y++) {
            g.setColor(new Color(blendRgb(top, bottom, y / (double) Math.max(1, r.height - 1))));
            g.drawLine(r.x, r.y + y, r.x + r.width - 1, r.y + y);
        }
        g.setColor(Color.BLACK);
        g.drawRect(r.x, r.y, r.width - 1, r.height - 1);
        g.setColor(new Color(hover ? 0xCFD6FF : 0xBEBEBE));
        g.drawLine(r.x + 1, r.y + 1, r.x + r.width - 2, r.y + 1);
        g.setFont(font(15));
        int w = g.getFontMetrics().stringWidth(label);
        int tx = r.x + (r.width - w) / 2;
        int ty = r.y + (r.height + 10) / 2;
        g.setColor(new Color(0x202020));
        g.drawString(label, tx + 1, ty + 1);
        g.setColor(Color.WHITE);
        g.drawString(label, tx, ty);
    }

    private void field(Graphics2D g, Rectangle r, String label, String value, boolean active) {
        text(g, label, r.x, r.y - 8, 13, 0xDADADA, false);
        g.setColor(Color.BLACK);
        g.fillRect(r.x, r.y, r.width, r.height);
        g.setColor(new Color(active ? 0xFFFFFF : 0x9A9A9A));
        g.drawRect(r.x, r.y, r.width - 1, r.height - 1);
        text(g, value, r.x + 6, r.y + r.height - 8, 14, 0xE8E8E8, false);
        if (active && (System.currentTimeMillis() / 500) % 2 == 0) {
            g.setFont(font(14));
            int w = g.getFontMetrics().stringWidth(value);
            g.setColor(Color.WHITE);
            g.fillRect(r.x + 7 + w, r.y + 4, 1, r.height - 8);
        }
    }

    private static int blendRgb(int a, int b, double t) {
        int ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        return ((int) (ar + (br - ar) * t) << 16) | ((int) (ag + (bg - ag) * t) << 8)
                | (int) (ab + (bb - ab) * t);
    }

    private void drawTitle(Graphics2D g) {
        text(g, "WebsusCraft", RW / 2, 100, 52, 0xEDEDED, true);
        text(g, Lang.t(Lang.EDITION) + " " + VERSION, RW / 2, 124, 14, 0xAFAFAF, true);

        Graphics2D gg = (Graphics2D) g.create();
        gg.translate(RW / 2 + 170, 78);
        gg.rotate(Math.toRadians(-17));
        gg.setFont(font(14));
        gg.setColor(new Color(0x3B3B00));
        gg.drawString("Websus Studio", 1, 1);
        gg.setColor(new Color(0xFFFF3C));
        gg.drawString("Websus Studio", 0, 0);
        gg.dispose();

        String[] labels = {
            Lang.t(Lang.TITLE_CONTINUE), Lang.t(Lang.TITLE_NEW), Lang.t(Lang.TITLE_MP),
            Lang.t(Lang.TITLE_SETTINGS), Lang.t(Lang.TITLE_QUIT)
        };
        boolean canContinue = hasSave();
        for (int i = 0; i < labels.length; i++) {
            button(g, titleB[i], labels[i], titleB[i].contains(mouseX, mouseY));
            if (i == 0 && !canContinue) {
                g.setColor(new Color(0, 0, 0, 120));
                g.fillRect(titleB[i].x, titleB[i].y, titleB[i].width, titleB[i].height);
            }
        }
        text(g, "WebsusCraft " + VERSION, 6, RH - 8, 12, 0xD0D0D0, false);
        text(g, Lang.LANGS[Lang.current], RW - 90, RH - 8, 12, 0xD0D0D0, true);
    }

    private void drawLang(Graphics2D g) {
        text(g, Lang.t(Lang.LANG_TITLE), RW / 2, 88, 30, 0xEDEDED, true);
        for (int i = 0; i < 4; i++) {
            button(g, langB[i], Lang.LANGS[i], langB[i].contains(mouseX, mouseY), Lang.current == i);
        }
        text(g, Lang.t(Lang.LANG_HINT), RW / 2, 340, 12, 0xC0C0C0, true);
        if (langBackTo != -1) {
            button(g, langBack, Lang.t(Lang.BACK), langBack.contains(mouseX, mouseY));
        }
    }

    private void drawMode(Graphics2D g) {
        text(g, Lang.t(Lang.NEW_WORLD), RW / 2, 72, 30, 0xEDEDED, true);
        text(g, Lang.t(Lang.PICK_MODE), RW / 2, 110, 14, 0xC8C8C8, true);
        for (int i = 0; i < 3; i++) {
            boolean sel = mode == i;
            button(g, modeB[i], (sel ? "> " : "") + Lang.t(MODE_KEY[i]), modeB[i].contains(mouseX, mouseY));
        }
        field(g, seedR, Lang.t(Lang.SEED), seedText, editField == 1);
        button(g, startR, Lang.t(Lang.START), startR.contains(mouseX, mouseY));
        button(g, modeBackR, Lang.t(Lang.BACK), modeBackR.contains(mouseX, mouseY));
    }

    private void drawMultiplayer(Graphics2D g) {
        text(g, Lang.t(Lang.MP_TITLE), RW / 2, 70, 30, 0xEDEDED, true);
        text(g, Lang.t(Lang.MP_HINT), RW / 2, 100, 13, 0xC0C0C0, true);
        field(g, nameR, Lang.t(Lang.PLAYER_NAME), playerName, editField == 2);
        field(g, ipR, Lang.t(Lang.IP), ipText, editField == 3);
        button(g, hostR, Lang.t(Lang.HOST) + " (" + PORT + ")", hostR.contains(mouseX, mouseY));
        button(g, joinR, Lang.t(Lang.JOIN), joinR.contains(mouseX, mouseY));
        button(g, mpBackR, Lang.t(Lang.BACK), mpBackR.contains(mouseX, mouseY));
        if (!status.isEmpty()) text(g, status, RW / 2, 380, 13, 0xFFE066, true);
        text(g, Lang.t(Lang.MP_TIP), RW / 2, 410, 12, 0xA8A8A8, true);
    }

    int settingsPage = 0; // 0=Graphics, 1=Controls, 2=Sound, 3=Language, 4=Mouse, 5=Mods/Shaders, 6=Sections list
    private void drawSettings(Graphics2D g) {
        text(g, Lang.t(Lang.SETTINGS_TITLE), RW / 2, 62, 30, 0xEDEDED, true);
        int[] pageIds = {Lang.SETTINGS_GRAPHICS, Lang.SETTINGS_CONTROLS, Lang.SETTINGS_SOUND,
            Lang.SETTINGS_LANGUAGE, Lang.SETTINGS_MOUSE, Lang.SETTINGS_MODS, Lang.SETTINGS_SECTIONS};
        String pageTitle = Lang.t(pageIds[Math.max(0, Math.min(pageIds.length - 1, settingsPage))]);
        text(g, pageTitle, RW / 2, 86, 22, 0xFFFF88, true);
        if (settingsPage != 6) {
            boolean ph = setPrevR.contains(mouseX, mouseY);
            boolean nh = setNextR.contains(mouseX, mouseY);
            g.setColor(new Color(ph ? 0x8E9ED8 : 0x5E5E5E));
            g.fillRect(setPrevR.x, setPrevR.y, setPrevR.width, setPrevR.height);
            g.fillRect(setNextR.x, setNextR.y, setNextR.width, setNextR.height);
            g.setColor(Color.BLACK);
            g.drawRect(setPrevR.x, setPrevR.y, setPrevR.width - 1, setPrevR.height - 1);
            g.drawRect(setNextR.x, setNextR.y, setNextR.width - 1, setNextR.height - 1);
            text(g, "<", setPrevR.x + setPrevR.width / 2, setPrevR.y + 17, 15, 0xFFFFFF, true);
            text(g, ">", setNextR.x + setNextR.width / 2, setNextR.y + 17, 15, 0xFFFFFF, true);
        }
        button(g, settingsBackR, Lang.t(Lang.BACK), settingsBackR.contains(mouseX, mouseY));
        // Sections list page
        if (settingsPage == 6) {
            String[] sectionLabels = {
                Lang.t(Lang.SETTINGS_GRAPHICS), Lang.t(Lang.SETTINGS_CONTROLS),
                Lang.t(Lang.SETTINGS_SOUND), Lang.t(Lang.SETTINGS_MOUSE),
                Lang.t(Lang.SETTINGS_LANGUAGE), Lang.t(Lang.SETTINGS_MODS),
                Lang.t(Lang.FULLSCREEN)
            };
            for (int i = 0; i < sectionLabels.length; i++) {
                Rectangle r = new Rectangle(210, 140 + i * 30, 380, 26);
                boolean hover = r.contains(mouseX, mouseY);
                g.setColor(new Color(hover ? 0x50596E : 0x3A3A3A, true));
                g.fillRect(r.x, r.y, r.width, r.height);
                g.setColor(new Color(0x161616));
                g.drawRect(r.x, r.y, r.width - 1, r.height - 1);
                text(g, sectionLabels[i], r.x + 20, r.y + r.height - 8, 14, 0xE0E0E0, true);
                // Highlight selected section
                if (sectionSelected == i) {
                    g.setColor(new Color(0xFFD700));
                    g.drawRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4);
                }
            }
            return;
        }
        // Graphics page
        if (settingsPage == 0) {
            String[] glabels = {
                Lang.t(Lang.FOV), Lang.t(Lang.DIST), Lang.t(Lang.VSYNC),
                Lang.t(Lang.FPS_CAP), Lang.t(Lang.PARTICLES), Lang.t(Lang.BRIGHT),
                Lang.t(Lang.QUALITY)
            };
            String[] gvalues = {
                (int) Math.round(baseFov) + "",
                renderDistChunks + " " + Lang.t(Lang.CHUNK_UNIT),
                vsync ? Lang.t(Lang.ON) : Lang.t(Lang.OFF),
                fpsCap == 0 ? "∞" : fpsCap + "",
                particles == 0 ? Lang.t(Lang.HINT_MINIMAL) : particles == 1 ? Lang.t(Lang.HINT_MEDIUM) : Lang.t(Lang.HINT_MANY),
                (int) Math.round(brightness * 100) + "%",
                qualityLevel == 0 ? Lang.t(Lang.LOW) : qualityLevel == 1 ? Lang.t(Lang.MID) : Lang.t(Lang.HIGH)
            };
            for (int i = 0; i < glabels.length; i++) {
                Rectangle r = setRows[i];
                boolean hover = r.contains(mouseX, mouseY);
                g.setColor(new Color(hover ? 0x50596E : 0x3A3A3A, true));
                g.fillRect(r.x, r.y, r.width, r.height);
                g.setColor(new Color(0x161616));
                g.drawRect(r.x, r.y, r.width - 1, r.height - 1);
                text(g, glabels[i], r.x + 10, r.y + r.height - 8, 13, 0xE0E0E0, false);
                text(g, "<", r.x + r.width - 150, r.y + r.height - 8, 14, 0xFFE066, false);
                text(g, gvalues[i], r.x + r.width - 72, r.y + r.height - 8, 13, 0xFFFF88, true);
                text(g, ">", r.x + r.width - 16, r.y + r.height - 8, 14, 0xFFE066, false);
            }
        }
        // Controls page
        if (settingsPage == 1) {
            String[] clabels = {
                Lang.t(Lang.CTRL_FORWARD), Lang.t(Lang.CTRL_BACK), Lang.t(Lang.CTRL_LEFT),
                Lang.t(Lang.CTRL_RIGHT), Lang.t(Lang.CTRL_SPRINT), Lang.t(Lang.CTRL_JUMP),
                Lang.t(Lang.CTRL_INVENTORY), Lang.t(Lang.CTRL_PLACE), Lang.t(Lang.CTRL_BREAK),
                Lang.t(Lang.CTRL_CHAT), Lang.t(Lang.CTRL_PAUSE), Lang.t(Lang.CTRL_TOGGLE_SPRINT),
                Lang.t(Lang.CTRL_TOGGLE_CROUCH)
            };
            String[] cvalues = {
                getKeyName(keyBindings[0]), getKeyName(keyBindings[1]),
                getKeyName(keyBindings[2]), getKeyName(keyBindings[3]),
                getKeyName(keyBindings[4]), getKeyName(keyBindings[5]),
                getKeyName(keyBindings[6]), getKeyName(keyBindings[7]),
                getKeyName(keyBindings[8]),
                getKeyName(keyBindings[9]), getKeyName(keyBindings[10]),
                getKeyName(keyBindings[11]), getKeyName(keyBindings[12])
            };
            for (int i = 0; i < clabels.length; i++) {
                Rectangle r = setRows[i];
                boolean hover = r.contains(mouseX, mouseY);
                g.setColor(new Color(hover ? 0x50596E : 0x3A3A3A, true));
                g.fillRect(r.x, r.y, r.width, r.height);
                g.setColor(new Color(0x161616));
                g.drawRect(r.x, r.y, r.width - 1, r.height - 1);
                text(g, clabels[i], r.x + 10, r.y + r.height - 8, 13, 0xE0E0E0, false);
                text(g, "<", r.x + r.width - 150, r.y + r.height - 8, 14, 0xFFE066, false);
                text(g, cvalues[i], r.x + r.width - 72, r.y + r.height - 8, 13, 0xFFFF88, true);
                text(g, ">", r.x + r.width - 16, r.y + r.height - 8, 14, 0xFFE066, false);
                // If key binding mode is active, show prompt
                if (keyBindingIndex == i) {
                    g.setColor(Color.WHITE);
                    g.drawString(Lang.t(Lang.PRESS_KEY), r.x + 10, r.y + r.height - 8);
                }
            }
        }
        // Sound page
        if (settingsPage == 2) {
            String[] slabels = {
                Lang.t(Lang.SND_MASTER), Lang.t(Lang.SND_MUSIC),
                Lang.t(Lang.SND_BLOCKS), Lang.t(Lang.SND_FX),
                Lang.t(Lang.SND_MUSIC) + " (on/off)"
            };
            String[] svalues = {
                (int) Math.round(masterVolume * 100) + "",
                (int) Math.round(musicVolume * 100) + "",
                (int) Math.round(blockVolume * 100) + "",
                (int) Math.round(soundVolume * 100) + "",
                Lang.t(soundEnabled ? Lang.ON : Lang.OFF)
            };
            for (int i = 0; i < slabels.length; i++) {
                Rectangle r = setRows[i];
                boolean hover = r.contains(mouseX, mouseY);
                g.setColor(new Color(hover ? 0x50596E : 0x3A3A3A, true));
                g.fillRect(r.x, r.y, r.width, r.height);
                g.setColor(new Color(0x161616));
                g.drawRect(r.x, r.y, r.width - 1, r.height - 1);
                text(g, slabels[i], r.x + 10, r.y + r.height - 8, 13, 0xE0E0E0, false);
                text(g, "<", r.x + r.width - 150, r.y + r.height - 8, 14, 0xFFE066, false);
                text(g, svalues[i], r.x + r.width - 72, r.y + r.height - 8, 13, 0xFFFF88, true);
                text(g, ">", r.x + r.width - 16, r.y + r.height - 8, 14, 0xFFE066, false);
            }
        }
        // Language page
        if (settingsPage == 3) {
            String[] llabels = Lang.LANGS;
            String[] lvalues = {
                Lang.current == Lang.LOTIN ? "✓" : "",
                Lang.current == Lang.KIRILL ? "✓" : "",
                Lang.current == Lang.RUS ? "✓" : "",
                Lang.current == Lang.ENG ? "✓" : ""
            };
            for (int i = 0; i < llabels.length; i++) {
                Rectangle r = setRows[i];
                boolean hover = r.contains(mouseX, mouseY);
                g.setColor(new Color(hover ? 0x50596E : 0x3A3A3A, true));
                g.fillRect(r.x, r.y, r.width, r.height);
                g.setColor(new Color(0x161616));
                g.drawRect(r.x, r.y, r.width - 1, r.height - 1);
                text(g, llabels[i], r.x + 10, r.y + r.height - 8, 13, 0xE0E0E0, false);
                text(g, lvalues[i], r.x + r.width - 72, r.y + r.height - 8, 13, 0xFFFF88, true);
            }
        }
        // Mouse page
        if (settingsPage == 4) {
            String[] mlabels = {
                Lang.t(Lang.SENS), Lang.t(Lang.INVERT_Y)
            };
            String[] mvalues = {
                String.format("%.1f", mouseSensitivity / 1000),
                mouseInvertY ? Lang.t(Lang.ON) : Lang.t(Lang.OFF)
            };
            for (int i = 0; i < mlabels.length; i++) {
                Rectangle r = setRows[i];
                boolean hover = r.contains(mouseX, mouseY);
                g.setColor(new Color(hover ? 0x50596E : 0x3A3A3A, true));
                g.fillRect(r.x, r.y, r.width, r.height);
                g.setColor(new Color(0x161616));
                g.drawRect(r.x, r.y, r.width - 1, r.height - 1);
                text(g, mlabels[i], r.x + 10, r.y + r.height - 8, 13, 0xE0E0E0, false);
                text(g, "<", r.x + r.width - 150, r.y + r.height - 8, 14, 0xFFE066, false);
                text(g, mvalues[i], r.x + r.width - 72, r.y + r.height - 8, 13, 0xFFFF88, true);
                text(g, ">", r.x + r.width - 16, r.y + r.height - 8, 14, 0xFFE066, false);
            }
        }
        // Mods/Shaders page
        if (settingsPage == 5) {
            String[] mlabels = {
                Lang.t(Lang.MODS_LABEL) + ": " + mods.size(),
                Lang.t(Lang.SHADERS_LABEL) + ": " + shaders.size()
            };
            String[] mvalues = {
                "", ""
            };
            for (int i = 0; i < mlabels.length; i++) {
                Rectangle r = setRows[i];
                boolean hover = r.contains(mouseX, mouseY);
                g.setColor(new Color(hover ? 0x50596E : 0x3A3A3A, true));
                g.fillRect(r.x, r.y, r.width, r.height);
                g.setColor(new Color(0x161616));
                g.drawRect(r.x, r.y, r.width - 1, r.height - 1);
                text(g, mlabels[i], r.x + 10, r.y + r.height - 8, 13, 0xE0E0E0, false);
                text(g, mvalues[i], r.x + r.width - 72, r.y + r.height - 8, 13, 0xFFFF88, true);
            }
        }
        // Fullscreen and Back buttons
        button(g, fullB, Lang.t(Lang.FULLSCREEN), fullB.contains(mouseX, mouseY));
        button(g, settingsBackR, Lang.t(Lang.BACK), settingsBackR.contains(mouseX, mouseY));
    }

    private void drawPause(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 160));
        g.fillRect(0, 0, RW, RH);
        text(g, Lang.t(Lang.PAUSE_TITLE), RW / 2, 92, 24, 0xEDEDED, true);
        String[] labels = {
            Lang.t(Lang.RESUME), Lang.t(Lang.SAVE_BUTTON), Lang.t(Lang.SETTINGS_TITLE),
            Lang.t(Lang.MAIN_MENU), Lang.t(Lang.QUIT)
        };
        for (int i = 0; i < labels.length; i++) {
            button(g, pauseB[i], labels[i], pauseB[i].contains(mouseX, mouseY));
        }
    }

    private void drawDead(Graphics2D g) {
        g.setColor(new Color(120, 0, 0, 170));
        g.fillRect(0, 0, RW, RH);
        text(g, mode == HARDCORE ? Lang.t(Lang.DEAD_HARDCORE) : Lang.t(Lang.DEAD_TITLE),
                RW / 2, 150, 32, 0xFFFFFF, true);
        String[] labels = {
            mode == HARDCORE ? Lang.t(Lang.NEW_WORLD) : Lang.t(Lang.RESPAWN), Lang.t(Lang.MAIN_MENU)
        };
        for (int i = 0; i < 2; i++) {
            button(g, deadB[i], labels[i], deadB[i].contains(mouseX, mouseY));
        }
    }

    /** Block list of the open tab, in id order. */
    private int[] invList() {
        int n = 0;
        for (int id = 1; id < Blocks.COUNT; id++) {
            if (invTab == Blocks.CAT_ALL || Blocks.CAT_OF[id] == invTab) n++;
        }
        int[] out = new int[n];
        int k = 0;
        for (int id = 1; id < Blocks.COUNT; id++) {
            if (invTab == Blocks.CAT_ALL || Blocks.CAT_OF[id] == invTab) out[k++] = id;
        }
        return out;
    }

    /** Opens an inventory group for the shot tool. */
    void shotInventory(int tab, int page) {
        invTab = tab;
        invPage = page;
    }

    private static int invPageCount(int n) {
        int per = INV_COLS * INV_ROWS;
        return Math.max(1, (n + per - 1) / per);
    }

    private void drawInventory(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 185));
        g.fillRect(0, 0, RW, RH);
        g.setColor(new Color(28, 30, 38, 242));
        g.fillRect(196, 74, 408, 348);
        g.setColor(new Color(70, 78, 96));
        g.drawRect(196, 74, 408, 348);
        text(g, Lang.t(Lang.INV_TITLE), 214, 100, 20, 0xEDEDED, false);

        String[] tabNames = {
            Lang.t(Lang.INV_TAB_ALL), Lang.t(Lang.INV_TAB_NATURAL), Lang.t(Lang.INV_TAB_WOOD),
            Lang.t(Lang.INV_TAB_ORE), Lang.t(Lang.INV_TAB_BUILD), Lang.t(Lang.INV_TAB_WOOL),
            Lang.t(Lang.INV_TAB_ITEM)
        };
        for (int i = 0; i < invTabR.length && i < tabNames.length; i++) {
            Rectangle r = invTabR[i];
            boolean on = i == invTab;
            boolean hover = r.contains(mouseX, mouseY);
            g.setColor(on ? new Color(92, 100, 118, 240)
                    : hover ? new Color(70, 76, 92, 235) : new Color(44, 46, 56, 225));
            g.fillRect(r.x, r.y, r.width, r.height);
            g.setColor(new Color(24, 26, 30));
            g.drawRect(r.x, r.y, r.width - 1, r.height - 1);
            text(g, tabNames[i], r.x + r.width / 2, r.y + 16, 9,
                    on ? 0xFFFF88 : 0xD8D8D8, true);
        }

        int[] list = invList();
        int pages = invPageCount(list.length);
        if (invPage >= pages) invPage = pages - 1;
        if (invPage < 0) invPage = 0;
        int per = INV_COLS * INV_ROWS;
        int from = invPage * per;
        int to = Math.min(list.length, from + per);

        String hoverName = null;
        int hoverCount = 0;
        for (int i = from; i < to; i++) {
            int id = list[i];
            int k = i - from;
            int x = invX + (k % INV_COLS) * invCell;
            int y = invY + (k / INV_COLS) * invCell;
            boolean hover = gx >= x && gx < x + invCell - 2 && gy >= y && gy < y + invCell - 2;
            int haveSlot = hotbarSlotOf(id);
            boolean owned = mode == CREATIVE || haveSlot >= 0;
            g.setColor(hover ? new Color(92, 100, 118, 235)
                    : owned ? new Color(70, 74, 88, 225) : new Color(44, 46, 54, 215));
            g.fillRect(x, y, invCell - 2, invCell - 2);
            g.setColor(new Color(24, 26, 30));
            g.drawRect(x, y, invCell - 3, invCell - 3);
            g.drawImage(Blocks.ICON[id], x + 4, y + 4, invCell - 10, invCell - 10, null);
            if (!owned) {
                g.setColor(new Color(0, 0, 0, 150));
                g.fillRect(x + 1, y + 1, invCell - 4, invCell - 4);
            }
            if (haveSlot >= 0) {
                int n = counts[haveSlot];
                if (mode != CREATIVE && n > 0) {
                    text(g, Integer.toString(n), x + invCell - 6, y + invCell - 7, 11, 0xFFFFFF, true);
                }
                g.setColor(new Color(255, 226, 120));
                g.drawRect(x, y, invCell - 3, invCell - 3);
            }
            if (hover) {
                hoverName = Lang.block(id);
                hoverCount = mode == CREATIVE ? -1 : (haveSlot >= 0 ? counts[haveSlot] : 0);
            }
        }

        // Hotbar row: shows where each block sits and which slot is selected.
        for (int i = 0; i < 9; i++) {
            int sx = invHotR.x + i * 34;
            boolean sel = i == slot;
            g.setColor(sel ? new Color(96, 104, 124) : new Color(56, 60, 70));
            g.fillRect(sx, invHotR.y, 32, 32);
            g.setColor(sel ? new Color(255, 226, 120) : new Color(110, 116, 130));
            g.drawRect(sx, invHotR.y, 31, 31);
            g.drawImage(Blocks.ICON[hotbar[i]], sx + 4, invHotR.y + 4, 24, 24, null);
            text(g, Integer.toString(i + 1), sx + 2, invHotR.y + 10, 9, 0xA0A0A0, true);
        }

        if (pages > 1) {
            button(g, invPrevR, "<", invPrevR.contains(mouseX, mouseY));
            button(g, invNextR, ">", invNextR.contains(mouseX, mouseY));
        }
        text(g, (invPage + 1) + "/" + pages, 288, 405, 11, 0xA8A8A8, true);

        String line = hoverName == null ? Lang.t(Lang.INV_HINT) : hoverName;
        if (hoverName != null && mode != CREATIVE) {
            line = line + " - " + (hoverCount > 0 ? hoverCount + " " + Lang.t(Lang.PIECES) : Lang.t(Lang.INV_NONE));
        }
        text(g, line, RW / 2, 436, 13, hoverName == null ? 0xC0C0C0 : 0xFFFF88, true);
        button(g, invCloseR, Lang.t(Lang.INV_CLOSE), invCloseR.contains(mouseX, mouseY));
    }

    /** Hotbar slot that holds this block, or -1. */
    private int hotbarSlotOf(int id) {
        for (int i = 0; i < 9; i++) {
            if (hotbar[i] == id && (mode == CREATIVE || counts[i] > 0)) return i;
        }
        return -1;
    }

    // ---------------------------------------------------------------- hud

    private static final String[] HEART = {
        "0110110", "1111111", "1111111", "0111110", "0011100", "0001000"
    };

    private void drawHud(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 160));
        g.fillRect(RW / 2 - 8, RH / 2 - 1, 7, 2);
        g.fillRect(RW / 2 + 1, RH / 2 - 1, 7, 2);
        g.fillRect(RW / 2 - 1, RH / 2 - 8, 2, 7);
        g.fillRect(RW / 2 - 1, RH / 2 + 1, 2, 7);
        g.setColor(new Color(255, 255, 255, 235));
        g.fillRect(RW / 2 - 7, RH / 2, 6, 1);
        g.fillRect(RW / 2 + 1, RH / 2, 6, 1);
        g.fillRect(RW / 2, RH / 2 - 7, 1, 6);
        g.fillRect(RW / 2, RH / 2 + 1, 1, 6);

        if (haveTarget && state == PLAY) outline(g);

        int ss = 26;
        int barW = 9 * ss + 2;
        int barX = RW / 2 - barW / 2;
        int barY = RH - ss - 6;
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(barX - 1, barY - 1, barW + 2, ss + 2);
        for (int i = 0; i < 9; i++) {
            int sx = barX + 1 + i * ss;
            g.setColor(new Color(70, 70, 70, 200));
            g.fillRect(sx, barY, ss - 1, ss);
            g.setColor(new Color(120, 120, 120, 255));
            g.drawRect(sx, barY, ss - 2, ss - 1);
            g.drawImage(Blocks.ICON[hotbar[i]], sx + 5, barY + 5, 16, 16, null);
            if (counts[i] > 0) {
                text(g, Integer.toString(counts[i]), sx + ss - 4, barY + ss - 3, 10, 0xFFFFFF, true);
            }
        }
        int selX = barX + 1 + slot * ss;
        g.setColor(Color.WHITE);
        g.drawRect(selX - 1, barY - 1, ss, ss + 1);
        g.drawRect(selX - 2, barY - 2, ss + 2, ss + 3);

        if (nameTimer > 0) {
            String name = Lang.block(hotbar[slot]);
            g.setFont(font(13));
            int tw = g.getFontMetrics().stringWidth(name);
            g.setColor(new Color(0, 0, 0, 130));
            g.fillRect(RW / 2 - tw / 2 - 4, barY - 22, tw + 8, 16);
            text(g, name, RW / 2, barY - 10, 13, 0xFFFFFF, true);
        }

        if (mode != CREATIVE) {
            for (int i = 0; i < 10; i++) {
                int hp = health - i * 2;
                drawHeart(g, RW / 2 - 91 + i * 18, barY - 34, hp >= 2 ? 2 : hp == 1 ? 1 : 0);
            }
            for (int i = 0; i < 10; i++) {
                int hun = hunger - i * 2;
                drawHunger(g, RW / 2 + 91 - i * 18 - 9, barY - 34, hun >= 2 ? 2 : hun == 1 ? 1 : 0);
            }
            if (air < 20) {
                int bubbles = (int) Math.ceil(air / 2.0);
                for (int i = 0; i < bubbles; i++) drawBubble(g, RW / 2 + 91 - i * 18 - 9, barY - 54);
            }
        }

        if (savedToast > 0) {
            String saved = Lang.t(Lang.SAVED_TOAST);
            g.setFont(font(13));
            int tw = g.getFontMetrics().stringWidth(saved);
            g.setColor(new Color(0, 0, 0, 140));
            g.fillRect(RW / 2 - tw / 2 - 6, 12, tw + 12, 20);
            text(g, saved, RW / 2, 27, 13, 0x9CE89C, true);
        }

        text(g, Lang.t(MODE_KEY[mode]), 8, 20, 13, 0xFFFFFF, false);
        if (net != null && net.active) {
            text(g, (net.host ? "Server · " : "LAN · ") + net.playerCount() + " "
                    + Lang.t(Lang.PLAYERS), 8, 38, 12, 0xA8E8A8, false);
        }
        if (debug) {
            String where = String.format("X %.1f  Y %.1f  Z %.1f", player.x, player.y, player.z);
            String info = Lang.t(Lang.SEED) + ": " + seed + "   chunk "
                    + ((int) Math.floor(player.x)) / 16 + "," + ((int) Math.floor(player.z)) / 16;
            text(g, where, 8, 60, 12, 0xFFFF88, false);
            text(g, info, 8, 76, 12, 0xFFFF88, false);
            text(g, "FPS: " + (int) Math.round(fps) + "   " + Lang.t(Lang.DIST) + ": "
                    + renderDistChunks + "   " + Lang.t(Lang.QUALITY) + ": "
                    + (lowQuality ? Lang.t(Lang.LOW) : Lang.t(Lang.HIGH)), 8, 92, 12, 0xFFFF88, false);
        }
    }

    private void drawHeart(Graphics2D g, int x, int y, int fill) {
        for (int py = 0; py < 6; py++) {
            for (int px = 0; px < 7; px++) {
                if (HEART[py].charAt(px) != '1') continue;
                int c = px < 3 ? fill : Math.min(fill, 2);
                if (c == 0) g.setColor(new Color(70, 30, 30));
                else if (c == 1) g.setColor(new Color(0xE04A4A));
                else g.setColor(new Color(0xD01010));
                g.fillRect(x + px, y + py, 1, 1);
            }
        }
    }

    private void drawHunger(Graphics2D g, int x, int y, int fill) {
        g.setColor(fill > 0 ? new Color(0xC08A3E) : new Color(60, 48, 34));
        g.fillRect(x + 2, y + 1, 5, 4);
        g.setColor(fill > 1 ? new Color(0xE8C080) : (fill == 1 ? new Color(0xC08A3E) : new Color(60, 48, 34)));
        g.fillRect(x + 3, y, 3, 2);
        g.setColor(fill > 0 ? new Color(0xF0E6D0) : new Color(50, 50, 50));
        g.fillRect(x + 1, y + 5, 2, 2);
    }

    private void drawBubble(Graphics2D g, int x, int y) {
        g.setColor(new Color(0, 0, 0, 140));
        g.fillRect(x, y, 7, 7);
        g.setColor(new Color(0x9AD4FF));
        g.fillRect(x + 1, y + 1, 5, 5);
        g.setColor(new Color(0xE8F8FF));
        g.fillRect(x + 2, y + 2, 2, 2);
    }

    private void outline(Graphics2D g) {
        double scale = (RW / 2.0) / Math.tan(Math.toRadians(fov) / 2.0);
        double cp = Math.cos(player.pitch), sp = Math.sin(player.pitch);
        double cy = Math.cos(player.yaw), sy = Math.sin(player.yaw);
        double fx = cp * cy, fy = sp, fz = cp * sy;
        double rx = -sy, rz = cy;
        double ux = -cy * fy, uy = cp, uz = -sy * fy;
        double ex = player.x, ey = player.eyeY(), ez = player.z;
        double[] sxs = new double[8], sys = new double[8];
        boolean[] ok = new boolean[8];
        int k = 0;
        for (int dz = 0; dz <= 1; dz++) {
            for (int dy = 0; dy <= 1; dy++) {
                for (int dx = 0; dx <= 1; dx++) {
                    double vx = target[0] + dx - ex, vy = target[1] + dy - ey, vz = target[2] + dz - ez;
                    double a = vx * rx + vz * rz;
                    double b = vx * ux + vy * uy + vz * uz;
                    double c = vx * fx + vy * fy + vz * fz;
                    ok[k] = c > 0.08;
                    if (ok[k]) {
                        sxs[k] = RW / 2.0 + a / c * scale;
                        sys[k] = RH / 2.0 - b / c * scale;
                    }
                    k++;
                }
            }
        }
        g.setColor(new Color(0x101010));
        for (int a = 0; a < 8; a++) {
            for (int b = a + 1; b < 8; b++) {
                int diff = a ^ b;
                if (diff != 1 && diff != 2 && diff != 4) continue;
                if (!ok[a] || !ok[b]) continue;
                g.drawLine((int) sxs[a], (int) sys[a], (int) sxs[b], (int) sys[b]);
            }
        }
        if (breakTime > 0 && haveTarget) {
            int id = world.get(target[0], target[1], target[2]);
            double hard = Math.max(0.05, Blocks.HARD[id]);
            double t = Math.min(1, breakTime / hard);
            int sz = (int) (26 - 18 * t);
            g.setColor(new Color(255, 255, 255, 90));
            g.fillRect(RW / 2 - sz / 2, RH / 2 - sz / 2, sz, sz);
        }
    }

    // ---------------------------------------------------------------- particles

    private void addParticles(int x, int y, int z, int id) {
        int n = particles == 0 ? 6 : particles == 1 ? 14 : 28;
        int[] tex = Blocks.SIDE[id] != null ? Blocks.SIDE[id] : Blocks.SIDE[Blocks.STONE];
        java.util.Random r = new java.util.Random();
        for (int i = 0; i < n; i++) {
            int c = tex[r.nextInt(tex.length)];
            parts.add(new double[]{
                x + 0.15 + r.nextDouble() * 0.7, y + 0.15 + r.nextDouble() * 0.7,
                z + 0.15 + r.nextDouble() * 0.7,
                (r.nextDouble() - 0.5) * 2.4, 1.2 + r.nextDouble() * 2.2, (r.nextDouble() - 0.5) * 2.4,
                0.7, c
            });
        }
        if (parts.size() > 400) parts.subList(0, parts.size() - 400).clear();
    }

    private void updateParticles(double dt) {
        for (int i = parts.size() - 1; i >= 0; i--) {
            double[] p = parts.get(i);
            p[6] -= dt;
            if (p[6] <= 0) {
                parts.remove(i);
                continue;
            }
            p[3 + 0] += 0;
            p[3] += 0;
            p[4] -= 12 * dt;
            p[0] += p[3] * dt;
            p[1] += p[4] * dt;
            p[2] += p[5] * dt;
        }
    }

    private void drawParticles(Graphics2D g) {
        if (parts.isEmpty()) return;
        double scale = (RW / 2.0) / Math.tan(Math.toRadians(fov) / 2.0);
        double cp = Math.cos(player.pitch), sp = Math.sin(player.pitch);
        double cy = Math.cos(player.yaw), sy = Math.sin(player.yaw);
        double fx = cp * cy, fy = sp, fz = cp * sy;
        double rx = -sy, rz = cy;
        double ux = -cy * fy, uy = cp, uz = -sy * fy;
        for (double[] p : parts) {
            double vx = p[0] - player.x, vy = p[1] - player.eyeY(), vz = p[2] - player.z;
            double a = vx * rx + vz * rz;
            double b = vx * ux + vy * uy + vz * uz;
            double c = vx * fx + vy * fy + vz * fz;
            if (c < 0.3) continue;
            int sx = (int) (RW / 2.0 + a / c * scale);
            int sy2 = (int) (RH / 2.0 - b / c * scale);
            int size = Math.max(1, (int) (scale * 0.06 / c));
            g.setColor(new Color((int) p[7]));
            g.fillRect(sx, sy2, size, size);
        }
    }

    // ---------------------------------------------------------------- chat

    private void drawChat(Graphics2D g) {
        if (chatOpen) {
            g.setColor(new Color(0, 0, 0, 170));
            g.fillRect(4, RH - 210, RW - 8, 180);
            int y = RH - 30;
            for (int i = chatLines.size() - 1; i >= 0 && y > RH - 200; i--, y -= 16) {
                text(g, chatLines.get(i), 12, y, 13, 0xFFFFFF, false);
            }
            g.setColor(new Color(0, 0, 0, 210));
            int fy = RH - 26;
            g.fillRect(4, fy, RW - 8, 22);
            g.setColor(new Color(0xCFCFCF));
            g.drawRect(4, fy, RW - 9, 21);
            text(g, chatText, 12, fy + 16, 14, 0xFFFFFF, false);
            if ((System.currentTimeMillis() / 450) % 2 == 0) {
                g.setFont(font(14));
                int w = g.getFontMetrics().stringWidth(chatText);
                g.setColor(Color.WHITE);
                g.fillRect(13 + w, fy + 4, 1, 15);
            }
        } else {
            int y = RH - 76;
            for (int i = chatLines.size() - 1; i >= 0 && y > RH - 240; i--, y -= 16) {
                double age = chatAges.get(i);
                int alpha = age > 8 ? 255 : (int) (255 * age / 8);
                alpha = Math.max(0, Math.min(255, alpha));
                g.setFont(font(13));
                g.setColor(new Color(0, 0, 0, alpha / 2));
                g.drawString(chatLines.get(i), 7, y + 1);
                g.setColor(new Color(255, 255, 255, alpha));
                g.drawString(chatLines.get(i), 6, y);
            }
            text(g, Lang.t(Lang.HINT), 6, RH - 6, 11, 0xD8D8D8, false);
        }
    }

    public void addChat(String line) {
        chatLines.add(line);
        chatAges.add(10.0);
        while (chatLines.size() > 60) {
            chatLines.remove(0);
            chatAges.remove(0);
        }
    }

    /** Used by the screenshot tool to show a chat example. */
    public void addShotChat() {
        addChat("Bekzod: salom, qalesan?");
        addChat(playerName + ": yaxshi, dunyo zo'r");
        addChat("/time night");
        for (int i = 0; i < chatAges.size(); i++) chatAges.set(i, 9.0);
    }

    private void sendChat() {
        String t = chatText.trim();
        chatText = "";
        chatOpen = false;
        if (t.isEmpty()) return;
        if (t.startsWith("/")) command(t.substring(1));
        else {
            if (net != null && net.active) net.send("CHAT " + playerName + " " + t);
            addChat(playerName + ": " + t);
        }
    }

    private void command(String body) {
        String[] p = body.trim().split("\\s+");
        String cmd = p[0].toLowerCase();
        switch (cmd) {
            case "yordam":
            case "help":
                addChat(Lang.t(Lang.C_HELP));
                break;
            case "gamemode": {
                if (p.length < 2) {
                    addChat(Lang.t(Lang.C_USAGE_GAMEMODE));
                    break;
                }
                int m = parseMode(p[1]);
                if (m < 0) {
                    addChat(Lang.t(Lang.C_UNKNOWN_MODE) + p[1]);
                    break;
                }
                mode = m;
                flying = m == CREATIVE && flying;
                addChat(Lang.t(Lang.C_MODE_NOW) + Lang.t(MODE_KEY[m]));
                break;
            }
            case "give": {
                if (p.length < 2) {
                    addChat(Lang.t(Lang.C_USAGE_GIVE));
                    break;
                }
                int id = blockId(p[1]);
                if (id <= 0) {
                    addChat(Lang.t(Lang.C_NO_BLOCK) + p[1]);
                    break;
                }
                int n = 64;
                if (p.length >= 3) {
                    try {
                        n = Math.max(1, Math.min(999, Integer.parseInt(p[2])));
                    } catch (NumberFormatException ignored) {
                    }
                }
                hotbar[slot] = id;
                counts[slot] = n;
                nameTimer = 2.0;
                addChat(n + " x " + Lang.block(id) + Lang.t(Lang.C_GOT));
                break;
            }
            case "tp": {
                if (p.length < 4) {
                    addChat(Lang.t(Lang.C_USAGE_TP));
                    break;
                }
                try {
                    player.x = Double.parseDouble(p[1]);
                    player.y = Double.parseDouble(p[2]);
                    player.z = Double.parseDouble(p[3]);
                    player.vy = 0;
                    world.ensureAround(player.x, player.z, 2, 32);
                    addChat(Lang.t(Lang.C_TP) + fmt(player.x) + " " + fmt(player.y) + " " + fmt(player.z));
                } catch (NumberFormatException ex) {
                    addChat(Lang.t(Lang.C_BAD_NUMBER));
                }
                break;
            }
            case "time": {
                if (p.length < 2) {
                    addChat(Lang.t(Lang.C_USAGE_TIME));
                    break;
                }
                String v = p[1].toLowerCase();
                if (v.equals("day") || v.equals("kun")) dayTime = 0.5;
                else if (v.equals("night") || v.equals("tun")) dayTime = 0.0;
                else if (v.equals("set") && p.length >= 3) {
                    try {
                        dayTime = Math.max(0, Math.min(1, Double.parseDouble(p[2])));
                    } catch (NumberFormatException ignored) {
                    }
                } else if (v.equals("add") && p.length >= 3) {
                    try {
                        dayTime = (dayTime + Double.parseDouble(p[2]) / 600.0) % 1.0;
                    } catch (NumberFormatException ignored) {
                    }
                }
                addChat(Lang.t(Lang.C_TIME) + String.format("%.2f", dayTime));
                break;
            }
            case "seed":
                addChat(Lang.t(Lang.C_SEED) + seed);
                break;
            case "heal":
                health = 20;
                hunger = 20;
                air = 20;
                addChat(Lang.t(Lang.C_HEAL));
                break;
            case "kill":
                health = 0;
                die();
                break;
            case "spawn":
                spawnPlayer();
                addChat(Lang.t(Lang.C_SPAWN));
                break;
            case "fly":
                if (mode != CREATIVE) {
                    // Flight is a creative tool only. Survival keeps gravity.
                    flying = false;
                    addChat(Lang.t(Lang.C_FLY_SURVIVAL));
                    break;
                }
                flying = !flying;
                addChat(Lang.t(flying ? Lang.C_FLY_ON : Lang.C_FLY_OFF));
                break;
            case "clear":
                for (int i = 0; i < 9; i++) counts[i] = 0;
                addChat(Lang.t(Lang.C_CLEAR));
                break;
            case "pos":
                addChat(Lang.t(Lang.C_POS) + String.format("%.1f %.1f %.1f", player.x, player.y, player.z));
                break;
            case "say": {
                String msg = body.length() > 3 ? body.substring(3).trim() : "";
                if (msg.isEmpty()) {
                    addChat(Lang.t(Lang.C_USAGE_SAY));
                    break;
                }
                if (net != null && net.active) net.send("CHAT " + playerName + " " + msg);
                addChat(playerName + ": " + msg);
                break;
            }
            default:
                addChat(Lang.t(Lang.C_UNKNOWN) + "/" + cmd);
                break;
        }
    }

    private static int parseMode(String s) {
        s = s.toLowerCase();
        if (s.equals("0") || s.equals("survival") || s.equals("omon")) return SURVIVAL;
        if (s.equals("1") || s.equals("creative") || s.equals("ijodkor")) return CREATIVE;
        if (s.equals("2") || s.equals("hardcore") || s.equals("xardkor")) return HARDCORE;
        return -1;
    }

    private static int blockId(String s) {
        try {
            int id = Integer.parseInt(s);
            return id > 0 && id < Blocks.COUNT ? id : -1;
        } catch (NumberFormatException ignored) {
        }
        String q = s.toLowerCase().replace("'", "").replace("’", "");
        for (int id = 1; id < Blocks.COUNT; id++) {
            for (int l = 0; l < 4; l++) {
                String name = Blocks.NAME_LANG[l][id];
                if (name == null) continue;
                if (name.toLowerCase().replace("'", "").replace("’", "").startsWith(q)) return id;
            }
        }
        return -1;
    }

    // ---------------------------------------------------------------- input

    private int dragSetting = -1;

    public boolean heldTorch() {
        return hotbar[slot] == Blocks.TORCH;
    }

    private boolean keysHeld(int k) {
        return keys.contains(k);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_F11) {
            if (fullscreenAction != null) fullscreenAction.run();
            return;
        }
        if (keyBindingIndex >= 0 && state == SETTINGS) {
            if (k != KeyEvent.VK_ESCAPE) keyBindings[keyBindingIndex] = k;
            keyBindingIndex = -1;
            saveSettings();
            return;
        }
        if (state == INTRO) {
            if (k == KeyEvent.VK_SPACE || k == KeyEvent.VK_ESCAPE || k == KeyEvent.VK_ENTER) {
                afterIntro();
            }
            return;
        }
        if (chatOpen) {
            if (k == KeyEvent.VK_ESCAPE) {
                chatOpen = false;
                chatText = "";
            } else if (k == KeyEvent.VK_ENTER) {
                sendChat();
            } else if (k == KeyEvent.VK_BACK_SPACE) {
                if (!chatText.isEmpty()) chatText = chatText.substring(0, chatText.length() - 1);
            }
            return;
        }
        if (editField != 0) {
            if (k == KeyEvent.VK_BACK_SPACE) {
                String v = editValue();
                if (!v.isEmpty()) setEditValue(v.substring(0, v.length() - 1));
                return;
            }
            if (k == KeyEvent.VK_ENTER) {
                if (editField == 1 && state == MODE) startWorld();
                else editField = 0;
                return;
            }
            if (k == KeyEvent.VK_ESCAPE) {
                editField = 0;
                return;
            }
        }
        boolean wasHeld = keys.contains(k);
        keys.add(k);
        if (k == KeyEvent.VK_ESCAPE) {
            if (state == PLAY) {
                saveWorld();
                state = PAUSE;
                release();
            } else if (state == PAUSE || state == INVENTORY) {
                state = PLAY;
                grab();
            } else if (state == SETTINGS) {
                state = settingsBack;
                editField = 0;
                saveConfig();
                if (state != PLAY) release();
            } else if (state == MODE || state == MULTIPLAYER) {
                state = TITLE;
            } else if (state == LANG) {
                if (langBackTo != -1) state = langBackTo;
            }
            return;
        }
        if (state != PLAY) return;
        if (k == keyBindings[10] && k != KeyEvent.VK_ESCAPE) {
            saveWorld();
            state = PAUSE;
            release();
        } else if (k == keyBindings[9]) {
            chatOpen = true;
            chatText = "";
            release();
        } else if (k == KeyEvent.VK_SLASH) {
            chatOpen = true;
            chatText = "/";
            release();
        } else if (k == keyBindings[6]) {
            state = INVENTORY;
            Sounds.play("open");
            release();
        } else if (k == keyBindings[11] && !wasHeld) {
            sprintToggled = !sprintToggled;
            addChat(Lang.t(Lang.CTRL_SPRINT) + ": " + Lang.t(sprintToggled ? Lang.ON : Lang.OFF));
        } else if (k == keyBindings[12] && !wasHeld) {
            crouchToggled = !crouchToggled;
        } else if (k == keyBindings[7]) {
            place();
        } else if (k == keyBindings[8]) {
            leftDown = true;
            mine(0.0001);
        } else if (k == KeyEvent.VK_F3) {
            debug = !debug;
        } else if (k == KeyEvent.VK_F && mode == CREATIVE) {
            flying = !flying;
            addChat(Lang.t(flying ? Lang.C_FLY_ON : Lang.C_FLY_OFF));
        } else if (k == KeyEvent.VK_SPACE && mode == CREATIVE && !wasHeld) {
            // Creative flight, like Minecraft: a double tap of space toggles
            // flying. While flying, holding space goes up and shift goes down.
            long now = System.currentTimeMillis();
            if (now - lastSpaceTap < 320) {
                flying = !flying;
                lastSpaceTap = 0;
                player.vy = 0;
                addChat(Lang.t(flying ? Lang.C_FLY_ON : Lang.C_FLY_OFF));
            } else {
                lastSpaceTap = now;
            }
        } else if (k >= KeyEvent.VK_1 && k <= KeyEvent.VK_9) {
            slot = k - KeyEvent.VK_1;
            nameTimer = 2.0;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int k = e.getKeyCode();
        keys.remove(k);
        if (state == PLAY && k == keyBindings[8]) leftDown = false;
    }

    @Override
    public void keyTyped(KeyEvent e) {
        char c = e.getKeyChar();
        if (c < 32 || c == 127) return;
        if (chatOpen) {
            if (chatText.length() < 120) chatText += c;
            return;
        }
        if (editField != 0) {
            String v = editValue();
            if (v.length() < 40) setEditValue(v + c);
        }
    }

    private String editValue() {
        if (editField == 1) return seedText;
        if (editField == 2) return playerName;
        if (editField == 3) return ipText;
        return "";
    }

    private void setEditValue(String v) {
        if (editField == 1) seedText = v;
        else if (editField == 2) playerName = v;
        else if (editField == 3) ipText = v;
    }

    private int toGameX(int x) {
        computeView(getWidth(), getHeight());
        return (int) ((x - viewX) * (double) RW / Math.max(1, viewW));
    }

    private int toGameY(int y) {
        computeView(getWidth(), getHeight());
        return (int) ((y - viewY) * (double) RH / Math.max(1, viewH));
    }

    @Override
    public void mousePressed(MouseEvent e) {
        requestFocusInWindow();
        gx = toGameX(e.getX());
        gy = toGameY(e.getY());
        mouseX = gx;
        mouseY = gy;
        boolean left = SwingUtilities.isLeftMouseButton(e);

        if (state == INTRO) {
            afterIntro();
            return;
        }
        if (state == PLAY) {
            if (!grabbed) {
                grab();
                return;
            }
            if (chatOpen) {
                chatOpen = false;
                chatText = "";
                return;
            }
            if (left) {
                leftDown = true;
                mine(0.0001);
            } else {
                rightDown = true;
                place();
            }
            return;
        }
        if (state == TITLE) {
            for (int i = 0; i < titleB.length; i++) {
                if (!titleB[i].contains(gx, gy)) continue;
                if (i == 0) {
                    if (hasSave()) continueWorld();
                } else if (i == 1) {
                    state = MODE;
                } else if (i == 2) {
                    state = MULTIPLAYER;
                } else if (i == 3) {
                    settingsBack = TITLE;
                    settingsPage = 0;
                    state = SETTINGS;
                } else {
                    saveOnExit();
                    System.exit(0);
                }
                return;
            }
        } else if (state == LANG) {
            for (int i = 0; i < 4; i++) {
                if (langB[i].contains(gx, gy)) {
                    Lang.current = i;
                    saveConfig();
                    if (firstRun) {
                        firstRun = false;
                        state = TITLE;
                        startMusic();
                    }
                    return;
                }
            }
            if (langBackTo != -1 && langBack.contains(gx, gy)) state = langBackTo;
        } else if (state == MODE) {
            for (int i = 0; i < 3; i++) {
                if (modeB[i].contains(gx, gy)) mode = i;
            }
            if (seedR.contains(gx, gy)) editField = 1;
            else if (startR.contains(gx, gy)) startWorld();
            else if (modeBackR.contains(gx, gy)) {
                editField = 0;
                state = TITLE;
            } else editField = 0;
        } else if (state == MULTIPLAYER) {
            if (nameR.contains(gx, gy)) editField = 2;
            else if (ipR.contains(gx, gy)) editField = 3;
            else if (hostR.contains(gx, gy)) {
                editField = 0;
                hostGame();
            } else if (joinR.contains(gx, gy)) {
                editField = 0;
                joinGame();
            } else if (mpBackR.contains(gx, gy)) {
                editField = 0;
                state = TITLE;
            } else editField = 0;
        } else if (state == SETTINGS) {
            if (settingsPage != 6 && setPrevR.contains(gx, gy)) {
                settingsPage = (settingsPage + 6) % 7;
                keyBindingIndex = -1;
                return;
            }
            if (settingsPage != 6 && setNextR.contains(gx, gy)) {
                settingsPage = (settingsPage + 1) % 7;
                keyBindingIndex = -1;
                return;
            }
            if (fullB.contains(gx, gy)) {
                if (fullscreenAction != null) fullscreenAction.run();
                return;
            }
            if (settingsPage == 6) {
                for (int i = 0; i < 7; i++) {
                    Rectangle r = new Rectangle(210, 140 + i * 30, 380, 26);
                    if (!r.contains(gx, gy)) continue;
                    if (i < 6) settingsPage = i;
                    else if (fullscreenAction != null) fullscreenAction.run();
                    sectionSelected = -1;
                    inSectionList = false;
                    return;
                }
                if (settingsBackR.contains(gx, gy)) settingsPage = 0;
                return;
            }
            if (settingsBackR.contains(gx, gy)) {
                state = settingsBack;
                keyBindingIndex = -1;
                saveConfig();
                if (state != PLAY) release();
                return;
            }
            for (int i = 0; i < setRows.length; i++) {
                Rectangle r = setRows[i];
                if (!r.contains(gx, gy)) continue;
                boolean plus = gx > r.x + r.width - 40;
                boolean minus = gx < r.x + 40;
                if (!plus && !minus) plus = true;
                changeSetting(i, plus ? 1 : -1);
                return;
            }
        } else if (state == PAUSE) {
            for (int i = 0; i < pauseB.length; i++) {
                if (!pauseB[i].contains(gx, gy)) continue;
                if (i == 0) {
                    state = PLAY;
                    grab();
                } else if (i == 1) {
                    saveWorld();
                } else if (i == 2) {
                    settingsBack = PAUSE;
                    settingsPage = 0;
                    state = SETTINGS;
                } else if (i == 3) {
                    saveWorld();
                    leaveWorld();
                } else {
                    saveWorld();
                    saveOnExit();
                    System.exit(0);
                }
                return;
            }
        } else if (state == INVENTORY) {
            if (invCloseR.contains(gx, gy)) {
                state = PLAY;
                grab();
                return;
            }
            for (int i = 0; i < invTabR.length; i++) {
                if (!invTabR[i].contains(gx, gy)) continue;
                invTab = i;
                invPage = 0;
                return;
            }
            int[] list = invList();
            int pages = invPageCount(list.length);
            if (invPrevR.contains(gx, gy) && pages > 1) {
                invPage = Math.max(0, invPage - 1);
                return;
            }
            if (invNextR.contains(gx, gy) && pages > 1) {
                invPage = Math.min(pages - 1, invPage + 1);
                return;
            }
            for (int i = 0; i < 9; i++) {
                int sx = invHotR.x + i * 34;
                if (gx >= sx && gx < sx + 32 && gy >= invHotR.y && gy < invHotR.y + 32) {
                    slot = i;
                    nameTimer = 2.0;
                    return;
                }
            }
            int per = INV_COLS * INV_ROWS;
            int from = Math.min(invPage, pages - 1) * per;
            for (int i = from; i < Math.min(list.length, from + per); i++) {
                int id = list[i];
                int k = i - from;
                int x = invX + (k % INV_COLS) * invCell;
                int y = invY + (k / INV_COLS) * invCell;
                if (gx < x || gx >= x + invCell - 2 || gy < y || gy >= y + invCell - 2) continue;
                int haveSlot = hotbarSlotOf(id);
                if (haveSlot >= 0) {
                    slot = haveSlot;
                } else if (mode == CREATIVE) {
                    hotbar[slot] = id;
                    counts[slot] = 0;
                } else {
                    addChat(Lang.t(Lang.INV_NONE));
                    return;
                }
                nameTimer = 2.0;
                addChat(Lang.t(Lang.C_SELECTED) + Lang.block(id));
                return;
            }
        } else if (state == DEAD) {
            if (deadB[0].contains(gx, gy)) {
                if (mode == HARDCORE) {
                    mode = SURVIVAL;
                    newWorld(System.nanoTime());
                } else {
                    health = 20;
                    hunger = 20;
                    air = 20;
                    spawnPlayer();
                    addChat(Lang.t(Lang.C_RESPAWNED));
                }
                state = PLAY;
                grab();
            } else if (deadB[1].contains(gx, gy)) {
                leaveWorld();
            }
        }
    }

    private void changeSetting(int i, int dir) {
        if (keyBindingIndex >= 0) {
            // We are in key binding mode
            if (i == keyBindingIndex) {
                // Set the new key - allow ESC to cancel
                keyBindingIndex = -1;
            }
            return;
        }
        switch (settingsPage) {
            case 0: // Graphics
                switch (i) {
                    case 0: baseFov = clampD(baseFov + dir * 5, 60, 110); fov = baseFov * zoom; break;
                    case 1:
                        renderDistChunks = clampInt(renderDistChunks + dir * 2, 2, 16);
                        renderDist = renderDistChunks;
                        break;
                    case 2: vsync = !vsync; break;
                    case 3: fpsCap += dir; if (fpsCap < 0) fpsCap = 0; if (fpsCap > 120) fpsCap = 120; break;
                    case 4: particles = clampInt(particles + dir, 0, 2); break;
                    case 5: brightness = clampD(brightness + dir * 0.1, 0, 1); break;
                    case 6:
                        qualityLevel = (qualityLevel + dir + 3) % 3;
                        lowQuality = qualityLevel == 0;
                        makeRenderer();
                        saveConfig();
                        break;
                }
                break;
            case 1: // Controls
                if (i >= 0 && i <= 12 && keyBindingIndex < 0) keyBindingIndex = i;
                break;
            case 2: // Sound
                switch (i) {
                    case 0: masterVolume = clampD(masterVolume + dir * 0.1, 0, 1); applySoundSettings(); break;
                    case 1: musicVolume = clampD(musicVolume + dir * 0.1, 0, 1); applySoundSettings(); break;
                    case 2: blockVolume = clampD(blockVolume + dir * 0.1, 0, 1); applySoundSettings(); Sounds.playBlock("click"); break;
                    case 3: soundVolume = clampD(soundVolume + dir * 0.1, 0, 1); applySoundSettings(); Sounds.play("click"); break;
                    case 4: soundEnabled = !soundEnabled; applySoundSettings(); Sounds.play("click"); break;
                }
                break;
            case 3: // Language
                switch (i) {
                    case 0: if (Lang.current != Lang.LOTIN) Lang.current = Lang.LOTIN; break;
                    case 1: if (Lang.current != Lang.KIRILL) Lang.current = Lang.KIRILL; break;
                    case 2: if (Lang.current != Lang.RUS) Lang.current = Lang.RUS; break;
                    case 3: if (Lang.current != Lang.ENG) Lang.current = Lang.ENG; break;
                }
                break;
            case 4: // Mouse
                switch (i) {
                    case 0: mouseSensitivity = clampD(mouseSensitivity + dir * 0.0002, 0.001, 0.01); sensitivity = mouseSensitivity; break;
                    case 1: mouseInvertY = !mouseInvertY; break;
                }
                break;
            case 5: // Mods/Shaders
                break;
        }
        saveSettings();
    }

    private String getKeyName(int keyCode) {
        if (keyCode == MouseEvent.BUTTON1) return "LMB";
        if (keyCode == MouseEvent.BUTTON3) return "RMB";
        if (keyCode == KeyEvent.VK_W) return "W";
        if (keyCode == KeyEvent.VK_S) return "S";
        if (keyCode == KeyEvent.VK_A) return "A";
        if (keyCode == KeyEvent.VK_D) return "D";
        if (keyCode == KeyEvent.VK_SPACE) return "Space";
        if (keyCode == KeyEvent.VK_SHIFT) return "Shift";
        if (keyCode == KeyEvent.VK_CONTROL) return "Ctrl";
        if (keyCode == KeyEvent.VK_ESCAPE) return "Esc";
        if (keyCode == KeyEvent.VK_ENTER) return "Enter";
        if (keyCode <= 0) return "?";
        String name = KeyEvent.getKeyText(keyCode);
        return name == null || name.isEmpty() || name.startsWith("Unknown") ? "K" + keyCode : name;
    }

    private void startWorld() {
        long s;
        String t = seedText.trim();
        if (t.isEmpty()) s = System.nanoTime();
        else {
            try {
                s = Long.parseLong(t);
            } catch (NumberFormatException ex) {
                s = t.hashCode();
            }
        }
        newWorld(s);
        resetInventory();
        saveConfig();
        inGame = true;
        autoSaveTimer = 0;
        saveWorld();
        state = PLAY;
        startMusic();
        grab();
    }

    private void leaveWorld() {
        saveWorld();
        if (net != null) {
            net.close();
            net = null;
        }
        others.clear();
        release();
        inGame = false;
        state = TITLE;
        startMusic();
    }

    // --------------------------------------------------------------- saving

    /** True when the last world can be continued. */
    public boolean hasSave() {
        return forceContinue || SaveGame.exists(WORLD_NAME);
    }

    /** Copies the current game state into save data. */
    private SaveGame.Data saveData() {
        SaveGame.Data d = new SaveGame.Data();
        d.seed = seed;
        d.mode = mode;
        d.dayTime = dayTime;
        d.x = player.x;
        d.y = player.y;
        d.z = player.z;
        d.yaw = player.yaw;
        d.pitch = player.pitch;
        d.flying = flying;
        d.health = health;
        d.hunger = hunger;
        d.air = air;
        d.slot = slot;
        d.hotbar = hotbar.clone();
        d.counts = counts.clone();
        return d;
    }

    /** Writes the world at once and shows "Saqlandi". */
    public boolean saveWorld() {
        if (world == null || saving) return false;
        saving = true;
        try {
            // One save at a time: the timer, Esc and the exit hook must not mix.
            synchronized (SaveGame.class) {
                boolean ok = SaveGame.save(WORLD_NAME, saveData(), world);
                if (ok) {
                    savedToast = 2.5;
                    autoSaveTimer = 0;
                } else {
                    addChat(Lang.t(Lang.SAVE_FAIL) + SaveGame.worldDir(WORLD_NAME));
                }
                return ok;
            }
        } finally {
            saving = false;
        }
    }

    /** Saves on window close and on exit, if a world is open. */
    public void saveOnExit() {
        if (!inGame && state != PLAY && state != PAUSE && state != INVENTORY) return;
        saveWorld();
        saveConfig();
    }

    /** Reads the last save into a fresh world. False when there is none. */
    public boolean loadSavedWorld() {
        if (!SaveGame.exists(WORLD_NAME)) return false;
        try {
            SaveGame.Data d = SaveGame.readLevel(WORLD_NAME);
            World w = new World(d.seed);
            SaveGame.readEdits(WORLD_NAME, w);
            world = w;
            seed = d.seed;
            mode = Math.max(0, Math.min(2, d.mode));
            dayTime = d.dayTime;
            player.x = d.x;
            player.y = d.y;
            player.z = d.z;
            player.yaw = d.yaw;
            player.pitch = d.pitch;
            player.vy = 0;
            flying = d.flying;
            health = d.health;
            hunger = d.hunger;
            air = d.air;
            slot = Math.max(0, Math.min(8, d.slot));
            for (int i = 0; i < 9; i++) {
                hotbar[i] = d.hotbar[i] > 0 && d.hotbar[i] < Blocks.COUNT ? d.hotbar[i] : Blocks.AIR;
                counts[i] = Math.max(0, d.counts[i]);
            }
            inGame = true;
            autoSaveTimer = 0;
            return true;
        } catch (Exception e) {
            addChat(Lang.t(Lang.LOAD_FAIL));
            System.err.println("Dunyo yuklanmadi: " + e.getMessage());
            return false;
        }
    }

    /** Main menu "Davom etish": opens the last save. */
    private void continueWorld() {
        if (!loadSavedWorld()) return;
        state = PLAY;
        startMusic();
        grab();
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        dragSetting = -1;
        leftDown = false;
        rightDown = false;
        breakTime = 0;
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        mouseMoved(e);
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        gx = toGameX(e.getX());
        gy = toGameY(e.getY());
        mouseX = gx;
        mouseY = gy;
        if (state != PLAY || !grabbed || chatOpen) return;
        computeView(getWidth(), getHeight());
        int cx = viewX + viewW / 2, cy = viewY + viewH / 2;
        int dx = e.getX() - cx, dy = e.getY() - cy;
        if (dx == 0 && dy == 0) return;
        if (mouseInvertY) dy = -dy;
        player.yaw += dx * mouseSensitivity / Math.max(0.3, zoom);
        player.pitch -= dy * mouseSensitivity / Math.max(0.3, zoom);
        if (player.pitch > 1.54) player.pitch = 1.54;
        if (player.pitch < -1.54) player.pitch = -1.54;
        centerMouse();
    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {
        if (state == INVENTORY) {
            slot = (slot + e.getWheelRotation()) % 9;
            if (slot < 0) slot += 9;
            nameTimer = 2.0;
            return;
        }
        if (state != PLAY) return;
        slot = (slot + e.getWheelRotation()) % 9;
        if (slot < 0) slot += 9;
        nameTimer = 2.0;
    }

    @Override
    public void mouseEntered(MouseEvent e) {
        requestFocusInWindow();
    }

    @Override
    public void mouseExited(MouseEvent e) {
    }

    @Override
    public void mouseClicked(MouseEvent e) {
    }

    private void grab() {
        if (robot == null) {
            try {
                robot = new Robot();
            } catch (Exception ex) {
                return;
            }
        }
        grabbed = true;
        setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        centerMouse();
        keys.clear();
    }

    private void release() {
        grabbed = false;
        setCursor(Cursor.getDefaultCursor());
        keys.clear();
        leftDown = false;
        rightDown = false;
    }

    private void centerMouse() {
        if (robot == null || movingMouse) return;
        try {
            computeView(getWidth(), getHeight());
            Point p = getLocationOnScreen();
            movingMouse = true;
            robot.mouseMove(p.x + viewX + viewW / 2, p.y + viewY + viewH / 2);
            movingMouse = false;
        } catch (Exception ex) {
            grabbed = false;
        }
    }

    // ---------------------------------------------------------------- picking

    private void pickTarget() {
        haveTarget = false;
        double cp = Math.cos(player.pitch), sp = Math.sin(player.pitch);
        double dx = Math.cos(player.yaw) * cp, dy = sp, dz = Math.sin(player.yaw) * cp;
        double ox = player.x, oy = player.eyeY(), oz = player.z;
        int px = (int) Math.floor(ox), py = (int) Math.floor(oy), pz = (int) Math.floor(oz);
        for (double d = 0.05; d < 6.0; d += 0.02) {
            int bx = (int) Math.floor(ox + dx * d);
            int by = (int) Math.floor(oy + dy * d);
            int bz = (int) Math.floor(oz + dz * d);
            if (bx == px && by == py && bz == pz) continue;
            if (world.solid(bx, by, bz)) {
                target[0] = bx;
                target[1] = by;
                target[2] = bz;
                target[3] = px;
                target[4] = py;
                target[5] = pz;
                haveTarget = true;
                return;
            }
            px = bx;
            py = by;
            pz = bz;
        }
    }

    private void mine(double dt) {
        if (!haveTarget) {
            breakTime = 0;
            return;
        }
        int x = target[0], y = target[1], z = target[2];
        int id = world.get(x, y, z);
        if (id == Blocks.BEDROCK || id == Blocks.WATER || y < 1) return;
        if (x != breakX || y != breakY || z != breakZ) {
            breakX = x;
            breakY = y;
            breakZ = z;
            breakTime = 0;
        }
        breakTime += dt;
        double hard = Blocks.HARD[id];
        if (mode == CREATIVE) hard = 0.02;
        if (breakTime >= hard) {
            breakTime = 0;
            world.set(x, y, z, Blocks.AIR);
            addParticles(x, y, z, id);
            Sounds.playBlock("break");
            if (net != null && net.active) {
                net.send("BLOCK " + x + " " + y + " " + z + " " + Blocks.AIR);
                logEdit(x, y, z, Blocks.AIR);
            }
            if (mode != CREATIVE) {
                for (int i = 0; i < 9; i++) if (hotbar[i] == id) counts[i] += 1;
                if (!hasBlock(id)) {
                    hotbar[slot] = id;
                    counts[slot] = 1;
                }
            }
        }
    }

    private boolean hasBlock(int id) {
        for (int b : hotbar) if (b == id) return true;
        return false;
    }

    private void place() {
        if (!haveTarget) return;
        int x = target[3], y = target[4], z = target[5];
        if (y < 0 || y >= World.H) return;
        if (world.solid(x, y, z)) return;
        if (overlaps(x, y, z)) return;
        int id = hotbar[slot];
        if (id == Blocks.AIR) return;
        if (!Blocks.placeable(id)) return;
        if (mode != CREATIVE && counts[slot] <= 0) return;
        world.set(x, y, z, id);
        if (mode != CREATIVE) counts[slot]--;
        Sounds.playBlock("place");
        if (net != null && net.active) {
            net.send("BLOCK " + x + " " + y + " " + z + " " + id);
            logEdit(x, y, z, id);
        }
    }

    private void logEdit(int x, int y, int z, int id) {
        if (!net.host) return;
        synchronized (editLog) {
            if (editLog.size() > 40000) editLog.remove(0);
            editLog.add(new int[]{x, y, z, id});
        }
    }

    private boolean overlaps(int x, int y, int z) {
        return player.x + Player.RADIUS > x && player.x - Player.RADIUS < x + 1
                && player.z + Player.RADIUS > z && player.z - Player.RADIUS < z + 1
                && player.y + Player.HEIGHT > y && player.y < y + 1;
    }
}
