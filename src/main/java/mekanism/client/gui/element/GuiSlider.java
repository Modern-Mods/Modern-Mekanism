package mekanism.client.gui.element;

import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import java.util.function.DoubleConsumer;
import mekanism.client.gui.GuiUtils;
import mekanism.client.gui.IGuiWrapper;
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.MekanismUtils.ResourceType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

public class GuiSlider extends GuiElement {

    private static final Identifier SLIDER = MekanismUtils.getResource(ResourceType.GUI, "smooth_slider.png");

    private final DoubleConsumer callback;

    private double value;

    public GuiSlider(IGuiWrapper gui, int x, int y, int width, DoubleConsumer callback) {
        super(gui, x, y, width, 12);
        this.callback = callback;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    @Override
    public void renderBackgroundOverlay(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        super.renderBackgroundOverlay(guiGraphics, mouseX, mouseY);
        GuiUtils.fill(guiGraphics, relativeX + 2, relativeY + 3, width - 4, 6, 0xFF555555);
        int posX = (int) (value * (width - 6));
        GuiUtils.blit(guiGraphics, SLIDER, relativeX + posX, relativeY, 0, 0, 7, 12, 12, 12);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        super.onClick(event, doubleClick);
        set(mouseX, mouseY);
        setDragging(true);
    }

    @Override
    public void onDrag(MouseButtonEvent event, double deltaX, double deltaY) {
        double mouseX = event.x();
        double mouseY = event.y();
        super.onDrag(event, deltaX, deltaY);
        if (isDragging()) {
            set(mouseX, mouseY);
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        int i = event.scancode();
        int j = event.modifiers();
        if (super.keyPressed(event)) {
            return true;
        }
        double shift;
        if (isPreviousButton(key) && value > 0) {
            shift = -0.01;
        } else if (isNextButton(key) && value < 1) {
            shift = 0.01;
        } else {
            return false;
        }
        value = Mth.clamp(value + shift, 0, 1);
        callback.accept(value);
        return true;
    }

    private void set(double mouseX, double mouseY) {
        double oldValue = value;
        value = Mth.clamp(((mouseX - getX() - 2) / (width - 6)), 0, 1);
        if (!Mth.equal(value, oldValue)) {
            callback.accept(value);
        }
    }

    private boolean isPreviousButton(int key) {
        return key == GLFW.GLFW_KEY_UP || key == GLFW.GLFW_KEY_LEFT;
    }

    private boolean isNextButton(int key) {
        return key == GLFW.GLFW_KEY_DOWN || key == GLFW.GLFW_KEY_RIGHT;
    }
}
