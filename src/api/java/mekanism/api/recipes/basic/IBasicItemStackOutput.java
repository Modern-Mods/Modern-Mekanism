package mekanism.api.recipes.basic;

import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.ItemStack;

public interface IBasicItemStackOutput {

    /**
     * For Serializer use. DO NOT MODIFY RETURN VALUE.
     *
     * @return the uncopied basic output
     */
    ItemStack getOutputRaw();

    /**
     * For Serializer use. Deferred form of the output, which can exist before item components are bound.
     */
    ItemStackTemplate getOutputTemplate();
}
