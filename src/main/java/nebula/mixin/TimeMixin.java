package nebula.mixin;
import nebula.Module;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(net.minecraft.client.world.ClientWorld.Properties.class)
public class TimeMixin {
    @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
    private void nebula(CallbackInfoReturnable<Long> ci) { if (Module.TIME.on) ci.setReturnValue((long) Module.TIME.get("Время")); }
}
