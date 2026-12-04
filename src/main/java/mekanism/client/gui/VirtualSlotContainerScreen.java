package mekanism.client.gui;

import mekanism.common.inventory.container.slot.IVirtualSlot;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.glfw.GLFW;

//TODO - 1.22: Heavily re-evaluate this class/make sure nothing has gotten broken
public abstract class VirtualSlotContainerScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {

    private long lastClickTime;
    private int lastClickButton;

    public VirtualSlotContainerScreen(T container, Inventory inv, Component titleIn, int imageWidth, int imageHeight) {
        super(container, inv, titleIn, imageWidth, imageHeight);
    }

    protected abstract boolean isMouseOverSlot(@NotNull Slot slot, double mouseX, double mouseY);

    @Override
    @Deprecated//Don't use directly, this is normally private in ContainerScreen
    protected final boolean isHovering(@NotNull Slot slot, double mouseX, double mouseY) {
        boolean mouseOver = isMouseOverSlot(slot, mouseX, mouseY);
        if (mouseOver && slot instanceof IVirtualSlot) {
            //Fake that the slot is "not" selected so that when this is called by render
            // we don't render hover mask as it will be in the incorrect position
            if (hoveredSlot == null && slot.isActive()) {
                //If needed though we do make sure to update the hovered slot for use elsewhere
                hoveredSlot = slot;
            }
            return false;
        }
        return mouseOver;
    }

    //TODO(port26): In 1.21.1 we overrode renderFloatingItem so that the snapback animation of a stack returning to a virtual slot followed the (moving) slot.
    // In 26.1 the snapback data is private in AbstractContainerScreen so the stack just returns to the position it was recorded with.

    @Override
    @Deprecated//Don't use directly, this is normally private in ContainerScreen
    protected final void extractSlot(@NotNull GuiGraphicsExtractor graphics, @NotNull Slot slot, int mouseX, int mouseY) {
        if (!(slot instanceof IVirtualSlot virtualSlot)) {
            //If we are not a virtual slot, the super method is good enough
            super.extractSlot(graphics, slot, mouseX, mouseY);
            return;
        }
        //Basically a copy of super.extractSlot, except with the rendering at the bottom adjusted
        // for if we are a virtual slot
        ItemStack currentStack = slot.getItem();
        boolean shouldDrawOverlay = false;
        boolean skipStackRendering = slot == this.clickedSlot && !this.draggingItem.isEmpty() && !this.isSplittingStack;
        ItemStack heldStack = menu.getCarried();
        String s = null;
        if (slot == this.clickedSlot && !this.draggingItem.isEmpty() && this.isSplittingStack && !currentStack.isEmpty()) {
            currentStack = currentStack.copyWithCount(currentStack.getCount() / 2);
        } else if (isQuickCrafting && quickCraftSlots.contains(slot) && !heldStack.isEmpty()) {
            if (quickCraftSlots.size() == 1) {
                return;
            }
            if (AbstractContainerMenu.canItemQuickReplace(slot, heldStack, true) && this.menu.canDragTo(slot)) {
                int max = Math.min(heldStack.getMaxStackSize(), slot.getMaxStackSize(heldStack));
                int placed = AbstractContainerMenu.getQuickCraftPlaceCount(this.quickCraftSlots.size(), this.quickCraftingType, heldStack) +
                             (slot.getItem().isEmpty() ? 0 : slot.getItem().getCount());
                if (placed > max) {
                    placed = max;
                    s = ChatFormatting.YELLOW.toString() + max;
                }
                currentStack = heldStack.copyWithCount(placed);
                shouldDrawOverlay = true;
            } else {
                quickCraftSlots.remove(slot);
                recalculateQuickCraftRemaining();
            }
        }
        //Note: We don't include vanilla's no item icon rendering here as virtual slots can just have that set directly, and it simplifies our copy
        //If the slot is a virtual slot, have the GuiSlot that corresponds to it handle the rendering
        virtualSlot.updateRenderInfo(skipStackRendering ? ItemStack.EMPTY : currentStack, shouldDrawOverlay, s);
    }

    public boolean slotClicked(@NotNull Slot slot, int button) {
        //Copy of super.mouseClicked, minus the call to all the sub elements as we know how we are interacting with it
        boolean pickBlockButton = minecraft.options.keyPickItem.matchesMouse(new MouseButtonEvent(0, 0, new MouseButtonInfo(button, 0)));
        long time = Util.getMillis();
        this.doubleclick = this.lastClickSlot == slot && time - this.lastClickTime < 250L && this.lastClickButton == button;
        this.skipNextRelease = false;
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT && button != GLFW.GLFW_MOUSE_BUTTON_RIGHT && !pickBlockButton) {
            checkHotbarMouseClicked(button);
        } else if (slot.index != -1) {
            if (minecraft.options.touchscreen().get()) {
                if (slot.hasItem()) {
                    this.clickedSlot = slot;
                    this.draggingItem = ItemStack.EMPTY;
                    this.isSplittingStack = button == GLFW.GLFW_MOUSE_BUTTON_RIGHT;
                } else {
                    this.clickedSlot = null;
                }
            } else if (!this.isQuickCrafting) {
                if (menu.getCarried().isEmpty()) {
                    if (pickBlockButton) {
                        this.slotClicked(slot, slot.index, button, ContainerInput.CLONE);
                    } else {
                        ContainerInput containerInput = ContainerInput.PICKUP;
                        if (minecraft.hasShiftDown()) {
                            this.lastQuickMoved = slot.hasItem() ? slot.getItem().copy() : ItemStack.EMPTY;
                            containerInput = ContainerInput.QUICK_MOVE;
                        }
                        this.slotClicked(slot, slot.index, button, containerInput);
                    }
                    this.skipNextRelease = true;
                } else {
                    this.isQuickCrafting = true;
                    this.quickCraftingButton = button;
                    this.quickCraftSlots.clear();
                    if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                        this.quickCraftingType = AbstractContainerMenu.QUICKCRAFT_TYPE_CHARITABLE;
                    } else if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
                        this.quickCraftingType = AbstractContainerMenu.QUICKCRAFT_TYPE_GREEDY;
                    } else { //pickBlockButton
                        this.quickCraftingType = AbstractContainerMenu.QUICKCRAFT_TYPE_CLONE;
                    }
                }
            }
        }
        this.lastClickSlot = slot;
        this.lastClickTime = time;
        this.lastClickButton = button;
        return true;
    }

    //Copy of the now private AbstractContainerScreen#checkHotbarMouseClicked
    private void checkHotbarMouseClicked(int button) {
        if (this.hoveredSlot != null && this.menu.getCarried().isEmpty()) {
            MouseButtonEvent event = new MouseButtonEvent(0, 0, new MouseButtonInfo(button, 0));
            if (minecraft.options.keySwapOffhand.matchesMouse(event)) {
                this.slotClicked(this.hoveredSlot, this.hoveredSlot.index, 40, ContainerInput.SWAP);
                return;
            }
            for (int i = 0; i < 9; i++) {
                if (minecraft.options.keyHotbarSlots[i].matchesMouse(event)) {
                    this.slotClicked(this.hoveredSlot, this.hoveredSlot.index, i, ContainerInput.SWAP);
                }
            }
        }
    }
}
