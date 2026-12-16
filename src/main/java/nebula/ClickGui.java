package nebula;
import java.util.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

final class ClickGui extends Screen {
    private static String category = "Combat Visuals";
    private static final List<String> CATS = List.of("Combat Visuals", "World", "HUD", "Effects", "Particles", "Cosmetics", "Settings");
    private Module expanded;
    private Module.Num drag;
    private int scroll;
    private float open;
    ClickGui() { super(Text.literal("NEBULA")); }
    private int left() { return width / 2 - 170; }
    private int top() { return height / 2 - 105; }

    @Override public void render(DrawContext c, int mx, int my, float delta) {
        open += (1 - open) * Math.min(1, delta * 0.35f);
        int x = left(), y = top() + (int) ((1 - open) * 20);
        c.fill(0, 0, width, height, (int) (open * 150) << 24);
        for (int i = 5; i > 0; i--) c.fill(x - i, y - i, x + 340 + i, y + 210 + i, 0x128B5CF6);
        c.fillGradient(x, y, x + 340, y + 210, 0xF5151027, 0xF5090812);
        c.drawTextWithShadow(textRenderer, "✦ NEBULA", x + 12, y + 10, 0xFFB79CFF);
        for (int i = 0; i < CATS.size(); i++) {
            boolean sel = CATS.get(i).equals(category);
            if (sel) c.fill(x + 6, y + 30 + i * 22, x + 102, y + 48 + i * 22, 0x558B5CF6);
            c.drawTextWithShadow(textRenderer, CATS.get(i), x + 12, y + 35 + i * 22, sel ? -1 : 0xFF8D87A8);
        }
        c.enableScissor(x + 110, y + 8, x + 334, y + 202);
        int row = y + 10 - scroll;
        for (Module m : Module.ALL) {
            if (!m.category.equals(category)) continue;
            m.anim += ((m.on ? 1 : 0) - m.anim) * Math.min(1, delta * 0.5f);
            c.fill(x + 112, row, x + 330, row + 20, 0x22FFFFFF);
            c.drawTextWithShadow(textRenderer, m.name, x + 119, row + 6, -1);
            c.fill(x + 300, row + 5, x + 324, row + 15, m.on ? 0xFF8B5CF6 : 0xFF3A354D);
            int knob = x + 301 + (int) (m.anim * 14);
            c.fill(knob, row + 6, knob + 8, row + 14, -1);
            row += 22;
            if (m != expanded) continue;
            for (var e : m.settings.entrySet()) {
                var n = e.getValue();
                String value = String.format(Locale.ROOT, n.max > 100 ? "%.0f" : "%.2f", n.v);
                c.drawTextWithShadow(textRenderer, e.getKey() + (e.getKey().equals("Цвет") ? "" : ": " + value), x + 119, row + 2, 0xFFC9C4DC);
                if (e.getKey().equals("Цвет"))
                    for (int i = 0; i < 100; i++) c.fill(x + 220 + i, row + 3, x + 221 + i, row + 9, 0xFF000000 | MathHelper.hsvToRgb(i / 101f, 0.7f, 1));
                else c.fill(x + 220, row + 5, x + 320, row + 7, 0xFF3A354D);
                int k = x + 220 + (int) ((n.v - n.min) / (n.max - n.min) * 100);
                c.fill(k - 1, row + 1, k + 2, row + 11, -1);
                row += 14;
            }
        }
        c.disableScissor();
        c.drawTextWithShadow(textRenderer, "ЛКМ: вкл · ПКМ: настройки", x + 112, y + 214, 0xFF8D87A8);
    }

    private void slide(double mx) {
        float t = (float) MathHelper.clamp((mx - left() - 220) / 100, 0, 1);
        drag.v = drag.min + t * (drag.max - drag.min);
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        int x = left(), y = top();
        for (int i = 0; i < CATS.size(); i++)
            if (mx >= x + 6 && mx < x + 102 && my >= y + 30 + i * 22 && my < y + 48 + i * 22) {
                category = CATS.get(i); scroll = 0; expanded = null; return true;
            }
        if (mx < x + 112 || mx > x + 330 || my < y + 8 || my > y + 202) return false;
        int row = y + 10 - scroll;
        for (Module m : Module.ALL) {
            if (!m.category.equals(category)) continue;
            if (my >= row && my < row + 20) {
                if (button == 0) m.on = !m.on; else expanded = expanded == m ? null : m;
                return true;
            }
            row += 22;
            if (m != expanded) continue;
            for (var n : m.settings.values()) {
                if (my >= row && my < row + 14 && mx >= x + 216) { drag = n; slide(mx); return true; }
                row += 14;
            }
        }
        return false;
    }
    @Override public boolean mouseDragged(double mx, double my, int b, double dx, double dy) { if (drag != null) slide(mx); return true; }
    @Override public boolean mouseReleased(double mx, double my, int b) { drag = null; return true; }
    @Override public boolean mouseScrolled(double mx, double my, double h, double v) { scroll = Math.max(0, scroll - (int) (v * 14)); return true; }
    @Override public void removed() { Config.save(); }
    @Override public boolean shouldPause() { return false; }
}
