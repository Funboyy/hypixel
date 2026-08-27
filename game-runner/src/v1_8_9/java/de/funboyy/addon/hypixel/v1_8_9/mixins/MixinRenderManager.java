package de.funboyy.addon.hypixel.v1_8_9.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.funboyy.addon.hypixel.api.Hypixel;
import de.funboyy.addon.hypixel.api.legacy.LegacyEntity;
import de.funboyy.addon.hypixel.core.HypixelAddon;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RenderManager.class)
public class MixinRenderManager {

  @Shadow
  private boolean renderOutlines;

  @WrapOperation(
      method = "doRenderEntity",
      at = @At(
          value = "INVOKE",
          target = "Lnet/minecraft/client/renderer/entity/RenderManager;renderDebugBoundingBox(Lnet/minecraft/entity/Entity;DDDFF)V"
      )
  )
  private void hypixel$fixHitBoxGlow(final RenderManager manager, final Entity entity, final double x,
      final double y, final double z, final float entityYaw, final float partialTicks, final Operation<Void> original) {

    if (this.renderOutlines) {
      return;
    }

    original.call(manager, entity, x, y, z, entityYaw, partialTicks);
  }

  @WrapOperation(
      method = "renderEntitySimple",
      at = @At(
          value = "INVOKE",
          target = "Lnet/minecraft/client/renderer/entity/RenderManager;renderEntityStatic(Lnet/minecraft/entity/Entity;FZ)Z"
      )
  )
  private boolean murder$checkGlowing(final RenderManager manager, final Entity entity,
      final float partialTicks, final boolean debugBoundingBox, final Operation<Boolean> original) {

    if (!this.renderOutlines) {
      return original.call(manager, entity, partialTicks, debugBoundingBox);
    }

    if (this.hypixel$isDisabled()) {
      return false;
    }

    if (!(entity instanceof LegacyEntity legacyEntity)) {
      return false;
    }

    if (!legacyEntity.isGlowing()) {
      return false;
    }

    return original.call(manager, entity, partialTicks, debugBoundingBox);
  }

  @Unique
  private boolean hypixel$isDisabled() {
    final Hypixel hypixel = HypixelAddon.get();

    return !hypixel.isEnabled() || !hypixel.configuration().glowing().get();
  }

}
