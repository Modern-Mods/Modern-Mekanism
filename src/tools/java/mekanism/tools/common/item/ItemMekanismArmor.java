package mekanism.tools.common.item;

import java.util.function.Consumer;
import mekanism.common.item.TooltipList;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import mekanism.tools.common.util.ToolsUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;

public class ItemMekanismArmor extends Item {

    public ItemMekanismArmor(ArmorMaterial material, ArmorType armorType, Item.Properties properties) {
        super(properties.humanoidArmor(material, armorType));
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context, @NotNull TooltipDisplay display, @NotNull Consumer<Component> tooltipAdder,
          @NotNull TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltipAdder, flag);
        ToolsUtils.addDurability(TooltipList.of(tooltipAdder), stack);
    }
}
