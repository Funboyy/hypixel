package de.funboyy.addon.hypixel.v1_8_9;

import java.nio.FloatBuffer;
import net.labymod.api.client.gfx.GlConst;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public class RenderHelper {

  private static final FloatBuffer COLOR_BUFFER = BufferUtils.createFloatBuffer(4);

  public static void enableBrightness() {
    GlStateManager.enableLighting();
    GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
    GlStateManager.enableTexture2D();
    GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
  }

  public static boolean disableBrightness() {
    GlStateManager.disableLighting();
    GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
    GlStateManager.disableTexture2D();
    GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
    return true;
  }

  public static void enableOutlineMode(final int color) {
    final float red = (float) (color >> 16 & 255) / 255.0F;
    final float green = (float) (color >> 8 & 255) / 255.0F;
    final float blue = (float) (color & 255) / 255.0F;

    COLOR_BUFFER.put(0, red);
    COLOR_BUFFER.put(1, green);
    COLOR_BUFFER.put(2, blue);
    COLOR_BUFFER.put(3, 1.0F);

    GL11.glTexEnvfv(GlConst.GL_TEXTURE_ENV, GlConst.GL_TEXTURE_ENV_COLOR, COLOR_BUFFER);

    GL11.glTexEnvi(GlConst.GL_TEXTURE_ENV, GlConst.GL_TEXTURE_ENV_MODE, GlConst.GL_COMBINE);
    GL11.glTexEnvi(GlConst.GL_TEXTURE_ENV, GlConst.GL_COMBINE_RGB, GlConst.GL_REPLACE);
    GL11.glTexEnvi(GlConst.GL_TEXTURE_ENV, GlConst.GL_SOURCE0_RGB, GlConst.GL_CONSTANT);
    GL11.glTexEnvi(GlConst.GL_TEXTURE_ENV, GlConst.GL_OPERAND0_RGB, GlConst.GL_SRC_COLOR);
    GL11.glTexEnvi(GlConst.GL_TEXTURE_ENV, GlConst.GL_COMBINE_ALPHA, GlConst.GL_REPLACE);
    GL11.glTexEnvi(GlConst.GL_TEXTURE_ENV, GlConst.GL_SOURCE0_ALPHA, GlConst.GL_TEXTURE);
    GL11.glTexEnvi(GlConst.GL_TEXTURE_ENV, GlConst.GL_OPERAND0_ALPHA, GlConst.GL_SRC_ALPHA);
  }

  public static void disableOutlineMode() {
    GL11.glTexEnvi(GlConst.GL_TEXTURE_ENV, GlConst.GL_TEXTURE_ENV_MODE, GlConst.GL_MODULATE);
    GL11.glTexEnvi(GlConst.GL_TEXTURE_ENV, GlConst.GL_COMBINE_RGB, GlConst.GL_MODULATE);
    GL11.glTexEnvi(GlConst.GL_TEXTURE_ENV, GlConst.GL_COMBINE_ALPHA, GlConst.GL_MODULATE);
    GL11.glTexEnvi(GlConst.GL_TEXTURE_ENV, GlConst.GL_SOURCE0_RGB, GlConst.GL_TEXTURE);
    GL11.glTexEnvi(GlConst.GL_TEXTURE_ENV, GlConst.GL_SOURCE0_ALPHA, GlConst.GL_TEXTURE);
    GL11.glTexEnvi(GlConst.GL_TEXTURE_ENV, GlConst.GL_OPERAND0_RGB, GlConst.GL_SRC_COLOR);
    GL11.glTexEnvi(GlConst.GL_TEXTURE_ENV, GlConst.GL_OPERAND0_ALPHA, GlConst.GL_SRC_ALPHA);
  }

}
