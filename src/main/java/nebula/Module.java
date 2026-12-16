package nebula;
import java.util.*;
import net.minecraft.util.math.MathHelper;

public final class Module {
    public static final class Num {
        public final float min, max; public float v;
        Num(float v, float min, float max) { this.v = v; this.min = min; this.max = max; }
    }
    public final String name, category;
    public boolean on;
    public float anim;
    public final Map<String, Num> settings = new LinkedHashMap<>();
    static final List<Module> ALL = new ArrayList<>();
    private Module(String c, String n) { category = c; name = n; ALL.add(this); }
    static Module of(String c, String n) { return new Module(c, n); }
    Module set(String n, float v, float min, float max) { settings.put(n, new Num(v, min, max)); return this; }
    Module color(float hue) { return set("Цвет", hue, 0, 0.99f); }
    public float get(String n) { return settings.get(n).v; }
    public int rgb() { return MathHelper.hsvToRgb(get("Цвет"), 0.7f, 1f); }

    public static final Module
        HIT = of("Combat Visuals", "Hit Particles").color(0.75f).set("Количество", 16, 4, 48).set("Размер", 1, 0.3f, 2),
        DAMAGE = of("Combat Visuals", "Damage Indicator").color(0.0f),
        DEATH = of("Effects", "Death Burst").color(0.85f).set("Количество", 60, 10, 150),
        TRAIL = of("Particles", "Trails").color(0.6f).set("Размер", 1, 0.3f, 2),
        ORBIT = of("Particles", "Orbits").color(0.5f).set("Радиус", 1, 0.5f, 2).set("Скорость", 1, 0.2f, 4),
        HAT = of("Cosmetics", "China Hat").color(0.75f).set("Размер", 0.6f, 0.3f, 1).set("Прозрачность", 0.9f, 0.2f, 1),
        BLOCK = of("World", "Block Overlay").color(0.75f).set("Прозрачность", 1, 0.2f, 1),
        BRIGHT = of("World", "FullBright"),
        TIME = of("World", "Time Changer").set("Время", 18000, 0, 23999),
        WEATHER = of("World", "Weather Changer").set("Дождь", 0, 0, 1).set("Гроза", 0, 0, 1),
        SKY = of("World", "Sky Color").color(0.72f),
        CROSS = of("HUD", "Crosshair").color(0.5f).set("Длина", 5, 2, 12).set("Зазор", 2, 0, 8),
        INFO = of("HUD", "Info").color(0.75f).set("X", 0.01f, 0, 0.8f).set("Y", 0.02f, 0, 0.8f).set("Фон", 0.6f, 0, 1),
        ARMOR = of("HUD", "Armor").set("X", 0.01f, 0, 0.9f).set("Y", 0.6f, 0, 0.9f),
        PERF = of("Settings", "Максимум FPS");
}
