package mekanism.client.render.item.block;

import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import mekanism.common.tile.qio.TileEntityQIODriveArray.DriveStatus;
import mekanism.common.registries.MekanismDataComponents;
import mekanism.common.lib.frequency.IFrequencyItem;
import mekanism.common.lib.frequency.FrequencyType;
import mekanism.common.content.qio.QIOFrequency;
import mekanism.common.content.qio.IQIODriveItem;
import mekanism.common.attachments.qio.DriveMetadata;
import mekanism.common.attachments.containers.ContainerType;
import mekanism.common.attachments.FrequencyAware;
import mekanism.api.inventory.IInventorySlot;
import com.mojang.serialization.MapCodec;
import java.util.List;
import mekanism.client.model.baked.DriveArrayBakedModel;
import mekanism.client.render.MekanismRenderer;
import mekanism.client.render.item.MekanismISTER;
import mekanism.common.tile.qio.TileEntityQIODriveArray;
import mekanism.client.render.lib.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class RenderDriveArrayItem extends MekanismISTER {

    @Override
    protected void renderByItem(@NotNull ItemStack stack, @NotNull PoseStack matrix, @NotNull MultiBufferSource renderer, @NotNull SubmitNodeCollector collector,
          int light, int overlayLight, boolean hasFoil) {
        List<IInventorySlot> inventorySlots = ContainerType.ITEM.getAttachmentContainersIfPresent(stack);
        byte[] driveStatus = new byte[TileEntityQIODriveArray.DRIVE_SLOTS];
        boolean hasFrequency = hasFrequency(stack);
        boolean allEmpty = true;
        for (int i = 0; i < driveStatus.length; i++) {
            DriveStatus status;
            ItemStack driveStack;
            if (i < inventorySlots.size()) {
                driveStack = inventorySlots.get(i).getStack();
            } else {
                driveStack = ItemStack.EMPTY;
            }
            if (driveStack.isEmpty() || !(driveStack.getItem() instanceof IQIODriveItem driveItem)) {
                status = DriveStatus.NONE;
            } else {
                DriveMetadata metadata = driveStack.getOrDefault(MekanismDataComponents.DRIVE_METADATA, DriveMetadata.EMPTY);
                if (metadata.isEmpty()) {
                    status = DriveStatus.NONE;
                } else if (hasFrequency) {
                    allEmpty = false;
                    long countCapacity = driveItem.getCountCapacity(driveStack);
                    if (metadata.count() == countCapacity) {
                        //If we are at max item capacity: Full
                        status = DriveStatus.FULL;
                    } else if (metadata.types() == driveItem.getTypeCapacity(driveStack) || metadata.count() >= countCapacity * 0.75) {
                        //If we are at max type capacity OR we are at 75% or more capacity: Near full
                        status = DriveStatus.NEAR_FULL;
                    } else {
                        //Otherwise: Ready
                        status = DriveStatus.READY;
                    }
                } else {
                    allEmpty = false;
                    status = DriveStatus.OFFLINE;
                }
            }
            driveStatus[i] = status.status();
        }
        if (!allEmpty) {//Only bother actually rendering if there are some drives that aren't empty
            MekanismRenderer.putQuads(renderer.getBuffer(RenderTypes.entityCutoutCull(TextureAtlas.LOCATION_BLOCKS)), matrix.last(), DriveArrayBakedModel.getDriveQuads(driveStatus, Direction.NORTH),
                  light, overlayLight, -1);
        }
    }

    private boolean hasFrequency(ItemStack stack) {
        if (stack.getItem() instanceof IFrequencyItem frequencyItem && frequencyItem.getFrequencyType() == FrequencyType.QIO) {
            FrequencyAware<QIOFrequency> frequencyAware = stack.getOrDefault(MekanismDataComponents.QIO_FREQUENCY, FrequencyAware.none());
            return frequencyAware.identity().isPresent() && frequencyAware.getOwner() != null;
        }
        return false;
    }

    public record Unbaked() implements SpecialModelRenderer.Unbaked<ItemStack> {

        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());

        @NotNull
        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }

        @Override
        public RenderDriveArrayItem bake(@NotNull SpecialModelRenderer.BakingContext context) {
            return new RenderDriveArrayItem();
        }
    }
}
