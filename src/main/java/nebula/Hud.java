package nebula;
import static nebula.Module.*;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

final class Hud {
    static void render(DrawContext c, float damage) {
        var mc = MinecraftClient.getInstance();
        var p = mc.player;
        if (p == null || mc.options.hudHidden) return;
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();
        var font = mc.textRenderer;
        if (INFO.on) {
            long now = System.currentTimeMillis();
            while (!Nebula.CLICKS.isEmpty() && now - Nebula.CLICKS.peekFirst() > 1000) Nebula.CLICKS.pollFirst();
            var entry = mc.getNetworkHandler().getPlayerListEntry(p.getUuid());
            String[] lines = {
                "NEBULA  " + p.getName().getString(),
                String.format(Locale.ROOT, "XYZ %.1f %.1f %.1f", p.getX(), p.getY(), p.getZ()),
                "FPS " + mc.getCurrentFps() + "  CPS " + Nebula.CLICKS.size(),
                "Ping " + (entry == null ? 0 : entry.getLatency()) + " ms"};
            int x = (int) (INFO.get("X") * w), y = (int) (INFO.get("Y") * h);
            c.fill(x, y, x + 130, y + 52, (int) (INFO.get("Фон") * 255) << 24 | 0x0D0B1A);
            c.fill(x, y, x + 2, y + 52, 0xFF000000 | INFO.rgb());
            for (int i = 0; i < lines.length; i++)
                c.drawTextWithShadow(font, lines[i], x + 7, y + 5 + i * 11, i == 0 ? 0xFF000000 | INFO.rgb() : -1);
        }
        if (ARMOR.on) {
            int x = (int) (ARMOR.get("X") * w), y = (int) (ARMOR.get("Y") * h) + 54;
            for (var stack : p.getArmorItems()) {
                if (!stack.isEmpty()) { c.drawItem(stack, x, y); c.drawItemInSlot(font, stack, x, y); }
                y -= 18;
            }
        }
        if (CROSS.on && mc.options.getPerspective().isFirstPerson()) {
            int x = w / 2, y = h / 2, l = (int) CROSS.get("Длина"), g = (int) CROSS.get("Зазор"), col = 0xFF000000 | CROSS.rgb();
            c.fill(x - g - l, y, x - g, y + 1, col); c.fill(x + g + 1, y, x + g + l + 1, y + 1, col);
            c.fill(x, y - g - l, x + 1, y - g, col); c.fill(x, y + g + 1, x + 1, y + g + l + 1, col);
        }
        if (DAMAGE.on && damage > 0)
            c.drawTextWithShadow(font, String.format(Locale.ROOT, "-%.1f", damage), w / 2 + 12, h / 2 - 16, 0xFF000000 | DAMAGE.rgb());
    }
}
