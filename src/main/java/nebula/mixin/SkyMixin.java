package nebula.mixin;
import nebula.Module;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.util.math.Vec3d;
@Mixin(net.minecraft.client.world.ClientWorld.class)
public class SkyMixin {
    @Inject(method = "getSkyColor", at = @At("HEAD"), cancellable = true)
    private void nebula(CallbackInfoReturnable<Vec3d> ci) { if (Module.SKY.on) ci.setReturnValue(Vec3d.unpackRgb(Module.SKY.rgb())); }
}
