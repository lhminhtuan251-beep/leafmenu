package com.leafmenu.mixin;

import com.leafmenu.LeafMenuConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.MusicTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MusicTracker.class)
public class MusicTrackerMixin {
	/** Khong phat nhac menu goc khi dang o menu (nhac cua video thay the). */
	@Inject(method = "tick()V", at = @At("HEAD"), cancellable = true)
	private void leafmenu$noVanillaMenuMusic(CallbackInfo ci) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (LeafMenuConfig.music && mc.world == null) ci.cancel();
	}
}
