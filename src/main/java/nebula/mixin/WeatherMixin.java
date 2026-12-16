package nebula.mixin;
import nebula.Module;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(net.minecraft.world.World.class)
public class WeatherMixin {
    @Inject(method = "getRainGradient", at = @At("HEAD"), cancellable = true)
    private void rain(float delta, CallbackInfoReturnable<Float> ci) {
        if (Module.WEATHER.on && ((net.minecraft.world.World) (Object) this).isClient) ci.setReturnValue(Module.WEATHER.get("Дождь"));
    }
    @Inject(method = "getThunderGradient", at = @At("HEAD"), cancellable = true)
    private void thunder(float delta, CallbackInfoReturnable<Float> ci) {
        if (Module.WEATHER.on && ((net.minecraft.world.World) (Object) this).isClient) ci.setReturnValue(Module.WEATHER.get("Гроза"));
    }
}
