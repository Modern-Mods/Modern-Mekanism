package mekanism.client.recipe_viewer.jei;

import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.input.MouseButtonEvent;
import mekanism.client.gui.element.GuiElement;
import mezz.jei.api.gui.inputs.IJeiGuiEventListener;
import net.minecraft.client.gui.navigation.ScreenRectangle;

public class MekJeiWidget implements IJeiGuiEventListener {

    private final ScreenRectangle area;
    private final GuiElement element;

    public MekJeiWidget(GuiElement element) {
        this.element = element;
        this.area = element.getRectangle();
    }

    @Override
    public final ScreenRectangle getArea() {
        return area;
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        //Shift the mouse positions to being global instead of relative
        mouseX += element.getX();
        mouseY += element.getY();
        element.mouseMoved(mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        //Shift the mouse positions to being global instead of relative
        mouseX += element.getX();
        mouseY += element.getY();
        return element.mouseClicked(new MouseButtonEvent(mouseX, mouseY, new MouseButtonInfo(button, 0)), false);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        //Shift the mouse positions to being global instead of relative
        mouseX += element.getX();
        mouseY += element.getY();
        return element.mouseReleased(new MouseButtonEvent(mouseX, mouseY, new MouseButtonInfo(button, 0)));
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        //Shift the mouse positions to being global instead of relative
        mouseX += element.getX();
        mouseY += element.getY();
        return element.mouseDragged(new MouseButtonEvent(mouseX, mouseY, new MouseButtonInfo(button, 0)), dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        //Shift the mouse positions to being global instead of relative
        mouseX += element.getX();
        mouseY += element.getY();
        return element.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(double mouseX, double mouseY, int keyCode, int scanCode, int modifiers) {
        return element.keyPressed(new KeyEvent(keyCode, scanCode, modifiers));
    }
}