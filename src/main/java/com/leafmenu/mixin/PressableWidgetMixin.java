package com.leafmenu.mixin;

import com.leafmenu.LeafField;
import com.leafmenu.LeafMenuConfig;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.PressableWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PressableWidget.class)
public abstract class PressableWidgetMixin {
	/** drawMessage chay sau khi ve nen nut va truoc khi ve chu -> la nam giua nen va chu. */
	@Inject(method = "drawMessage(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/font/TextRenderer;I)V",
		at = @At("HEAD"))
	private void leafmenu$leaves(DrawContext ctx, TextRenderer tr, int color, CallbackInfo ci) {
		if (!LeafMenuConfig.leaves) return;
		PressableWidget self = (PressableWidget) (Object) this;
		if (!self.active || self.getWidth() < 40 || self.getHeight() < 16) return;
		LeafField.draw(ctx, self.getX(), self.getY(), self.getWidth(), self.getHeight(), self.isHovered());
	}
}
