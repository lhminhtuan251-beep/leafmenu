package com.leafmenu.mixin;

import com.leafmenu.LeafMenuClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public class ScreenMixin {
	/** Khong lam mo video nen. */
	@Inject(method = "applyBlur(Lnet/minecraft/client/gui/DrawContext;)V", at = @At("HEAD"), cancellable = true)
	private void leafmenu$noBlur(DrawContext ctx, CallbackInfo ci) {
		if (LeafMenuClient.menuVideoMode()) ci.cancel();
	}
}
