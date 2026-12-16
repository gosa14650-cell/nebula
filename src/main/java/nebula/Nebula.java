package nebula;
import static nebula.Module.*;
import java.util.ArrayDeque;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.*;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.*;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.*;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

public final class Nebula implements ClientModInitializer {
    public static final ArrayDeque<Long> CLICKS = new ArrayDeque<>();
    private static LivingEntity target;
    private static float lastHealth, damage;
    private static int targetTicks, damageTicks, age;

    public void onInitializeClient() {
        Config.load();
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding("NEBULA menu", GLFW.GLFW_KEY_RIGHT_SHIFT, "NEBULA"));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.wasPressed()) mc.setScreen(new ClickGui());
            if (mc.world == null || mc.player == null) { target = null; return; }
            if (!mc.isPaused()) tick(mc);
        });
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient && entity instanceof LivingEntity e && !player.isSpectator()) {
                target = e; lastHealth = e.getHealth(); targetTicks = 60;
                if (HIT.on) burst(e, HIT.rgb(), HIT.get("Количество"), HIT.get("Размер"));
            }
            return ActionResult.PASS;
        });
        HudRenderCallback.EVENT.register((ctx, counter) -> Hud.render(ctx, damageTicks > 0 ? damage : 0));
        WorldRenderEvents.BLOCK_OUTLINE.register((ctx, o) -> {
            if (!BLOCK.on) return true;
            var mc = MinecraftClient.getInstance();
            if (mc.crosshairTarget == null || mc.crosshairTarget.getType() != HitResult.Type.BLOCK) return true;
            var shape = o.blockState().getOutlineShape(mc.world, o.blockPos());
            if (shape.isEmpty()) return true;
            Box box = shape.getBoundingBox().offset(o.blockPos()).expand(0.002).offset(-o.cameraX(), -o.cameraY(), -o.cameraZ());
            int c = BLOCK.rgb();
            WorldRenderer.drawBox(ctx.matrixStack(), ctx.consumers().getBuffer(RenderLayer.getLines()), box,
                (c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f, BLOCK.get("Прозрачность"));
            return false;
        });
        WorldRenderEvents.AFTER_ENTITIES.register(ctx -> {
            var mc = MinecraftClient.getInstance();
            if (!HAT.on || mc.player == null || mc.options.getPerspective().isFirstPerson() || mc.player.isInvisible()) return;
            Vec3d p = mc.player.getLerpedPos(ctx.tickCounter().getTickDelta(true)).subtract(ctx.camera().getPos());
            MatrixStack ms = ctx.matrixStack();
            VertexConsumer buf = ctx.consumers().getBuffer(RenderLayer.getLines());
            float r = HAT.get("Размер"), base = (float) p.y + mc.player.getHeight() + 0.05f;
            int color = (int) (HAT.get("Прозрачность") * 255) << 24 | HAT.rgb();
            int sides = PERF.on ? 16 : 40;
            Vec3d top = new Vec3d(p.x, base + r * 0.5, p.z);
            for (int i = 0; i < sides; i++) {
                double a = i * Math.PI * 2 / sides, b = (i + 1) * Math.PI * 2 / sides;
                Vec3d v = new Vec3d(p.x + Math.cos(a) * r, base, p.z + Math.sin(a) * r);
                line(buf, ms, v, new Vec3d(p.x + Math.cos(b) * r, base, p.z + Math.sin(b) * r), color);
                line(buf, ms, v, top, color);
            }
        });
    }

    private static void line(VertexConsumer buf, MatrixStack ms, Vec3d a, Vec3d b, int color) {
        Vec3d n = b.subtract(a).normalize();
        for (Vec3d v : new Vec3d[]{a, b})
            buf.vertex(ms.peek(), (float) v.x, (float) v.y, (float) v.z).color(color)
               .normal(ms.peek(), (float) n.x, (float) n.y, (float) n.z);
    }

    private static void dust(int rgb, float size, double x, double y, double z) {
        var color = new Vector3f((rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f);
        MinecraftClient.getInstance().world.addParticle(new DustParticleEffect(color, size), x, y, z, 0, 0, 0);
    }

    private static void burst(Entity e, int rgb, float count, float size) {
        int n = (int) (PERF.on ? count / 4 : count);
        var r = e.getWorld().random;
        for (int i = 0; i < n; i++)
            dust(rgb, size, e.getParticleX(1), e.getY() + r.nextDouble() * e.getHeight(), e.getParticleZ(1));
    }

    private static void tick(MinecraftClient mc) {
        age++;
        if (damageTicks > 0) damageTicks--;
        if (target != null) {
            float h = target.getHealth();
            if (h < lastHealth && DAMAGE.on) { damage = lastHealth - h; damageTicks = 20; }
            lastHealth = h;
            if (h <= 0) { if (DEATH.on) burst(target, DEATH.rgb(), DEATH.get("Количество"), 1.3f); target = null; }
            else if (--targetTicks <= 0 || target.isRemoved() || target.getWorld() != mc.world) target = null;
        }
        var p = mc.player;
        if (p.isInvisible() || (PERF.on && age % 3 != 0)) return;
        if (TRAIL.on && (p.getX() != p.prevX || p.getZ() != p.prevZ))
            dust(TRAIL.rgb(), TRAIL.get("Размер"), p.getX(), p.getY() + 0.15, p.getZ());
        if (ORBIT.on) {
            double a = age * 0.15 * ORBIT.get("Скорость"), r = ORBIT.get("Радиус");
            for (int i = 0; i < 2; i++, a += Math.PI)
                dust(ORBIT.rgb(), 0.6f, p.getX() + Math.cos(a) * r, p.getY() + 1, p.getZ() + Math.sin(a) * r);
        }
    }
}
