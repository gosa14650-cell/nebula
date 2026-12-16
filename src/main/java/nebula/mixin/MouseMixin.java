package nebula.mixin;
import nebula.Module;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(net.minecraft.client.Mouse.class)
public class MouseMixin {
    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void nebula(long window, int button, int action, int mods, CallbackInfo ci) {
        var mc = net.minecraft.client.MinecraftClient.getInstance();
        if (action == 1 && button == 0 && mc.currentScreen == null) { nebula.Nebula.CLICKS.add(System.currentTimeMillis()); if (nebula.Nebula.CLICKS.size() > 100) nebula.Nebula.CLICKS.pollFirst(); }
    }
}
