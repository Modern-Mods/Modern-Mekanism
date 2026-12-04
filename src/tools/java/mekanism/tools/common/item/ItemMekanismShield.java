package mekanism.tools.common.item;

import java.util.function.Consumer;
import mekanism.common.item.TooltipList;
import net.minecraft.world.item.component.TooltipDisplay;
import java.util.List;
import java.util.Optional;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.component.BlocksAttacks;
import mekanism.tools.common.material.BaseMekanismMaterial;
import mekanism.tools.common.util.ToolsUtils;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import org.jetbrains.annotations.NotNull;

public class ItemMekanismShield extends ShieldItem {

    private final BaseMekanismMaterial material;

    public ItemMekanismShield(BaseMekanismMaterial material, Item.Properties properties) {
        super(applyShieldProperties(material, properties));
        this.material = material;
    }

    private static Item.Properties applyShieldProperties(BaseMekanismMaterial material, Item.Properties properties) {
        //Note: The shield durability config allows zero
        if (material.getShieldDurability() > 0) {
            properties.durability(material.getShieldDurability());
        }
        //Same components as the vanilla shield
        return properties.component(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY)
              .repairable(material.getRepairTag())
              .enchantable(material.getEnchantmentValue())
              .equippableUnswappable(EquipmentSlot.OFFHAND)
              .delayedComponent(DataComponents.BLOCKS_ATTACKS, context -> new BlocksAttacks(
                    0.25F,
                    1.0F,
                    List.of(new BlocksAttacks.DamageReduction(90.0F, Optional.empty(), 0.0F, 1.0F)),
                    new BlocksAttacks.ItemDamageFunction(3.0F, 1.0F, 1.0F),
                    Optional.of(context.getOrThrow(DamageTypeTags.BYPASSES_SHIELD)),
                    Optional.of(SoundEvents.SHIELD_BLOCK),
                    Optional.of(SoundEvents.SHIELD_BREAK)
              ))
              .component(DataComponents.BREAK_SOUND, SoundEvents.SHIELD_BREAK);
    }

    @NotNull
    public TagKey<Item> getRepairTag() {
        return material.getRepairTag();
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context, @NotNull TooltipDisplay display, @NotNull Consumer<Component> tooltipAdder,
          @NotNull TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltipAdder, flag);
        ToolsUtils.addDurability(TooltipList.of(tooltipAdder), stack);
    }
}
