package com.boundingelf10.fec.mixin;

import com.boundingelf10.fec.cosmetics.CosmeticsPipeline;
import com.boundingelf10.fec.emotes.EmoteTimeline;
import com.boundingelf10.fec.ui.TimelineBar;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.moulberry.flashback.keyframe.handler.KeyframeHandler;
import com.moulberry.flashback.keyframe.handler.MinecraftKeyframeHandler;
import com.moulberry.flashback.state.EditorState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(value = EditorState.class, remap = false)
public class MixinEditorState {

	@Unique
	private static final boolean fec$hasStampedApply = fec$hasStampedApply();

	@Inject(method = "applyKeyframes(Lcom/moulberry/flashback/keyframe/handler/KeyframeHandler;FJ)V", at = @At("HEAD"), require = 0)
	private void fec$applyEssentialKeyframes(KeyframeHandler keyframeHandler, float tick, long stamp, CallbackInfo ci) {
		fec$apply(keyframeHandler, tick, stamp);
	}

	@Inject(method = "applyKeyframes(Lcom/moulberry/flashback/keyframe/handler/KeyframeHandler;F)V", at = @At("HEAD"), require = 0)
	private void fec$applyEssentialKeyframesLegacy(KeyframeHandler keyframeHandler, float tick, CallbackInfo ci) {
		if (!fec$hasStampedApply) {
			fec$apply(keyframeHandler, tick, 0L);
		}
	}

	@Unique
	private void fec$apply(KeyframeHandler keyframeHandler, float tick, long stamp) {
		if (keyframeHandler instanceof MinecraftKeyframeHandler) {
			EditorState editorState = (EditorState) (Object) this;
			CosmeticsPipeline.apply(editorState, tick, stamp);
			EmoteTimeline.apply(editorState, tick, stamp);
		}
	}

	@Unique
	private static boolean fec$hasStampedApply() {
		try {
			EditorState.class.getMethod("applyKeyframes", KeyframeHandler.class, float.class, long.class);
			return true;
		} catch (NoSuchMethodException e) {
			return false;
		}
	}

	@Inject(method = "markDirty", at = @At("HEAD"))
	private void fec$reapplyEmotesAfterEdit(CallbackInfo ci) {
		EmoteTimeline.reapply();
	}

	// an open-ended bar would push the end of the export range out to about a billion ticks
	@ModifyExpressionValue(method = "getFirstAndLastTicksInTracks", at = @At(value = "INVOKE", target = "Lcom/moulberry/flashback/keyframe/Keyframe;getCustomWidthInTicks()F"), require = 0)
	private float fec$ignoreOpenEndedWidth(float width) {
		return width == TimelineBar.OPEN_ENDED ? -1.0F : width;
	}
}
