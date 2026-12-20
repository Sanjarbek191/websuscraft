package com.websus.websuscraft;

/**
 * Every text in the game in four languages: new Uzbek (Latin), old Uzbek
 * (Cyrillic), Russian and English. Index 0 is the key.
 */
public final class Lang {
    public static final int LOTIN = 0, KIRILL = 1, RUS = 2, ENG = 3;
    public static final String[] LANGS = {"O'zbekcha", "Ўзбекча", "Русский", "English"};
    public static final String[] CODE = {"uz", "uz-cyrl", "ru", "en"};

    public static int current = LOTIN;

    // menu and screens
    public static final int TITLE_NEW = 1, TITLE_MP = 2, TITLE_SETTINGS = 3, TITLE_QUIT = 4,
            TITLE_LANG = 5, NEW_WORLD = 6, PICK_MODE = 7, MODE_SURVIVAL = 8, MODE_CREATIVE = 9,
            MODE_HARDCORE = 10, SEED = 11, START = 12, BACK = 13,
            MP_TITLE = 14, MP_HINT = 15, PLAYER_NAME = 16, IP = 17, HOST = 18, JOIN = 19,
            MP_TIP = 20, SETTINGS_TITLE = 21, SENS = 22, FOV = 23, DIST = 24,
            VSYNC = 25, FPS_CAP = 26, PARTICLES = 27, BRIGHT = 28, SOUND = 29,
            QUALITY = 30, FULLSCREEN = 31, ON = 32, OFF = 33, LOW = 34, MID = 35, HIGH = 36,
            PAUSE_TITLE = 37, RESUME = 38, INVENTORY = 39, MAIN_MENU = 40, QUIT = 41,
            DEAD_TITLE = 42, RESPAWN = 43, DEAD_HARDCORE = 44, INV_TITLE = 45,
            INV_HINT = 46, INV_CLOSE = 47, CHOSEN = 48, SERVER_OPEN = 49, SERVER_JOINED = 50,
            SERVER_FAIL = 51, JOIN_FAIL = 52, PLAYERS = 53, LANG_TITLE = 54, LANG_HINT = 55,
            INTRO_HINT = 56, HINT = 57, BREAK_HINT = 58, HINT_MINIMAL = 59, HINT_MEDIUM = 60,
            HINT_MANY = 61, SAVED = 62, MODE_LINE = 63;

    // chat commands and game messages
    public static final int C_HELP = 70, C_USAGE_GAMEMODE = 71, C_UNKNOWN_MODE = 72,
            C_MODE_NOW = 73, C_USAGE_GIVE = 74, C_NO_BLOCK = 75, C_GOT = 76,
            C_USAGE_TP = 77, C_TP = 78, C_BAD_NUMBER = 79, C_USAGE_TIME = 80,
            C_TIME = 81, C_SEED = 82, C_HEAL = 83, C_SPAWN = 84, C_FLY_ON = 85,
            C_FLY_OFF = 86, C_FLY_SURVIVAL = 87, C_CLEAR = 88, C_POS = 89,
            C_USAGE_SAY = 90, C_UNKNOWN = 91, C_JOINED = 92, C_SERVER_OPENED = 93,
            C_JOINED_SERVER = 94, C_DIED = 95, C_HARDCORE_DEAD = 96, C_RESPAWNED = 97,
            C_FELL = 98, C_DROWN = 99, C_STARVE = 100, C_SELECTED = 101,
            C_CHAT_HELP = 102, C_ZERO = 103, C_DAY = 104, C_NIGHT = 105, C_LEFT = 106,
            C_WELCOME = 107, INV_NONE = 108,
            INV_TAB_ALL = 109, INV_TAB_NATURAL = 110, INV_TAB_WOOD = 111, INV_TAB_ORE = 112,
            INV_TAB_BUILD = 113, INV_TAB_WOOL = 114, INV_TAB_ITEM = 115,
            TITLE_CONTINUE = 116, SAVE_BUTTON = 117, SAVED_TOAST = 118, SAVE_FAIL = 119,
            LOAD_FAIL = 120,
            SETTINGS_GRAPHICS = 121, SETTINGS_CONTROLS = 122, SETTINGS_SOUND = 123,
            SETTINGS_LANGUAGE = 124, SETTINGS_MOUSE = 125, SETTINGS_MODS = 126,
            SETTINGS_SECTIONS = 127,
            CTRL_FORWARD = 128, CTRL_BACK = 129, CTRL_LEFT = 130, CTRL_RIGHT = 131,
            CTRL_SPRINT = 132, CTRL_JUMP = 133, CTRL_INVENTORY = 134, CTRL_PLACE = 135,
            CTRL_BREAK = 136, CTRL_CHAT = 137, CTRL_PAUSE = 138, CTRL_TOGGLE_SPRINT = 139,
            CTRL_TOGGLE_CROUCH = 140, PRESS_KEY = 141,
            SND_MASTER = 142, SND_MUSIC = 143, SND_BLOCKS = 144, SND_FX = 145,
            INVERT_Y = 146, MODS_LABEL = 147, SHADERS_LABEL = 148, CHUNK_UNIT = 149,
            PIECES = 150, EDITION = 151, JUMP = 152, DESTROY = 153, PLACE = 154,
            CANCEL = 155, SEED_TITLE = 156, SEED_MSG = 157, BLOCK_PREFIX = 158,
            INV_NOT_PLACE = 159;

    private static final String[][] T = new String[4][160];

    private Lang() {}

    private static void set(int id, String lotin, String kirill, String rus, String eng) {
        T[LOTIN][id] = lotin;
        T[KIRILL][id] = kirill;
        T[RUS][id] = rus;
        T[ENG][id] = eng;
    }

    static {
        set(TITLE_NEW, "Yangi dunyo", "Янги дунё", "Новый мир", "New world");
        set(TITLE_MP, "Ko'p o'yinchi (LAN)", "Кўп ўйинчи (LAN)", "Сетевая игра (LAN)", "Multiplayer (LAN)");
        set(TITLE_SETTINGS, "Sozlamalar", "Созламалар", "Настройки", "Settings");
        set(TITLE_QUIT, "Chiqish", "Чиқиш", "Выход", "Quit");
        set(TITLE_LANG, "Til", "Тил", "Язык", "Language");
        set(NEW_WORLD, "Yangi dunyo", "Янги дунё", "Новый мир", "New world");
        set(PICK_MODE, "Rejimni tanlang", "Режимни танланг", "Выберите режим", "Choose a mode");
        set(MODE_SURVIVAL, "Omon qolish", "Омон қолиш", "Выживание", "Survival");
        set(MODE_CREATIVE, "Ijodkor", "Ижодкор", "Творческий", "Creative");
        set(MODE_HARDCORE, "Xardkor", "Хардкор", "Хардкор", "Hardcore");
        set(SEED, "Dunyo urug'i", "Дунё уруғи", "Сид мира", "World seed");
        set(START, "Boshlash", "Бошлаш", "Начать", "Start");
        set(BACK, "Orqaga", "Орқага", "Назад", "Back");
        set(MP_TITLE, "Ko'p o'yinchi", "Кўп ўйинчи", "Сетевая игра", "Multiplayer");
        set(MP_HINT, "Bir Wi-Fi tarmog'idagi do'stlar bilan o'ynang",
                "Бир Wi-Fi тармоғидаги дўстлар билан ўйнанг",
                "Играйте с друзьями в одной сети Wi-Fi", "Play with friends on the same Wi-Fi");
        set(PLAYER_NAME, "Ismingiz", "Исмингиз", "Ваше имя", "Your name");
        set(IP, "Server IP manzili", "Сервер IP манзили", "IP адрес сервера", "Server IP address");
        set(HOST, "Server ochish", "Сервер очиш", "Открыть сервер", "Open server");
        set(JOIN, "Serverga ulanish", "Серверга уланиш", "Подключиться", "Join server");
        set(MP_TIP, "Host o'yinchining IP manzilini do'stlar kiriting.",
                "Хост ўйинчининг IP манзилини дўстлар киритинг.",
                "Друзья вводят IP адрес хоста.",
                "Friends type the host player's IP.");
        set(SETTINGS_TITLE, "Sozlamalar", "Созламалар", "Настройки", "Settings");
        set(SENS, "Sichqoncha sezgirligi", "Сичқонча сезгирлиги", "Чувствительность мыши", "Mouse sensitivity");
        set(FOV, "Ko'rish maydoni", "Кўриш майдони", "Угол обзора", "Field of view");
        set(DIST, "Ko'rish masofasi", "Кўриш масофаси", "Дальность прорисовки", "Render distance");
        set(VSYNC, "VSync", "VSync", "VSync", "VSync");
        set(FPS_CAP, "FPS chegarasi", "FPS чегараси", "Лимит FPS", "FPS limit");
        set(PARTICLES, "Zarrachalar", "Заррачалар", "Частицы", "Particles");
        set(BRIGHT, "Yorqinlik", "Ёрқинлик", "Яркость", "Brightness");
        set(SOUND, "Tovush", "Товуш", "Звук", "Sound");
        set(QUALITY, "Sifat", "Сифат", "Качество", "Quality");
        set(FULLSCREEN, "Oynani kattalashtirish (F11)", "Ойнани катталаштириш (F11)",
                "Во весь экран (F11)", "Full screen (F11)");
        set(ON, "Yoqilgan", "Ёқилган", "Включено", "On");
        set(OFF, "O'chirilgan", "Ўчирилган", "Выключено", "Off");
        set(LOW, "Past", "Паст", "Низкое", "Low");
        set(MID, "O'rta", "Ўрта", "Среднее", "Medium");
        set(HIGH, "Yuqori", "Юқори", "Высокое", "High");
        set(PAUSE_TITLE, "O'yin to'xtatildi", "Ўйин тўхтатилди", "Игра на паузе", "Game paused");
        set(RESUME, "Davom etish", "Давом этиш", "Продолжить", "Resume");
        set(INVENTORY, "Inventar", "Инвентар", "Инвентарь", "Inventory");
        set(MAIN_MENU, "Asosiy menyu", "Асосий меню", "Главное меню", "Main menu");
        set(QUIT, "Chiqish", "Чиқиш", "Выход", "Quit");
        set(DEAD_TITLE, "Siz o'ldingiz", "Сиз ўлдингиз", "Вы погибли", "You died");
        set(RESPAWN, "Qayta tirilish", "Қайта тирилиш", "Возродиться", "Respawn");
        set(DEAD_HARDCORE, "Xardkor: dunyo tugadi.", "Хардкор: дунё тугади.",
                "Хардкор: мир окончен.", "Hardcore: the world is over.");
        set(INV_TITLE, "Inventar", "Инвентар", "Инвентарь", "Inventory");
        set(INV_HINT, "Blokni tanlang: u pastdagi tanlangan uyaga tushadi",
                "Блокни танланг: у пастдаги танланган уяга тушади",
                "Выберите блок: он попадёт в выбранную ячейку",
                "Pick a block: it goes into the selected slot");
        set(INV_CLOSE, "Yopish", "Ёпиш", "Закрыть", "Close");
        set(INV_NONE, "Bu blok sizda yo'q", "Бу блок сизда йўқ", "Этого блока у вас нет",
                "You do not have this block");
        set(INV_TAB_ALL, "Hammasi", "Ҳаммаси", "Все", "All");
        set(INV_TAB_NATURAL, "Tabiat", "Табиат", "Природа", "Nature");
        set(INV_TAB_WOOD, "Daraxt", "Дарахт", "Дерево", "Wood");
        set(INV_TAB_ORE, "Ruda", "Руда", "Руда", "Ores");
        set(INV_TAB_BUILD, "Qurilish", "Қурилиш", "Стройка", "Building");
        set(INV_TAB_WOOL, "Jun", "Жун", "Шерсть", "Wool");
        set(INV_TAB_ITEM, "Narsalar", "Нарсалар", "Предметы", "Items");
        set(TITLE_CONTINUE, "Davom etish", "Давом этиш", "Продолжить", "Continue");
        set(SAVE_BUTTON, "Saqlash", "Сақлаш", "Сохранить", "Save");
        set(SAVED_TOAST, "Saqlandi", "Сақланди", "Сохранено", "Saved");
        set(SAVE_FAIL, "Saqlanmadi: ", "Сақланмади: ", "Не сохранено: ", "Save failed: ");
        set(LOAD_FAIL, "Saqlangan dunyo o'qilmadi, yangi dunyo ochildi",
                "Сақланган дунё ўқилмади, янги дунё очилди",
                "Сохранённый мир не прочитан, открыт новый мир",
                "The saved world could not be read, a new world started");
        set(CHOSEN, "Tanlangan", "Танланган", "Выбрано", "Selected");
        set(SERVER_OPEN, "Server ochiq, port ", "Сервер очиқ, порт ", "Сервер открыт, порт ", "Server open, port ");
        set(SERVER_JOINED, "Ulandi", "Уланди", "Подключено", "Connected");
        set(SERVER_FAIL, "Server ochilmadi: ", "Сервер очилмади: ", "Сервер не открыт: ", "Server failed: ");
        set(JOIN_FAIL, "Ulanmadi: ", "Уланмади: ", "Не подключено: ", "Join failed: ");
        set(PLAYERS, "o'yinchi", "ўйинчи", "игроков", "players");
        set(LANG_TITLE, "Tilni tanlang", "Тилни танланг", "Выберите язык", "Choose your language");
        set(LANG_HINT, "Tilni asosiy menyuda ham o'zgartirish mumkin",
                "Тилни асосий менюда ҳам ўзгартириш мумкин",
                "Язык можно изменить и в главном меню",
                "You can change the language in the main menu too");
        set(INTRO_HINT, "Space - o'tkazib yuborish", "Space - ўтказиб юбориш",
                "Space - пропустить", "Space - skip");
        set(HINT, "T chat · E inventar · C zoom · F3 ma'lumot",
                "T чат · E инвентар · C зум · F3 маълумот",
                "T чат · E инвентарь · C зум · F3 инфо",
                "T chat · E inventory · C zoom · F3 info");
        set(BREAK_HINT, "Sindirish: sichqoncha chap tugmasi", "Синдириш: сичқонча чап тугмаси",
                "Ломать: левая кнопка мыши", "Break: left mouse button");
        set(HINT_MINIMAL, "Minimal", "Минимал", "Минимум", "Minimal");
        set(HINT_MEDIUM, "O'rta", "Ўрта", "Средне", "Medium");
        set(HINT_MANY, "Ko'p", "Кўп", "Много", "Many");
        set(SAVED, "Saqlandi", "Сақланди", "Сохранено", "Saved");
        set(MODE_LINE, "Rejim", "Режим", "Режим", "Mode");

        set(C_HELP, "Buyruqlar: /gamemode /give /tp /time /seed /heal /kill /spawn /fly /clear /pos /say",
                "Буйруқлар: /gamemode /give /tp /time /seed /heal /kill /spawn /fly /clear /pos /say",
                "Команды: /gamemode /give /tp /time /seed /heal /kill /spawn /fly /clear /pos /say",
                "Commands: /gamemode /give /tp /time /seed /heal /kill /spawn /fly /clear /pos /say");
        set(C_USAGE_GAMEMODE, "Ishlatish: /gamemode survival|creative|hardcore",
                "Ишлатиш: /gamemode survival|creative|hardcore",
                "Используйте: /gamemode survival|creative|hardcore",
                "Use: /gamemode survival|creative|hardcore");
        set(C_UNKNOWN_MODE, "Noma'lum rejim: ", "Номаълум режим: ", "Неизвестный режим: ", "Unknown mode: ");
        set(C_MODE_NOW, "Rejim: ", "Режим: ", "Режим: ", "Mode: ");
        set(C_USAGE_GIVE, "Ishlatish: /give <blok nomi yoki raqami> [son]",
                "Ишлатиш: /give <блок номи ёки рақами> [сон]",
                "Используйте: /give <блок или номер> [кол-во]",
                "Use: /give <block name or id> [count]");
        set(C_NO_BLOCK, "Bunday blok yo'q: ", "Бундай блок йўқ: ", "Нет такого блока: ", "No such block: ");
        set(C_GOT, " olindi", " олинди", " получено", " received");
        set(C_USAGE_TP, "Ishlatish: /tp <x> <y> <z>", "Ишлатиш: /tp <x> <y> <z>",
                "Используйте: /tp <x> <y> <z>", "Use: /tp <x> <y> <z>");
        set(C_TP, "Teleport: ", "Телепорт: ", "Телепорт: ", "Teleport: ");
        set(C_BAD_NUMBER, "Raqam noto'g'ri", "Рақам нотўғри", "Неверное число", "Bad number");
        set(C_USAGE_TIME, "Ishlatish: /time day|night|set <0..1>|add <soniya>",
                "Ишлатиш: /time day|night|set <0..1>|add <сония>",
                "Используйте: /time day|night|set <0..1>|add <сек>",
                "Use: /time day|night|set <0..1>|add <sec>");
        set(C_TIME, "Vaqt: ", "Вақт: ", "Время: ", "Time: ");
        set(C_SEED, "Dunyo urug'i: ", "Дунё уруғи: ", "Сид мира: ", "World seed: ");
        set(C_HEAL, "Sog'liq to'ldirildi", "Соғлиқ тўлдирилди", "Здоровье восстановлено", "Health restored");
        set(C_SPAWN, "Boshlang'ich nuqtaga qaytdingiz", "Бошланғич нуқтага қайтдингиз",
                "Вы вернулись на точку старта", "Back at the start point");
        set(C_FLY_ON, "Uchish yoqildi", "Учиш ёқилди", "Полёт включён", "Flying on");
        set(C_FLY_OFF, "Uchish o'chirildi", "Учиш ўчирилди", "Полёт выключен", "Flying off");
        set(C_FLY_SURVIVAL, "Uchish faqat ijodkor rejimida ishlaydi",
                "Учиш фақат ижодкор режимида ишлайди",
                "Полёт работает только в творческом режиме",
                "Flying works only in creative mode");
        set(C_CLEAR, "Inventar tozalandi", "Инвентар тозаланди", "Инвентарь очищен", "Inventory cleared");
        set(C_POS, "Joylashuv: ", "Жойлашув: ", "Позиция: ", "Position: ");
        set(C_USAGE_SAY, "Ishlatish: /say <matn>", "Ишлатиш: /say <матн>",
                "Используйте: /say <текст>", "Use: /say <text>");
        set(C_UNKNOWN, "Noma'lum buyruq: ", "Номаълум буйруқ: ", "Неизвестная команда: ", "Unknown command: ");
        set(C_JOINED, " qo'shildi", " қўшилди", " подключился", " joined");
        set(C_SERVER_OPENED, "Server ochildi. Port ", "Сервер очилди. Порт ", "Сервер открыт. Порт ", "Server opened. Port ");
        set(C_JOINED_SERVER, "Serverga ulandingiz: ", "Серверга уландингиз: ", "Вы подключились: ", "Joined server: ");
        set(C_DIED, "Siz o'ldingiz. Qayta tirilishingiz mumkin.",
                "Сиз ўлдингиз. Қайта тирилишингиз мумкин.",
                "Вы погибли. Можно возродиться.", "You died. You can respawn.");
        set(C_HARDCORE_DEAD, "Xardkor: dunyo tugadi. Yangi dunyo boshlang.",
                "Хардкор: дунё тугади. Янги дунё бошланг.",
                "Хардкор: мир окончен. Начните новый мир.",
                "Hardcore: the world is over. Start a new world.");
        set(C_RESPAWNED, "Qayta tirildingiz", "Қайта тирилдингиз", "Вы возродились", "You respawned");
        set(C_FELL, "Yiqilishdan", "Йиқилишдан", "От падения", "Fall");
        set(C_DROWN, "Suvda cho'kish", "Сувда чўкиш", "Утопление", "Drowning");
        set(C_STARVE, "Ochlikdan", "Очликдан", "От голода", "Starvation");
        set(C_SELECTED, "Tanlandi: ", "Танланди: ", "Выбрано: ", "Selected: ");
        set(C_CHAT_HELP, "", "", "", "");
        set(C_ZERO, "", "", "", "");
        set(C_DAY, "kun", "кун", "день", "day");
        set(C_NIGHT, "tun", "тун", "ночь", "night");
        set(C_LEFT, " chiqdi", " чиқди", " вышел", " left");
        set(C_WELCOME, "WebsusCraft'ga xush kelibsiz!", "WebsusCraft'га хуш келибсиз!",
                "Добро пожаловать в WebsusCraft!", "Welcome to WebsusCraft!");

        set(SETTINGS_GRAPHICS, "Grafika", "Графика", "Графика", "Graphics");
        set(SETTINGS_CONTROLS, "Boshqaruv", "Бошқарув", "Управление", "Controls");
        set(SETTINGS_SOUND, "Ovoz", "Овоз", "Звук", "Sound");
        set(SETTINGS_LANGUAGE, "Til", "Тил", "Язык", "Language");
        set(SETTINGS_MOUSE, "Sichqoncha", "Сичқонча", "Мышь", "Mouse");
        set(SETTINGS_MODS, "Modlar va sheyderlar", "Модлар ва шейдерлар",
                "Моды и шейдеры", "Mods and shaders");
        set(SETTINGS_SECTIONS, "Bo'limlar", "Бўлимлар", "Разделы", "Sections");
        set(CTRL_FORWARD, "Oldinga", "Олдинга", "Вперёд", "Forward");
        set(CTRL_BACK, "Orqaga", "Орқага", "Назад", "Back");
        set(CTRL_LEFT, "Chapga", "Чапга", "Влево", "Left");
        set(CTRL_RIGHT, "O'ngga", "Ўнгга", "Вправо", "Right");
        set(CTRL_SPRINT, "Yugurish", "Югуриш", "Бег", "Sprint");
        set(CTRL_JUMP, "Sakrash", "Сакраш", "Прыжок", "Jump");
        set(CTRL_INVENTORY, "Inventar", "Инвентар", "Инвентарь", "Inventory");
        set(CTRL_PLACE, "Qo'yish", "Қўйиш", "Поставить", "Place");
        set(CTRL_BREAK, "Sindirish", "Синдириш", "Сломать", "Break");
        set(CTRL_CHAT, "Chat", "Чат", "Чат", "Chat");
        set(CTRL_PAUSE, "Pauza", "Пауза", "Пауза", "Pause");
        set(CTRL_TOGGLE_SPRINT, "Yugurishni almashtirish", "Югуришни алмаштириш",
                "Переключить бег", "Toggle sprint");
        set(CTRL_TOGGLE_CROUCH, "Engashishni almashtirish", "Энгашишни алмаштириш",
                "Переключить присед", "Toggle crouch");
        set(PRESS_KEY, "Tugmani bosing...", "Тугмани босинг...", "Нажмите клавишу...", "Press a key...");
        set(SND_MASTER, "Umumiy", "Умумий", "Общая", "Master");
        set(SND_MUSIC, "Musiqa", "Мусиқа", "Музыка", "Music");
        set(SND_BLOCKS, "Bloklar", "Блоклар", "Блоки", "Blocks");
        set(SND_FX, "Effektlar", "Эффектлар", "Эффекты", "Effects");
        set(INVERT_Y, "Y o'qini teskarilash", "Y ўқини тескарилаш",
                "Инвертировать Y", "Invert Y");
        set(MODS_LABEL, "Modlar", "Модлар", "Моды", "Mods");
        set(SHADERS_LABEL, "Sheyderlar", "Шейдерлар", "Шейдеры", "Shaders");
        set(CHUNK_UNIT, "chunk", "chunk", "чанк", "chunk");
        set(PIECES, "dona", "дона", "шт.", "pcs");
        set(EDITION, "Java nashri", "Java нашри", "Java-издание", "Java edition");
        set(JUMP, "Sakrash", "Сакраш", "Прыжок", "Jump");
        set(DESTROY, "Sindirish", "Синдириш", "Сломать", "Break");
        set(PLACE, "Qo'yish", "Қўйиш", "Поставить", "Place");
        set(CANCEL, "Bekor qilish", "Бекор қилиш", "Отмена", "Cancel");
        set(SEED_TITLE, "Dunyo urug'i (seed)", "Дунё уруғи (seed)", "Сид мира (seed)", "World seed");
        set(SEED_MSG, "Bir seed — bir xil dunyo. Bo'sh qoldirsangiz tasodifiy seed olinadi.",
                "Бир seed — бир хил дунё. Бўш қолдирсангиз тасодифий seed олинади.",
                "Один seed — один и тот же мир. Пустое поле даст случайный seed.",
                "One seed — one same world. An empty field picks a random seed.");
        set(BLOCK_PREFIX, "Blok: ", "Блок: ", "Блок: ", "Block: ");
        set(INV_NOT_PLACE, "Bu narsani dunyoga qo'yib bo'lmaydi",
                "Бу нарсани дунёга қўйиб бўлмайди",
                "Этот предмет нельзя поставить в мир",
                "This item cannot be placed in the world");
    }

    public static String t(int id) {
        String[] row = T[current];
        if (id < 0 || id >= row.length) return "";
        String s = row[id];
        if (s == null) s = T[LOTIN][id];
        return s == null ? "" : s;
    }

    public static String t(int id, String arg) {
        return t(id) + arg;
    }

    /** Block name in the current language. */
    public static String block(int id) {
        if (id <= 0 || id >= Blocks.COUNT) return "";
        String[] row = Blocks.NAME_LANG[current];
        if (id < row.length && row[id] != null) return row[id];
        return Blocks.NAME[id];
    }
}
