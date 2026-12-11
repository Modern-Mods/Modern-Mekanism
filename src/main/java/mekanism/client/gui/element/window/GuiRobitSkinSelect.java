package mekanism.client.gui.element.window;

import mekanism.api.robit.RobitSkin;
import mekanism.api.text.EnumColor;
import mekanism.client.gui.GuiMekanism;
import mekanism.client.gui.element.button.TranslationButton;
import mekanism.client.gui.element.scroll.GuiRobitSkinSelectScroll;
import mekanism.client.gui.robit.GuiRobitMain;
import mekanism.common.MekanismLang;
import mekanism.common.entity.EntityRobit;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.inventory.container.SelectedWindowData.WindowType;
import mekanism.common.lib.Color;
import mekanism.common.network.PacketUtils;
import mekanism.common.network.to_server.PacketGuiInteract;
import mekanism.common.network.to_server.PacketGuiInteract.GuiInteractionEntity;
import mekanism.common.network.to_server.robit.PacketRobitSkin;
import mekanism.common.network.to_server.robit.PacketRobitTint;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.ResourceKey;

public class GuiRobitSkinSelect extends GuiWindow {

    private final GuiRobitSkinSelectScroll selection;
    private final EntityRobit robit;
    private boolean tintEnabled;
    private int tintColor;
    private boolean eyeTintEnabled;
    private int eyeTintColor;

    public GuiRobitSkinSelect(GuiRobitMain gui, int x, int y, EntityRobit robit) {
        super(gui, x, y, 168, 214, WindowType.SKIN_SELECT);
        this.robit = robit;
        this.tintEnabled = robit.isTinted();
        this.tintColor = robit.getTintColor();
        this.eyeTintEnabled = robit.isEyeTinted();
        this.eyeTintColor = robit.getEyeTintColor();
        selection = addChild(new GuiRobitSkinSelectScroll(gui(), relativeX + 6, relativeY + 18, this.robit, () -> gui.getMenu().getUnlockedSkins()));
        //Colors of the robit and of its eyes. The tint also colors the white parts of the skin, but not its face. The on/off option is inside of the color window and
        // the buttons are green while their tint is on
        addChild(new TranslationButton(gui, relativeX + 6, relativeY + 165, 74, 20, MekanismLang.ROBIT_TINT_COLOR, (element, mouseX, mouseY) -> {
            gui.addWindow(new GuiColorWindow(gui, (getGuiWidth() - 174) / 2, (getGuiHeight() - 136) / 2, false, Color.rgb(tintColor), color -> tintColor = color.rgb(),
                  MekanismLang.ROBIT_TINT.translate(), enabled -> tintEnabled = enabled));
            return true;
        }, () -> tintEnabled ? EnumColor.BRIGHT_GREEN : EnumColor.DARK_GRAY));
        addChild(new TranslationButton(gui, relativeX + 86, relativeY + 165, 76, 20, MekanismLang.ROBIT_EYE_TINT_COLOR, (element, mouseX, mouseY) -> {
            gui.addWindow(new GuiColorWindow(gui, (getGuiWidth() - 174) / 2, (getGuiHeight() - 136) / 2, false, Color.rgb(eyeTintColor), color -> eyeTintColor = color.rgb(),
                  MekanismLang.ROBIT_EYE_TINT_COLOR.translate(), enabled -> eyeTintEnabled = enabled));
            return true;
        }, () -> eyeTintEnabled ? EnumColor.BRIGHT_GREEN : EnumColor.DARK_GRAY));
        addChild(new TranslationButton(gui, relativeX + width / 2 - 61, relativeY + 189, 60, 20, MekanismLang.BUTTON_CANCEL, this::close));
        addChild(new TranslationButton(gui, relativeX + width / 2 + 1, relativeY + 189, 60, 20, MekanismLang.BUTTON_CONFIRM, (element, mouseX, mouseY) -> {
            ResourceKey<RobitSkin> selectedSkin = selection.getSelectedSkin();
            if (selectedSkin != this.robit.getSkin()) {
                PacketUtils.sendToServer(new PacketRobitSkin(this.robit, selectedSkin));
            }
            if (tintEnabled != this.robit.isTinted() || tintColor != this.robit.getTintColor() || eyeTintEnabled != this.robit.isEyeTinted() || eyeTintColor != this.robit.getEyeTintColor()) {
                PacketUtils.sendToServer(new PacketRobitTint(this.robit, tintEnabled, tintColor, eyeTintEnabled, eyeTintColor));
            }
            return close(element, mouseX, mouseY);
        }));
        gui.getMenu().startTracking(MekanismContainer.SKIN_SELECT_WINDOW, gui.getMenu());
        PacketUtils.sendToServer(new PacketGuiInteract(GuiInteractionEntity.CONTAINER_TRACK_SKIN_SELECT, this.robit, MekanismContainer.SKIN_SELECT_WINDOW));
    }

    @Override
    public void close() {
        super.close();
        PacketUtils.sendToServer(new PacketGuiInteract(GuiInteractionEntity.CONTAINER_STOP_TRACKING, robit, MekanismContainer.SKIN_SELECT_WINDOW));
        ((MekanismContainer) ((GuiMekanism<?>) gui()).getMenu()).stopTracking(MekanismContainer.SKIN_SELECT_WINDOW);
    }

    @Override
    public void renderForeground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        super.renderForeground(guiGraphics, mouseX, mouseY);
        drawTitleText(guiGraphics, MekanismLang.ROBIT_SKIN_SELECT.translate(), 7);
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        // only allow clicks here
        return true;
    }

    @Override
    protected boolean isFocusOverlay() {
        return true;
    }
}
