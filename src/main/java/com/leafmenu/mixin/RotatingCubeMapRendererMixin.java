package com.leafmenu.mixin;

import com.leafmenu.LeafMenuClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.RotatingCubeMapRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RotatingCubeMapRenderer.class)
public class RotatingCubeMapRendererMixin {
	/** Tat panorama goc de video nen hien ra. */
	@Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;IIZ)V", at = @At("HEAD"), cancellable = true)
	private void leafmenu$noPanorama(DrawContext ctx, int w, int h, boolean rotate, CallbackInfo ci) {
		if (LeafMenuClient.menuVideoMode()) ci.cancel();
	}
}
