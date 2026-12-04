package mekanism.client.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;

/**
 * Gui element render state that allows submitting arbitrary vertices (in groups of 4 as the gui pipelines use {@link com.mojang.blaze3d.vertex.VertexFormat.Mode#QUADS})
 * with a color per vertex and optionally uv coordinates. This is the replacement for the manual {@code Tesselator}/{@code BufferBuilder} usage the gui had in 1.21.1.
 */
public record GuiVertexRenderState(RenderPipeline pipeline, TextureSetup textureSetup, Matrix3x2f pose, float[] x, float[] y, @Nullable float[] u, @Nullable float[] v,
                                   int[] color, @Nullable ScreenRectangle scissorArea, @Nullable ScreenRectangle bounds) implements GuiElementRenderState {

    /**
     * Submits the vertices to the gui render state. The vertex count must be a multiple of four. If {@code u} and {@code v} are not null the pipeline must be one that has uv
     * data such as {@link net.minecraft.client.renderer.RenderPipelines#GUI_TEXTURED}.
     */
    public static void submit(GuiGraphicsExtractor guiGraphics, RenderPipeline pipeline, TextureSetup textureSetup, float[] x, float[] y, @Nullable float[] u,
          @Nullable float[] v, int[] color) {
        Matrix3x2f pose = new Matrix3x2f(guiGraphics.pose());
        ScreenRectangle scissor = guiGraphics.peekScissorStack();
        guiGraphics.submitGuiElementRenderState(new GuiVertexRenderState(pipeline, textureSetup, pose, x, y, u, v, color, scissor, getBounds(x, y, pose, scissor)));
    }

    @Override
    public void buildVertices(VertexConsumer vertexConsumer) {
        for (int i = 0; i < x.length; i++) {
            VertexConsumer vertex = vertexConsumer.addVertexWith2DPose(pose, x[i], y[i]);
            if (u != null && v != null) {
                vertex.setUv(u[i], v[i]);
            }
            vertex.setColor(color[i]);
        }
    }

    @Nullable
    private static ScreenRectangle getBounds(float[] x, float[] y, Matrix3x2f pose, @Nullable ScreenRectangle scissor) {
        if (x.length == 0) {
            return null;
        }
        float minX = x[0], maxX = x[0], minY = y[0], maxY = y[0];
        for (int i = 1; i < x.length; i++) {
            minX = Math.min(minX, x[i]);
            maxX = Math.max(maxX, x[i]);
            minY = Math.min(minY, y[i]);
            maxY = Math.max(maxY, y[i]);
        }
        int left = (int) Math.floor(minX);
        int top = (int) Math.floor(minY);
        ScreenRectangle bounds = new ScreenRectangle(left, top, (int) Math.ceil(maxX) - left, (int) Math.ceil(maxY) - top).transformMaxBounds(pose);
        return scissor != null ? scissor.intersection(bounds) : bounds;
    }
}
