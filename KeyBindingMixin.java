package com.settings1.mixin;

import com.settings1.MultiBinds;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Hooks the same two entry points vanilla uses when a key is pressed/released,
// so extra keys react instantly (no waiting for the next tick).
@Mixin(KeyBinding.class)
public class KeyBindingMixin {
    @Inject(method = "onKeyPressed", at = @At("HEAD"))
    private static void settings1$onKeyPressed(InputUtil.Key key, CallbackInfo ci) {
        MultiBinds.onPress(key.getCode());
    }

    @Inject(method = "setKeyPressed", at = @At("HEAD"))
    private static void settings1$setKeyPressed(InputUtil.Key key, boolean pressed, CallbackInfo ci) {
        MultiBinds.onState(key.getCode(), pressed);
    }
}
