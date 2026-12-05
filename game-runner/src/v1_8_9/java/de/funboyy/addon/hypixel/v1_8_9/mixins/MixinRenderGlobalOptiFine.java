package de.funboyy.addon.hypixel.v1_8_9.mixins;

import com.llamalad7.mixinextras.sugar.Local;
import de.funboyy.addon.hypixel.api.Hypixel;
import de.funboyy.addon.hypixel.api.legacy.LegacyEntity;
import de.funboyy.addon.hypixel.core.HypixelAddon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(RenderGlobal.class)
public class MixinRenderGlobalOptiFine {

  @Final
  @Shadow
  private Minecraft mc;

  @ModifyVariable(
      method = "renderEntities",
      at = @At(
          value = "STORE",
          ordinal = 0
      ),
      ordinal = 3
  )
  private boolean hypixel$checkGlow(final boolean value, @Local(ordinal = 2) final Entity entity,
      @Local(ordinal = 0) final double x, @Local(ordinal = 1) final double y,
      @Local(ordinal = 2) final double z, @Local(ordinal = 0, argsOnly = true) final ICamera camera) {

    if (this.hypixel$isDisabled()) {
      return value;
    }

    if (entity.isInRangeToRender3d(x, y, z)
        && (entity.ignoreFrustumCheck
        || camera.isBoundingBoxInFrustum(entity.getEntityBoundingBox())
        || entity.riddenByEntity == this.mc.thePlayer)
        && (entity instanceof LegacyEntity legacyEntity && legacyEntity.isGlowing())) {

      return true;
    }

    return value && (!(entity instanceof EntityPlayer)
        || this.mc.gameSettings.keyBindSpectatorOutlines.isKeyDown());
  }

  @Unique
  private boolean hypixel$isDisabled() {
    final Hypixel hypixel = HypixelAddon.get();

    return !hypixel.isEnabled() || !hypixel.configuration().glowing().get();
  }

}
