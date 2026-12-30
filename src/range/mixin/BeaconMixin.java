package range.mixin;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import range.BeaconData;
import range.Overlay;

@Mixin(BeaconBlockEntity.class)
abstract class BeaconMixin implements BeaconData {
    @Shadow private int levels;
    @Shadow private Holder<MobEffect> primaryPower;
    @Shadow private Holder<MobEffect> secondaryPower;
    @Unique private double beaconrange$paper = -1;

    public int beaconrange$tier() { return levels; }
    public double beaconrange$radius() { return beaconrange$paper; }
    public void beaconrange$effects(java.util.Map<String,Integer> effects) {
        range.Powers.add(effects,levels,
            primaryPower==null?null:primaryPower.value().getDisplayName().getString(),
            secondaryPower==null?null:secondaryPower.value().getDisplayName().getString());
    }

    @Inject(method="loadAdditional", at=@At("TAIL"))
    private void beaconrange$load(ValueInput input, CallbackInfo ci) {
        beaconrange$paper = input.getDoubleOr("Paper.Range", -1);
    }

    @Inject(method="setLevel", at=@At("TAIL"))
    private void beaconrange$track(Level level, CallbackInfo ci) {
        if (level.isClientSide()) Overlay.track((BeaconBlockEntity)(Object)this);
    }
}
