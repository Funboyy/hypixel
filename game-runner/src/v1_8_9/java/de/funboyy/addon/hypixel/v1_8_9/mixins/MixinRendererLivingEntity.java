package de.funboyy.addon.hypixel.v1_8_9.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import de.funboyy.addon.hypixel.api.Hypixel;
import de.funboyy.addon.hypixel.core.HypixelAddon;
import de.funboyy.addon.hypixel.v1_8_9.RenderHelper;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RendererLivingEntity.class)
public abstract class MixinRendererLivingEntity<T extends EntityLivingBase> {

  @Shadow
  protected abstract void renderModel(final T entity, final float limbSwing, final float limbSwingAmount,
      final float ageInTicks, final float headYaw, final float headPitch, final float scale);

  @Shadow
  protected abstract void renderLayers(final T entity, final float limbSwing, final float limbSwingAmount,
      final float partialTicks, final float ageInTicks, final float headYaw, final float headPitch, final float scale);

  @WrapOperation(
      method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V",
      at = @At(
          value = "INVOKE",
          target = "Lnet/minecraft/client/renderer/entity/RendererLivingEntity;renderModel(Lnet/minecraft/entity/EntityLivingBase;FFFFFF)V",
          ordinal = 0
      )
  )
  private void hypixel$outlineRender(
      final RendererLivingEntity<T> renderer,
      final T entity,
      final float limbSwing,
      final float limbSwingAmount,
      final float ageInTicks,
      final float headYaw,
      final float headPitch,
      final float scale,
      final Operation<Void> original,
      @Local(argsOnly = true, ordinal = 1) final float partialTicks
  ) {

    if (this.hypixel$isDisabled()) {
      original.call(renderer, entity, limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale);
      return;
    }

    this.renderModel(entity, limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale);

    if (!(entity instanceof EntityPlayer player) || !player.isSpectator()) {
      this.renderLayers(entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, headYaw, headPitch, scale);
    }
  }

  @Inject(
      method = "setScoreTeamColor",
      at = @At(
          value = "INVOKE",
          target = "Lnet/minecraft/client/renderer/GlStateManager;disableLighting()V"
      ),
      cancellable = true
  )
  private void hypixel$enableGlowingColor(final CallbackInfoReturnable<Boolean> returnable, @Local final int color) {
    if (this.hypixel$isDisabled()) {
      return;
    }

    RenderHelper.disableBrightness();
    GlStateManager.enableColorMaterial();
    RenderHelper.enableOutlineMode(color);

    returnable.setReturnValue(true);
  }

  @Inject(
      method = "unsetScoreTeamColor",
      at = @At("HEAD"),
      cancellable = true
  )
  private void hypixel$disableGlowingColor(final CallbackInfo callbackInfo) {
    if (this.hypixel$isDisabled()) {
      return;
    }

    RenderHelper.disableOutlineMode();
    GlStateManager.disableColorMaterial();
    RenderHelper.enableBrightness();

    callbackInfo.cancel();
  }

  @Unique
  private boolean hypixel$isDisabled() {
    final Hypixel hypixel = HypixelAddon.get();

    return !hypixel.isEnabled() || !hypixel.configuration().glowing().get();
  }

}
