package nebula.mixin;
import nebula.Module;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(net.minecraft.client.render.LightmapTextureManager.class)
public class LightMixin {
    @Inject(method = "getBrightness", at = @At("HEAD"), cancellable = true)
    private static void nebula(CallbackInfoReturnable<Float> ci) { if (Module.BRIGHT.on) ci.setReturnValue(1f); }
}
