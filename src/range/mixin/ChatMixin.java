package range.mixin;

import net.minecraft.client.gui.screens.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import range.Overlay;

@Mixin(ChatScreen.class)
abstract class ChatMixin {
    @Inject(method="handleChatInput", at=@At("HEAD"), cancellable=true)
    private void beaconrange$command(String input, boolean history, CallbackInfo ci) {
        String[] parts = input.strip().split("\\s+");
        if (parts[0].equalsIgnoreCase("/brange")) {
            ci.cancel();
            Overlay.command(parts);
        }
    }
}
