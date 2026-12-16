package nebula;
import com.google.gson.*;
import java.nio.file.*;
import net.fabricmc.loader.api.FabricLoader;

final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nebula.json");
    static void save() {
        JsonObject root = new JsonObject();
        for (Module m : Module.ALL) {
            JsonObject o = new JsonObject();
            o.addProperty("on", m.on);
            m.settings.forEach((k, n) -> o.addProperty(k, n.v));
            root.add(m.name, o);
        }
        try { Files.writeString(FILE, root.toString()); }
        catch (Exception e) { System.err.println("NEBULA: config save failed: " + e); }
    }
    static void load() {
        if (!Files.exists(FILE)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            for (Module m : Module.ALL) {
                if (!root.has(m.name)) continue;
                JsonObject o = root.getAsJsonObject(m.name);
                if (o.has("on")) m.on = o.get("on").getAsBoolean();
                m.settings.forEach((k, n) -> { if (o.has(k)) n.v = Math.clamp(o.get(k).getAsFloat(), n.min, n.max); });
            }
        } catch (Exception e) { System.err.println("NEBULA: config load failed: " + e); }
    }
}
