package mekanism.client.gui.element.tab;

import net.minecraft.client.input.MouseButtonEvent;
import mekanism.client.gui.GuiUtils;
import mekanism.client.SpecialColors;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.tooltip.TooltipUtils;
import mekanism.client.render.MekanismRenderer;
import mekanism.common.MekanismLang;
import mekanism.common.inventory.container.QIOItemViewerContainer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;

public class GuiTargetDirectionTab extends GuiInsetToggleElement<QIOItemViewerContainer> {

    private static final Tooltip QIO_TRANSFER_TO_WINDOW = TooltipUtils.create(MekanismLang.QIO_TRANSFER_TO_WINDOW);
    private static final Tooltip QIO_TRANSFER_TO_FREQUENCY = TooltipUtils.create(MekanismLang.QIO_TRANSFER_TO_FREQUENCY);

    public GuiTargetDirectionTab(IGuiWrapper gui, QIOItemViewerContainer holder, int y) {
        super(gui, holder, -26, y, 26, 18, true, getButtonLocation("crafting_in"), getButtonLocation("crafting_out"), QIOItemViewerContainer::shiftClickIntoFrequency);
    }

    @Override
    public void updateTooltip(int mouseX, int mouseY) {
        //Note: This is backwards as it describes what the button will be doing
        setTooltip(dataSource.shiftClickIntoFrequency() ? QIO_TRANSFER_TO_WINDOW : QIO_TRANSFER_TO_FREQUENCY);
    }

    @Override
    protected void colorTab(GuiGraphicsExtractor guiGraphics) {
        GuiUtils.color(guiGraphics, SpecialColors.TAB_TARGET_DIRECTION);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        dataSource.toggleTargetDirection();
    }
}