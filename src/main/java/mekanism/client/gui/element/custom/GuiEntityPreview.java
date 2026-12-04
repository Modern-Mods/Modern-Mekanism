package mekanism.client.gui.element.custom;

import net.minecraft.client.input.MouseButtonEvent;
import java.util.function.Supplier;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.GuiElement;
import mekanism.client.gui.element.GuiInnerScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.joml.Vector2f;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class GuiEntityPreview extends GuiElement {

    private static final Quaternionf PREVIEW_ANGLE = new Quaternionf().rotateZ(Mth.PI);

    private final Supplier<LivingEntity> preview;
    private final int scale;
    private final float xOffset;
    private final float yOffset;

    private float rotation;

    public GuiEntityPreview(IGuiWrapper gui, int x, int y, int size, Supplier<LivingEntity> preview) {
        this(gui, x, y, size, size, preview);
    }

    public GuiEntityPreview(IGuiWrapper gui, int x, int y, int width, int height, Supplier<LivingEntity> preview) {
        super(gui, x, y, width, height);
        int size = Math.min(this.width, this.height);
        this.scale = size / 2;
        this.xOffset = this.width / 2F;
        this.yOffset = this.height - 2 - (this.height - size) / 2F;
        this.preview = preview;
    }

    @Override
    public void drawBackground(@NotNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        super.drawBackground(guiGraphics, mouseX, mouseY, partialTicks);
        renderBackgroundTexture(guiGraphics, GuiInnerScreen.SCREEN, GuiInnerScreen.SCREEN_SIZE, GuiInnerScreen.SCREEN_SIZE);
    }

    @Override
    public void renderForeground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        super.renderForeground(guiGraphics, mouseX, mouseY);
        LivingEntity preview = this.preview.get();
        float oldBodyRot = preview.yBodyRot;
        float oldYRot = preview.getYRot();
        //Apply our rotation to the entity
        preview.yBodyRot = 180.0F + rotation * 20.0F;
        preview.setYRot(180.0F + rotation * 40.0F);
        //Note: The picture in picture state takes screen coordinates (it ignores the pose), and centers the entity in the given area, so we offset it
        // so that the entity's origin ends up at the same spot as before
        Vector2f min = guiGraphics.pose().transformPosition(relativeX, relativeY, new Vector2f());
        EntityRenderState renderState = minecraft.getEntityRenderDispatcher().getRenderer(preview).createRenderState(preview, 1.0F);
        renderState.shadowPieces.clear();
        renderState.outlineColor = 0;
        int x0 = Mth.floor(min.x);
        int y0 = Mth.floor(min.y);
        guiGraphics.entity(renderState, scale, new Vector3f(0, (yOffset - height / 2F) / scale, 0), PREVIEW_ANGLE, null, x0, y0, x0 + width, y0 + height);
        //Reset the values to what they were before we applied the rotation, even though our one use case doesn't actually care
        // as we only use the preview entity for rendering, so the correct rotation gets set every time before it is rendered
        preview.yBodyRot = oldBodyRot;
        preview.setYRot(oldYRot);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        super.onClick(event, doubleClick);
        setDragging(true);
    }

    @Override
    public void onDrag(MouseButtonEvent event, double deltaX, double deltaY) {
        double mouseX = event.x();
        double mouseY = event.y();
        super.onDrag(event, deltaX, deltaY);
        if (isDragging()) {
            rotation = Mth.wrapDegrees(rotation - (float) (deltaX / 10));
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        if (isMouseOver(mouseX, mouseY)) {
            rotation = Mth.wrapDegrees(rotation + (float) deltaY);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, deltaX, deltaY);
    }
}