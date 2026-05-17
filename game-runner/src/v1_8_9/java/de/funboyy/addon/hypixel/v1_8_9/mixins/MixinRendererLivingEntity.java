package de.funboyy.addon.hypixel.v1_8_9.mixins;

import com.llamalad7.mixinextras.sugar.Local;
import de.funboyy.addon.hypixel.api.Hypixel;
import de.funboyy.addon.hypixel.core.HypixelAddon;
import de.funboyy.addon.hypixel.v1_8_9.RenderHelper;
import net.labymod.api.client.entity.player.GameMode;
import net.labymod.api.client.entity.player.Player;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.scoreboard.ScorePlayerTeam;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RendererLivingEntity.class)
public abstract class MixinRendererLivingEntity<T extends EntityLivingBase> extends Render<T> {

  protected MixinRendererLivingEntity(final RenderManager manager) {
    super(manager);
  }

  @Shadow
  protected abstract void renderLayers(final T entity, final float limbSwing, final float limbSwingAmount,
      final float partialTicks, final float ageInTicks, final float headYaw, final float headPitch, final float scale);

  @Inject(
      method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V",
      at = @At(
          value = "INVOKE",
          target = "Lnet/minecraft/client/renderer/entity/RendererLivingEntity;renderModel(Lnet/minecraft/entity/EntityLivingBase;FFFFFF)V",
          ordinal = 0
      )
  )
  private void hypixel$preOutlineRender(final T entity, final double x, final double y, final double z,
      final float entityYaw, final float partialTicks, final CallbackInfo callbackInfo) {

    if (!this.hypixel$isEnabled()) {
      return;
    }

    GlStateManager.enableColorMaterial();
    RenderHelper.enableOutlineMode(this.hypixel$getTeamColor(entity));
  }

  @Inject(
      method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V",
      at = @At(
          value = "INVOKE",
          target = "Lnet/minecraft/client/renderer/entity/RendererLivingEntity;renderModel(Lnet/minecraft/entity/EntityLivingBase;FFFFFF)V",
          shift = Shift.AFTER,
          ordinal = 0
      )
  )
  private void hypixel$postOutlineRender(final T entity, final double x, final double y, final double z,
      final float entityYaw, final float partialTicks, final CallbackInfo callbackInfo,
      @Local(ordinal = 9) final float limbSwing, @Local(ordinal = 8) final float limbSwingAmount,
      @Local(ordinal = 6) final float ageInTicks, @Local(ordinal = 4) final float headYaw,
      @Local(ordinal = 5) final float headPitch) {

    if (!this.hypixel$isEnabled()) {
      return;
    }

    if (!(entity instanceof Player player) || player.gameMode() != GameMode.SPECTATOR) {
      this.renderLayers(entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, headYaw, headPitch, 0.0625F);
    }

    RenderHelper.disableOutlineMode();
    GlStateManager.disableColorMaterial();
  }

  @Inject(
      method = "setScoreTeamColor",
      at = @At("HEAD"),
      cancellable = true,
      order = 500
  )
  private void hypixel$enableGlowingColor(final T entity, final CallbackInfoReturnable<Boolean> returnable) {
    if (!this.hypixel$isEnabled()) {
      return;
    }

    returnable.setReturnValue(RenderHelper.disableBrightness());
    returnable.cancel();
  }

  @Inject(
      method = "unsetScoreTeamColor",
      at = @At("HEAD"),
      cancellable = true,
      order = 500
  )
  private void hypixel$disableGlowingColor(final CallbackInfo callbackInfo) {
    if (!this.hypixel$isEnabled()) {
      return;
    }

    RenderHelper.enableBrightness();
    callbackInfo.cancel();
  }

  @Unique
  private boolean hypixel$isEnabled() {
    final Hypixel hypixel = HypixelAddon.get();

    return hypixel.isEnabled() && hypixel.configuration().glowing().get();
  }

  @Unique
  private int hypixel$getTeamColor(final T entity) {
    int color = 16777215;

    if (entity instanceof EntityPlayer) {
      final ScorePlayerTeam team = (ScorePlayerTeam) entity.getTeam();

      if (team != null) {
        final String prefix = FontRenderer.getFormatFromString(team.getColorPrefix());

        if (prefix.length() >= 2) {
          color = this.getFontRendererFromRenderManager().getColorCode(prefix.charAt(1));
        }
      }
    }

    return color;
  }

}
