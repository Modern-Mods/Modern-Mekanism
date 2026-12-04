package mekanism.common.item.predicate;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.List;
import mekanism.api.fluid.IExtendedFluidTank;
import mekanism.common.attachments.containers.ContainerType;
import mekanism.common.item.gear.ItemCanteen;
import mekanism.common.registries.MekanismFluids;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.predicates.DataComponentPredicate;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class FullCanteenItemPredicate implements DataComponentPredicate {

    public static final FullCanteenItemPredicate INSTANCE = new FullCanteenItemPredicate();
    public static final Codec<FullCanteenItemPredicate> CODEC = MapCodec.unitCodec(INSTANCE);
    public static final DataComponentPredicate.Type<FullCanteenItemPredicate> TYPE = new DataComponentPredicate.ConcreteType<>(CODEC);

    private FullCanteenItemPredicate() {
    }

    @Override
    public boolean matches(@NotNull DataComponentGetter components) {
        if (components instanceof ItemStack stack && stack.getItem() instanceof ItemCanteen) {
            List<IExtendedFluidTank> tanks = ContainerType.FLUID.getAttachmentContainersIfPresent(stack);
            return !tanks.isEmpty() && tanks.stream().allMatch(tank -> tank.getNeeded() == 0 && tank.getFluid().is(MekanismFluids.NUTRITIONAL_PASTE));
        }
        return false;
    }
}