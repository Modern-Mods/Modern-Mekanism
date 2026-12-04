package mekanism.additions.client;

import com.mojang.serialization.MapCodec;
import mekanism.additions.common.item.ItemWalkieTalkie.WalkieData;
import mekanism.additions.common.registries.AdditionsDataComponents;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Item model property for the channel of a walkie talkie (zero if it is turned off)
 */
public class WalkieChannelProperty implements RangeSelectItemModelProperty {

    private static final WalkieChannelProperty INSTANCE = new WalkieChannelProperty();
    public static final MapCodec<WalkieChannelProperty> MAP_CODEC = MapCodec.unit(INSTANCE);

    private WalkieChannelProperty() {
    }

    @Override
    public float get(@NotNull ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        WalkieData data = stack.getOrDefault(AdditionsDataComponents.WALKIE_DATA, WalkieData.DEFAULT);
        return data.running() ? data.channel() : 0;
    }

    @NotNull
    @Override
    public MapCodec<WalkieChannelProperty> type() {
        return MAP_CODEC;
    }
}
