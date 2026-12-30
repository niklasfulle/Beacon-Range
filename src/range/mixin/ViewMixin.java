package range.mixin;

import net.minecraft.client.renderer.extract.LevelExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import range.Overlay;

@Mixin(LevelExtractor.class)
abstract class ViewMixin {
    @Inject(method="extractGizmos", at=@At("HEAD"))
    private void beaconrange$draw(CallbackInfo ci) {
        try (var collector = ((LevelExtractor)(Object)this).collectPerFrameMainThreadGizmos()) {
            Overlay.draw();
        }
    }
}
