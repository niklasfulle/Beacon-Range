package range.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import range.Overlay;

@Mixin(Hud.class)
abstract class HudMixin {
    // Both versions take the graphics extractor first. Only 26.3 also takes DeltaTracker.
    @ModifyVariable(method="extractRenderState", at=@At("HEAD"), argsOnly=true, ordinal=0)
    private GuiGraphicsExtractor beaconrange$hud(GuiGraphicsExtractor graphics) {
        Overlay.hud(graphics);
        return graphics;
    }
}
