package de.funboyy.addon.hypixel.v1_8_9.mixinplugin;

import java.util.ArrayList;
import java.util.List;
import net.labymod.api.Laby;
import net.labymod.api.mixin.ConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;

@ConfigPlugin
public class HypixelMixinConfigPlugin implements IMixinConfigPlugin {

  private final List<String> optiFineMixins = new ArrayList<>();
  private final List<String> vanillaMixins = new ArrayList<>();

  public HypixelMixinConfigPlugin() {
    this.addMixin(this.optiFineMixins, "MixinRenderGlobalOptiFine");
    this.addMixin(this.vanillaMixins, "MixinRenderGlobalVanilla");
  }

  private void addMixin(final List<String> mixins, final String path) {
    mixins.add("de.funboyy.addon.hypixel.v1_8_9.mixins." + path);
  }

  @Override
  public boolean shouldApplyMixin(final String targetClassName, final String mixinClassName) {
    final boolean hasOptiFine = Laby.references().optiFine().isOptiFinePresent();

    if (hasOptiFine) {
      return !this.vanillaMixins.contains(mixinClassName);
    }

    return !this.optiFineMixins.contains(mixinClassName);
  }

  @Override
  public List<String> getMixins() {
    return List.of();
  }

}
