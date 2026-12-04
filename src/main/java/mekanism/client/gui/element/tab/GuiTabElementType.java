package mekanism.client.gui.element.tab;

import net.minecraft.client.input.MouseButtonEvent;
import mekanism.client.gui.GuiUtils;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.GuiInsetElement;
import mekanism.client.gui.tooltip.TooltipUtils;
import mekanism.client.render.MekanismRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.level.block.entity.BlockEntity;

public abstract class GuiTabElementType<TILE extends BlockEntity, TAB extends Enum<?> & TabType<TILE>> extends GuiInsetElement<TILE> {

    private final TAB tabType;

    public GuiTabElementType(IGuiWrapper gui, TILE tile, TAB type) {
        super(type.getResource(), gui, tile, -26, type.getYPos(), 26, 18, true);
        tabType = type;
        setTooltip(TooltipUtils.create(tabType.getDescription()));
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        tabType.onClick(dataSource);
    }

    @Override
    protected void colorTab(GuiGraphicsExtractor guiGraphics) {
        GuiUtils.color(guiGraphics, tabType.getTabColor());
    }
}